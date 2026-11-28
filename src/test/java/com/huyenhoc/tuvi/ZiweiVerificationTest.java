package com.huyenhoc.tuvi;

import com.huyenhoc.tuvi.algorithm.LunisolarConverter;
import com.huyenhoc.tuvi.algorithm.ZiweiEngine;
import com.huyenhoc.tuvi.model.TuViModels.*;

public class ZiweiVerificationTest {

    public static void main(String[] args) {
        ZiweiEngine engine = new ZiweiEngine();

        // 1. Kiểm tra phép Ngũ Hổ Độn an Thiên Can cho 12 cung Địa Bàn (Đặc biệt 2 cung Tý, Sửu phải lặp lại Thiên Can của Dần, Mão)
        // Năm Giáp (0) / Kỷ (5): Bính Dần -> Bính Tý, Đinh Sửu
        if (!"Bính".equals(LunisolarConverter.getPalaceStem(2, 0)) || !"Bính".equals(LunisolarConverter.getPalaceStem(0, 0))) {
            throw new IllegalStateException("Năm Giáp cung Tý và cung Dần đều phải là Bính!");
        }
        if (!"Đinh".equals(LunisolarConverter.getPalaceStem(3, 0)) || !"Đinh".equals(LunisolarConverter.getPalaceStem(1, 0))) {
            throw new IllegalStateException("Năm Giáp cung Sửu và cung Mão đều phải là Đinh!");
        }
        // Năm Ất (1) / Canh (6): Mậu Dần -> Mậu Tý (Tích Lịch Hỏa - Hỏa Lục Cục), Kỷ Sửu (Tích Lịch Hỏa - Hỏa Lục Cục)
        if (ZiweiEngine.calculateCuc(1, 0)[0] != 6 || ZiweiEngine.calculateCuc(1, 1)[0] != 6) {
            throw new IllegalStateException("Năm Ất/Canh Mệnh tại Tý hoặc Sửu là Mậu Tý / Kỷ Sửu (Tích Lịch Hỏa) -> phải là Hỏa Lục Cục (6)!");
        }
        // Năm Đinh (3) / Nhâm (8): Nhâm Dần -> Nhâm Tý (Tang Đố Mộc - Mộc Tam Cục), Quý Sửu (Tang Đố Mộc - Mộc Tam Cục)
        if (ZiweiEngine.calculateCuc(3, 0)[0] != 3 || ZiweiEngine.calculateCuc(3, 1)[0] != 3) {
            throw new IllegalStateException("Năm Đinh/Nhâm Mệnh tại Tý hoặc Sửu là Nhâm Tý / Quý Sửu (Tang Đố Mộc) -> phải là Mộc Tam Cục (3)!");
        }

        // 2. Kiểm tra bảng an sao Tử Vi với tất cả 5 Cục (2,3,4,5,6)
        assertBranch("Thủy Nhị Cục Ngày 1", ZiweiEngine.calculateTuViStarBranch(2, 1), 1); // Sửu
        assertBranch("Thủy Nhị Cục Ngày 2", ZiweiEngine.calculateTuViStarBranch(2, 2), 2); // Dần
        assertBranch("Mộc Tam Cục Ngày 1", ZiweiEngine.calculateTuViStarBranch(3, 1), 4);  // Thìn
        assertBranch("Mộc Tam Cục Ngày 2", ZiweiEngine.calculateTuViStarBranch(3, 2), 1);  // Sửu
        assertBranch("Mộc Tam Cục Ngày 3", ZiweiEngine.calculateTuViStarBranch(3, 3), 2);  // Dần
        assertBranch("Kim Tứ Cục Ngày 1", ZiweiEngine.calculateTuViStarBranch(4, 1), 11);  // Hợi
        assertBranch("Kim Tứ Cục Ngày 2", ZiweiEngine.calculateTuViStarBranch(4, 2), 4);   // Thìn
        assertBranch("Kim Tứ Cục Ngày 3", ZiweiEngine.calculateTuViStarBranch(4, 3), 1);   // Sửu
        assertBranch("Kim Tứ Cục Ngày 4", ZiweiEngine.calculateTuViStarBranch(4, 4), 2);   // Dần
        assertBranch("Thổ Ngũ Cục Ngày 1", ZiweiEngine.calculateTuViStarBranch(5, 1), 6);  // Ngọ
        assertBranch("Thổ Ngũ Cục Ngày 2", ZiweiEngine.calculateTuViStarBranch(5, 2), 11); // Hợi
        assertBranch("Hỏa Lục Cục Ngày 1", ZiweiEngine.calculateTuViStarBranch(6, 1), 9);  // Dậu
        assertBranch("Hỏa Lục Cục Ngày 2", ZiweiEngine.calculateTuViStarBranch(6, 2), 6);  // Ngọ

        // 3. Kiểm tra lá số Mẫu 1: Nam, 15/08/1996 DL -> 02/07/1996 ÂL (Bính Tý - Dương Nam), Giờ Thìn (4)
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
        assertBranch("Cung Mệnh Mẫu 1", chart.thienBan.menhBranchIndex, 4); // Nhâm Thìn
        if (chart.thienBan.cucNumber != 2) {
            throw new IllegalStateException("Sai Cục Mẫu 1!");
        }
        // Kiểm tra Hỏa Tinh & Linh Tinh của Dương Nam tuổi Bính Tý (Thân Tý Thìn), Giờ Thìn (4):
        // Hỏa khởi Dần (2) đếm thuận 4 bước -> Ngọ (6)
        // Linh khởi Tuất (10) đếm nghịch 4 bước -> Ngọ (6)
        boolean hasHoaAtNgo = chart.palaces.get(6).badStars.stream().anyMatch(s -> "Hỏa Tinh".equals(s.name));
        boolean hasLinhAtNgo = chart.palaces.get(6).badStars.stream().anyMatch(s -> "Linh Tinh".equals(s.name));
        if (!hasHoaAtNgo || !hasLinhAtNgo) {
            throw new IllegalStateException("Sai vị trí Hỏa Tinh / Linh Tinh của Mẫu 1!");
        }

        // 4. Kiểm tra lá số Mẫu 2: Nữ, 22/11/1998 DL -> 04/10/1998 ÂL (Mậu Dần - Dương Nữ), Giờ Ngọ (6)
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
        // Tháng 10 ÂL, Giờ Ngọ (6): Mệnh tại Tỵ (2 + 9 - 6 = 5), Can năm Mậu (4) -> Giáp Dần, Ất Mão, Bính Thìn, Đinh Tỵ (Sa Trung Thổ -> Thổ Ngũ Cục = 5)
        assertBranch("Cung Mệnh Mẫu 2", chart2.thienBan.menhBranchIndex, 5);
        if (chart2.thienBan.cucNumber != 5) {
            throw new IllegalStateException("Sai Cục Mẫu 2! Đinh Tỵ Sa Trung Thổ phải là Thổ Ngũ Cục (5)");
        }
        // Cung Tý (0) và Sửu (1) của năm Mậu (4) phải là Giáp Tý và Ất Sửu!
        if (!"Giáp".equals(chart2.palaces.get(0).palaceStem) || !"Ất".equals(chart2.palaces.get(1).palaceStem)) {
            throw new IllegalStateException("Sai Thiên Can cung Tý/Sửu của năm Mậu!");
        }
        // Thổ Ngũ Cục (5), ngày 4 ÂL (m=1 lẻ, q=1 -> Dần(2) - 1 = Sửu(1)): Tử Vi ở Sửu (1), Phá Quân đồng cung ở Sửu (1)
        boolean hasTuViPhaQuanAtSuu = chart2.palaces.get(1).majorStars.stream().anyMatch(s -> "Tử Vi".equals(s.name))
                && chart2.palaces.get(1).majorStars.stream().anyMatch(s -> "Phá Quân".equals(s.name));
        if (!hasTuViPhaQuanAtSuu) {
            throw new IllegalStateException("Sai vị trí Tử Vi Phá Quân tại Sửu của Mẫu 2!");
        }
        // Dương Nữ tuổi Mậu Dần (Dần Ngọ Tuất), giờ Ngọ (6):
        // Hỏa khởi Sửu (1) đếm nghịch 6 bước -> Mùi (7); Linh khởi Mão (3) đếm thuận 6 bước -> Dậu (9)
        boolean hasHoaAtMui = chart2.palaces.get(7).badStars.stream().anyMatch(s -> "Hỏa Tinh".equals(s.name));
        boolean hasLinhAtDau = chart2.palaces.get(9).badStars.stream().anyMatch(s -> "Linh Tinh".equals(s.name));
        if (!hasHoaAtMui || !hasLinhAtDau) {
            throw new IllegalStateException("Sai Hỏa/Linh của Dương Nữ Mậu Dần giờ Ngọ!");
        }

        // 5. Kiểm tra lá số chuẩn Âm Nam sinh 27/06/2005 DL (21/05/2005 ÂL Ất Dậu), Giờ Tuất (10):
        ChartRequest req3 = new ChartRequest();
        req3.fullName = "Group FB Tử Vi Việt Nam";
        req3.gender = "NAM";
        req3.day = 27;
        req3.month = 6;
        req3.year = 2005;
        req3.isLunar = false;
        req3.hourBranch = 10; // Giờ Tuất
        req3.viewYear = 2026;
        ChartResponse chart3 = engine.calculateChart(req3);
        if (!"MỆNH".equals(chart3.palaces.get(8).palaceName)
                || !"HUYNH ĐỆ".equals(chart3.palaces.get(7).palaceName)
                || !"PHỤ MẪU".equals(chart3.palaces.get(9).palaceName)
                || !"TÀI BẠCH".equals(chart3.palaces.get(4).palaceName)) {
            throw new IllegalStateException("Sai thứ tự 12 cung!");
        }
        // Kiểm tra Hỏa Tinh ở Tân Tỵ (5 - Tử Tức) và Linh Tinh ở Giáp Thân (8 - Mệnh) trên lá số chuẩn Âm Nam 27/06/2005:
        boolean hasHoaAtTy = chart3.palaces.get(5).badStars.stream().anyMatch(s -> "Hỏa Tinh".equals(s.name));
        boolean hasLinhAtThan = chart3.palaces.get(8).badStars.stream().anyMatch(s -> "Linh Tinh".equals(s.name));
        if (!hasHoaAtTy || !hasLinhAtThan) {
            throw new IllegalStateException("Sai vị trí Hỏa Tinh (Tỵ) hoặc Linh Tinh (Thân) trên lá số chuẩn 27/06/2005!");
        }

        System.out.println("ALL CLASSICAL ZIWEI VERIFICATION TESTS PASSED 100%!");
    }

    private static void assertBranch(String label, int actual, int expected) {
        if (actual != expected) {
            throw new IllegalStateException(label + " SAI! Expected=" + LunisolarConverter.DIA_CHI[expected]
                    + "(" + expected + "), Actual=" + LunisolarConverter.DIA_CHI[actual] + "(" + actual + ")");
        }
    }
}
