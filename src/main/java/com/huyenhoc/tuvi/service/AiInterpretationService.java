package com.huyenhoc.tuvi.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.huyenhoc.tuvi.algorithm.ZiweiEngine;
import com.huyenhoc.tuvi.model.TuViModels.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * Dịch vụ Luận Giải & Hỏi-Đáp Tử Vi bằng Google Gemini AI.
 * Luôn đọc dữ liệu lá số chuẩn từ ZiweiEngine để AI không bịa vị trí sao.
 */
@Service
public class AiInterpretationService {

    private static final String GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent";
    private static final String GEMINI_STREAM_URL = "https://generativelanguage.googleapis.com/v1beta/models/%s:streamGenerateContent?alt=sse";
    private static final String FALLBACK_MODEL = "gemini-3.5-flash-lite";
    private static final Set<String> ALLOWED_MODELS = Set.of(
            "gemini-3.5-flash-lite",
            "gemini-3.5-flash",
            "gemini-3.1-pro-preview",
            "gemini-flash-latest"
    );

    private final ZiweiEngine ziweiEngine;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    @Value("${ai.gemini.api-key:}")
    private String apiKey;

    @Value("${ai.gemini.model:gemini-3.5-flash-lite}")
    private String defaultModel;

    public AiInterpretationService(ZiweiEngine ziweiEngine, ObjectMapper objectMapper) {
        this.ziweiEngine = ziweiEngine;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();
    }

    public static class ChatMessage {
        public String role; // "user" or "model"
        public String text;
    }

    public static class AiAskRequest {
        public ChartRequest chartRequest;
        public String mode; // "chat" or "deep"
        public String question;
        public String model;
        public Integer selectedPalaceBranch;
        public List<ChatMessage> history = new ArrayList<>();
    }

    public static class AiAskResponse {
        public boolean success;
        public String answer;
        public String modelUsed;
        public String notice;
        public String error;
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    public Map<String, Object> getStatus() {
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("configured", isConfigured());
        status.put("defaultModel", resolveModel(defaultModel));
        status.put("models", List.of(
                Map.of("id", "gemini-3.5-flash-lite", "label", "Gemini 3.5 Flash Lite (Nhanh • Free)"),
                Map.of("id", "gemini-3.5-flash", "label", "Gemini 3.5 Flash (Cân bằng)"),
                Map.of("id", "gemini-3.1-pro-preview", "label", "Gemini 3.1 Pro (Suy luận sâu)")
        ));
        return status;
    }

    public AiAskResponse ask(AiAskRequest req) {
        AiAskResponse res = new AiAskResponse();
        if (!isConfigured()) {
            res.success = false;
            res.error = "Chưa cấu hình GEMINI_API_KEY trên máy chủ.";
            return res;
        }
        if (req == null || req.chartRequest == null) {
            res.success = false;
            res.error = "Thiếu thông tin lá số để luận giải.";
            return res;
        }

        boolean isDeep = "deep".equalsIgnoreCase(req.mode);
        if (!isDeep && (req.question == null || req.question.isBlank())) {
            res.success = false;
            res.error = "Vui lòng nhập câu hỏi cần luận giải.";
            return res;
        }

        ChartResponse chart = ziweiEngine.calculateChart(req.chartRequest);
        String chartContext = buildStructuredChartContext(chart, req.chartRequest, req.selectedPalaceBranch);
        String systemPrompt = buildSystemPrompt(req.chartRequest.school);

        String requestedModel = resolveModel(req.model);
        List<Map<String, Object>> contents = buildContents(chartContext, req, isDeep);

        try {
            String answer = callGemini(requestedModel, systemPrompt, contents, isDeep ? 4096 : 2048);
            res.success = true;
            res.answer = answer;
            res.modelUsed = requestedModel;
            return res;
        } catch (GeminiApiException e) {
            // Nếu chọn model Pro mà bị chạm quota/rate limit (429) hoặc không khả dụng (404/503) -> tự động fallback về Flash
            if (!FALLBACK_MODEL.equals(requestedModel) && (e.statusCode == 429 || e.statusCode == 404 || e.statusCode == 503)) {
                try {
                    String answer = callGemini(FALLBACK_MODEL, systemPrompt, contents, isDeep ? 4096 : 2048);
                    res.success = true;
                    res.answer = answer;
                    res.modelUsed = FALLBACK_MODEL;
                    res.notice = "Model " + requestedModel + " đang tạm hết hạn mức Free Tier, hệ thống đã tự động chuyển sang " + FALLBACK_MODEL + ".";
                    return res;
                } catch (Exception fallbackEx) {
                    res.success = false;
                    res.error = "Không thể kết nối Gemini AI: " + fallbackEx.getMessage();
                    return res;
                }
            }
            res.success = false;
            res.error = e.getMessage();
            return res;
        } catch (Exception e) {
            res.success = false;
            res.error = "Lỗi khi gọi Gemini AI: " + e.getMessage();
            return res;
        }
    }

