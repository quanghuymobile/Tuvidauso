package com.huyenhoc.tuvi.security;

/**
 * Danh sách quyền chi tiết (RBAC Permissions)
 */
public enum Permission {
    CHART_CALCULATE,
    CHART_SAVE,
    CHART_DELETE_OWN,
    CHART_DELETE_ANY,
    CHART_COMPARE,
    CHART_HOUR_FINDER,

    AI_CHAT,
    AI_DEEP_ANALYSIS,
    AI_PRO_MODEL,

    ADMIN_VIEW_USERS,
    ADMIN_MANAGE_USERS,
    ADMIN_VIEW_AUDIT
}
