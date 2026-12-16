package com.huyenhoc.tuvi.security;

import com.huyenhoc.tuvi.service.AuthService.UserDto;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Bộ máy đánh giá chính sách kết hợp RBAC + ABAC (Attribute-Based Access Control):
 * - Subject attributes: userId, role, account status (ACTIVE / LOCKED), clientIp
 * - Action: Permission (AI_CHAT, AI_DEEP_ANALYSIS, CHART_DELETE_OWN, ADMIN_MANAGE_USERS...)
 * - Resource attributes: ownerId, requestedAiModel, aiMode
 * - Environment attributes: ngày hiện tại (GMT+7), số lượt AI đã dùng trong ngày
 */
@Service
public class AbacPolicyEngine {

    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final String PRO_MODEL_ID = "gemini-3.1-pro-preview";

    private final ConcurrentHashMap<String, AtomicInteger> dailyAiCounters = new ConcurrentHashMap<>();
    private volatile LocalDate counterDate = LocalDate.now(VN_ZONE);

    public record PolicyDecision(boolean allowed, int httpStatus, String reason) {
        public static PolicyDecision allow() {
            return new PolicyDecision(true, 200, "ALLOW");
        }

        public static PolicyDecision deny(int httpStatus, String reason) {
            return new PolicyDecision(false, httpStatus, reason);
        }
    }

    /** Kiểm tra quyền chung (RBAC + trạng thái tài khoản ABAC) */
    public PolicyDecision evaluate(UserDto user, Permission requiredPermission) {
        if (user != null && "LOCKED".equalsIgnoreCase(user.status)) {
            return PolicyDecision.deny(403, "Tài khoản của bạn đang bị tạm khóa. Vui lòng liên hệ quản trị viên.");
        }
        Role role = resolveRole(user);
        if (!RolePermissions.hasPermission(role, requiredPermission)) {
            if (role == Role.GUEST) {
                return PolicyDecision.deny(401, "Vui lòng đăng nhập để sử dụng tính năng này.");
            }
            return PolicyDecision.deny(403, "Vai trò [" + role.name() + "] không có quyền thực hiện thao tác này (" + requiredPermission.name() + ").");
        }
        return PolicyDecision.allow();
    }

    /** ABAC: Kiểm tra quyền xóa lá số (Chủ sở hữu hoặc ADMIN) */
    public PolicyDecision evaluateChartDelete(UserDto user, Long chartOwnerId) {
        if (user == null) {
            return PolicyDecision.deny(401, "Vui lòng đăng nhập để xóa lá số.");
        }
        if ("LOCKED".equalsIgnoreCase(user.status)) {
            return PolicyDecision.deny(403, "Tài khoản đang bị khóa.");
        }
        Role role = resolveRole(user);
        if (RolePermissions.hasPermission(role, Permission.CHART_DELETE_ANY)) {
            return PolicyDecision.allow();
        }
        if (RolePermissions.hasPermission(role, Permission.CHART_DELETE_OWN)
                && chartOwnerId != null && chartOwnerId.equals(user.id)) {
            return PolicyDecision.allow();
        }
        return PolicyDecision.deny(403, "Bạn chỉ có thể xóa lá số do chính mình tạo (hoặc cần quyền ADMIN).");
    }

    /** ABAC: Kiểm tra quyền hỏi AI (Role + Account Status + AI Mode + AI Model + Daily Quota) */
    public PolicyDecision evaluateAiAccess(UserDto user, String clientIp, String mode, String requestedModel, boolean consumeQuota) {
        if (user != null && "LOCKED".equalsIgnoreCase(user.status)) {
            return PolicyDecision.deny(403, "Tài khoản đang bị khóa, không thể sử dụng Trợ lý AI.");
        }
        Role role = resolveRole(user);

        // 1. Kiểm tra quyền cơ bản AI_CHAT
        if (!RolePermissions.hasPermission(role, Permission.AI_CHAT)) {
            return PolicyDecision.deny(403, "Tài khoản không có quyền sử dụng Trợ lý AI.");
        }

        // 2. ABAC Action: Chế độ Luận Chuyên Sâu 6 Trụ Cột yêu cầu USER/VIP/ADMIN
        if ("deep".equalsIgnoreCase(mode) && !RolePermissions.hasPermission(role, Permission.AI_DEEP_ANALYSIS)) {
            return PolicyDecision.deny(403, "Tính năng Luận AI Chuyên Sâu 6 Trụ Cột dành cho Thành viên (USER/VIP). Vui lòng đăng nhập miễn phí để mở khóa!");
        }

        // 3. ABAC Resource: Model Gemini Pro chỉ dành cho VIP / ADMIN
        if (PRO_MODEL_ID.equalsIgnoreCase(requestedModel) && !RolePermissions.hasPermission(role, Permission.AI_PRO_MODEL)) {
            return PolicyDecision.deny(403, "Model Gemini 3.1 Pro dành riêng cho hội viên VIP / ADMIN. Bạn hãy chọn Gemini 3.5 Flash Lite hoặc nâng cấp VIP.");
        }

        // 4. ABAC Environment: Hạn mức số câu AI mỗi ngày theo Role
        int limit = RolePermissions.getDailyAiLimit(role);
        if (limit > 0) {
            resetCountersIfNewDay();
            String quotaKey = (user != null && user.id != null)
                    ? "u:" + user.id
                    : "ip:" + (clientIp == null ? "unknown" : clientIp);
            AtomicInteger used = dailyAiCounters.computeIfAbsent(quotaKey, k -> new AtomicInteger(0));
            if (used.get() >= limit) {
                String hint = (role == Role.GUEST)
                        ? " Đăng nhập tài khoản miễn phí để tăng lên 20 câu/ngày!"
                        : (role == Role.USER ? " Nâng cấp VIP để tăng lên 100 câu/ngày!" : "");
                return PolicyDecision.deny(429, "Bạn đã dùng hết hạn mức " + limit + " lượt AI hôm nay cho nhóm [" + role.name() + "]." + hint);
            }
            if (consumeQuota) {
                used.incrementAndGet();
            }
        }

        return PolicyDecision.allow();
    }

    public int getDailyAiUsed(UserDto user, String clientIp) {
        resetCountersIfNewDay();
        String quotaKey = (user != null && user.id != null)
                ? "u:" + user.id
                : "ip:" + (clientIp == null ? "unknown" : clientIp);
        AtomicInteger c = dailyAiCounters.get(quotaKey);
        return c == null ? 0 : c.get();
    }

    public Role resolveRole(UserDto user) {
        if (user == null) return Role.GUEST;
        return Role.fromString(user.role);
    }

    private void resetCountersIfNewDay() {
        LocalDate today = LocalDate.now(VN_ZONE);
        if (!today.equals(counterDate)) {
            synchronized (this) {
                if (!today.equals(counterDate)) {
                    dailyAiCounters.clear();
                    counterDate = today;
                }
            }
        }
    }
}
