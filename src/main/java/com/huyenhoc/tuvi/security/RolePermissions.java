package com.huyenhoc.tuvi.security;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Ma trận phân quyền RBAC: ánh xạ Role -> Tập Permission & hạn mức AI mỗi ngày
 */
public final class RolePermissions {

    private static final Map<Role, Set<Permission>> MATRIX = Map.of(
            Role.GUEST, EnumSet.of(
                    Permission.CHART_CALCULATE,
                    Permission.CHART_COMPARE,
                    Permission.CHART_HOUR_FINDER,
                    Permission.AI_CHAT
            ),
            Role.USER, EnumSet.of(
                    Permission.CHART_CALCULATE,
                    Permission.CHART_SAVE,
                    Permission.CHART_DELETE_OWN,
                    Permission.CHART_COMPARE,
                    Permission.CHART_HOUR_FINDER,
                    Permission.AI_CHAT,
                    Permission.AI_DEEP_ANALYSIS
            ),
            Role.VIP, EnumSet.of(
                    Permission.CHART_CALCULATE,
                    Permission.CHART_SAVE,
                    Permission.CHART_DELETE_OWN,
                    Permission.CHART_COMPARE,
                    Permission.CHART_HOUR_FINDER,
                    Permission.AI_CHAT,
                    Permission.AI_DEEP_ANALYSIS,
                    Permission.AI_PRO_MODEL
            ),
            Role.ADMIN, EnumSet.allOf(Permission.class)
    );

    private RolePermissions() {}

    public static Set<Permission> getPermissions(Role role) {
        return MATRIX.getOrDefault(role == null ? Role.GUEST : role, Set.of());
    }

    public static boolean hasPermission(Role role, Permission permission) {
        return getPermissions(role).contains(permission);
    }

    /** Hạn mức số lượt hỏi AI mỗi ngày theo Role (-1 = không giới hạn) */
    public static int getDailyAiLimit(Role role) {
        if (role == null) return 5;
        return switch (role) {
            case GUEST -> 5;
            case USER -> 20;
            case VIP -> 100;
            case ADMIN -> -1;
        };
    }
}
