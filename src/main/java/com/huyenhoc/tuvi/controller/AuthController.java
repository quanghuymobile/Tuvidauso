package com.huyenhoc.tuvi.controller;

import com.huyenhoc.tuvi.config.RateLimitService;
import com.huyenhoc.tuvi.security.AbacPolicyEngine;
import com.huyenhoc.tuvi.security.Permission;
import com.huyenhoc.tuvi.security.Role;
import com.huyenhoc.tuvi.security.RolePermissions;
import com.huyenhoc.tuvi.service.AuthService;
import com.huyenhoc.tuvi.service.AuthService.LoginRequest;
import com.huyenhoc.tuvi.service.AuthService.RegisterRequest;
import com.huyenhoc.tuvi.service.AuthService.UserDto;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * RESTful API Controller cho Đăng Ký, Đăng Nhập, Đăng Xuất và Kiểm Tra Phiên Người Dùng
 * Tích hợp chống brute-force mật khẩu, spam đăng ký & trả về ma trận RBAC/ABAC của người dùng.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final int MAX_LOGIN_ATTEMPTS = 10;
    private static final long LOGIN_WINDOW_MS = 5 * 60_000L;
    private static final int MAX_REGISTER_ATTEMPTS = 5;
    private static final long REGISTER_WINDOW_MS = 15 * 60_000L;

    private final AuthService authService;
    private final RateLimitService rateLimitService;
    private final AbacPolicyEngine policyEngine;

    public AuthController(AuthService authService, RateLimitService rateLimitService, AbacPolicyEngine policyEngine) {
        this.authService = authService;
        this.rateLimitService = rateLimitService;
        this.policyEngine = policyEngine;
    }

    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> authConfig() {
        return ResponseEntity.ok(Map.of("demoUsersEnabled", authService.isDemoUsersEnabled()));
    }

    @GetMapping("/access")
    public ResponseEntity<Map<String, Object>> getAccessProfile(
            @RequestHeader(value = "Authorization", required = false) String token,
            HttpServletRequest httpReq) {
        UserDto user = authService.getUserByToken(token);
        Role role = policyEngine.resolveRole(user);
        String ip = rateLimitService.extractClientIp(httpReq);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("authenticated", user != null);
        body.put("role", role.name());
        body.put("status", user != null ? user.status : "GUEST");
        body.put("permissions", RolePermissions.getPermissions(role).stream().map(Permission::name).sorted().collect(Collectors.toList()));
        body.put("dailyAiLimit", RolePermissions.getDailyAiLimit(role));
        body.put("dailyAiUsed", policyEngine.getDailyAiUsed(user, ip));
        return ResponseEntity.ok(body);
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request, HttpServletRequest httpReq) {
        String ip = rateLimitService.extractClientIp(httpReq);
        if (!rateLimitService.allow("auth_register", ip, MAX_REGISTER_ATTEMPTS, REGISTER_WINDOW_MS)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(Map.of(
                    "success", false,
                    "message", "Bạn đã gửi quá nhiều yêu cầu đăng ký. Vui lòng thử lại sau 15 phút."
            ));
        }
        try {
            UserDto user = authService.register(request);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Đăng ký tài khoản thành công!",
                    "user", user
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request, HttpServletRequest httpReq) {
        String ip = rateLimitService.extractClientIp(httpReq);
        if (!rateLimitService.allow("auth_login", ip, MAX_LOGIN_ATTEMPTS, LOGIN_WINDOW_MS)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(Map.of(
                    "success", false,
                    "message", "Thử đăng nhập quá nhiều lần. Vui lòng đợi 5 phút rồi thử lại."
            ));
        }
        try {
            UserDto user = authService.login(request);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Đăng nhập thành công!",
                    "user", user
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@RequestHeader(value = "Authorization", required = false) String token) {
        UserDto user = authService.getUserByToken(token);
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of(
                    "authenticated", false,
                    "message", "Phiên đăng nhập không hợp lệ hoặc đã hết hạn."
            ));
        }
        return ResponseEntity.ok(Map.of(
                "authenticated", true,
                "user", user
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader(value = "Authorization", required = false) String token) {
        authService.logout(token);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Đã đăng xuất thành công."
        ));
    }
}
