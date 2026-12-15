package com.huyenhoc.tuvi.controller;

import com.huyenhoc.tuvi.service.AuthService;
import com.huyenhoc.tuvi.service.AuthService.LoginRequest;
import com.huyenhoc.tuvi.service.AuthService.RegisterRequest;
import com.huyenhoc.tuvi.service.AuthService.UserDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * RESTful API Controller cho Đăng Ký, Đăng Nhập, Đăng Xuất và Kiểm Tra Phiên Người Dùng
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> authConfig() {
        return ResponseEntity.ok(Map.of("demoUsersEnabled", authService.isDemoUsersEnabled()));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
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
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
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
