package com.huyenhoc.tuvi.controller;

import com.huyenhoc.tuvi.config.RateLimitService;
import com.huyenhoc.tuvi.security.AbacPolicyEngine;
import com.huyenhoc.tuvi.security.AbacPolicyEngine.PolicyDecision;
import com.huyenhoc.tuvi.security.AuditLogService;
import com.huyenhoc.tuvi.service.AiInterpretationService;
import com.huyenhoc.tuvi.service.AiInterpretationService.AiAskRequest;
import com.huyenhoc.tuvi.service.AiInterpretationService.AiAskResponse;
import com.huyenhoc.tuvi.service.AiInterpretationService.ChatMessage;
import com.huyenhoc.tuvi.service.AuthService;
import com.huyenhoc.tuvi.service.AuthService.UserDto;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

/**
 * RESTful API Controller cho Luận Giải & Hỏi-Đáp Tử Vi bằng Gemini AI
 * Tích hợp Streaming SSE realtime + Rate-limit tập trung + Kiểm soát truy cập RBAC/ABAC (Role, Model, Mode, Quota/ngày).
 */
@RestController
@RequestMapping("/api/tuvi/ai")
public class AiController {

    private static final int MAX_REQUESTS_PER_MINUTE = 15;
    private static final long WINDOW_MS = 60_000L;
    private static final int MAX_QUESTION_CHARS = 2_000;
    private static final int MAX_HISTORY_MESSAGES = 12;

    private final AiInterpretationService aiService;
    private final RateLimitService rateLimitService;
    private final AuthService authService;
    private final AbacPolicyEngine policyEngine;
    private final AuditLogService auditLogService;

    public AiController(AiInterpretationService aiService,
                        RateLimitService rateLimitService,
                        AuthService authService,
                        AbacPolicyEngine policyEngine,
                        AuditLogService auditLogService) {
        this.aiService = aiService;
        this.rateLimitService = rateLimitService;
        this.authService = authService;
        this.policyEngine = policyEngine;
        this.auditLogService = auditLogService;
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> status() {
        return ResponseEntity.ok(aiService.getStatus());
    }

    @PostMapping("/ask")
    public ResponseEntity<AiAskResponse> ask(
            @RequestBody AiAskRequest request,
            @RequestHeader(value = "Authorization", required = false) String token,
            HttpServletRequest httpReq) {
        String ip = rateLimitService.extractClientIp(httpReq);
        if (!rateLimitService.allow("ai_ask", ip, MAX_REQUESTS_PER_MINUTE, WINDOW_MS)) {
            AiAskResponse limited = new AiAskResponse();
            limited.success = false;
            limited.error = "Bạn đang gửi quá nhanh (tối đa " + MAX_REQUESTS_PER_MINUTE + " câu/phút). Vui lòng đợi vài giây rồi thử lại.";
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(limited);
        }
        UserDto user = authService.getUserByToken(token);
        String mode = request != null ? request.mode : "chat";
        String model = request != null ? request.model : null;
        PolicyDecision decision = policyEngine.evaluateAiAccess(user, ip, mode, model, true);
        if (!decision.allowed()) {
            auditLogService.record(
                    user != null ? user.id : null,
                    user != null ? user.username : "GUEST",
                    policyEngine.resolveRole(user).name(),
                    "AI_ASK",
                    "mode=" + mode + ",model=" + model,
                    "DENY",
                    decision.reason(),
                    ip
            );
            AiAskResponse denied = new AiAskResponse();
            denied.success = false;
            denied.error = decision.reason();
            return ResponseEntity.status(decision.httpStatus()).body(denied);
        }
        sanitizeAiRequest(request);
        AiAskResponse response = aiService.ask(request);
        if (!response.success) {
            return ResponseEntity.badRequest().body(response);
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/ask-stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public ResponseEntity<SseEmitter> askStream(
            @RequestBody AiAskRequest request,
            @RequestHeader(value = "Authorization", required = false) String token,
            HttpServletRequest httpReq) {
        String ip = rateLimitService.extractClientIp(httpReq);
        if (!rateLimitService.allow("ai_ask", ip, MAX_REQUESTS_PER_MINUTE, WINDOW_MS)) {
            return sseErrorResponse(HttpStatus.TOO_MANY_REQUESTS.value(),
                    "Bạn đang gửi quá nhanh (tối đa " + MAX_REQUESTS_PER_MINUTE + " câu/phút). Vui lòng đợi vài giây rồi thử lại.");
        }
        UserDto user = authService.getUserByToken(token);
        String mode = request != null ? request.mode : "chat";
        String model = request != null ? request.model : null;
        PolicyDecision decision = policyEngine.evaluateAiAccess(user, ip, mode, model, true);
        if (!decision.allowed()) {
            auditLogService.record(
                    user != null ? user.id : null,
                    user != null ? user.username : "GUEST",
                    policyEngine.resolveRole(user).name(),
                    "AI_ASK_STREAM",
                    "mode=" + mode + ",model=" + model,
                    "DENY",
                    decision.reason(),
                    ip
            );
            return sseErrorResponse(decision.httpStatus(), decision.reason());
        }
        sanitizeAiRequest(request);
        return ResponseEntity.ok(aiService.askStream(request));
    }

    private ResponseEntity<SseEmitter> sseErrorResponse(int statusCode, String message) {
        SseEmitter emitter = new SseEmitter(5_000L);
        String escaped = message.replace("\\", "\\\\").replace("\"", "\\\"");
        try {
            emitter.send(SseEmitter.event().name("error").data("{\"error\":\"" + escaped + "\"}"));
            emitter.complete();
        } catch (Exception ignored) {
            emitter.completeWithError(ignored);
        }
        return ResponseEntity.status(statusCode).body(emitter);
    }

    private void sanitizeAiRequest(AiAskRequest req) {
        if (req == null) return;
        if (req.question != null && req.question.length() > MAX_QUESTION_CHARS) {
            req.question = req.question.substring(0, MAX_QUESTION_CHARS);
        }
        if (req.history != null && !req.history.isEmpty()) {
            if (req.history.size() > MAX_HISTORY_MESSAGES) {
                List<ChatMessage> tail = req.history.subList(req.history.size() - MAX_HISTORY_MESSAGES, req.history.size());
                req.history = new java.util.ArrayList<>(tail);
            }
            for (ChatMessage msg : req.history) {
                if (msg != null && msg.text != null && msg.text.length() > MAX_QUESTION_CHARS) {
                    msg.text = msg.text.substring(0, MAX_QUESTION_CHARS);
                }
            }
        }
    }
}
