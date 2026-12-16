package com.huyenhoc.tuvi.security;

/**
 * Các vai trò (RBAC Roles) trong hệ thống Tử Vi Đẩu Số
 */
public enum Role {
    GUEST,
    USER,
    VIP,
    ADMIN;

    public static Role fromString(String raw) {
        if (raw == null || raw.isBlank()) return GUEST;
        try {
            return Role.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return USER;
        }
    }
}
