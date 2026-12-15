package com.huyenhoc.tuvi.controller;

import com.huyenhoc.tuvi.algorithm.LunisolarConverter;
import com.huyenhoc.tuvi.model.TuViModels.*;
import com.huyenhoc.tuvi.service.AdvancedTuViService;
import com.huyenhoc.tuvi.service.AdvancedTuViService.CompareRequest;
import com.huyenhoc.tuvi.service.AuthService;
import com.huyenhoc.tuvi.service.AuthService.UserDto;
import com.huyenhoc.tuvi.service.InterpretationService;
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

    private final InterpretationService interpretationService;
    private final AuthService authService;
    private final AdvancedTuViService advancedTuViService;

    public TuViController(InterpretationService interpretationService, AuthService authService,
                          AdvancedTuViService advancedTuViService) {
        this.interpretationService = interpretationService;
        this.authService = authService;
        this.advancedTuViService = advancedTuViService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of("status", "ok", "service", "TuViDauSo"));
    }

    @PostMapping("/calculate")
    public ResponseEntity<ChartResponse> calculateChart(
            @RequestBody ChartRequest request,
            @RequestParam(defaultValue = "true") boolean save,
            @RequestHeader(value = "Authorization", required = false) String token) {
        UserDto user = authService.getUserByToken(token);
        Long userId = (user != null) ? user.id : null;
        ChartResponse response = interpretationService.generateAndSaveChart(request, save, userId);
        return ResponseEntity.ok(response);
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
            @RequestHeader(value = "Authorization", required = false) String token) {
        UserDto user = authService.getUserByToken(token);
        Long userId = (user != null) ? user.id : null;
        boolean isAdmin = (user != null && "ADMIN".equalsIgnoreCase(user.role));
        boolean deleted = interpretationService.deleteHistoryById(id, userId, isAdmin);
        if (!deleted) {
            return ResponseEntity.status(403).body(Map.of(
                    "deleted", false,
                    "message", "Bạn không có quyền xóa lá số này hoặc lá số không tồn tại."
            ));
        }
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
