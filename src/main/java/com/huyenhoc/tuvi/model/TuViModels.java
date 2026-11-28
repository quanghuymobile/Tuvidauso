package com.huyenhoc.tuvi.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TuViModels {

    public static class ChartRequest {
        public String fullName;
        public String gender; // "NAM" or "NU"
        public int day;
        public int month;
        public int year;
        public boolean isLunar;
        public boolean isLeapMonth;
        public int hourBranch; // 0: Tý (23-1h), 1: Sửu (1-3h), ..., 11: Hợi (21-23h)
        public int viewYear;   // e.g. 2026
        public String school;  // "VIETNAM_TAN_BIEN" (default) or "TOAN_THU"
    }

    public static class StarInfo {
        public String name;
        public String element;     // KIM, MOC, THUY, HOA, THO
        public String elementVi;   // Kim, Mộc, Thủy, Hỏa, Thổ
        public String brightness;  // M (Miếu), V (Vượng), Đ (Đắc), B (Bình), H (Hãm), ""
        public String brightnessFull;
        public boolean isMajor;    // 14 Chính Tinh
        public boolean isAuspicious; // Cát tinh (true) vs Hung/Sát tinh (false)
        public String category;    // CHINH_TINH, LUC_CAT, LUC_SAT, TU_HOA, THAI_TUE, LOC_TON, TRANG_SINH, KHAC
        public String hoaType;     // Lộc, Quyền, Khoa, Kỵ if applicable

        public StarInfo() {}

        public StarInfo(String name, String element, String elementVi, String brightness, String brightnessFull,
                        boolean isMajor, boolean isAuspicious, String category) {
            this.name = name;
            this.element = element;
            this.elementVi = elementVi;
            this.brightness = brightness;
            this.brightnessFull = brightnessFull;
            this.isMajor = isMajor;
            this.isAuspicious = isAuspicious;
            this.category = category;
        }
    }

    public static class PalaceInfo {
        public int branchIndex;        // 0: Tý .. 11: Hợi
        public String branchName;      // Tý, Sửu, Dần...
        public String palaceStem;      // Thiên can của cung (Giáp, Ất...)
        public String branchElement;   // Ngũ hành của cung địa chi
        public int palaceOrder;        // 0: Mệnh, 1: Phụ Mẫu, 2: Phúc Đức, 3: Điền Trạch, 4: Quan Lộc, 5: Nô Bộc, 6: Thiên Di, 7: Tật Ách, 8: Tài Bạch, 9: Tử Tức, 10: Phu Thê, 11: Huynh Đệ
        public String palaceName;      // MỆNH, PHỤ MẪU, ...
        public boolean isMenh;
        public boolean isThan;
        public int majorPeriodStart;   // Đại vận (e.g. 4, 14, 24...)
        public int majorPeriodEnd;     // e.g. 13, 23, 33...
        public String minorPeriodBranch; // Tiểu vận địa chi tại cung này
        public int yearAgeAtPalace;    // Lưu niên / Tuổi âm năm xem nếu rơi vào cung này
        public boolean isCurrentYearTieuHan; // Cung Tiểu Hạn năm xem (e.g. 2026)
        public boolean isCurrentYearLuuNien; // Cung Lưu Thái Tuế năm xem (e.g. 2026 Ngọ)
        public boolean isCurrentMajorPeriod; // Đại vận hiện tại đang đi qua cung này
        public String trangSinhStar;   // Sao vòng Tràng Sinh tại cung
        public String thangAm;         // Nguyệt hạn (Tháng 1..12 âm lịch năm xem)
        public boolean hasTuan;
        public boolean hasTriet;

        public List<StarInfo> majorStars = new ArrayList<>();
        public List<StarInfo> goodStars = new ArrayList<>();
        public List<StarInfo> badStars = new ArrayList<>();

        public String interpretationSummary;
        public List<String> detailedBullets = new ArrayList<>();
        public int auspiciousScore;    // Điểm cát lợi của cung (0-100)
    }

    public static class ThienBanInfo {
        public String fullName;
        public String genderVi;
        public String amDuongNamNu;    // Dương Nam, Âm Nữ, ...
        public String solarDateStr;
        public String lunarDateStr;
        public String yearCanChi;
        public String monthCanChi;
        public String dayCanChi;
        public String hourCanChi;
        public String viewYearCanChi;
        public int nominalAge;         // Tuổi mụ (Tuổi Âm) năm xem
        public String currentMajorPeriodRange;
        public String currentMajorPeriodPalace;

        public String banMenhName;     // Ví dụ: Hải Trung Kim (Vàng trong biển)
        public String banMenhElement;  // KIM, MOC, THUY, HOA, THO
        public String banMenhElementVi;// Kim, Mộc, Thủy, Hỏa, Thổ
        public String cucName;         // Thủy Nhị Cục, Mộc Tam Cục...
        public int cucNumber;          // 2, 3, 4, 5, 6
        public String cucElement;
        public String menhCucRelation; // Cục sinh Mệnh, Mệnh sinh Cục, Mệnh Cục bình hòa...
        public String amDuongLy;       // Âm Dương Thuận Lý / Nghịch Lý
        public String menhChu;         // Sao Chủ Mệnh
        public String thanChu;         // Sao Chủ Thân
        public String thanCuPalace;    // Thân cư Mệnh / Phúc Đức / Quan Lộc / Thiên Di / Tài Bạch / Phu Thê
        public String canLuongWeight;  // Ví dụ: 4 lượng 7 chỉ
        public String canLuongPoem;    // Lời giải Cân Xương Tính Số Viên Thiên Cang
        public String tuanPosition;    // Ví dụ: Tuần tại Thìn - Tỵ
        public String trietPosition;   // Ví dụ: Triệt tại Thân - Dậu
        public int tuanBranch1;
        public int tuanBranch2;
        public int trietBranch1;
        public int trietBranch2;
        public int menhBranchIndex;
        public int thanBranchIndex;
    }

    public static class OverallInterpretation {
        public String patternTitle;          // Cách cục chính (ví dụ: Tử Phủ Vũ Tướng / Cơ Nguyệt Đồng Lương / Sát Phá Tham / Nhật Nguyệt Tịnh Minh...)
        public String patternDescription;
        public String personalityAnalysis;   // Tính cách & Bản mệnh
        public String careerAnalysis;        // Công danh & Sự nghiệp
        public String wealthAnalysis;        // Tài bạch & Điền sản
        public String loveAnalysis;          // Tình duyên & Gia đạo
        public String healthAnalysis;        // Sức khỏe & Tật ách
        public String year2026Analysis;      // Vận hạn năm xem (2026 - Bính Ngọ)
        public List<String> specialPatterns = new ArrayList<>(); // Các cách cục đặc biệt phát hiện được
    }

    public static class ChartResponse {
        public Long chartId;
        public ThienBanInfo thienBan;
        public List<PalaceInfo> palaces = new ArrayList<>(); // 12 palaces indexed 0 (Tý) to 11 (Hợi)
        public OverallInterpretation overallInterpretation;
        public Map<String, Object> metadata = new LinkedHashMap<>();
    }
}
