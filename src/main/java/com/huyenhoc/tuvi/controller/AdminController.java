package com.huyenhoc.tuvi.controller;

import com.huyenhoc.tuvi.config.RateLimitService;
import com.huyenhoc.tuvi.security.AbacPolicyEngine;
import com.huyenhoc.tuvi.security.AbacPolicyEngine.PolicyDecision;
import com.huyenhoc.tuvi.security.AuditLogService;
import com.huyenhoc.tuvi.security.Permission;
import com.huyenhoc.tuvi.service.AuthService;
import com.huyenhoc.tuvi.service.AuthService.UserDto;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * RESTful API Quản Trị Phân Quyền RBAC / ABAC (chỉ dành cho ADMIN)
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AuthService authService;
    private final AbacPolicyEngine policyEngine;
    private final AuditLogService auditLogService;
    private final RateLimitService rateLimitService;

    public AdminController(AuthService authService,
                           AbacPolicyEngine policyEngine,
                           AuditLogService auditLogService,
                           RateLimitService rateLimitService) {
        this.authService = authService;
        this.policyEngine = policyEngine;
        this.auditLogService = auditLogService;
        this.rateLimitService = rateLimitService;
    }

    @GetMapping("/users")
    public ResponseEntity<?> listUsers(
            @RequestHeader(value = "Authorization", required = false) String token,
            HttpServletRequest httpReq) {
        UserDto actor = authService.getUserByToken(token);
        String ip = rateLimitService.extractClientIp(httpReq);
        PolicyDecision decision = policyEngine.evaluate(actor, Permission.ADMIN_VIEW_USERS);
        if (!decision.allowed()) {
            auditLogService.record(actor != null ? actor.id : null, actor != null ? actor.username : "GUEST",
                    policyEngine.resolveRole(actor).name(), "ADMIN_VIEW_USERS", "users", "DENY", decision.reason(), ip);
            return ResponseEntity.status(decision.httpStatus()).body(Map.of("success", false, "message", decision.reason()));
        }
        return ResponseEntity.ok(Map.of("success", true, "users", authService.listAllUsers()));
    }

    @PutMapping("/users/{id}/role")
    public ResponseEntity<?> changeUserRole(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            @RequestHeader(value = "Authorization", required = false) String token,
            HttpServletRequest httpReq) {
        UserDto actor = authService.getUserByToken(token);
        String ip = rateLimitService.extractClientIp(httpReq);
        PolicyDecision decision = policyEngine.evaluate(actor, Permission.ADMIN_MANAGE_USERS);
        if (!decision.allowed()) {
            auditLogService.record(actor != null ? actor.id : null, actor != null ? actor.username : "GUEST",
                    policyEngine.resolveRole(actor).name(), "ADMIN_CHANGE_ROLE", "user:" + id, "DENY", decision.reason(), ip);
            return ResponseEntity.status(decision.httpStatus()).body(Map.of("success", false, "message", decision.reason()));
        }
        if (actor.id.equals(id)) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Không thể tự hạ quyền tài khoản ADMIN đang đăng nhập."));
        }
        String newRole = body != null ? body.get("role") : null;
        boolean ok = authService.updateUserRole(id, newRole);
        auditLogService.record(actor.id, actor.username, actor.role, "ADMIN_CHANGE_ROLE",
                "user:" + id + "->" + newRole, ok ? "ALLOW" : "NOT_FOUND", "Đổi vai trò RBAC", ip);
        return ResponseEntity.ok(Map.of("success", ok, "id", id, "role", String.valueOf(newRole).toUpperCase()));
    }

    @PutMapping("/users/{id}/status")
    public ResponseEntity<?> changeUserStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            @RequestHeader(value = "Authorization", required = false) String token,
            HttpServletRequest httpReq) {
        UserDto actor = authService.getUserByToken(token);
        String ip = rateLimitService.extractClientIp(httpReq);
        PolicyDecision decision = policyEngine.evaluate(actor, Permission.ADMIN_MANAGE_USERS);
        if (!decision.allowed()) {
            auditLogService.record(actor != null ? actor.id : null, actor != null ? actor.username : "GUEST",
                    policyEngine.resolveRole(actor).name(), "ADMIN_CHANGE_STATUS", "user:" + id, "DENY", decision.reason(), ip);
            return ResponseEntity.status(decision.httpStatus()).body(Map.of("success", false, "message", decision.reason()));
        }
        if (actor.id.equals(id)) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Không thể tự khóa tài khoản ADMIN đang đăng nhập."));
        }
        String newStatus = body != null ? body.get("status") : null;
        boolean ok = authService.updateUserStatus(id, newStatus);
        auditLogService.record(actor.id, actor.username, actor.role, "ADMIN_CHANGE_STATUS",
                "user:" + id + "->" + newStatus, ok ? "ALLOW" : "NOT_FOUND", "Cập nhật trạng thái ABAC", ip);
        return ResponseEntity.ok(Map.of("success", ok, "id", id, "status", String.valueOf(newStatus).toUpperCase()));
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<?> getAuditLogs(
            @RequestParam(defaultValue = "50") int limit,
            @RequestHeader(value = "Authorization", required = false) String token,
            HttpServletRequest httpReq) {
        UserDto actor = authService.getUserByToken(token);
        String ip = rateLimitService.extractClientIp(httpReq);
        PolicyDecision decision = policyEngine.evaluate(actor, Permission.ADMIN_VIEW_AUDIT);
        if (!decision.allowed()) {
            auditLogService.record(actor != null ? actor.id : null, actor != null ? actor.username : "GUEST",
                    policyEngine.resolveRole(actor).name(), "ADMIN_VIEW_AUDIT", "audit_logs", "DENY", decision.reason(), ip);
            return ResponseEntity.status(decision.httpStatus()).body(Map.of("success", false, "message", decision.reason()));
        }
        return ResponseEntity.ok(Map.of("success", true, "logs", auditLogService.getRecentLogs(limit)));
    }
}
