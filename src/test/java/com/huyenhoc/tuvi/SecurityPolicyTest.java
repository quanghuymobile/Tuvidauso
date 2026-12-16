package com.huyenhoc.tuvi;

import com.huyenhoc.tuvi.security.AbacPolicyEngine;
import com.huyenhoc.tuvi.security.AbacPolicyEngine.PolicyDecision;
import com.huyenhoc.tuvi.security.Permission;
import com.huyenhoc.tuvi.service.AuthService.UserDto;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SecurityPolicyTest {

    private UserDto makeUser(Long id, String role, String status) {
        UserDto u = new UserDto();
        u.id = id;
        u.username = "user_" + id;
        u.role = role;
        u.status = status;
        return u;
    }

    @Test
    void testRbacAdminAndUserPermissions() {
        AbacPolicyEngine engine = new AbacPolicyEngine();
        UserDto normalUser = makeUser(1L, "USER", "ACTIVE");
        UserDto adminUser = makeUser(2L, "ADMIN", "ACTIVE");

        assertFalse(engine.evaluate(normalUser, Permission.ADMIN_VIEW_USERS).allowed());
        assertEquals(403, engine.evaluate(normalUser, Permission.ADMIN_VIEW_USERS).httpStatus());
        assertTrue(engine.evaluate(adminUser, Permission.ADMIN_VIEW_USERS).allowed());
        assertTrue(engine.evaluate(adminUser, Permission.ADMIN_MANAGE_USERS).allowed());
    }

    @Test
    void testAbacLockedAccountDeniedEverywhere() {
        AbacPolicyEngine engine = new AbacPolicyEngine();
        UserDto lockedAdmin = makeUser(9L, "ADMIN", "LOCKED");

        PolicyDecision d1 = engine.evaluate(lockedAdmin, Permission.ADMIN_VIEW_USERS);
        assertFalse(d1.allowed());
        assertEquals(403, d1.httpStatus());

        PolicyDecision d2 = engine.evaluateAiAccess(lockedAdmin, "1.2.3.4", "chat", "gemini-3.5-flash-lite", false);
        assertFalse(d2.allowed());
        assertEquals(403, d2.httpStatus());
    }

    @Test
    void testAbacChartOwnership() {
        AbacPolicyEngine engine = new AbacPolicyEngine();
        UserDto owner = makeUser(10L, "USER", "ACTIVE");
        UserDto other = makeUser(11L, "USER", "ACTIVE");
        UserDto admin = makeUser(1L, "ADMIN", "ACTIVE");

        assertTrue(engine.evaluateChartDelete(owner, 10L).allowed());
        assertFalse(engine.evaluateChartDelete(other, 10L).allowed());
        assertTrue(engine.evaluateChartDelete(admin, 10L).allowed());
    }

    @Test
    void testAbacAiModeModelAndDailyQuota() {
        AbacPolicyEngine engine = new AbacPolicyEngine();
        UserDto normalUser = makeUser(20L, "USER", "ACTIVE");
        UserDto vipUser = makeUser(21L, "VIP", "ACTIVE");

        // Guest cannot use deep mode or Pro model
        assertFalse(engine.evaluateAiAccess(null, "10.0.0.1", "deep", "gemini-3.5-flash-lite", false).allowed());
        assertFalse(engine.evaluateAiAccess(null, "10.0.0.1", "chat", "gemini-3.1-pro-preview", false).allowed());

        // User can use deep mode, cannot use Pro model
        assertTrue(engine.evaluateAiAccess(normalUser, "10.0.0.2", "deep", "gemini-3.5-flash-lite", false).allowed());
        assertFalse(engine.evaluateAiAccess(normalUser, "10.0.0.2", "chat", "gemini-3.1-pro-preview", false).allowed());

        // VIP can use Pro model
        assertTrue(engine.evaluateAiAccess(vipUser, "10.0.0.3", "deep", "gemini-3.1-pro-preview", false).allowed());

        // Guest daily quota = 5
        for (int i = 0; i < 5; i++) {
            assertTrue(engine.evaluateAiAccess(null, "10.0.0.99", "chat", "gemini-3.5-flash-lite", true).allowed());
        }
        PolicyDecision sixth = engine.evaluateAiAccess(null, "10.0.0.99", "chat", "gemini-3.5-flash-lite", true);
        assertFalse(sixth.allowed());
        assertEquals(429, sixth.httpStatus());
    }
}
