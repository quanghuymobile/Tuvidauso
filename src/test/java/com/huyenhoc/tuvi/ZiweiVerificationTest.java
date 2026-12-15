package com.huyenhoc.tuvi;

import com.huyenhoc.tuvi.algorithm.LunisolarConverter;
import com.huyenhoc.tuvi.algorithm.ZiweiEngine;
import com.huyenhoc.tuvi.model.TuViModels.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ZiweiVerificationTest {

    private final ZiweiEngine engine = new ZiweiEngine();

    @Test
    void testNguHoDonAndCuc() {
        assertEquals("Bính", LunisolarConverter.getPalaceStem(2, 0));
        assertEquals("Bính", LunisolarConverter.getPalaceStem(0, 0));
        assertEquals("Đinh", LunisolarConverter.getPalaceStem(3, 0));
        assertEquals("Đinh", LunisolarConverter.getPalaceStem(1, 0));

        assertEquals(6, ZiweiEngine.calculateCuc(1, 0)[0]);
        assertEquals(6, ZiweiEngine.calculateCuc(1, 1)[0]);
        assertEquals(3, ZiweiEngine.calculateCuc(3, 0)[0]);
        assertEquals(3, ZiweiEngine.calculateCuc(3, 1)[0]);
    }

    @Test
    void testTuViStarTableForAllFiveCucs() {
        assertEquals(1, ZiweiEngine.calculateTuViStarBranch(2, 1));
        assertEquals(2, ZiweiEngine.calculateTuViStarBranch(2, 2));
        assertEquals(4, ZiweiEngine.calculateTuViStarBranch(3, 1));
        assertEquals(1, ZiweiEngine.calculateTuViStarBranch(3, 2));
        assertEquals(2, ZiweiEngine.calculateTuViStarBranch(3, 3));
        assertEquals(11, ZiweiEngine.calculateTuViStarBranch(4, 1));
        assertEquals(4, ZiweiEngine.calculateTuViStarBranch(4, 2));
        assertEquals(1, ZiweiEngine.calculateTuViStarBranch(4, 3));
        assertEquals(2, ZiweiEngine.calculateTuViStarBranch(4, 4));
        assertEquals(6, ZiweiEngine.calculateTuViStarBranch(5, 1));
        assertEquals(11, ZiweiEngine.calculateTuViStarBranch(5, 2));
        assertEquals(9, ZiweiEngine.calculateTuViStarBranch(6, 1));
        assertEquals(6, ZiweiEngine.calculateTuViStarBranch(6, 2));
    }

    @Test
    void testSampleChart1AndLuuTuHoa() {
        ChartRequest req = new ChartRequest();
        req.fullName = "Nguyễn Minh Quân";
        req.gender = "NAM";
        req.day = 15;
        req.month = 8;
        req.year = 1996;
        req.isLunar = false;
        req.hourBranch = 4; // Thìn
        req.viewYear = 2026;
        req.school = "VIETNAM_TAN_BIEN";

        ChartResponse chart = engine.calculateChart(req);
        assertEquals(4, chart.thienBan.menhBranchIndex);
        assertEquals(2, chart.thienBan.cucNumber);

        assertTrue(chart.palaces.get(6).badStars.stream().anyMatch(s -> "Hỏa Tinh".equals(s.name)));
        assertTrue(chart.palaces.get(6).badStars.stream().anyMatch(s -> "Linh Tinh".equals(s.name)));

        // Kiểm tra đầy đủ Lưu Tứ Hóa năm xem 2026
        List<String> allStars = chart.palaces.stream()
                .flatMap(p -> java.util.stream.Stream.concat(p.goodStars.stream(), p.badStars.stream()))
                .map(s -> s.name)
                .toList();
        assertTrue(allStars.contains("L.Hóa Lộc"));
        assertTrue(allStars.contains("L.Hóa Quyền"));
        assertTrue(allStars.contains("L.Hóa Khoa"));
        assertTrue(allStars.contains("L.Hóa Kỵ"));
        assertTrue(allStars.contains("L.Đào Hoa"));
    }

    @Test
    void testSampleChart2AndChart3() {
        ChartRequest req2 = new ChartRequest();
        req2.fullName = "Trần Ngọc Bảo Trâm";
        req2.gender = "NU";
        req2.day = 22;
        req2.month = 11;
        req2.year = 1998;
        req2.isLunar = false;
        req2.hourBranch = 6; // Ngọ
        req2.viewYear = 2026;
        req2.school = "VIETNAM_TAN_BIEN";

        ChartResponse chart2 = engine.calculateChart(req2);
        assertEquals(5, chart2.thienBan.menhBranchIndex);
        assertEquals(5, chart2.thienBan.cucNumber);
        assertEquals("Giáp", chart2.palaces.get(0).palaceStem);
        assertEquals("Ất", chart2.palaces.get(1).palaceStem);
        assertTrue(chart2.palaces.get(1).majorStars.stream().anyMatch(s -> "Tử Vi".equals(s.name)));
        assertTrue(chart2.palaces.get(1).majorStars.stream().anyMatch(s -> "Phá Quân".equals(s.name)));
        assertTrue(chart2.palaces.get(7).badStars.stream().anyMatch(s -> "Hỏa Tinh".equals(s.name)));
        assertTrue(chart2.palaces.get(9).badStars.stream().anyMatch(s -> "Linh Tinh".equals(s.name)));

        ChartRequest req3 = new ChartRequest();
        req3.fullName = "Đương Số Ất Dậu";
        req3.gender = "NAM";
        req3.day = 27;
        req3.month = 6;
        req3.year = 2005;
        req3.isLunar = false;
        req3.hourBranch = 10; // Giờ Tuất
        req3.viewYear = 2026;
        ChartResponse chart3 = engine.calculateChart(req3);
        assertEquals("MỆNH", chart3.palaces.get(8).palaceName);
        assertEquals("HUYNH ĐỆ", chart3.palaces.get(7).palaceName);
        assertEquals("PHỤ MẪU", chart3.palaces.get(9).palaceName);
        assertEquals("TÀI BẠCH", chart3.palaces.get(4).palaceName);
        assertTrue(chart3.palaces.get(5).badStars.stream().anyMatch(s -> "Hỏa Tinh".equals(s.name)));
        assertTrue(chart3.palaces.get(8).badStars.stream().anyMatch(s -> "Linh Tinh".equals(s.name)));
    }
}