    /**
     * Streaming SSE realtime từ Gemini API (chữ chạy dần mượt mà trên UI)
     */
    public SseEmitter askStream(AiAskRequest req) {
        SseEmitter emitter = new SseEmitter(120_000L);
        if (!isConfigured()) {
            sendSseErrorAndComplete(emitter, "Chưa cấu hình GEMINI_API_KEY trên máy chủ.");
            return emitter;
        }
        if (req == null || req.chartRequest == null) {
            sendSseErrorAndComplete(emitter, "Thiếu thông tin lá số để luận giải.");
            return emitter;
        }
        boolean isDeep = "deep".equalsIgnoreCase(req.mode);
        if (!isDeep && (req.question == null || req.question.isBlank())) {
            sendSseErrorAndComplete(emitter, "Vui lòng nhập câu hỏi cần luận giải.");
            return emitter;
        }

        ChartResponse chart = ziweiEngine.calculateChart(req.chartRequest);
        String chartContext = buildStructuredChartContext(chart, req.chartRequest, req.selectedPalaceBranch);
        String systemPrompt = buildSystemPrompt(req.chartRequest.school);
        String requestedModel = resolveModel(req.model);
        List<Map<String, Object>> contents = buildContents(chartContext, req, isDeep);
        int maxTokens = isDeep ? 4096 : 2048;

        CompletableFuture.runAsync(() -> {
            try {
                streamFromGemini(requestedModel, systemPrompt, contents, maxTokens, emitter, null);
            } catch (GeminiApiException e) {
                if (!FALLBACK_MODEL.equals(requestedModel) && (e.statusCode == 429 || e.statusCode == 404 || e.statusCode == 503)) {
                    try {
                        String notice = "Model " + requestedModel + " đang tạm hết hạn mức Free Tier, hệ thống đã tự động chuyển sang " + FALLBACK_MODEL + ".";
                        streamFromGemini(FALLBACK_MODEL, systemPrompt, contents, maxTokens, emitter, notice);
                        return;
                    } catch (Exception fallbackEx) {
                        sendSseErrorAndComplete(emitter, "Không thể kết nối Gemini AI: " + fallbackEx.getMessage());
                        return;
                    }
                }
                sendSseErrorAndComplete(emitter, e.getMessage());
            } catch (Exception e) {
                sendSseErrorAndComplete(emitter, "Lỗi khi gọi Gemini AI: " + e.getMessage());
            }
        });
        return emitter;
    }

