package com.huyenhoc.tuvi.controller;

import com.huyenhoc.tuvi.algorithm.LunisolarConverter;
import com.huyenhoc.tuvi.config.RateLimitService;
import com.huyenhoc.tuvi.model.TuViModels.*;
import com.huyenhoc.tuvi.security.AbacPolicyEngine;
import com.huyenhoc.tuvi.security.AbacPolicyEngine.PolicyDecision;
import com.huyenhoc.tuvi.security.AuditLogService;
import com.huyenhoc.tuvi.security.Permission;
import com.huyenhoc.tuvi.service.AdvancedTuViService;
import com.huyenhoc.tuvi.service.AdvancedTuViService.CompareRequest;
import com.huyenhoc.tuvi.service.AuthService;
import com.huyenhoc.tuvi.service.AuthService.UserDto;
import com.huyenhoc.tuvi.service.InterpretationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * RESTful API Controller cho Hệ Thống Tử Vi Đẩu Số
 */
@RestController
@RequestMapping("/api/tuvi")
public class TuViController {

    private static final int MAX_CHART_REQ_PER_MIN = 40;
    private static final long ONE_MIN_MS = 60_000L;

    private final InterpretationService interpretationService;
    private final AuthService authService;
    private final AdvancedTuViService advancedTuViService;
    private final RateLimitService rateLimitService;
    private final AbacPolicyEngine policyEngine;
    private final AuditLogService auditLogService;

