package com.huyenhoc.tuvi.service;

import com.huyenhoc.tuvi.algorithm.LunisolarConverter;
import com.huyenhoc.tuvi.algorithm.ZiweiEngine;
import com.huyenhoc.tuvi.model.TuViModels.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Dịch vụ Tử Vi Nâng Cao:
 * 1. So sánh 2 lá số (Hợp tuổi / Phối ngẫu / Đối tác làm ăn)
 * 2. Định Giờ Sinh (Đối chiếu nhanh 3 giờ sinh liền kề)
 */
@Service
public class AdvancedTuViService {

    private static final String[] HOUR_LABELS = {
            "Giờ Tý (23:00 - 00:59)", "Giờ Sửu (01:00 - 02:59)", "Giờ Dần (03:00 - 04:59)",
            "Giờ Mão (05:00 - 06:59)", "Giờ Thìn (07:00 - 08:59)", "Giờ Tỵ (09:00 - 10:59)",
            "Giờ Ngọ (11:00 - 12:59)", "Giờ Mùi (13:00 - 14:59)", "Giờ Thân (15:00 - 16:59)",
            "Giờ Dậu (17:00 - 18:59)", "Giờ Tuất (19:00 - 20:59)", "Giờ Hợi (21:00 - 22:59)"
    };

