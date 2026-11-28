package com.huyenhoc.tuvi.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Dịch vụ Xác thực Người dùng (Đăng ký, Đăng nhập, Đăng xuất, Quản lý Token phiên đăng nhập)
 * Tương thích 100% với cả H2 Database và Supabase PostgreSQL.
 */
@Service
public class AuthService {

    private static final int PBKDF2_ITERATIONS = 65536;
    private static final int PBKDF2_KEY_LENGTH = 256;
    private static final long SESSION_TTL_DAYS = 7;

    private final JdbcTemplate jdbcTemplate;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.seed-demo-users:false}")
    private boolean seedDemoUsers;

    public static class UserDto {
        public Long id;
        public String username;
        public String email;
        public String fullName;
        public String role;
        public String token;
    }

    public static class RegisterRequest {
        public String username;
        public String email;
        public String password;
        public String fullName;
    }

    public static class LoginRequest {
        public String usernameOrEmail;
        public String password;
    }

    public AuthService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void initAuthTables() {
        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS users (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                username VARCHAR(64) UNIQUE NOT NULL,
                email VARCHAR(128) UNIQUE NOT NULL,
                password_hash VARCHAR(256) NOT NULL,
                salt VARCHAR(64) NOT NULL,
                full_name VARCHAR(128),
                role VARCHAR(32) DEFAULT 'USER',
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """);

        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS user_sessions (
                token VARCHAR(128) PRIMARY KEY,
                user_id BIGINT NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """);

        if (seedDemoUsers) {
            seedDefaultUsers();
        }
    }

    private void seedDefaultUsers() {
        ensureAccountExists("admin", "admin@tuvi.vn", "admin123", "Chuyên Gia Tử Vi (Admin)", "ADMIN");
        ensureAccountExists("minhquan", "quan@tuvi.vn", "123456", "Nguyễn Minh Quân", "USER");
    }

    private void ensureAccountExists(String username, String email, String rawPassword, String fullName, String role) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE LOWER(username) = ?", Integer.class, username.toLowerCase());
        if (count == null || count == 0) {
            createAccount(username, email, rawPassword, fullName, role);
        }
    }

    public UserDto register(RegisterRequest req) {
        if (req.username == null || req.username.trim().length() < 3) {
            throw new IllegalArgumentException("Tên đăng nhập phải có ít nhất 3 ký tự.");
        }
        if (req.password == null || req.password.length() < 6) {
            throw new IllegalArgumentException("Mật khẩu phải có ít nhất 6 ký tự.");
        }
        String username = req.username.trim().toLowerCase();
        String email = (req.email == null || req.email.isBlank())
                ? username + "@tuvi.vn"
                : req.email.trim().toLowerCase();
        String fullName = (req.fullName == null || req.fullName.isBlank())
                ? req.username.trim()
                : req.fullName.trim();

        Integer existingUser = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE LOWER(username) = ? OR LOWER(email) = ?",
                Integer.class, username, email);
        if (existingUser != null && existingUser > 0) {
            throw new IllegalArgumentException("Tên đăng nhập hoặc Email đã tồn tại trong hệ thống.");
        }

        Long userId = createAccount(username, email, req.password, fullName, "USER");
        String token = createSessionToken(userId);

        UserDto dto = new UserDto();
        dto.id = userId;
        dto.username = username;
        dto.email = email;
        dto.fullName = fullName;
        dto.role = "USER";
        dto.token = token;
        return dto;
    }

    public UserDto login(LoginRequest req) {
        if (req.usernameOrEmail == null || req.usernameOrEmail.isBlank() || req.password == null) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ tên đăng nhập/email và mật khẩu.");
        }
        String key = req.usernameOrEmail.trim().toLowerCase();
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT * FROM users WHERE LOWER(username) = ? OR LOWER(email) = ?",
                key, key);
        if (rows.isEmpty()) {
            throw new IllegalArgumentException("Tài khoản không tồn tại hoặc sai thông tin đăng nhập.");
        }

        Map<String, Object> user = rows.get(0);
        String salt = (String) user.get("SALT");
        String expectedHash = (String) user.get("PASSWORD_HASH");

        boolean validPassword = verifyPassword(req.password, salt, expectedHash);
        if (!validPassword) {
            throw new IllegalArgumentException("Tài khoản hoặc mật khẩu không chính xác.");
        }

        Long userId = ((Number) user.get("ID")).longValue();
        // Tự động nâng cấp tài khoản cũ (SHA-256) sang PBKDF2 mạnh hơn khi đăng nhập thành công
        if (expectedHash != null && !expectedHash.startsWith("pbkdf2$")) {
            String upgradedHash = hashPassword(req.password, salt);
            jdbcTemplate.update("UPDATE users SET password_hash = ? WHERE id = ?", upgradedHash, userId);
        }

        String token = createSessionToken(userId);

        UserDto dto = new UserDto();
        dto.id = userId;
        dto.username = (String) user.get("USERNAME");
        dto.email = (String) user.get("EMAIL");
        dto.fullName = (String) user.get("FULL_NAME");
        dto.role = (String) user.get("ROLE");
        dto.token = token;
        return dto;
    }

    public UserDto getUserByToken(String token) {
        if (token == null || token.isBlank()) return null;
        String cleanToken = token.replace("Bearer ", "").trim();
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
            SELECT u.id, u.username, u.email, u.full_name, u.role, s.created_at
            FROM user_sessions s
            JOIN users u ON s.user_id = u.id
            WHERE s.token = ?
        """, cleanToken);

        if (rows.isEmpty()) return null;
        Map<String, Object> u = rows.get(0);
        Object createdAtObj = u.get("CREATED_AT");
        if (createdAtObj instanceof Timestamp ts) {
            Instant expiry = ts.toInstant().plus(SESSION_TTL_DAYS, ChronoUnit.DAYS);
            if (Instant.now().isAfter(expiry)) {
                jdbcTemplate.update("DELETE FROM user_sessions WHERE token = ?", cleanToken);
                return null;
            }
        }
        UserDto dto = new UserDto();
        dto.id = ((Number) u.get("ID")).longValue();
        dto.username = (String) u.get("USERNAME");
        dto.email = (String) u.get("EMAIL");
        dto.fullName = (String) u.get("FULL_NAME");
        dto.role = (String) u.get("ROLE");
        dto.token = cleanToken;
        return dto;
    }

    public void logout(String token) {
        if (token == null || token.isBlank()) return;
        String cleanToken = token.replace("Bearer ", "").trim();
        jdbcTemplate.update("DELETE FROM user_sessions WHERE token = ?", cleanToken);
    }

    private Long createAccount(String username, String email, String rawPassword, String fullName, String role) {
        String salt = generateRandomHex(16);
        String hash = hashPassword(rawPassword, salt);
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement("""
                INSERT INTO users (username, email, password_hash, salt, full_name, role)
                VALUES (?, ?, ?, ?, ?, ?)
            """, new String[]{"ID"});
            ps.setString(1, username);
            ps.setString(2, email);
            ps.setString(3, hash);
            ps.setString(4, salt);
            ps.setString(5, fullName);
            ps.setString(6, role);
            return ps;
        }, keyHolder);
        Map<String, Object> keys = keyHolder.getKeys();
        if (keys != null && keys.get("ID") instanceof Number num) {
            return num.longValue();
        }
        return keyHolder.getKey() != null ? keyHolder.getKey().longValue() : 1L;
    }

    private String createSessionToken(Long userId) {
        String token = UUID.randomUUID().toString().replace("-", "") + generateRandomHex(16);
        jdbcTemplate.update("INSERT INTO user_sessions (token, user_id) VALUES (?, ?)", token, userId);
        return token;
    }

    private String generateRandomHex(int byteLen) {
        byte[] bytes = new byte[byteLen];
        secureRandom.nextBytes(bytes);
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private String hashPassword(String password, String salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(
                    password.toCharArray(),
                    salt.getBytes(StandardCharsets.UTF_8),
                    PBKDF2_ITERATIONS,
                    PBKDF2_KEY_LENGTH
            );
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hash = skf.generateSecret(spec).getEncoded();
            return "pbkdf2$" + toHex(hash);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi mã hóa mật khẩu", e);
        }
    }

    private boolean verifyPassword(String rawPassword, String salt, String storedHash) {
        if (storedHash == null || salt == null) return false;
        String candidate;
        if (storedHash.startsWith("pbkdf2$")) {
            candidate = hashPassword(rawPassword, salt);
        } else {
            // Tương thích ngược với các tài khoản cũ dùng SHA-256
            candidate = legacySha256(rawPassword, salt);
        }
        return MessageDigest.isEqual(
                storedHash.getBytes(StandardCharsets.UTF_8),
                candidate.getBytes(StandardCharsets.UTF_8)
        );
    }

    private String legacySha256(String password, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encoded = digest.digest((salt + ":" + password).getBytes(StandardCharsets.UTF_8));
            return toHex(encoded);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi mã hóa mật khẩu", e);
        }
    }

    private String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
