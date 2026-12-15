package com.huyenhoc.tuvi.controller;

import com.huyenhoc.tuvi.service.AiInterpretationService;
import com.huyenhoc.tuvi.service.AiInterpretationService.AiAskRequest;
import com.huyenhoc.tuvi.service.AiInterpretationService.AiAskResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * RESTful API Controller cho Luận Giải & Hỏi-Đáp Tử Vi bằng Gemini AI
 * Tích hợp Streaming SSE realtime + Rate-limit theo IP bảo vệ quota khi mở web 24/7.
 */
@RestController
@RequestMapping("/api/tuvi/ai")
public class AiController {

    private static final int MAX_REQUESTS_PER_MINUTE = 15;
    private static final long WINDOW_MS = 60_000L;

    private final AiInterpretationService aiService;
    private final ConcurrentHashMap<String, Deque<Long>> rateBuckets = new ConcurrentHashMap<>();

    public AiController(AiInterpretationService aiService) {
        this.aiService = aiService;
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> status() {
        return ResponseEntity.ok(aiService.getStatus());
    }

    @PostMapping("/ask")
    public ResponseEntity<AiAskResponse> ask(@RequestBody AiAskRequest request, HttpServletRequest httpReq) {
        if (!allowRequest(extractClientIp(httpReq))) {
            AiAskResponse limited = new AiAskResponse();
            limited.success = false;
            limited.error = "Bạn đang gửi quá nhanh (tối đa " + MAX_REQUESTS_PER_MINUTE + " câu/phút). Vui lòng đợi vài giây rồi thử lại.";
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(limited);
        }
        AiAskResponse response = aiService.ask(request);
        if (!response.success) {
            return ResponseEntity.badRequest().body(response);
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/ask-stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public ResponseEntity<SseEmitter> askStream(@RequestBody AiAskRequest request, HttpServletRequest httpReq) {
        if (!allowRequest(extractClientIp(httpReq))) {
            SseEmitter emitter = new SseEmitter(5_000L);
            try {
                emitter.send(SseEmitter.event().name("error")
                        .data("{\"error\":\"Bạn đang gửi quá nhanh (tối đa " + MAX_REQUESTS_PER_MINUTE + " câu/phút). Vui lòng đợi vài giây rồi thử lại.\"}"));
                emitter.complete();
            } catch (Exception ignored) {
                emitter.completeWithError(ignored);
            }
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(emitter);
        }
        return ResponseEntity.ok(aiService.askStream(request));
    }

    private boolean allowRequest(String clientKey) {
        long now = System.currentTimeMillis();
        Deque<Long> timestamps = rateBuckets.computeIfAbsent(clientKey, k -> new ArrayDeque<>());
        synchronized (timestamps) {
            while (!timestamps.isEmpty() && now - timestamps.peekFirst() > WINDOW_MS) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= MAX_REQUESTS_PER_MINUTE) {
                return false;
            }
            timestamps.addLast(now);
            return true;
        }
    }

    private String extractClientIp(HttpServletRequest req) {
        String forwarded = req.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return req.getRemoteAddr() == null ? "unknown" : req.getRemoteAddr();
    }
}