    private static final int[] NHI_HOP = {1, 0, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final Map<String, String> NGU_HANH_SINH = Map.of(
            "KIM", "THUY", "THUY", "MOC", "MOC", "HOA", "HOA", "THO", "THO", "KIM"
    );
    private static final Map<String, String> NGU_HANH_KHAC = Map.of(
            "KIM", "MOC", "MOC", "THO", "THO", "THUY", "THUY", "HOA", "HOA", "KIM"
    );

    private final InterpretationService interpretationService;

    public AdvancedTuViService(InterpretationService interpretationService) {
        this.interpretationService = interpretationService;
    }

    public static class CompareRequest {
        public ChartRequest person1;
        public ChartRequest person2;
        public String relationType; // "COUPLE" (Tình duyên/Hôn nhân) or "PARTNER" (Đối tác/Bạn bè)
    }

    public Map<String, Object> compareCharts(CompareRequest req) {
        if (req == null || req.person1 == null || req.person2 == null) {
            throw new IllegalArgumentException("Cần cung cấp đầy đủ thông tin của cả 2 lá số để so sánh.");
        }
        boolean isPartner = "PARTNER".equalsIgnoreCase(req.relationType);

        ChartResponse c1 = interpretationService.generateAndSaveChart(req.person1, false, null);
        ChartResponse c2 = interpretationService.generateAndSaveChart(req.person2, false, null);

        ThienBanInfo tb1 = c1.thienBan;
        ThienBanInfo tb2 = c2.thienBan;

        // 1. Ngũ Hành Bản Mệnh
        int elScore;
        String elDetail;
        if (tb1.banMenhElement.equals(tb2.banMenhElement)) {
            elScore = 82;
            elDetail = String.format("Cùng hành **%s** (Tỷ Hòa): Dễ đồng cảm, chung nhịp sống và quan điểm.", tb1.banMenhElementVi);
        } else if (NGU_HANH_SINH.get(tb1.banMenhElement).equals(tb2.banMenhElement)) {
            elScore = 94;
            elDetail = String.format("**%s** sinh **%s** (Tương Sinh): %s nâng đỡ, tiếp sức và mang lại thuận lợi cho %s.",
                    tb1.banMenhElementVi, tb2.banMenhElementVi, tb1.fullName, tb2.fullName);
        } else if (NGU_HANH_SINH.get(tb2.banMenhElement).equals(tb1.banMenhElement)) {
            elScore = 94;
            elDetail = String.format("**%s** sinh **%s** (Tương Sinh): %s là hậu phương nâng đỡ tốt cho %s.",
                    tb2.banMenhElementVi, tb1.banMenhElementVi, tb2.fullName, tb1.fullName);
        } else if (NGU_HANH_KHAC.get(tb1.banMenhElement).equals(tb2.banMenhElement)
                || NGU_HANH_KHAC.get(tb2.banMenhElement).equals(tb1.banMenhElement)) {
            elScore = 54;
            elDetail = String.format("**%s** khắc **%s** (Tương Khắc): Cá tính đối lập mạnh; cần nhường nhịn và phân vai rõ ràng để chuyển hóa thành bổ trợ.",
                    tb1.banMenhElementVi, tb2.banMenhElementVi);
        } else {
            elScore = 74;
            elDetail = "Ngũ hành bình hòa, không xung khắc.";
        }

        // 2. Địa Chi Mệnh - Mệnh & Cung Liên Quan (Phu Thê hoặc Nô Bộc)
        int m1 = tb1.menhBranchIndex;
        int m2 = tb2.menhBranchIndex;
        String targetPalaceName = isPartner ? "NÔ BỘC" : "PHU THÊ";
        PalaceInfo p1Target = findPalace(c1, targetPalaceName);
        PalaceInfo p2Target = findPalace(c2, targetPalaceName);
        PalaceInfo p1Menh = c1.palaces.get(m1);
        PalaceInfo p2Menh = c2.palaces.get(m2);

        int branchScore;
        String branchDetail;
        if (m1 == m2) {
            branchScore = 88;
            branchDetail = String.format("Hai cung Mệnh đồng cung tại **%s**: Rất hiểu nhau, tư duy tương đồng.", p1Menh.branchName);
        } else if (Math.floorMod(m1 - m2, 4) == 0) {
            branchScore = 92;
            branchDetail = String.format("Cung Mệnh **%s** và **%s** nằm trong bộ **Tam Hợp**: Phối hợp ăn ý, dễ đồng hành lâu dài.", p1Menh.branchName, p2Menh.branchName);
        } else if (NHI_HOP[m1] == m2) {
            branchScore = 90;
            branchDetail = String.format("Cung Mệnh **%s** và **%s** tạo thế **Lục Hợp (Nhị Hợp)**: Gắn kết tự nhiên, dễ bù trừ cho nhau.", p1Menh.branchName, p2Menh.branchName);
        } else if (Math.floorMod(m1 - m2, 6) == 0) {
            branchScore = 60;
            branchDetail = String.format("Cung Mệnh **%s** và **%s** ở thế **Xung Chiếu**: Sức hút ban đầu mạnh nhưng quan điểm dễ trái chiều, cần tôn trọng không gian riêng.", p1Menh.branchName, p2Menh.branchName);
        } else {
            branchScore = 76;
            branchDetail = String.format("Cung Mệnh **%s** và **%s** ở thế bình hòa, ít xung đột trực diện.", p1Menh.branchName, p2Menh.branchName);
        }

        // 3. Tương tác Mệnh với Cung Phu Thê / Nô Bộc của đối phương
        boolean crossMatch = (m1 == p2Target.branchIndex || m2 == p1Target.branchIndex
                || Math.floorMod(m1 - p2Target.branchIndex, 4) == 0
                || Math.floorMod(m2 - p1Target.branchIndex, 4) == 0);
        int targetAvg = (p1Target.auspiciousScore + p2Target.auspiciousScore) / 2;
        int relationScore = Math.min(98, targetAvg + (crossMatch ? 12 : 0));
        String relationDetail = String.format(
                "Cung **%s** của %s (%d/100) và %s (%d/100)%s.",
                ZiweiEngine.formatPalaceTitle(targetPalaceName),
                tb1.fullName, p1Target.auspiciousScore,
                tb2.fullName, p2Target.auspiciousScore,
                crossMatch ? " có trục Tam Hợp / Đồng Cung trực tiếp với Mệnh đối phương (rất có duyên gắn kết)" : " ở mức ổn định, cần chủ động nuôi dưỡng tin cậy"
        );

        // 4. Nền Phúc Đức & Tài Quan đồng hành
        PalaceInfo phuc1 = findPalace(c1, "PHÚC ĐỨC");
        PalaceInfo phuc2 = findPalace(c2, "PHÚC ĐỨC");
        PalaceInfo tai1 = findPalace(c1, "TÀI BẠCH");
        PalaceInfo tai2 = findPalace(c2, "TÀI BẠCH");
        int foundationScore = (phuc1.auspiciousScore + phuc2.auspiciousScore + tai1.auspiciousScore + tai2.auspiciousScore) / 4;
        String foundationDetail = String.format(
                "Nền Phúc Đức (%d & %d) cùng Tài Bạch (%d & %d) cho thấy mức độ cộng hưởng hậu vận và tài chính đạt **%d/100**.",
                phuc1.auspiciousScore, phuc2.auspiciousScore, tai1.auspiciousScore, tai2.auspiciousScore, foundationScore
        );

        int overallScore = (int) Math.round(
                0.28 * elScore + 0.24 * branchScore + 0.28 * relationScore + 0.20 * foundationScore
        );

        String verdict;
        if (overallScore >= 84) {
            verdict = "Đại Cát — Song Hành Cực Kỳ Ăn Ý";
        } else if (overallScore >= 72) {
            verdict = "Khá Hợp — Nền Tảng Tốt, Dễ Bù Trừ";
        } else if (overallScore >= 60) {
            verdict = "Trung Bình Khá — Cần Thấu Hiểu & Phân Vai Rõ";
        } else {
            verdict = "Nhiều Thử Thách — Cần Kiềm Chế Cái Tôi & Giao Tiếp Thẳng Thắn";
        }

        List<Map<String, Object>> dimensions = List.of(
                Map.of("name", "Ngũ Hành Bản Mệnh", "score", elScore, "detail", elDetail),
                Map.of("name", "Tương Quan Cung Mệnh", "score", branchScore, "detail", branchDetail),
                Map.of("name", isPartner ? "Trục Hợp Tác (Nô Bộc – Mệnh)" : "Trục Duyên Phận (Phu Thê – Mệnh)", "score", relationScore, "detail", relationDetail),
                Map.of("name", "Cộng Hưởng Phúc Đức & Tài Lộc", "score", foundationScore, "detail", foundationDetail)
        );

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("overallScore", overallScore);
        result.put("verdict", verdict);
        result.put("relationType", isPartner ? "PARTNER" : "COUPLE");
        result.put("dimensions", dimensions);
        result.put("person1", summarizePerson(c1));
        result.put("person2", summarizePerson(c2));
        result.put("advice", isPartner
                ? "Khi hợp tác kinh doanh, nên tận dụng người có cung Quan/Tài sáng hơn phụ trách đối ngoại hoặc dòng tiền, người còn lại giữ vai trò vận hành/kiểm soát rủi ro."
                : "Trong tình cảm & hôn nhân, điểm hòa hợp là nền tảng ban đầu; sự lắng nghe, minh bạch tài chính và tôn trọng không gian cá nhân sẽ quyết định hạnh phúc lâu dài.");
        return result;
    }

    public List<Map<String, Object>> findHourCandidates(ChartRequest baseRequest) {
        if (baseRequest == null) {
            throw new IllegalArgumentException("Thiếu thông tin ngày sinh để định giờ.");
        }
        int centerHour = Math.floorMod(baseRequest.hourBranch, 12);
        int[] offsets = {-1, 0, 1};
        List<Map<String, Object>> candidates = new ArrayList<>();

        for (int offset : offsets) {
            int hr = Math.floorMod(centerHour + offset, 12);
            ChartRequest clone = new ChartRequest();
            clone.fullName = baseRequest.fullName;
            clone.gender = baseRequest.gender;
            clone.day = baseRequest.day;
            clone.month = baseRequest.month;
            clone.year = baseRequest.year;
            clone.isLunar = baseRequest.isLunar;
            clone.isLeapMonth = baseRequest.isLeapMonth;
            clone.hourBranch = hr;
            clone.viewYear = baseRequest.viewYear > 0 ? baseRequest.viewYear : 2026;
            clone.school = baseRequest.school;

            ChartResponse chart = interpretationService.generateAndSaveChart(clone, false, null);
            PalaceInfo menh = chart.palaces.get(chart.thienBan.menhBranchIndex);
            PalaceInfo phuMau = findPalace(chart, "PHỤ MẪU");
            PalaceInfo quan = findPalace(chart, "QUAN LỘC");

            String majorStars = menh.majorStars.isEmpty()
                    ? "Vô Chính Diệu"
                    : menh.majorStars.stream()
                        .map(s -> s.name + (s.brightness != null && !s.brightness.isBlank() ? "(" + s.brightness + ")" : ""))
                        .collect(Collectors.joining(", "));

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("hourBranch", hr);
            item.put("hourLabel", HOUR_LABELS[hr]);
            item.put("hourChi", LunisolarConverter.DIA_CHI[hr]);
            item.put("isCurrent", offset == 0);
            item.put("menhPalace", menh.palaceStem + " " + menh.branchName);
            item.put("thanCuPalace", chart.thienBan.thanCuPalace);
            item.put("cucName", chart.thienBan.cucName);
            item.put("menhMajorStars", majorStars);
            item.put("menhScore", menh.auspiciousScore);
            item.put("patternTitle", chart.overallInterpretation != null ? chart.overallInterpretation.patternTitle : "");
            item.put("menhHint", menh.detailedBullets.size() > 1 ? menh.detailedBullets.get(1) : menh.interpretationSummary);
            item.put("phuMauHint", phuMau.interpretationSummary);
            item.put("quanHint", quan.interpretationSummary);
            candidates.add(item);
        }
        return candidates;
    }

    private Map<String, Object> summarizePerson(ChartResponse c) {
        PalaceInfo menh = c.palaces.get(c.thienBan.menhBranchIndex);
        String majors = menh.majorStars.isEmpty()
                ? "Vô Chính Diệu"
                : menh.majorStars.stream().map(s -> s.name).collect(Collectors.joining(", "));
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("fullName", c.thienBan.fullName);
        m.put("genderVi", c.thienBan.genderVi);
        m.put("solarDateStr", c.thienBan.solarDateStr);
        m.put("banMenhName", c.thienBan.banMenhName);
        m.put("banMenhElementVi", c.thienBan.banMenhElementVi);
        m.put("cucName", c.thienBan.cucName);
        m.put("menhPalace", menh.palaceStem + " " + menh.branchName);
        m.put("menhMajorStars", majors);
        m.put("menhScore", menh.auspiciousScore);
        return m;
    }

    private PalaceInfo findPalace(ChartResponse c, String name) {
        return c.palaces.stream().filter(p -> name.equals(p.palaceName)).findFirst().orElse(c.palaces.get(0));
    }
}