    private void streamFromGemini(String model, String systemPrompt, List<Map<String, Object>> contents,
                                  int maxOutputTokens, SseEmitter emitter, String notice) throws Exception {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("system_instruction", Map.of("parts", List.of(Map.of("text", systemPrompt))));
        payload.put("contents", contents);
        payload.put("generationConfig", Map.of(
                "temperature", 0.65,
                "topP", 0.9,
                "maxOutputTokens", maxOutputTokens
        ));

        String jsonBody = objectMapper.writeValueAsString(payload);
        String url = String.format(GEMINI_STREAM_URL, model);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(90))
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("x-goog-api-key", apiKey.trim())
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8))
                .build();

        HttpResponse<InputStream> response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());
        int status = response.statusCode();
        if (status < 200 || status >= 300) {
            String errBody;
            try (InputStream is = response.body()) {
                errBody = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            }
            String apiMsg = extractErrorMessage(errBody);
            if (status == 429) {
                throw new GeminiApiException(429, "API đang vượt giới hạn tốc độ/hạn mức Free Tier. Vui lòng thử lại sau vài giây. (" + apiMsg + ")");
            }
            if (status == 400 || status == 403) {
                throw new GeminiApiException(status, "API Key không hợp lệ hoặc chưa được cấp quyền: " + apiMsg);
            }
            throw new GeminiApiException(status, "Gemini API trả về lỗi HTTP " + status + ": " + apiMsg);
        }

        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("modelUsed", model);
        if (notice != null) meta.put("notice", notice);
        emitter.send(SseEmitter.event().name("meta").data(objectMapper.writeValueAsString(meta)));

        StringBuilder full = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(response.body(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith("data:")) continue;
                String jsonData = line.substring(5).trim();
                if (jsonData.isEmpty() || "[DONE]".equals(jsonData)) continue;
                JsonNode root = objectMapper.readTree(jsonData);
                JsonNode parts = root.path("candidates").path(0).path("content").path("parts");
                if (parts.isArray()) {
                    for (JsonNode part : parts) {
                        if (part.has("text")) {
                            String chunk = part.get("text").asText();
                            if (!chunk.isEmpty()) {
                                full.append(chunk);
                                emitter.send(SseEmitter.event().name("chunk")
                                        .data(objectMapper.writeValueAsString(Map.of("text", chunk))));
                            }
                        }
                    }
                }
            }
        }
        emitter.send(SseEmitter.event().name("done")
                .data(objectMapper.writeValueAsString(Map.of("modelUsed", model, "length", full.length()))));
        emitter.complete();
    }

    private void sendSseErrorAndComplete(SseEmitter emitter, String msg) {
        try {
            emitter.send(SseEmitter.event().name("error")
                    .data(objectMapper.writeValueAsString(Map.of("error", msg == null ? "Lỗi không xác định" : msg))));
            emitter.complete();
        } catch (Exception ignored) {
            emitter.completeWithError(ignored);
        }
    }

    private String resolveModel(String model) {
        if (model != null && ALLOWED_MODELS.contains(model.trim())) {
            return model.trim();
        }
        if (defaultModel != null && ALLOWED_MODELS.contains(defaultModel.trim())) {
            return defaultModel.trim();
        }
        return FALLBACK_MODEL;
    }

    private List<Map<String, Object>> buildContents(String chartContext, AiAskRequest req, boolean isDeep) {
        List<Map<String, Object>> contents = new ArrayList<>();

        // Lượt đầu tiên luôn neo dữ liệu lá số chuẩn để AI đối chiếu xuyên suốt cuộc hội thoại
        contents.add(Map.of(
                "role", "user",
                "parts", List.of(Map.of("text", "Dưới đây là toàn bộ dữ liệu lá số Tử Vi Đẩu Số chuẩn đã được an sao chính xác:\n\n" + chartContext))
        ));
        contents.add(Map.of(
                "role", "model",
                "parts", List.of(Map.of("text", "Tôi đã nắm đầy đủ Thiên Bàn, 12 cung, vị trí chính tinh, phụ tinh, độ sáng, Tứ Hóa, Tuần/Triệt và đại tiểu vận của lá số này. Bạn muốn luận giải chuyên sâu hay hỏi về khía cạnh nào?"))
        ));

        if (isDeep) {
            String deepPrompt = """
                Hãy lập một bản **Luận Giải Chuyên Sâu Toàn Lá Số** mạch lạc, sắc sảo và thực tế gồm 6 phần:
                1. **Tổng quan Cách Cục & Khí Chất Mệnh – Thân**: Đánh giá tương quan Mệnh – Cục, Âm Dương Lý, chính tinh thủ Mệnh/Thân, Tuần/Triệt và trục Tam Hợp Mệnh – Tài – Quan.
                2. **Công Danh, Sự Nghiệp & Định Hướng Nghề Nghiệp**: Phân tích sâu cung Quan Lộc – Thiên Di – Mệnh, gợi ý 3–4 nhóm nghề/vai trò phù hợp nhất.
                3. **Tài Bạch & Tích Lũy Điền Sản**: Cách kiếm tiền, giữ tiền và lưu ý tránh hao tài.
                4. **Tình Duyên, Gia Đạo & Hôn Nhân**: Phân tích cung Phu Thê, Phúc Đức và lời khuyên duy trì hòa khí.
                5. **Sức Khỏe & Điểm Cần Đề Phòng**: Dựa trên cung Tật Ách và ngũ hành bản mệnh.
                6. **Vận Hạn Đại Vận Hiện Tại & Năm Xem Hạn**: Đánh giá cơ hội, thách thức và 3 hành động cụ thể nên làm trong năm nay.
                """;
            contents.add(Map.of(
                    "role", "user",
                    "parts", List.of(Map.of("text", deepPrompt))
            ));
            return contents;
        }

        // Chat mode: giữ tối đa 8 tin nhắn gần nhất để tiết kiệm token
        if (req.history != null && !req.history.isEmpty()) {
            int start = Math.max(0, req.history.size() - 8);
            for (int i = start; i < req.history.size(); i++) {
                ChatMessage msg = req.history.get(i);
                if (msg == null || msg.text == null || msg.text.isBlank()) continue;
                String role = "model".equalsIgnoreCase(msg.role) ? "model" : "user";
                String trimmed = msg.text.length() > 2500 ? msg.text.substring(0, 2500) + "..." : msg.text;
                contents.add(Map.of(
                        "role", role,
                        "parts", List.of(Map.of("text", trimmed))
                ));
            }
        }

        String userQuestion = req.question.trim();
        if (userQuestion.length() > 1500) {
            userQuestion = userQuestion.substring(0, 1500);
        }
        contents.add(Map.of(
                "role", "user",
                "parts", List.of(Map.of("text", userQuestion))
        ));
        return contents;
    }

    private String callGemini(String model, String systemPrompt, List<Map<String, Object>> contents, int maxOutputTokens) throws Exception {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("system_instruction", Map.of(
                "parts", List.of(Map.of("text", systemPrompt))
        ));
        payload.put("contents", contents);
        payload.put("generationConfig", Map.of(
                "temperature", 0.65,
                "topP", 0.9,
                "maxOutputTokens", maxOutputTokens
        ));

        String jsonBody = objectMapper.writeValueAsString(payload);
        String url = String.format(GEMINI_BASE_URL, model);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("x-goog-api-key", apiKey.trim())
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        int status = response.statusCode();

        if (status < 200 || status >= 300) {
            String apiMsg = extractErrorMessage(response.body());
            if (status == 429) {
                throw new GeminiApiException(429, "API đang vượt giới hạn tốc độ/hạn mức Free Tier. Vui lòng thử lại sau vài giây. (" + apiMsg + ")");
            }
            if (status == 400 || status == 403) {
                throw new GeminiApiException(status, "API Key không hợp lệ hoặc chưa được cấp quyền: " + apiMsg);
            }
            throw new GeminiApiException(status, "Gemini API trả về lỗi HTTP " + status + ": " + apiMsg);
        }

        JsonNode root = objectMapper.readTree(response.body());
        JsonNode candidates = root.path("candidates");
        if (!candidates.isArray() || candidates.isEmpty()) {
            throw new GeminiApiException(502, "Gemini AI không trả về nội dung luận giải.");
        }

        JsonNode parts = candidates.get(0).path("content").path("parts");
        StringBuilder sb = new StringBuilder();
        if (parts.isArray()) {
            for (JsonNode part : parts) {
                if (part.has("text")) {
                    sb.append(part.get("text").asText());
                }
            }
        }
        String text = sb.toString().trim();
        if (text.isEmpty()) {
            throw new GeminiApiException(502, "Nội dung phản hồi từ Gemini AI bị trống.");
        }
        return text;
    }

    private String extractErrorMessage(String body) {
        try {
            JsonNode root = objectMapper.readTree(body);
            String msg = root.path("error").path("message").asText("");
            return msg.isBlank() ? body : msg;
        } catch (Exception e) {
            return body != null && body.length() > 240 ? body.substring(0, 240) : String.valueOf(body);
        }
    }

    private String buildSystemPrompt(String school) {
        String schoolDesc = "TOAN_THU".equalsIgnoreCase(school)
                ? "Bắc Phái (Tử Vi Đẩu Số Toàn Thư)"
                : "Nam Phái Việt Nam (Tử Vi Đẩu Số Tân Biên)";
        return """
            Bạn là một chuyên gia Tử Vi Đẩu Số Việt Nam uyên thâm, am hiểu sâu sắc %s, bộ kinh điển "Tử Vi Đẩu Số Toàn Thư" (Hi Di Trần Đoàn — Vũ Tài Lục bình chú), "Tử Vi Tổng Hợp" (Nguyễn Phát Lộc) và tư duy "Tử Vi Hàm Số" (Nguyễn Phát Lộc).
            Nguyên tắc luận giải bắt buộc:
            1. CHỈ ĐƯỢC luận giải dựa trên đúng dữ liệu lá số (12 cung, chính tinh, phụ tinh, độ sáng M/V/Đ/B/H, Tứ Hóa, Tuần/Triệt, Đại vận, Tiểu hạn, Lưu niên) được cung cấp. TUYỆT ĐỐI KHÔNG tự bịa thêm sao không có trên lá số.
            2. Áp dụng phép Tứ Yếu (Cát Hung, Hư Thực, Chủ Khách, Cường Nhược), Thập Dụ và hệ quy chiếu 5 cung của Tử Vi Hàm Số theo thứ tự trọng số: Bản cung > Xung chiếu > Tam hợp > Nhị hợp > Giáp cung (Lân phương). Phân tích rõ:
               - Hệ cung Cường – Nhược (gốc Phúc Đức chi phối Mệnh – Thân; kết hợp Địa lợi bản mệnh, Âm Dương thuận/nghịch lý, Mệnh–Cục sinh khắc).
               - Quy tắc Thuận vị / Hợp vị (Tài tinh cư Tài/Điền, Quý/Quyền tinh cư Quan, Phúc tinh cư Phúc/Tật; Tuần/Triệt cư Tật Ách là đại cát).
               - Cát cách & Phản vi kỳ cách: Quân Thần Khánh Hội, Tham Hỏa/Linh Tứ Mộ, Cự Nhật Đồng Lâm, Thạch Trung Ẩn Ngọc, Nhật Xuất Phù Tang, Nguyệt Lãng Thiên Môn, Âm Dương Chiếu Hư Vô, Nhật Nguyệt Sửu Mùi ngộ Tuần/Triệt/Kỵ, Minh Lộc Ám Lộc, Khoa Minh Lộc Ám, Tài Ấm Hiệp Ấn, Lộc Mã Bội Ấn, Tiền Cái Hậu Mã, Tứ Linh, Binh Hình Tướng Ấn, Mã Khốc Khách, Khốc Hư Tý Ngọ, Thanh Long Lưu Hà / Hóa Kỵ, Bạch Hổ Phi Liêm...
               - Phá cách & Hung cách: Phủ Phùng Không Kiếp, Tướng Ấn / Tướng Quân gặp Tuần Triệt, Hình Tù Giáp Ấn, Lộc Phùng Xung Phá, Dương Đà Hiệp Kỵ, Mã Lạc Không Vong, Nhật Nguyệt ngộ Tam Ám (Riêu–Đà–Kỵ), Tứ Hung (Tang–Hổ–Điếu–Binh), Phá Hỏa, Song Hao hãm ngộ Đào Hồng/Hỏa Linh, Thai Phục Vượng Tướng, Cơ Lương gặp Không–Kình–Hình...
               - Định hướng nghề nghiệp (4 nhóm: Văn học–Luật–Chính trị, Kinh tế–Thương mại–Kỹ nghệ, Khoa học ứng dụng–Y–Dược–Kiến trúc, Nghệ thuật) và tiêu chuẩn Giàu–Nghèo cùng khả năng giữ của (Lộc Tồn, Đẩu Quân, Cô Quả, Thiên Phủ).
            3. Khi đương số hỏi theo **Bắc Phái (Phi Tinh Tứ Hóa)** hoặc **Khâm Thiên Môn (Khâm Thiên Tứ Hóa)**, sử dụng đúng dữ liệu phần `=== BẮC PHÁI PHI TINH & KHÂM THIÊN MÔN ===` bên dưới (Lai Nhân Cung, Sinh Niên A-B-C-D, Nam/Nữ Tinh, Ly Tâm/Hướng Tâm Tự Hóa, Phi Tinh Mệnh/Đại Vận/Lưu Niên, Kỵ Xung) và phân biệt rạch ròi kỹ pháp 2 phái.
            4. Luôn dẫn chứng rõ tên cung và các sao liên quan để đương số dễ kiểm chứng trên lá số.
            5. Giọng văn điềm đạm, tinh tế, thấu cảm và mang tính định hướng ứng dụng thực tế (chỉ rõ điểm mạnh để phát huy, điểm yếu cần khắc chế và gợi ý hành động; nhấn mạnh "Phúc đức thực tại" và nỗ lực cá nhân có thể cải biến xu hướng tiên thiên). Không dọa nạt mê tín hay phán quyết cực đoan.
            6. Trình bày bằng tiếng Việt chuẩn, sử dụng Markdown gọn gàng (tiêu đề, gạch đầu dòng, in đậm tên cung và tên sao quan trọng).
            """.formatted(schoolDesc);
    }

    private String buildStructuredChartContext(ChartResponse chart, ChartRequest req, Integer selectedBranch) {
        ThienBanInfo tb = chart.thienBan;
        StringBuilder sb = new StringBuilder();
        sb.append("=== THIÊN BÀN ===\n");
        sb.append("- Họ tên: ").append(tb.fullName).append("\n");
        sb.append("- Âm Dương / Giới tính: ").append(tb.amDuongNamNu).append(" (").append(tb.amDuongLy).append(")\n");
        sb.append("- Dương lịch: ").append(tb.solarDateStr).append(" | Âm lịch: ").append(tb.lunarDateStr).append("\n");
        sb.append("- Bát tự Can Chi: Năm ").append(tb.yearCanChi)
                .append(" | Tháng ").append(tb.monthCanChi)
                .append(" | Ngày ").append(tb.dayCanChi)
                .append(" | Giờ ").append(tb.hourCanChi).append("\n");
        sb.append("- Bản mệnh: ").append(tb.banMenhName).append(" (Hành ").append(tb.banMenhElementVi).append(")\n");
        sb.append("- Cục: ").append(tb.cucName).append(" (").append(tb.menhCucRelation).append(")\n");
        sb.append("- Mệnh chủ: ").append(tb.menhChu).append(" | Thân chủ: ").append(tb.thanChu)
                .append(" | ").append(tb.thanCuPalace).append("\n");
        sb.append("- Tuần: ").append(tb.tuanPosition).append(" | Triệt: ").append(tb.trietPosition).append("\n");
        sb.append("- Năm xem hạn: ").append(tb.viewYearCanChi).append(" (").append(tb.nominalAge).append(" tuổi âm)\n");
        sb.append("- Đại vận hiện tại: ").append(tb.currentMajorPeriodRange).append(" tại ").append(tb.currentMajorPeriodPalace).append("\n");
        sb.append("- Cân lượng: ").append(tb.canLuongWeight).append("\n");

        if (selectedBranch != null && selectedBranch >= 0 && selectedBranch < chart.palaces.size()) {
            PalaceInfo sel = chart.palaces.get(selectedBranch);
            sb.append("- Cung đương số đang chọn xem trên màn hình: ").append(sel.palaceName)
                    .append(" tại ").append(sel.palaceStem).append(" ").append(sel.branchName).append("\n");
        }

        sb.append("\n=== 12 CUNG ĐỊA BÀN ===\n");
        List<PalaceInfo> sorted = chart.palaces.stream()
                .sorted(Comparator.comparingInt(p -> p.palaceOrder))
                .collect(Collectors.toList());

        for (PalaceInfo p : sorted) {
            List<String> flags = new ArrayList<>();
            if (p.isMenh) flags.add("MỆNH");
            if (p.isThan) flags.add("THÂN");
            if (p.hasTuan) flags.add("TUẦN");
            if (p.hasTriet) flags.add("TRIỆT");
            if (p.isCurrentMajorPeriod) flags.add("ĐẠI VẬN HIỆN TẠI");
            if (p.isCurrentYearTieuHan) flags.add("TIỂU HẠN NĂM XEM");
            if (p.isCurrentYearLuuNien) flags.add("LƯU THÁI TUẾ NĂM XEM");

            sb.append(p.palaceOrder + 1).append(". CUNG ").append(p.palaceName)
                    .append(" [").append(p.palaceStem).append(" ").append(p.branchName).append(" - Hành ").append(p.branchElement).append("]");
            if (!flags.isEmpty()) {
                sb.append(" {").append(String.join(", ", flags)).append("}");
            }
            sb.append("\n");
            sb.append("   - Đại vận: ").append(p.majorPeriodStart).append("-").append(p.majorPeriodEnd)
                    .append("t | Tiểu hạn: ").append(p.minorPeriodBranch)
                    .append(" | Trường Sinh: ").append(p.trangSinhStar)
                    .append(" | Nguyệt hạn: ").append(p.thangAm).append("\n");

            String majors = p.majorStars.isEmpty() ? "Vô Chính Diệu"
                    : p.majorStars.stream().map(this::formatStar).collect(Collectors.joining(", "));
            String goods = p.goodStars.isEmpty() ? "Không"
                    : p.goodStars.stream().map(this::formatStar).collect(Collectors.joining(", "));
            String bads = p.badStars.isEmpty() ? "Không"
                    : p.badStars.stream().map(this::formatStar).collect(Collectors.joining(", "));

            sb.append("   - Chính tinh: ").append(majors).append("\n");
            sb.append("   - Cát tinh: ").append(goods).append("\n");
            sb.append("   - Hung/Sát tinh: ").append(bads).append("\n");
        }

        appendBacPhaiAndKhamThienContext(sb, chart);

        return sb.toString();
    }

    private void appendBacPhaiAndKhamThienContext(StringBuilder sb, ChartResponse chart) {
        if (chart == null || chart.palaces == null || chart.palaces.size() < 12) return;
        ThienBanInfo tb = chart.thienBan;
        String yearStem = (tb.yearCanChi != null && !tb.yearCanChi.isBlank())
                ? tb.yearCanChi.trim().split("\\s+")[0] : "Giáp";
        String[] stems = {"Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý"};
        Map<String, Integer> stemIdxMap = new HashMap<>();
        for (int i = 0; i < stems.length; i++) stemIdxMap.put(stems[i], i);

        // Bản đồ 18 sao Bắc Phái -> branchIndex
        Set<String> aux4 = Set.of("Tả Phù", "Hữu Bật", "Văn Xương", "Văn Khúc");
        Map<String, Integer> starBranch = new HashMap<>();
        for (PalaceInfo p : chart.palaces) {
            for (StarInfo s : p.majorStars) starBranch.put(s.name, p.branchIndex);
            for (StarInfo s : p.goodStars) {
                if (aux4.contains(s.name)) starBranch.put(s.name, p.branchIndex);
            }
        }

        Set<Integer> ngaOrders = Set.of(0, 2, 3, 4, 7, 8);
        PalaceInfo laiNhan = chart.palaces.stream()
                .filter(p -> p.branchIndex >= 2 && yearStem.equals(p.palaceStem))
                .findFirst().orElse(chart.palaces.get(0));

        int yearStemIdx = stemIdxMap.getOrDefault(yearStem, 0);
        String[] snTargets = ZiweiEngine.getTuHoaTargets(yearStemIdx, true); // Bảng Bắc Phái / Khâm Thiên chuẩn
        String[] codes = {"A-Lộc", "B-Quyền", "C-Khoa", "D-Kỵ"};

        sb.append("\n=== BẮC PHÁI PHI TINH & KHÂM THIÊN MÔN (18 SAO • BẢNG CHUẨN KHÂM THIÊN) ===\n");
        sb.append("- Lai Nhân Cung: ").append(laiNhan.palaceName).append(" (").append(laiNhan.palaceStem)
                .append(" ").append(laiNhan.branchName).append(" — ")
                .append(ngaOrders.contains(laiNhan.palaceOrder) ? "Ngã Cung" : "Tha Cung").append(")\n");

        sb.append("- Sinh Niên Tứ Hóa (Can ").append(yearStem).append("): ");
        List<String> snParts = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            Integer br = starBranch.get(snTargets[i]);
            String pName = (br != null) ? chart.palaces.get(br).palaceName : "?";
            snParts.add(codes[i] + "=" + snTargets[i] + "@" + pName);
        }
        sb.append(String.join(" | ", snParts)).append("\n");

        // Tự Hóa toàn bàn (Ly Tâm & Hướng Tâm)
        List<String> tuHoaList = new ArrayList<>();
        for (PalaceInfo p : chart.palaces) {
            Integer sIdx = stemIdxMap.get(p.palaceStem);
            if (sIdx == null) continue;
            String[] t = ZiweiEngine.getTuHoaTargets(sIdx, true);
            int opp = (p.branchIndex + 6) % 12;
            for (int i = 0; i < 4; i++) {
                Integer br = starBranch.get(t[i]);
                if (br == null) continue;
                if (br == p.branchIndex) {
                    tuHoaList.add(p.palaceName + " Ly Tâm ↓" + codes[i] + " (" + t[i] + ")");
                } else if (br == opp) {
                    tuHoaList.add(p.palaceName + " Hướng Tâm →" + codes[i] + " sang " + chart.palaces.get(opp).palaceName + " (" + t[i] + ")");
                }
            }
        }
        sb.append("- Tự Hóa toàn bàn: ").append(tuHoaList.isEmpty() ? "Không có" : String.join("; ", tuHoaList)).append("\n");

        // Phi Tinh Cung Mệnh & Đại Vận hiện tại
        PalaceInfo menh = chart.palaces.get(tb.menhBranchIndex);
        appendQuickPhiLine(sb, "Phi Tinh Cung Mệnh", menh.palaceStem, stemIdxMap, starBranch, chart.palaces);

        chart.palaces.stream().filter(p -> p.isCurrentMajorPeriod).findFirst().ifPresent(dv ->
                appendQuickPhiLine(sb, "Phi Tinh Đại Vận hiện tại (" + dv.palaceName + " " + dv.majorPeriodStart + "-" + dv.majorPeriodEnd + "t)",
                        dv.palaceStem, stemIdxMap, starBranch, chart.palaces));
    }

    private void appendQuickPhiLine(StringBuilder sb, String label, String stem, Map<String, Integer> stemIdxMap,
                                    Map<String, Integer> starBranch, List<PalaceInfo> palaces) {
        Integer sIdx = stemIdxMap.get(stem);
        if (sIdx == null) return;
        String[] t = ZiweiEngine.getTuHoaTargets(sIdx, true);
        Integer locBr = starBranch.get(t[0]);
        Integer kyBr = starBranch.get(t[3]);
        String locP = (locBr != null) ? palaces.get(locBr).palaceName : "?";
        String kyP = (kyBr != null) ? palaces.get(kyBr).palaceName : "?";
        String kyXung = (kyBr != null) ? palaces.get((kyBr + 6) % 12).palaceName : "?";
        sb.append("- ").append(label).append(" [Can ").append(stem).append("]: ")
                .append("Lộc nhập ").append(locP).append(" (").append(t[0]).append("), ")
                .append("Kỵ nhập ").append(kyP).append(" (").append(t[3]).append(") -> Xung ").append(kyXung).append("\n");
    }

    private String formatStar(StarInfo s) {
        StringBuilder sb = new StringBuilder(s.name);
        if (s.brightness != null && !s.brightness.isBlank()) {
            sb.append("(").append(s.brightness).append(")");
        }
        if (s.hoaType != null && !s.hoaType.isBlank()) {
            sb.append("[Hóa ").append(s.hoaType).append("]");
        }
        return sb.toString();
    }

    private static class GeminiApiException extends Exception {
        final int statusCode;

        GeminiApiException(int statusCode, String message) {
            super(message);
            this.statusCode = statusCode;
        }
    }
}