    public TuViController(InterpretationService interpretationService, AuthService authService,
                          AdvancedTuViService advancedTuViService, RateLimitService rateLimitService,
                          AbacPolicyEngine policyEngine, AuditLogService auditLogService) {
        this.interpretationService = interpretationService;
        this.authService = authService;
        this.advancedTuViService = advancedTuViService;
        this.rateLimitService = rateLimitService;
        this.policyEngine = policyEngine;
        this.auditLogService = auditLogService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of("status", "ok", "service", "TuViDauSo"));
    }

    @PostMapping("/calculate")
    public ResponseEntity<?> calculateChart(
            @RequestBody ChartRequest request,
            @RequestParam(defaultValue = "true") boolean save,
            @RequestHeader(value = "Authorization", required = false) String token,
            HttpServletRequest httpReq) {
        String ip = rateLimitService.extractClientIp(httpReq);
        if (!rateLimitService.allow("tuvi_calc", ip, MAX_CHART_REQ_PER_MIN, ONE_MIN_MS)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of("success", false, "message", "Bạn thao tác quá nhanh. Vui lòng đợi vài giây rồi thử lại."));
        }
        validateChartRequest(request);
        UserDto user = authService.getUserByToken(token);
        Long userId = (user != null) ? user.id : null;
        ChartResponse response = interpretationService.generateAndSaveChart(request, save, userId);
        return ResponseEntity.ok(response);
    }

    private void validateChartRequest(ChartRequest req) {
        if (req == null) {
            throw new IllegalArgumentException("Thiếu thông tin lập lá số.");
        }
        if (req.day < 1 || req.day > 31) {
            throw new IllegalArgumentException("Ngày sinh phải trong khoảng 1–31.");
        }
        if (req.month < 1 || req.month > 12) {
            throw new IllegalArgumentException("Tháng sinh phải trong khoảng 1–12.");
        }
        if (req.year < 1900 || req.year > 2100) {
            throw new IllegalArgumentException("Năm sinh phải trong khoảng 1900–2100.");
        }
        if (req.viewYear != 0 && (req.viewYear < 1900 || req.viewYear > 2100)) {
            throw new IllegalArgumentException("Năm xem hạn phải trong khoảng 1900–2100.");
        }
        if (req.fullName != null) {
            req.fullName = req.fullName.trim().replaceAll("[\\p{Cntrl}]", "");
            if (req.fullName.length() > 80) {
                req.fullName = req.fullName.substring(0, 80);
            }
        }
    }

    @GetMapping("/convert-date")
    public ResponseEntity<Map<String, Object>> convertDate(
            @RequestParam int day,
            @RequestParam int month,
            @RequestParam int year,
            @RequestParam(defaultValue = "false") boolean isLunar,
            @RequestParam(defaultValue = "false") boolean isLeapMonth,
            @RequestParam(defaultValue = "0") int hourBranch) {

        Map<String, Object> result = new LinkedHashMap<>();
        LunisolarConverter.SolarDate solar;
        LunisolarConverter.LunarDate lunar;

        if (isLunar) {
            solar = LunisolarConverter.lunarToSolar(day, month, year, isLeapMonth);
            lunar = new LunisolarConverter.LunarDate(day, month, year, isLeapMonth, solar.julianDay);
        } else {
            int jd = LunisolarConverter.jdFromDate(day, month, year);
            solar = new LunisolarConverter.SolarDate(day, month, year, jd);
            lunar = LunisolarConverter.solarToLunar(day, month, year);
        }

        result.put("solarDate", String.format("%02d/%02d/%04d", solar.day, solar.month, solar.year));
        result.put("lunarDate", String.format("%02d/%02d/%04d", lunar.day, lunar.month, lunar.year));
        result.put("isLeapMonth", lunar.isLeapMonth);
        result.put("yearCanChi", LunisolarConverter.getYearCanChi(lunar.year));
        result.put("monthCanChi", LunisolarConverter.getMonthCanChi(lunar.month, lunar.year));
        result.put("dayCanChi", LunisolarConverter.getDayCanChi(solar.julianDay));
        result.put("hourCanChi", LunisolarConverter.getHourCanChi(Math.floorMod(hourBranch, 12), solar.julianDay));
        return ResponseEntity.ok(result);
    }

    @GetMapping("/history")
    public ResponseEntity<List<Map<String, Object>>> getHistory(
            @RequestHeader(value = "Authorization", required = false) String token) {
        UserDto user = authService.getUserByToken(token);
        Long userId = (user != null) ? user.id : null;
        return ResponseEntity.ok(interpretationService.getSavedHistory(userId));
    }

    @DeleteMapping("/history/{id}")
    public ResponseEntity<Map<String, Object>> deleteHistory(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String token,
            HttpServletRequest httpReq) {
        UserDto user = authService.getUserByToken(token);
        String ip = rateLimitService.extractClientIp(httpReq);
        if (user != null && "LOCKED".equalsIgnoreCase(user.status)) {
            auditLogService.record(user.id, user.username, user.role, "CHART_DELETE", "chart:" + id, "DENY", "Account locked", ip);
            return ResponseEntity.status(403).body(Map.of("deleted", false, "message", "Tài khoản của bạn đang bị khóa."));
        }
        Long userId = (user != null) ? user.id : null;
        boolean canDeleteAny = policyEngine.evaluate(user, Permission.CHART_DELETE_ANY).allowed();
        boolean deleted = interpretationService.deleteHistoryById(id, userId, canDeleteAny);
        if (!deleted) {
            auditLogService.record(userId, user != null ? user.username : "GUEST",
                    policyEngine.resolveRole(user).name(), "CHART_DELETE", "chart:" + id, "DENY", "Not owner or not found", ip);
            return ResponseEntity.status(403).body(Map.of(
                    "deleted", false,
                    "message", "Bạn không có quyền xóa lá số này hoặc lá số không tồn tại."
            ));
        }
        auditLogService.record(userId, user != null ? user.username : "GUEST",
                policyEngine.resolveRole(user).name(), "CHART_DELETE", "chart:" + id, "ALLOW", "Deleted chart", ip);
        return ResponseEntity.ok(Map.of("deleted", true, "id", id));
    }

    @PostMapping("/compare")
    public ResponseEntity<Map<String, Object>> compareCharts(@RequestBody CompareRequest request) {
        return ResponseEntity.ok(advancedTuViService.compareCharts(request));
    }

    @PostMapping("/hour-candidates")
    public ResponseEntity<List<Map<String, Object>>> findHourCandidates(@RequestBody ChartRequest request) {
        return ResponseEntity.ok(advancedTuViService.findHourCandidates(request));
    }

    @GetMapping("/samples")
    public ResponseEntity<List<Map<String, Object>>> getSampleProfiles() {
        List<Map<String, Object>> samples = List.of(
            Map.of(
                "label", "Nguyễn Minh Quân (Nam - 15/08/1996 DL - Giờ Thìn)",
                "fullName", "Nguyễn Minh Quân",
                "gender", "NAM",
                "day", 15, "month", 8, "year", 1996,
                "isLunar", false, "isLeapMonth", false,
                "hourBranch", 4, "viewYear", 2026
            ),
            Map.of(
                "label", "Trần Ngọc Bảo Trâm (Nữ - 22/11/1998 DL - Giờ Ngọ)",
                "fullName", "Trần Ngọc Bảo Trâm",
                "gender", "NU",
                "day", 22, "month", 11, "year", 1998,
                "isLunar", false, "isLeapMonth", false,
                "hourBranch", 6, "viewYear", 2026
            ),
            Map.of(
                "label", "Lê Hoàng Bách (Nam - 09/03/1990 DL - Giờ Dần)",
                "fullName", "Lê Hoàng Bách",
                "gender", "NAM",
                "day", 9, "month", 3, "year", 1990,
                "isLunar", false, "isLeapMonth", false,
                "hourBranch", 2, "viewYear", 2026
            ),
            Map.of(
                "label", "Phạm Thu Hà (Nữ - 18/05/2000 DL - Giờ Dậu)",
                "fullName", "Phạm Thu Hà",
                "gender", "NU",
                "day", 18, "month", 5, "year", 2000,
                "isLunar", false, "isLeapMonth", false,
                "hourBranch", 9, "viewYear", 2026
            )
        );
        return ResponseEntity.ok(samples);
    }
}
