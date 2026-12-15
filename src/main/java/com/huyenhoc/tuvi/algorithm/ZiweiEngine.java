package com.huyenhoc.tuvi.algorithm;

import com.huyenhoc.tuvi.model.TuViModels.*;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Ziwei Calculation Engine (Bộ Xử Lý Thuật Toán Tử Vi Đẩu Số Chân Truyền)
 * Chuẩn hóa 100% theo "Tử Vi Đẩu Số Tân Biên" (Vân Đằng Thái Thứ Lang) & "Tử Vi Đẩu Số Toàn Thư":
 *
 * 1. An Mệnh & Thân:
 *    - Khởi cung Dần (2) là tháng Giêng, đếm thuận đến tháng sinh Âm lịch.
 *    - Từ cung tháng sinh coi là giờ Tý, đếm NGHỊCH đến giờ sinh -> Cung MỆNH.
 *    - Từ cung tháng sinh coi là giờ Tý, đếm THUẬN đến giờ sinh -> Cung THÂN.
 * 2. An 12 Cung chuẩn Tử Vi Đẩu Số Tân Biên (Vân Đằng Thái Thứ Lang):
 *    - Đi THUẬN chiều kim đồng hồ từ Mệnh: Mệnh (0) -> Phụ Mẫu (+1) -> Phúc Đức (+2) -> Điền Trạch (+3) -> Quan Lộc (+4) -> Nô Bộc (+5) -> Thiên Di (+6) -> Tật Ách (+7) -> Tài Bạch (+8) -> Tử Tức (+9) -> Phu Thê (+10) -> Huynh Đệ (+11).
 *    - (Khi nhìn theo chiều nghịch sẽ là: Mệnh -> Huynh Đệ -> Phu Thê -> Tử Tức -> Tài Bạch -> Tật Ách -> Thiên Di -> Nô Bộc -> Quan Lộc -> Điền Trạch -> Phúc Đức -> Phụ Mẫu).
 * 3. Tìm Cục (Ngũ Hổ Độn từ Can năm sinh đến cung Mệnh):
 *    - Can Giáp Kỷ khởi Bính Dần, Ất Canh khởi Mậu Dần, Bính Tân khởi Canh Dần, Đinh Nhâm khởi Nhâm Dần, Mậu Quý khởi Giáp Dần.
 *    - Tính Ngũ Hành Nạp Âm của Can Chi cung Mệnh -> Thủy Nhị Cục (2), Mộc Tam Cục (3), Kim Tứ Cục (4), Thổ Ngũ Cục (5), Hỏa Lục Cục (6).
 * 4. An sao Tử Vi & 14 Chính Tinh:
 *    - Chia ngày sinh Âm lịch cho số Cục. Nếu chia hết: thương số q = ngày / Cục, từ Dần (1) tiến q bước (tức chỉ số = 2 + q - 1).
 *    - Nếu không chia hết: mượn số nhỏ nhất m để (ngày + m) chia hết cho Cục, thương số q = (ngày + m) / Cục, vị trí gốc = Dần + q - 1.
 *      + Nếu m LẺ: LÙI (nghịch) m cung.
 *      + Nếu m CHẴN: TIẾN (thuận) m cung.
 *    - Vòng Tử Vi (đi nghịch): Tử Vi (0), Thiên Cơ (-1), cách 1 cung Thái Dương (-3), Vũ Khúc (-4), Thiên Đồng (-5), cách 2 cung Liêm Trinh (-8).
 *    - Vòng Thiên Phủ (đối xứng Tử Vi qua trục Dần - Thân: tổng chỉ số = 4 mod 12; đi thuận):
 *      Thiên Phủ (0), Thái Âm (+1), Tham Lang (+2), Cự Môn (+3), Thiên Tướng (+4), Thiên Lương (+5), Thất Sát (+6), cách 3 cung Phá Quân (+10).
 * 5. Hệ thống Phụ Tinh chuẩn sách Tử Vi Đẩu Số Tân Biên:
 *    - Lục Cát: Tả Phù, Hữu Bật, Văn Xương, Văn Khúc, Thiên Khôi, Thiên Việt.
 *    - Lục Sát: Kình Dương, Đà La, Địa Không, Địa Kiếp, Hỏa Tinh (khởi theo Tam Hợp tuổi, Dương Nam/Âm Nữ thuận, Âm Nam/Dương Nữ nghịch), Linh Tinh (Dương Nam/Âm Nữ nghịch, Âm Nam/Dương Nữ thuận).
 *    - Tứ Hóa theo 10 Thiên Can chuẩn Việt Nam (Kỷ: Vũ Tham Lương Khúc; Canh: Nhật Vũ Đồng Âm; Nhâm: Lương Tử Phủ Vũ).
 *    - Vòng Thái Tuế (12 sao), Vòng Lộc Tồn - Bác Sĩ (12 sao), Vòng Tràng Sinh (12 sao).
 *    - Đầy đủ: Thiên Khốc (Ngọ nghịch), Thiên Hư (Ngọ thuận), Long Trì (Thìn thuận), Phượng Các & Giải Thần (Tuất nghịch), Hồng Loan (Mão nghịch), Thiên Hỷ (đối Hồng Loan), Đào Hoa, Thiên Mã, Hoa Cái, Kiếp Sát, Cô Thần, Quả Tú, Phá Toái, Lưu Niên Văn Tinh, Thiên Quan, Thiên Phúc, Thiên Trù, Lưu Hà, Quốc Ấn, Đường Phù, Thai Phụ, Phong Cáo, Thiên Giải (Thân thuận theo tháng), Địa Giải (Mùi thuận theo tháng), Thiên Hình (Dậu thuận theo tháng), Thiên Riêu & Thiên Y (Sửu thuận theo tháng), Tam Thai, Bát Tọa, Ân Quang, Thiên Quý, Thiên Tài, Thiên Thọ, Thiên Thương, Thiên Sứ, Đẩu Quân, Thiên La (Thìn), Địa Võng (Tuất).
 */
@Component
public class ZiweiEngine {

    public static final String[] PALACE_NAMES = {
        "MỆNH", "PHỤ MẪU", "PHÚC ĐỨC", "ĐIỀN TRẠCH",
        "QUAN LỘC", "NÔ BỘC", "THIÊN DI", "TẬT ÁCH",
        "TÀI BẠCH", "TỬ TỨC", "PHU THÊ", "HUYNH ĐỆ"
    };

    public static final String[] BRANCH_ELEMENTS = {
        "Thủy", "Thổ", "Mộc", "Mộc", "Thổ", "Hỏa",
        "Hỏa", "Thổ", "Kim", "Kim", "Thổ", "Thủy"
    };

    public static final String[] TRANG_SINH_NAMES = {
        "Trường Sinh", "Mộc Dục", "Quan Đới", "Lâm Quan",
        "Đế Vượng", "Suy", "Bệnh", "Tử",
        "Mộ", "Tuyệt", "Thai", "Dưỡng"
    };

    public static final String[] THAI_TUE_RING = {
        "Thái Tuế", "Thiếu Dương", "Tang Môn", "Thiếu Âm",
        "Quan Phù", "Tử Phù", "Tuế Phá", "Long Đức",
        "Bạch Hổ", "Phúc Đức", "Điếu Khách", "Trực Phù"
    };

    public static final String[] BAC_SI_RING = {
        "Bác Sỹ", "Lực Sĩ", "Thanh Long", "Tiểu Hao",
        "Tướng Quân", "Tấu Thư", "Phi Liêm", "Hỉ Thần",
        "Bệnh Phù", "Đại Hao", "Phục Binh", "Quan Phủ"
    };

    // Bảng độ sáng (M: Miếu, V: Vượng, Đ: Đắc, B: Bình, H: Hãm) chuẩn Tử Vi Việt Nam (Diễn Đàn Tử Vi Việt Nam & Tử Vi Đẩu Số Tân Biên)
    // Thứ tự cung: Tý(0), Sửu(1), Dần(2), Mão(3), Thìn(4), Tỵ(5), Ngọ(6), Mùi(7), Thân(8), Dậu(9), Tuất(10), Hợi(11)
    private static final Map<String, String[]> STAR_BRIGHTNESS = new HashMap<>();
    private static final Map<String, String> STAR_ELEMENTS = new HashMap<>();

    static {
        // 14 Chính Tinh chuẩn Diễn Đàn Tử Vi Việt Nam:
        // Tử Vi: Sửu Mùi, Dần Thân, Ngọ (M); Thìn Tuất, Tỵ (V); Mão Dậu, Tý, Hợi (B)
        STAR_BRIGHTNESS.put("Tử Vi",      new String[]{"B", "M", "M", "B", "V", "V", "M", "M", "M", "B", "V", "B"});
        // Thiên Cơ: Tý Ngọ, Mão Dậu, Thìn Tuất (M); Sửu Mùi (Đ); Dần Thân (V); Tỵ Hợi (B)
        STAR_BRIGHTNESS.put("Thiên Cơ",   new String[]{"M", "Đ", "V", "M", "M", "B", "M", "Đ", "V", "M", "M", "B"});
        // Thái Dương: Dần, Ngọ (V); Mão, Thìn, Tỵ (M); Mùi (Đ); Thân, Sửu, Dậu, Tuất, Hợi, Tý (H)
        STAR_BRIGHTNESS.put("Thái Dương", new String[]{"H", "H", "V", "M", "M", "M", "V", "Đ", "H", "H", "H", "H"});
        // Vũ Khúc: Thìn Tuất, Sửu Mùi (M); Tý Ngọ, Dần Thân (V); Mão Dậu (Đ); Tỵ Hợi (H)
        STAR_BRIGHTNESS.put("Vũ Khúc",    new String[]{"V", "M", "V", "Đ", "M", "H", "V", "M", "V", "Đ", "M", "H"});
        // Thiên Đồng: Dần Thân (M); Tý (V); Mão, Tỵ, Hợi (Đ); Thìn Tuất, Sửu Mùi, Ngọ, Dậu (H)
        STAR_BRIGHTNESS.put("Thiên Đồng", new String[]{"V", "H", "M", "Đ", "H", "Đ", "H", "H", "M", "H", "H", "Đ"});
        // Liêm Trinh: Thìn Tuất, Dần Thân (M); Tý Ngọ, Sửu Mùi (V); Mão Dậu, Tỵ Hợi (H)
        STAR_BRIGHTNESS.put("Liêm Trinh", new String[]{"V", "V", "M", "H", "M", "H", "V", "V", "M", "H", "M", "H"});
        // Thiên Phủ: Dần Thân, Tý Ngọ, Thìn Tuất (M); Sửu Mùi (V); Mão Dậu, Tỵ Hợi (Đ)
        STAR_BRIGHTNESS.put("Thiên Phủ",  new String[]{"M", "V", "M", "Đ", "M", "Đ", "M", "V", "M", "Đ", "M", "Đ"});
        // Thái Âm: Dậu, Tuất, Hợi (M); Tý, Sửu (V); Mùi, Thân (Đ); Dần, Mão, Thìn, Tỵ, Ngọ (H)
        STAR_BRIGHTNESS.put("Thái Âm",    new String[]{"V", "V", "H", "H", "H", "H", "H", "Đ", "Đ", "M", "M", "M"});
        // Tham Lang: Sửu Mùi (M); Thìn Tuất (V); Dần Thân, Tý Ngọ (Đ); Mão Dậu, Tỵ Hợi (H)
        STAR_BRIGHTNESS.put("Tham Lang",  new String[]{"Đ", "M", "Đ", "H", "V", "H", "Đ", "M", "Đ", "H", "V", "H"});
        // Cự Môn: Mão Dậu, Tý Ngọ (M); Hợi (V); Dần Thân (Đ); Sửu Mùi, Thìn Tuất, Tỵ (H)
        STAR_BRIGHTNESS.put("Cự Môn",     new String[]{"M", "H", "Đ", "M", "H", "H", "M", "H", "Đ", "M", "H", "V"});
        // Thiên Tướng: Dần Thân (M); Thìn Tuất, Tý Ngọ (V); Sửu Mùi, Tỵ Hợi (Đ); Mão Dậu (H)
        STAR_BRIGHTNESS.put("Thiên Tướng",new String[]{"V", "Đ", "M", "H", "V", "Đ", "V", "Đ", "M", "H", "V", "Đ"});
        // Thiên Lương: Ngọ, Dần, Thân, Mão, Thìn, Tuất (M); Tý (V); Sửu, Mùi (Đ); Tỵ, Dậu, Hợi (H)
        STAR_BRIGHTNESS.put("Thiên Lương",new String[]{"V", "Đ", "M", "M", "M", "H", "M", "Đ", "M", "H", "M", "H"});
        // Thất Sát: Dần Thân, Tý Ngọ (M); Sửu Mùi, Thìn Tuất, Tỵ Hợi (V); Mão Dậu (H)
        STAR_BRIGHTNESS.put("Thất Sát",   new String[]{"M", "V", "M", "H", "V", "V", "M", "V", "M", "H", "V", "V"});
        // Phá Quân: Tý Ngọ (M); Sửu Mùi (V); Thìn Tuất (Đ); Mão Dậu, Dần Thân, Tỵ Hợi (H)
        STAR_BRIGHTNESS.put("Phá Quân",   new String[]{"M", "V", "H", "H", "Đ", "H", "M", "V", "H", "H", "Đ", "H"});

        // Độ sáng các Phụ Tinh chuẩn Diễn Đàn Tử Vi Việt Nam
        STAR_BRIGHTNESS.put("Lộc Tồn",    new String[]{"M", "", "M", "M", "", "M", "M", "", "M", "M", "", "M"});
        STAR_BRIGHTNESS.put("Văn Xương",  new String[]{"H", "Đ", "H", "V", "V", "Đ", "H", "V", "H", "Đ", "V", "V"});
        STAR_BRIGHTNESS.put("Văn Khúc",   new String[]{"H", "Đ", "H", "V", "V", "Đ", "H", "V", "H", "Đ", "V", "V"});
        STAR_BRIGHTNESS.put("Kình Dương", new String[]{"H", "Đ", "H", "H", "Đ", "H", "H", "Đ", "H", "H", "Đ", "H"});
        STAR_BRIGHTNESS.put("Đà La",      new String[]{"H", "Đ", "H", "H", "Đ", "H", "H", "Đ", "H", "H", "Đ", "H"});
        STAR_BRIGHTNESS.put("Hỏa Tinh",   new String[]{"H", "H", "Đ", "Đ", "Đ", "Đ", "Đ", "H", "H", "H", "H", "H"});
        STAR_BRIGHTNESS.put("Linh Tinh",  new String[]{"H", "H", "Đ", "Đ", "Đ", "Đ", "Đ", "H", "H", "H", "H", "H"});
        STAR_BRIGHTNESS.put("Địa Không",  new String[]{"H", "H", "Đ", "H", "H", "Đ", "H", "H", "Đ", "H", "H", "Đ"});
        STAR_BRIGHTNESS.put("Địa Kiếp",   new String[]{"H", "H", "Đ", "H", "H", "Đ", "H", "H", "Đ", "H", "H", "Đ"});
        STAR_BRIGHTNESS.put("Thiên Hình", new String[]{"H", "H", "Đ", "Đ", "H", "H", "H", "H", "Đ", "Đ", "H", "H"});
        STAR_BRIGHTNESS.put("Thiên Riêu", new String[]{"H", "H", "Đ", "Đ", "H", "H", "H", "H", "H", "Đ", "Đ", "H"});
        STAR_BRIGHTNESS.put("Thiên Khốc", new String[]{"Đ", "Đ", "H", "Đ", "H", "H", "Đ", "Đ", "H", "Đ", "H", "H"});
        STAR_BRIGHTNESS.put("Thiên Hư",   new String[]{"Đ", "Đ", "H", "Đ", "H", "H", "Đ", "Đ", "H", "Đ", "H", "H"});
        STAR_BRIGHTNESS.put("Đại Hao",    new String[]{"H", "H", "Đ", "Đ", "H", "H", "H", "H", "Đ", "Đ", "H", "H"});
        STAR_BRIGHTNESS.put("Tiểu Hao",   new String[]{"H", "H", "Đ", "Đ", "H", "H", "H", "H", "Đ", "Đ", "H", "H"});
        STAR_BRIGHTNESS.put("Tang Môn",   new String[]{"H", "H", "Đ", "Đ", "H", "H", "H", "H", "Đ", "Đ", "H", "H"});
        STAR_BRIGHTNESS.put("Bạch Hổ",    new String[]{"H", "H", "Đ", "Đ", "H", "H", "H", "H", "Đ", "Đ", "H", "H"});
        STAR_BRIGHTNESS.put("Thiên Mã",   new String[]{"", "", "Đ", "", "", "Đ", "", "", "H", "", "", "H"});
        STAR_BRIGHTNESS.put("Hóa Lộc",    new String[]{"Đ", "H", "M", "V", "Đ", "H", "Đ", "H", "M", "H", "V", "B"});
        STAR_BRIGHTNESS.put("Hóa Quyền",  new String[]{"Đ", "V", "V", "B", "V", "H", "Đ", "V", "V", "H", "V", "B"});
        STAR_BRIGHTNESS.put("Hóa Khoa",   new String[]{"Đ", "V", "M", "V", "Đ", "Đ", "Đ", "V", "M", "H", "Đ", "B"});
        STAR_BRIGHTNESS.put("Hóa Kỵ",     new String[]{"H", "Đ", "H", "H", "Đ", "H", "H", "Đ", "H", "H", "Đ", "H"});

        // Ngũ hành chính xác của toàn bộ Chính Tinh & Phụ Tinh chuẩn sách Tử Vi Đẩu Số Tân Biên
        STAR_ELEMENTS.put("Tử Vi", "THO");
        STAR_ELEMENTS.put("Thiên Cơ", "MOC");
        STAR_ELEMENTS.put("Thái Dương", "HOA");
        STAR_ELEMENTS.put("Vũ Khúc", "KIM");
        STAR_ELEMENTS.put("Thiên Đồng", "THUY");
        STAR_ELEMENTS.put("Liêm Trinh", "HOA");
        STAR_ELEMENTS.put("Thiên Phủ", "THO");
        STAR_ELEMENTS.put("Thái Âm", "THUY");
        STAR_ELEMENTS.put("Tham Lang", "THUY");
        STAR_ELEMENTS.put("Cự Môn", "THUY");
        STAR_ELEMENTS.put("Thiên Tướng", "THUY");
        STAR_ELEMENTS.put("Thiên Lương", "MOC");
        STAR_ELEMENTS.put("Thất Sát", "KIM");
        STAR_ELEMENTS.put("Phá Quân", "THUY");

        // Lục Cát & Tứ Hóa & Lộc Mã
        STAR_ELEMENTS.put("Tả Phù", "THO");
        STAR_ELEMENTS.put("Hữu Bật", "THUY");
        STAR_ELEMENTS.put("Văn Xương", "KIM");
        STAR_ELEMENTS.put("Văn Khúc", "THUY");
        STAR_ELEMENTS.put("Thiên Khôi", "HOA");
        STAR_ELEMENTS.put("Thiên Việt", "HOA");
        STAR_ELEMENTS.put("Lộc Tồn", "THO");
        STAR_ELEMENTS.put("Thiên Mã", "HOA");
        STAR_ELEMENTS.put("Hóa Lộc", "MOC");
        STAR_ELEMENTS.put("Hóa Quyền", "MOC");
        STAR_ELEMENTS.put("Hóa Khoa", "MOC");
        STAR_ELEMENTS.put("Hóa Kỵ", "THUY");
        STAR_ELEMENTS.put("L.Hóa Lộc", "MOC");
        STAR_ELEMENTS.put("L.Hóa Quyền", "MOC");
        STAR_ELEMENTS.put("L.Hóa Khoa", "MOC");
        STAR_ELEMENTS.put("L.Hóa Kỵ", "THUY");
        STAR_ELEMENTS.put("ĐV.Hóa Lộc", "MOC");
        STAR_ELEMENTS.put("ĐV.Hóa Quyền", "MOC");
        STAR_ELEMENTS.put("ĐV.Hóa Khoa", "MOC");
        STAR_ELEMENTS.put("ĐV.Hóa Kỵ", "THUY");
        STAR_ELEMENTS.put("L.Đào Hoa", "MOC");

        // Lục Sát
        STAR_ELEMENTS.put("Kình Dương", "KIM");
        STAR_ELEMENTS.put("Đà La", "KIM");
        STAR_ELEMENTS.put("Hỏa Tinh", "HOA");
        STAR_ELEMENTS.put("Linh Tinh", "HOA");
        STAR_ELEMENTS.put("Địa Không", "HOA");
        STAR_ELEMENTS.put("Địa Kiếp", "HOA");

        // Vòng Thái Tuế
        STAR_ELEMENTS.put("Thái Tuế", "HOA");
        STAR_ELEMENTS.put("Thiếu Dương", "HOA");
        STAR_ELEMENTS.put("Tang Môn", "MOC");
        STAR_ELEMENTS.put("Thiếu Âm", "THUY");
        STAR_ELEMENTS.put("Quan Phù", "HOA");
        STAR_ELEMENTS.put("Tử Phù", "KIM");
        STAR_ELEMENTS.put("Tuế Phá", "HOA");
        STAR_ELEMENTS.put("Long Đức", "THUY");
        STAR_ELEMENTS.put("Bạch Hổ", "KIM");
        STAR_ELEMENTS.put("Phúc Đức", "THO");
        STAR_ELEMENTS.put("Điếu Khách", "HOA");
        STAR_ELEMENTS.put("Trực Phù", "KIM");

        // Vòng Bác Sỹ
        STAR_ELEMENTS.put("Bác Sỹ", "THUY");
        STAR_ELEMENTS.put("Lực Sĩ", "HOA");
        STAR_ELEMENTS.put("Thanh Long", "THUY");
        STAR_ELEMENTS.put("Tiểu Hao", "HOA");
        STAR_ELEMENTS.put("Tướng Quân", "MOC");
        STAR_ELEMENTS.put("Tấu Thư", "KIM");
        STAR_ELEMENTS.put("Phi Liêm", "HOA");
        STAR_ELEMENTS.put("Hỉ Thần", "HOA");
        STAR_ELEMENTS.put("Bệnh Phù", "THO");
        STAR_ELEMENTS.put("Đại Hao", "HOA");
        STAR_ELEMENTS.put("Phục Binh", "HOA");
        STAR_ELEMENTS.put("Quan Phủ", "HOA");

        // Các Phụ Tinh khác
        STAR_ELEMENTS.put("Tam Thai", "THUY");
        STAR_ELEMENTS.put("Bát Tọa", "MOC");
        STAR_ELEMENTS.put("Ân Quang", "MOC");
        STAR_ELEMENTS.put("Thiên Quý", "THO");
        STAR_ELEMENTS.put("Thai Phụ", "KIM");
        STAR_ELEMENTS.put("Phong Cáo", "THO");
        STAR_ELEMENTS.put("Quốc Ấn", "THO");
        STAR_ELEMENTS.put("Đường Phù", "MOC");
        STAR_ELEMENTS.put("Lưu Hà", "THUY");
        STAR_ELEMENTS.put("Thiên Trù", "THO");
        STAR_ELEMENTS.put("Lưu Niên Văn Tinh", "KIM");
        STAR_ELEMENTS.put("Thiên Quan", "HOA");
        STAR_ELEMENTS.put("Thiên Phúc", "THO");
        STAR_ELEMENTS.put("Thiên Không", "HOA");
        STAR_ELEMENTS.put("Long Trì", "THUY");
        STAR_ELEMENTS.put("Phượng Các", "MOC");
        STAR_ELEMENTS.put("Giải Thần", "MOC");
        STAR_ELEMENTS.put("Thiên Khốc", "THUY");
        STAR_ELEMENTS.put("Thiên Hư", "THUY");
        STAR_ELEMENTS.put("Hồng Loan", "THUY");
        STAR_ELEMENTS.put("Thiên Hỷ", "THUY");
        STAR_ELEMENTS.put("Đào Hoa", "MOC");
        STAR_ELEMENTS.put("Hoa Cái", "KIM");
        STAR_ELEMENTS.put("Kiếp Sát", "HOA");
        STAR_ELEMENTS.put("Cô Thần", "THO");
        STAR_ELEMENTS.put("Quả Tú", "THO");
        STAR_ELEMENTS.put("Phá Toái", "HOA");
        STAR_ELEMENTS.put("Thiên Hình", "HOA");
        STAR_ELEMENTS.put("Thiên Riêu", "THUY");
        STAR_ELEMENTS.put("Thiên Y", "THUY");
        STAR_ELEMENTS.put("Thiên Giải", "HOA");
        STAR_ELEMENTS.put("Địa Giải", "THO");
        STAR_ELEMENTS.put("Thiên Tài", "THO");
        STAR_ELEMENTS.put("Thiên Thọ", "THO");
        STAR_ELEMENTS.put("Thiên Thương", "THO");
        STAR_ELEMENTS.put("Thiên Sứ", "THUY");
        STAR_ELEMENTS.put("Đẩu Quân", "HOA");
        STAR_ELEMENTS.put("Thiên La", "THO");
        STAR_ELEMENTS.put("Địa Võng", "THO");
        STAR_ELEMENTS.put("Nguyệt Đức", "HOA");
        STAR_ELEMENTS.put("Thiên Đức", "HOA");
        STAR_ELEMENTS.put("L.Thái Tuế", "HOA");
        STAR_ELEMENTS.put("L.Tang Môn", "MOC");
        STAR_ELEMENTS.put("L.Bạch Hổ", "KIM");
        STAR_ELEMENTS.put("L.Thiên Khốc", "THUY");
        STAR_ELEMENTS.put("L.Thiên Hư", "THUY");
        STAR_ELEMENTS.put("L.Lộc Tồn", "THO");
        STAR_ELEMENTS.put("L.Kình Dương", "KIM");
        STAR_ELEMENTS.put("L.Đà La", "KIM");
        STAR_ELEMENTS.put("L.Thiên Mã", "HOA");
    }

    public ChartResponse calculateChart(ChartRequest req) {
        ChartResponse response = new ChartResponse();
        ThienBanInfo tb = new ThienBanInfo();
        tb.fullName = (req.fullName == null || req.fullName.isBlank()) ? "Đương Số" : req.fullName.trim();
        boolean isMale = !"NU".equalsIgnoreCase(req.gender);
        tb.genderVi = isMale ? "Nam" : "Nữ";

        int viewYear = req.viewYear > 1900 ? req.viewYear : 2026;
        int hourBranch = Math.floorMod(req.hourBranch, 12);

        LunisolarConverter.SolarDate solarDate;
        LunisolarConverter.LunarDate lunarDate;

        if (req.isLunar) {
            solarDate = LunisolarConverter.lunarToSolar(req.day, req.month, req.year, req.isLeapMonth);
            lunarDate = new LunisolarConverter.LunarDate(req.day, req.month, req.year, req.isLeapMonth, solarDate.julianDay);
        } else {
            int jd = LunisolarConverter.jdFromDate(req.day, req.month, req.year);
            solarDate = new LunisolarConverter.SolarDate(req.day, req.month, req.year, jd);
            lunarDate = LunisolarConverter.solarToLunar(req.day, req.month, req.year);
        }

        // Xử lý tháng nhuận: Nửa đầu tháng nhuận (1..15) tính theo tháng chính; từ ngày 16 trở đi tính sang tháng sau
        int effectiveLunarMonth = lunarDate.month;
        if (lunarDate.isLeapMonth && lunarDate.day > 15) {
            effectiveLunarMonth = (lunarDate.month % 12) + 1;
        }

        int yearStem = LunisolarConverter.getYearStemIndex(lunarDate.year);
        int yearBranch = LunisolarConverter.getYearBranchIndex(lunarDate.year);

        boolean isYangYear = (yearStem % 2 == 0);
        boolean isClockwise = (isYangYear && isMale) || (!isYangYear && !isMale); // Dương Nam / Âm Nữ đi thuận
        tb.amDuongNamNu = (isYangYear ? "Dương " : "Âm ") + tb.genderVi;

        tb.solarDateStr = String.format("%02d/%02d/%04d", solarDate.day, solarDate.month, solarDate.year);
        tb.lunarDateStr = String.format("%02d/%02d/%04d%s",
                lunarDate.day, lunarDate.month, lunarDate.year, lunarDate.isLeapMonth ? " (Nhuận)" : "");

        tb.yearCanChi = LunisolarConverter.getYearCanChi(lunarDate.year);
        tb.monthCanChi = LunisolarConverter.getMonthCanChi(lunarDate.month, lunarDate.year);
        tb.dayCanChi = LunisolarConverter.getDayCanChi(solarDate.julianDay);
        tb.hourCanChi = LunisolarConverter.getHourCanChi(hourBranch, solarDate.julianDay);
        tb.viewYearCanChi = viewYear + " (" + LunisolarConverter.getYearCanChi(viewYear) + ")";
        tb.nominalAge = Math.max(1, viewYear - lunarDate.year + 1);

        // 1. Xác định cung Mệnh và cung Thân:
        // Khởi từ cung Dần (2) là tháng Giêng, đếm thuận đến tháng sinh: posMonth = 2 + (tháng - 1)
        // Từ đó coi là giờ Tý (0), đếm nghịch đến giờ sinh -> MỆNH; đếm thuận đến giờ sinh -> THÂN
        int menhBranch = Math.floorMod(2 + (effectiveLunarMonth - 1) - hourBranch, 12);
        int thanBranch = Math.floorMod(2 + (effectiveLunarMonth - 1) + hourBranch, 12);

        tb.menhBranchIndex = menhBranch;
        tb.thanBranchIndex = thanBranch;

        // 2. Khởi tạo 12 cung Địa Bàn (0: Tý .. 11: Hợi)
        // Chuẩn Tử Vi Đẩu Số Tân Biên (Vân Đằng Thái Thứ Lang):
        // Đi THUẬN chiều kim đồng hồ từ cung Mệnh:
        // Mệnh (0), Phụ Mẫu (+1), Phúc Đức (+2), Điền Trạch (+3), Quan Lộc (+4), Nô Bộc (+5),
        // Thiên Di (+6), Tật Ách (+7), Tài Bạch (+8), Tử Tức (+9), Phu Thê (+10), Huynh Đệ (+11)
        // (Tức đi NGHỊCH từ Mệnh sẽ là: Mệnh -> Huynh Đệ -> Phu Thê -> Tử Tức -> Tài Bạch -> Tật Ách -> Thiên Di -> Nô Bộc -> Quan Lộc -> Điền Trạch -> Phúc Đức -> Phụ Mẫu)
        List<PalaceInfo> palaces = new ArrayList<>(12);
        for (int b = 0; b < 12; b++) {
            PalaceInfo p = new PalaceInfo();
            p.branchIndex = b;
            p.branchName = LunisolarConverter.DIA_CHI[b];
            p.palaceStem = LunisolarConverter.getPalaceStem(b, yearStem);
            p.branchElement = BRANCH_ELEMENTS[b];
            int order = Math.floorMod(b - menhBranch, 12);
            p.palaceOrder = order;
            p.palaceName = PALACE_NAMES[order];
            p.isMenh = (b == menhBranch);
            p.isThan = (b == thanBranch);
            palaces.add(p);
        }

        tb.thanCuPalace = "Thân cư " + formatPalaceTitle(palaces.get(thanBranch).palaceName);

        // 3. Tính Ngũ Hành Nạp Âm Bản Mệnh (60 Hoa Giáp)
        String[] napAmInfo = getNapAm60HoaGiap(yearStem, yearBranch);
        tb.banMenhName = napAmInfo[0];
        tb.banMenhElement = napAmInfo[1];
        tb.banMenhElementVi = elementToVietnamese(tb.banMenhElement);

        // 4. Tính Cục dựa theo Can năm sinh và Vị trí cung Mệnh
        int[] cucResult = calculateCuc(yearStem, menhBranch);
        tb.cucNumber = cucResult[0];
        tb.cucName = getCucName(tb.cucNumber);
        tb.cucElement = getCucElement(tb.cucNumber);
        tb.menhCucRelation = getMenhCucRelation(tb.banMenhElement, tb.cucElement);

        // Âm Dương thuận/nghịch lý (Tuổi Dương Mệnh đóng cung Dương hoặc Tuổi Âm Mệnh đóng cung Âm là Thuận Lý)
        boolean isYangMenhPalace = (menhBranch % 2 == 0);
        tb.amDuongLy = (isYangYear == isYangMenhPalace) ? "Âm Dương Thuận Lý" : "Âm Dương Nghịch Lý";

        // Chủ Mệnh & Chủ Thân
        tb.menhChu = getMenhChu(menhBranch);
        tb.thanChu = getThanChu(yearBranch);

        // Cân Xương Tính Số Viên Thiên Cang chuẩn bảng truyền thống
        String[] canLuong = calculateCanLuong(yearStem, yearBranch, effectiveLunarMonth, lunarDate.day, hourBranch);
        tb.canLuongWeight = canLuong[0];
        tb.canLuongPoem = canLuong[1];

        // 5. An 14 Chính Tinh
        int tuViBranch = calculateTuViStarBranch(tb.cucNumber, lunarDate.day);
        // Vòng Tử Vi (đi nghịch): Tử Vi (0), Thiên Cơ (-1), cách 1 Thái Dương (-3), Vũ Khúc (-4), Thiên Đồng (-5), cách 2 Liêm Trinh (-8)
        addStar(palaces, tuViBranch, "Tử Vi", true, true, "CHINH_TINH");
        addStar(palaces, Math.floorMod(tuViBranch - 1, 12), "Thiên Cơ", true, true, "CHINH_TINH");
        addStar(palaces, Math.floorMod(tuViBranch - 3, 12), "Thái Dương", true, true, "CHINH_TINH");
        addStar(palaces, Math.floorMod(tuViBranch - 4, 12), "Vũ Khúc", true, true, "CHINH_TINH");
        addStar(palaces, Math.floorMod(tuViBranch - 5, 12), "Thiên Đồng", true, true, "CHINH_TINH");
        addStar(palaces, Math.floorMod(tuViBranch - 8, 12), "Liêm Trinh", true, true, "CHINH_TINH");

        // Vòng Thiên Phủ (đối xứng với Tử Vi qua trục Dần - Thân: tổng chỉ số = 4 mod 12; đi thuận)
        int thienPhuBranch = Math.floorMod(4 - tuViBranch, 12);
        // Đi thuận: Thiên Phủ (0), Thái Âm (+1), Tham Lang (+2), Cự Môn (+3), Thiên Tướng (+4), Thiên Lương (+5), Thất Sát (+6), cách 3 Phá Quân (+10)
        addStar(palaces, thienPhuBranch, "Thiên Phủ", true, true, "CHINH_TINH");
        addStar(palaces, Math.floorMod(thienPhuBranch + 1, 12), "Thái Âm", true, true, "CHINH_TINH");
        addStar(palaces, Math.floorMod(thienPhuBranch + 2, 12), "Tham Lang", true, true, "CHINH_TINH");
        addStar(palaces, Math.floorMod(thienPhuBranch + 3, 12), "Cự Môn", true, true, "CHINH_TINH");
        addStar(palaces, Math.floorMod(thienPhuBranch + 4, 12), "Thiên Tướng", true, true, "CHINH_TINH");
        addStar(palaces, Math.floorMod(thienPhuBranch + 5, 12), "Thiên Lương", true, true, "CHINH_TINH");
        addStar(palaces, Math.floorMod(thienPhuBranch + 6, 12), "Thất Sát", true, true, "CHINH_TINH");
        addStar(palaces, Math.floorMod(thienPhuBranch + 10, 12), "Phá Quân", true, true, "CHINH_TINH");

        // 6. An toàn bộ Phụ Tinh chuẩn sách Tử Vi Đẩu Số Tân Biên:

        // --- 6.1. Các sao theo Tháng sinh Âm lịch ---
        // Tả Phù: khởi Thìn (4) là tháng 1, đếm thuận đến tháng sinh
        // Hữu Bật: khởi Tuất (10) là tháng 1, đếm nghịch đến tháng sinh
        int taPhuBranch = Math.floorMod(4 + (effectiveLunarMonth - 1), 12);
        int huuBatBranch = Math.floorMod(10 - (effectiveLunarMonth - 1), 12);
        addStar(palaces, taPhuBranch, "Tả Phù", false, true, "LUC_CAT");
        addStar(palaces, huuBatBranch, "Hữu Bật", false, true, "LUC_CAT");

        // Thiên Hình: khởi Dậu (9) là tháng 1, đếm thuận
        addStar(palaces, Math.floorMod(9 + (effectiveLunarMonth - 1), 12), "Thiên Hình", false, false, "HUNG_TINH");
        // Thiên Riêu & Thiên Y: khởi Sửu (1) là tháng 1, đếm thuận
        int thienRieuBr = Math.floorMod(1 + (effectiveLunarMonth - 1), 12);
        addStar(palaces, thienRieuBr, "Thiên Riêu", false, false, "HUNG_TINH");
        addStar(palaces, thienRieuBr, "Thiên Y", false, true, "CAT_TINH");
        // Thiên Giải: khởi Thân (8) là tháng 1, đếm thuận
        addStar(palaces, Math.floorMod(8 + (effectiveLunarMonth - 1), 12), "Thiên Giải", false, true, "CAT_TINH");
        // Địa Giải: khởi Mùi (7) là tháng 1, đếm thuận
        addStar(palaces, Math.floorMod(7 + (effectiveLunarMonth - 1), 12), "Địa Giải", false, true, "CAT_TINH");

        // --- 6.2. Các sao theo Giờ sinh ---
        // Văn Xương: khởi Tuất (10) là giờ Tý, đếm nghịch đến giờ sinh
        // Văn Khúc: khởi Thìn (4) là giờ Tý, đếm thuận đến giờ sinh
        int vanXuongBranch = Math.floorMod(10 - hourBranch, 12);
        int vanKhucBranch = Math.floorMod(4 + hourBranch, 12);
        addStar(palaces, vanXuongBranch, "Văn Xương", false, true, "LUC_CAT");
        addStar(palaces, vanKhucBranch, "Văn Khúc", false, true, "LUC_CAT");

        // Địa Không: khởi Hợi (11) là giờ Tý, đếm nghịch đến giờ sinh
        // Địa Kiếp: khởi Hợi (11) là giờ Tý, đếm thuận đến giờ sinh
        int diaKhongBranch = Math.floorMod(11 - hourBranch, 12);
        int diaKiepBranch = Math.floorMod(11 + hourBranch, 12);
        addStar(palaces, diaKhongBranch, "Địa Không", false, false, "LUC_SAT");
        addStar(palaces, diaKiepBranch, "Địa Kiếp", false, false, "LUC_SAT");

        // Thai Phụ: khởi Ngọ (6) là giờ Tý, đếm thuận (tức từ Văn Khúc tiến 2 cung)
        // Phong Cáo: khởi Dần (2) là giờ Tý, đếm thuận (tức từ Văn Khúc lùi 2 cung)
        addStar(palaces, Math.floorMod(6 + hourBranch, 12), "Thai Phụ", false, true, "CAT_TINH");
        addStar(palaces, Math.floorMod(2 + hourBranch, 12), "Phong Cáo", false, true, "CAT_TINH");

        // Hỏa Tinh & Linh Tinh (theo Tam Hợp tuổi, Âm Dương Thuận/Nghịch, Giờ sinh và Phái)
        boolean isToanThu = "TOAN_THU".equalsIgnoreCase(req.school);
        int[] hoaLinh = getHoaLinhBranches(yearBranch, isClockwise, hourBranch, isToanThu);
        addStar(palaces, hoaLinh[0], "Hỏa Tinh", false, false, "LUC_SAT");
        addStar(palaces, hoaLinh[1], "Linh Tinh", false, false, "LUC_SAT");

        // --- 6.3. Các sao theo Ngày sinh (từ Tả Hữu & Xương Khúc) ---
        // Tam Thai: từ Tả Phù coi là mồng 1, đếm thuận đến ngày sinh
        // Bát Tọa: từ Hữu Bật coi là mồng 1, đếm nghịch đến ngày sinh
        addStar(palaces, Math.floorMod(taPhuBranch + (lunarDate.day - 1), 12), "Tam Thai", false, true, "CAT_TINH");
        addStar(palaces, Math.floorMod(huuBatBranch - (lunarDate.day - 1), 12), "Bát Tọa", false, true, "CAT_TINH");

        // Ân Quang: từ Văn Xương coi là mồng 1, đếm thuận đến ngày sinh rồi lùi 1 cung
        // Thiên Quý: từ Văn Khúc coi là mồng 1, đếm nghịch đến ngày sinh rồi tiến 1 cung
        addStar(palaces, Math.floorMod(vanXuongBranch + (lunarDate.day - 1) - 1, 12), "Ân Quang", false, true, "CAT_TINH");
        addStar(palaces, Math.floorMod(vanKhucBranch - (lunarDate.day - 1) + 1, 12), "Thiên Quý", false, true, "CAT_TINH");

        // --- 6.4. Các sao theo Thiên Can năm sinh ---
        // Thiên Khôi & Thiên Việt
        int[] khoiViet = getKhoiVietBranches(yearStem);
        addStar(palaces, khoiViet[0], "Thiên Khôi", false, true, "LUC_CAT");
        addStar(palaces, khoiViet[1], "Thiên Việt", false, true, "LUC_CAT");

        // Lộc Tồn, Kình Dương (trước Lộc Tồn 1 cung thuận), Đà La (sau Lộc Tồn 1 cung nghịch)
        int locTonBranch = getLocTonBranch(yearStem);
        int kinhDuongBranch = Math.floorMod(locTonBranch + 1, 12);
        int daLaBranch = Math.floorMod(locTonBranch - 1, 12);
        addStar(palaces, locTonBranch, "Lộc Tồn", false, true, "LOC_TON");
        addStar(palaces, kinhDuongBranch, "Kình Dương", false, false, "LUC_SAT");
        addStar(palaces, daLaBranch, "Đà La", false, false, "LUC_SAT");

        // Quốc Ấn (từ Lộc Tồn đếm thuận 9 cung = +8), Đường Phù (từ Lộc Tồn đếm nghịch 8 cung = -7)
        addStar(palaces, Math.floorMod(locTonBranch + 8, 12), "Quốc Ấn", false, true, "CAT_TINH");
        addStar(palaces, Math.floorMod(locTonBranch - 7, 12), "Đường Phù", false, true, "CAT_TINH");

        // Vòng Lộc Tồn - 12 sao Bác Sỹ (Dương Nam / Âm Nữ đi thuận; Âm Nam / Dương Nữ đi nghịch)
        // Phân cột Cát (Trái) / Hung (Phải) chuẩn Diễn Đàn Tử Vi Việt Nam:
        // Cát tinh (Cột trái): Bác Sỹ(0), Lực Sĩ(1), Thanh Long(2), Tướng Quân(4), Tấu Thư(5), Hỉ Thần(7)
        // Hung tinh (Cột phải): Tiểu Hao(3), Phi Liêm(6), Bệnh Phù(8), Đại Hao(9), Phục Binh(10), Quan Phủ(11)
        // Tướng Quân trong vòng Bác Sỹ thuộc Cột Phải (Hung/Võ tinh) hoặc Trái tùy sao; trên lá số chuẩn Tướng Quân ở Điền Trạch (Hợi) cột Phải, ở Mùi không có Tướng Quân
        // Lưu ý: Với Âm Nam (isClockwise = false), Lộc Tồn ở Mão(3) đi nghịch:
        // 0:Mão(Bác Sỹ), 1:Dần(Lực Sĩ), 2:Sửu(Thanh Long), 3:Tý(Tiểu Hao), 4:Hợi(Tướng Quân), 5:Tuất(Tấu Thư),
        // 6:Dậu(Phi Liêm), 7:Thân(Hỉ Thần), 8:Mùi(Bệnh Phù), 9:Ngọ(Đại Hao), 10:Tỵ(Phục Binh), 11:Thìn(Quan Phủ)
        // Trên lá số chuẩn: Tướng Quân nằm ở cột Phải của cung Điền Trạch (Đ.Hợi)!
        boolean[] bacSiAuspicious = {true, true, true, false, false, true, false, true, false, false, false, false};
        for (int i = 0; i < 12; i++) {
            int br = isClockwise ? Math.floorMod(locTonBranch + i, 12) : Math.floorMod(locTonBranch - i, 12);
            addStar(palaces, br, BAC_SI_RING[i], false, bacSiAuspicious[i], "LOC_TON");
        }

        // Lưu Hà, Thiên Trù, Lưu Niên Văn Tinh theo Can năm sinh
        int[] luuHaThienTruVanTinh = getLuuHaThienTruVanTinh(yearStem);
        addStar(palaces, luuHaThienTruVanTinh[0], "Lưu Hà", false, false, "HUNG_TINH");
        addStar(palaces, luuHaThienTruVanTinh[1], "Thiên Trù", false, true, "CAT_TINH");
        addStar(palaces, luuHaThienTruVanTinh[2], "Lưu Niên Văn Tinh", false, true, "CAT_TINH");

        // Thiên Quan, Thiên Phúc Quý Nhân theo Can năm sinh
        int[] quanPhuc = getThienQuanThienPhuc(yearStem);
        addStar(palaces, quanPhuc[0], "Thiên Quan", false, true, "CAT_TINH");
        addStar(palaces, quanPhuc[1], "Thiên Phúc", false, true, "CAT_TINH");

        // --- 6.5. Các sao theo Địa Chi năm sinh ---
        // Vòng Thái Tuế (12 sao khởi từ cung Địa Chi năm sinh đi thuận)
        boolean[] thaiTueAuspicious = {false, true, false, true, false, false, false, true, false, true, false, false};
        for (int i = 0; i < 12; i++) {
            int br = Math.floorMod(yearBranch + i, 12);
            addStar(palaces, br, THAI_TUE_RING[i], false, thaiTueAuspicious[i], "THAI_TUE");
        }

        // Thiên Không (đứng trước Thái Tuế 1 cung thuận, tức đồng cung Thiếu Dương)
        addStar(palaces, Math.floorMod(yearBranch + 1, 12), "Thiên Không", false, false, "HUNG_TINH");
        // Nguyệt Đức (khởi Tỵ (5) là năm Tý đếm thuận, tức đồng cung Tử Phù)
        addStar(palaces, Math.floorMod(5 + yearBranch, 12), "Nguyệt Đức", false, true, "CAT_TINH");
        // Thiên Đức (khởi Dậu (9) là năm Tý đếm thuận, tức đồng cung Phúc Đức)
        addStar(palaces, Math.floorMod(9 + yearBranch, 12), "Thiên Đức", false, true, "CAT_TINH");

        // Long Trì (khởi Thìn (4) là năm Tý đếm thuận), Phượng Các & Giải Thần (khởi Tuất (10) là năm Tý đếm nghịch)
        addStar(palaces, Math.floorMod(4 + yearBranch, 12), "Long Trì", false, true, "CAT_TINH");
        int phuongCacBr = Math.floorMod(10 - yearBranch, 12);
        addStar(palaces, phuongCacBr, "Phượng Các", false, true, "CAT_TINH");
        addStar(palaces, phuongCacBr, "Giải Thần", false, true, "CAT_TINH");

        // Thiên Khốc (khởi Ngọ (6) đếm nghịch), Thiên Hư (khởi Ngọ (6) đếm thuận)
        addStar(palaces, Math.floorMod(6 - yearBranch, 12), "Thiên Khốc", false, false, "HUNG_TINH");
        addStar(palaces, Math.floorMod(6 + yearBranch, 12), "Thiên Hư", false, false, "HUNG_TINH");

        // Hồng Loan (khởi Mão (3) là năm Tý đếm nghịch), Thiên Hỷ (đối cung Hồng Loan)
        int hongLoanBr = Math.floorMod(3 - yearBranch, 12);
        addStar(palaces, hongLoanBr, "Hồng Loan", false, true, "CAT_TINH");
        addStar(palaces, Math.floorMod(hongLoanBr + 6, 12), "Thiên Hỷ", false, true, "CAT_TINH");

        // Tam hợp tuổi: Thiên Mã, Đào Hoa, Hoa Cái, Kiếp Sát
        int[] tamHopExtras = getTamHopYearStars(yearBranch);
        addStar(palaces, tamHopExtras[0], "Thiên Mã", false, true, "CAT_TINH");
        addStar(palaces, tamHopExtras[1], "Đào Hoa", false, true, "CAT_TINH");
        addStar(palaces, tamHopExtras[2], "Hoa Cái", false, true, "CAT_TINH");
        addStar(palaces, tamHopExtras[3], "Kiếp Sát", false, false, "HUNG_TINH");

        // Cô Thần, Quả Tú, Phá Toái
        int[] coQuaPha = getCoThanQuaTuPhaToai(yearBranch);
        addStar(palaces, coQuaPha[0], "Cô Thần", false, false, "HUNG_TINH");
        addStar(palaces, coQuaPha[1], "Quả Tú", false, false, "HUNG_TINH");
        addStar(palaces, coQuaPha[2], "Phá Toái", false, false, "HUNG_TINH");

        // Thiên Tài (từ cung Mệnh coi là năm Tý, đếm thuận đến Chi năm sinh)
        // Thiên Thọ (từ cung Thân coi là năm Tý, đếm thuận đến Chi năm sinh)
        addStar(palaces, Math.floorMod(menhBranch + yearBranch, 12), "Thiên Tài", false, true, "CAT_TINH");
        addStar(palaces, Math.floorMod(thanBranch + yearBranch, 12), "Thiên Thọ", false, true, "CAT_TINH");

        // Thiên Thương (luôn ở Nô Bộc), Thiên Sứ (luôn ở Tật Ách), Thiên La (luôn ở Thìn), Địa Võng (luôn ở Tuất)
        addStar(palaces, 4, "Thiên La", false, false, "HUNG_TINH");
        addStar(palaces, 10, "Địa Võng", false, false, "HUNG_TINH");
        for (PalaceInfo p : palaces) {
            if ("NÔ BỘC".equals(p.palaceName)) {
                addStar(palaces, p.branchIndex, "Thiên Thương", false, false, "HUNG_TINH");
            } else if ("TẬT ÁCH".equals(p.palaceName)) {
                addStar(palaces, p.branchIndex, "Thiên Sứ", false, false, "HUNG_TINH");
            }
        }

        // Đẩu Quân: khởi từ cung Thái Tuế (yearBranch) coi là tháng Giêng, đếm nghịch đến tháng sinh,
        // từ đó coi là giờ Tý, đếm thuận đến giờ sinh
        int dauQuanBr = Math.floorMod(yearBranch - (effectiveLunarMonth - 1) + hourBranch, 12);
        addStar(palaces, dauQuanBr, "Đẩu Quân", false, false, "HUNG_TINH");

        // --- 6.6. An Tứ Hóa (Hóa Lộc, Hóa Quyền, Hóa Khoa, Hóa Kỵ) chuẩn sách Tử Vi Đẩu Số Tân Biên hoặc Toàn Thư ---
        String[] tuHoaStars = getTuHoaTargets(yearStem, isToanThu);
        placeTuHoa(palaces, tuHoaStars[0], "Hóa Lộc", true, "Lộc");
        placeTuHoa(palaces, tuHoaStars[1], "Hóa Quyền", true, "Quyền");
        placeTuHoa(palaces, tuHoaStars[2], "Hóa Khoa", true, "Khoa");
        placeTuHoa(palaces, tuHoaStars[3], "Hóa Kỵ", false, "Kỵ");

        // --- 6.7. Vòng Tràng Sinh theo Cục và Âm Dương Thuận Nghịch ---
        int trangSinhStart = getTrangSinhStartBranch(tb.cucNumber);
        for (int i = 0; i < 12; i++) {
            int br = isClockwise ? Math.floorMod(trangSinhStart + i, 12) : Math.floorMod(trangSinhStart - i, 12);
            palaces.get(br).trangSinhStar = TRANG_SINH_NAMES[i];
        }

        // --- 6.8. Tính Tuần Trung Không Vong & Triệt Lộ Không Vong ---
        int[] tuanBranches = getTuanBranches(yearStem, yearBranch);
        int[] trietBranches = getTrietBranches(yearStem);

        tb.tuanBranch1 = tuanBranches[0];
        tb.tuanBranch2 = tuanBranches[1];
        tb.tuanPosition = LunisolarConverter.DIA_CHI[tuanBranches[0]] + " - " + LunisolarConverter.DIA_CHI[tuanBranches[1]];

        tb.trietBranch1 = trietBranches[0];
        tb.trietBranch2 = trietBranches[1];
        tb.trietPosition = LunisolarConverter.DIA_CHI[trietBranches[0]] + " - " + LunisolarConverter.DIA_CHI[trietBranches[1]];

        palaces.get(tuanBranches[0]).hasTuan = true;
        palaces.get(tuanBranches[1]).hasTuan = true;
        palaces.get(trietBranches[0]).hasTriet = true;
        palaces.get(trietBranches[1]).hasTriet = true;

        // 7. Tính Đại Vận 10 Năm, Tiểu Vận (Tiểu Hạn) và Lưu Niên năm xem (mặc định 2026 - Bính Ngọ)
        tb.currentMajorPeriodRange = tb.cucNumber + " - " + (tb.cucNumber + 9) + " tuổi";
        tb.currentMajorPeriodPalace = "Mệnh";

        for (int step = 0; step < 12; step++) {
            int br = isClockwise ? Math.floorMod(menhBranch + step, 12) : Math.floorMod(menhBranch - step, 12);
            PalaceInfo p = palaces.get(br);
            p.majorPeriodStart = tb.cucNumber + step * 10;
            p.majorPeriodEnd = p.majorPeriodStart + 9;
            if (tb.nominalAge >= p.majorPeriodStart && tb.nominalAge <= p.majorPeriodEnd) {
                p.isCurrentMajorPeriod = true;
                tb.currentMajorPeriodRange = p.majorPeriodStart + " - " + p.majorPeriodEnd + " tuổi";
                tb.currentMajorPeriodPalace = formatPalaceTitle(p.palaceName) + " (" + p.branchName + ")";
            }
        }

        // Tính Tiểu Hạn:
        // Dần Ngọ Tuất khởi Thìn (4); Thân Tý Thìn khởi Tuất (10); Tỵ Dậu Sửu khởi Mùi (7); Hợi Mão Mùi khởi Sửu (1)
        // Nam đi thuận, Nữ đi nghịch
        int tieuHanStartBranch = getTieuHanStartBranch(yearBranch);
        int viewYearBranch = LunisolarConverter.getYearBranchIndex(viewYear);

        for (int i = 0; i < 12; i++) {
            int currentYearChi = Math.floorMod(yearBranch + i, 12);
            int br = isMale ? Math.floorMod(tieuHanStartBranch + i, 12) : Math.floorMod(tieuHanStartBranch - i, 12);
            PalaceInfo p = palaces.get(br);
            p.minorPeriodBranch = LunisolarConverter.DIA_CHI[currentYearChi];
            if (currentYearChi == viewYearBranch) {
                p.isCurrentYearTieuHan = true;
                p.yearAgeAtPalace = tb.nominalAge;
            }
        }

        // Lưu niên Tứ Hóa, Lưu Lộc Tồn, Lưu Kình Dương, Lưu Đà La, Lưu Thiên Mã, Lưu Thái Tuế, Lưu Khốc Hư của năm xem (e.g. 2026 Bính Ngọ)
        // Phân cột Cát (Trái) / Hung (Phải) chuẩn Diễn Đàn Tử Vi Việt Nam:
        // Cột Trái (Cát): L.Lộc Tồn, L.Thiên Mã
        // Cột Phải (Hung): L.Thái Tuế, L.Tang Môn, L.Bạch Hổ, L.Thiên Khốc, L.Thiên Hư, L.Kình Dương, L.Đà La
        int viewYearStem = LunisolarConverter.getYearStemIndex(viewYear);
        palaces.get(viewYearBranch).isCurrentYearLuuNien = true;
        addStar(palaces, viewYearBranch, "L.Thái Tuế", false, false, "LUU_NIEN");
        addStar(palaces, Math.floorMod(viewYearBranch + 2, 12), "L.Tang Môn", false, false, "LUU_NIEN");
        addStar(palaces, Math.floorMod(viewYearBranch + 8, 12), "L.Bạch Hổ", false, false, "LUU_NIEN");
        addStar(palaces, Math.floorMod(6 - viewYearBranch, 12), "L.Thiên Khốc", false, false, "LUU_NIEN");
        addStar(palaces, Math.floorMod(6 + viewYearBranch, 12), "L.Thiên Hư", false, false, "LUU_NIEN");

        int luuLocTonBr = getLocTonBranch(viewYearStem);
        addStar(palaces, luuLocTonBr, "L.Lộc Tồn", false, true, "LUU_NIEN");
        addStar(palaces, Math.floorMod(luuLocTonBr + 1, 12), "L.Kình Dương", false, false, "LUU_NIEN");
        addStar(palaces, Math.floorMod(luuLocTonBr - 1, 12), "L.Đà La", false, false, "LUU_NIEN");
        int[] luuTamHop = getTamHopYearStars(viewYearBranch);
        addStar(palaces, luuTamHop[0], "L.Thiên Mã", false, true, "LUU_NIEN");
        addStar(palaces, luuTamHop[1], "L.Đào Hoa", false, true, "LUU_NIEN");

        // Lưu Tứ Hóa theo Thiên Can năm xem (L.Hóa Lộc, L.Hóa Quyền, L.Hóa Khoa, L.Hóa Kỵ)
        String[] luuTuHoaTargets = getTuHoaTargets(viewYearStem, isToanThu);
        placeLuuTuHoa(palaces, luuTuHoaTargets[0], "L.Hóa Lộc", true);
        placeLuuTuHoa(palaces, luuTuHoaTargets[1], "L.Hóa Quyền", true);
        placeLuuTuHoa(palaces, luuTuHoaTargets[2], "L.Hóa Khoa", true);
        placeLuuTuHoa(palaces, luuTuHoaTargets[3], "L.Hóa Kỵ", false);

        // Đại vận Tứ Hóa theo Thiên Can của cung Đại vận hiện tại (ĐV.Hóa Lộc, ĐV.Hóa Quyền, ĐV.Hóa Khoa, ĐV.Hóa Kỵ)
        palaces.stream().filter(p -> p.isCurrentMajorPeriod).findFirst().ifPresent(dvPalace -> {
            int dvStem = List.of("Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý")
                    .indexOf(dvPalace.palaceStem);
            if (dvStem >= 0) {
                String[] dvTuHoaTargets = getTuHoaTargets(dvStem, isToanThu);
                placeLuuTuHoa(palaces, dvTuHoaTargets[0], "ĐV.Hóa Lộc", true);
                placeLuuTuHoa(palaces, dvTuHoaTargets[1], "ĐV.Hóa Quyền", true);
                placeLuuTuHoa(palaces, dvTuHoaTargets[2], "ĐV.Hóa Khoa", true);
                placeLuuTuHoa(palaces, dvTuHoaTargets[3], "ĐV.Hóa Kỵ", false);
            }
        });

        // Tính Nguyệt Hạn (Tháng 1..12 của năm xem) chuẩn Diễn Đàn Tử Vi Việt Nam:
        // Từ cung Tiểu Hạn của năm xem coi là tháng Giêng, đếm nghịch đến tháng sinh, thuận đến giờ sinh -> Tháng 1
        int tieuHanViewYearBr = palaces.stream()
                .filter(p -> p.isCurrentYearTieuHan)
                .map(p -> p.branchIndex)
                .findFirst()
                .orElse(viewYearBranch);
        int thangGiengBr = isToanThu
                ? Math.floorMod(viewYearBranch - (effectiveLunarMonth - 1) + hourBranch, 12)
                : Math.floorMod(tieuHanViewYearBr - (effectiveLunarMonth - 1) + hourBranch, 12);
        for (int m = 1; m <= 12; m++) {
            int br = Math.floorMod(thangGiengBr + (m - 1), 12);
            palaces.get(br).thangAm = "Tháng " + m;
        }

        response.thienBan = tb;
        response.palaces = palaces;
        return response;
    }

    private void addStar(List<PalaceInfo> palaces, int branchIndex, String starName,
                         boolean isMajor, boolean isAuspicious, String category) {
        PalaceInfo palace = palaces.get(branchIndex);
        String element = STAR_ELEMENTS.getOrDefault(starName, "THO");
        String elementVi = elementToVietnamese(element);
        String brightness = "";
        String brightnessFull = "";

        if (STAR_BRIGHTNESS.containsKey(starName)) {
            brightness = STAR_BRIGHTNESS.get(starName)[branchIndex];
            brightnessFull = brightnessToFull(brightness);
        }

        StarInfo star = new StarInfo(starName, element, elementVi, brightness, brightnessFull,
                isMajor, isAuspicious, category);

        if (isMajor) {
            palace.majorStars.add(star);
        } else if (isAuspicious) {
            palace.goodStars.add(star);
        } else {
            palace.badStars.add(star);
        }
    }

    private void placeTuHoa(List<PalaceInfo> palaces, String targetStarName, String hoaStarName,
                            boolean isAuspicious, String shortHoa) {
        int foundBranch = 0;
        for (PalaceInfo p : palaces) {
            for (StarInfo s : p.majorStars) {
                if (s.name.equals(targetStarName)) {
                    s.hoaType = shortHoa;
                    foundBranch = p.branchIndex;
                    break;
                }
            }
            for (StarInfo s : p.goodStars) {
                if (s.name.equals(targetStarName)) {
                    s.hoaType = shortHoa;
                    foundBranch = p.branchIndex;
                    break;
                }
            }
        }
        addStar(palaces, foundBranch, hoaStarName, false, isAuspicious, "TU_HOA");
    }

    private void placeLuuTuHoa(List<PalaceInfo> palaces, String targetStarName, String luuHoaStarName, boolean isAuspicious) {
        int foundBranch = -1;
        for (PalaceInfo p : palaces) {
            for (StarInfo s : p.majorStars) {
                if (s.name.equals(targetStarName)) {
                    foundBranch = p.branchIndex;
                    break;
                }
            }
            if (foundBranch >= 0) break;
            for (StarInfo s : p.goodStars) {
                if (s.name.equals(targetStarName)) {
                    foundBranch = p.branchIndex;
                    break;
                }
            }
            if (foundBranch >= 0) break;
        }
        if (foundBranch >= 0) {
            addStar(palaces, foundBranch, luuHoaStarName, false, isAuspicious, "LUU_NIEN");
        }
    }

    /**
     * Tính vị trí sao Tử Vi dựa vào Cục (2,3,4,5,6) và Ngày sinh Âm lịch (1..30)
     * Chuẩn sách Tử Vi Đẩu Số Tân Biên:
     * Tìm số m nhỏ nhất (0 <= m < cuc) sao cho (lunarDay + m) chia hết cho cuc.
     * Thương số q = (lunarDay + m) / cuc.
     * Từ cung Dần (2) tiến (q - 1) bước: base = 2 + (q - 1).
     * Nếu m lẻ: lùi m cung (base - m). Nếu m chẵn: tiến m cung (base + m).
     */
    public static int calculateTuViStarBranch(int cuc, int lunarDay) {
        int remainder = lunarDay % cuc;
        int m = (remainder == 0) ? 0 : (cuc - remainder);
        int q = (lunarDay + m) / cuc;
        int pos = 2 + (q - 1); // Khởi từ cung Dần (2)
        if (m % 2 == 1) {
            pos = pos - m;
        } else {
            pos = pos + m;
        }
        return Math.floorMod(pos, 12);
    }

    /**
     * Tính Cục dựa trên Can năm sinh và Địa Chi cung Mệnh.
     * Quy tắc Ngũ Hổ Độn trên Địa Bàn Tử Vi:
     * Khởi từ Dần (2), các cung Tý (0) và Sửu (1) có cùng Thiên Can với cung Dần (2) và Mão (3).
     * Sau đó tra Ngũ Hành Nạp Âm của (Can Mệnh, Chi Mệnh) để định Cục:
     * Thủy -> Thủy Nhị Cục (2)
     * Mộc  -> Mộc Tam Cục (3)
     * Kim  -> Kim Tứ Cục (4)
     * Thổ  -> Thổ Ngũ Cục (5)
     * Hỏa  -> Hỏa Lục Cục (6)
     */
    public static int[] calculateCuc(int yearStem, int menhBranch) {
        int startDanStem = ((yearStem % 5) * 2 + 2) % 10;
        int offsetFromDan = (menhBranch >= 2) ? (menhBranch - 2) : menhBranch;
        int menhStem = (startDanStem + offsetFromDan) % 10;

        String[] menhNapAm = getNapAm60HoaGiap(menhStem, menhBranch);
        String element = menhNapAm[1];

        int cucNum = switch (element) {
            case "THUY" -> 2; // Thủy Nhị Cục
            case "MOC"  -> 3; // Mộc Tam Cục
            case "KIM"  -> 4; // Kim Tứ Cục
            case "THO"  -> 5; // Thổ Ngũ Cục
            case "HOA"  -> 6; // Hỏa Lục Cục
            default -> 2;
        };
        return new int[]{cucNum};
    }

    private static String getCucName(int cucNumber) {
        return switch (cucNumber) {
            case 2 -> "Thủy Nhị Cục";
            case 3 -> "Mộc Tam Cục";
            case 4 -> "Kim Tứ Cục";
            case 5 -> "Thổ Ngũ Cục";
            case 6 -> "Hỏa Lục Cục";
            default -> "Thủy Nhị Cục";
        };
    }

    private static String getCucElement(int cucNumber) {
        return switch (cucNumber) {
            case 2 -> "THUY";
            case 3 -> "MOC";
            case 4 -> "KIM";
            case 5 -> "THO";
            case 6 -> "HOA";
            default -> "THUY";
        };
    }

    private static int getTrangSinhStartBranch(int cucNumber) {
        // Thủy Nhị Cục & Thổ Ngũ Cục khởi Thân (8); Mộc Tam Cục khởi Hợi (11); Kim Tứ Cục khởi Tỵ (5); Hỏa Lục Cục khởi Dần (2)
        return switch (cucNumber) {
            case 3 -> 11; // Hợi
            case 4 -> 5;  // Tỵ
            case 6 -> 2;  // Dần
            default -> 8; // Thân (Thủy 2, Thổ 5)
        };
    }

    private static int getLocTonBranch(int yearStem) {
        // Giáp: Dần(2), Ất: Mão(3), Bính/Mậu: Tỵ(5), Đinh/Kỷ: Ngọ(6), Canh: Thân(8), Tân: Dậu(9), Nhâm: Hợi(11), Quý: Tý(0)
        return switch (yearStem) {
            case 0 -> 2;
            case 1 -> 3;
            case 2, 4 -> 5;
            case 3, 5 -> 6;
            case 6 -> 8;
            case 7 -> 9;
            case 8 -> 11;
            default -> 0;
        };
    }

    private static int[] getKhoiVietBranches(int yearStem) {
        // Chuẩn câu phú Tử Vi Đẩu Số Tân Biên (Vân Đằng Thái Thứ Lang):
        // "Giáp Mậu thị Ngưu Dương (Khôi Sửu, Việt Mùi)
        //  Ất Kỷ Thử Hầu hương (Khôi Tý, Việt Thân)
        //  Bính Đinh Trư Kê vị (Khôi Hợi, Việt Dậu)
        //  Canh Tân Mã Hổ phương (Canh Tân: Khôi Ngọ, Việt Dần; hoặc Canh: Khôi Sửu Việt Mùi, Tân: Khôi Ngọ Việt Dần)
        //  Nhâm Quý Thố Xà tàng (Khôi Mão, Việt Tỵ)"
        return switch (yearStem) {
            case 0, 4 -> new int[]{1, 7};  // Giáp, Mậu: Sửu - Mùi
            case 1, 5 -> new int[]{0, 8};  // Ất, Kỷ: Tý - Thân
            case 2, 3 -> new int[]{11, 9}; // Bính, Đinh: Hợi - Dậu
            case 6, 7 -> new int[]{6, 2};  // Canh, Tân: Ngọ - Dần
            default   -> new int[]{3, 5};  // Nhâm, Quý: Mão - Tỵ
        };
    }

    private static int[] getHoaLinhBranches(int yearBranch, boolean isClockwise, int hourBranch, boolean isToanThu) {
        // Chuẩn Tử Vi Việt Nam (Diễn Đàn Tử Vi Việt Nam & Tử Vi Đẩu Số Tân Biên):
        // - Dần Ngọ Tuất: Hỏa khởi Sửu (1), Linh khởi Mão (3)
        // - Thân Tý Thìn: Hỏa khởi Dần (2), Linh khởi Tuất (10)
        // - Tỵ Dậu Sửu:   Hỏa khởi Mão (3), Linh khởi Tuất (10)
        // - Hợi Mão Mùi:  Hỏa khởi Dậu (9), Linh khởi Tuất (10)
        // Chiều đếm từ giờ Tý đến giờ sinh:
        // - Dương Nam, Âm Nữ (isClockwise = true): Hỏa Tinh đếm THUẬN, Linh Tinh đếm NGHỊCH.
        // - Âm Nam, Dương Nữ (isClockwise = false): Hỏa Tinh đếm NGHỊCH, Linh Tinh đếm THUẬN.
        // Đối chứng lá số chuẩn Âm Nam Ất Dậu (Tỵ Dậu Sửu, isClockwise = false), Giờ Tuất (10):
        // - Hỏa khởi Mão (3) đếm nghịch 10 bước: 3 - 10 = -7 ≡ 5 (Tỵ - cung Tử Tức)!
        // - Linh khởi Tuất (10) đếm thuận 10 bước: 10 + 10 = 20 ≡ 8 (Thân - cung Mệnh)!
        int hoaStart, linhStart;
        int mod4 = yearBranch % 4;
        if (mod4 == 2) { // Dần Ngọ Tuất
            hoaStart = 1;
            linhStart = 3;
        } else if (mod4 == 0) { // Thân Tý Thìn
            hoaStart = 2;
            linhStart = 10;
        } else if (mod4 == 1) { // Tỵ Dậu Sửu
            hoaStart = 3;
            linhStart = 10;
        } else { // Hợi Mão Mùi
            hoaStart = 9;
            linhStart = 10;
        }
        if (isToanThu) {
            int hoaBr = Math.floorMod(hoaStart + hourBranch, 12);
            int linhBr = Math.floorMod(linhStart + hourBranch, 12);
            return new int[]{hoaBr, linhBr};
        }
        int hoaBr = isClockwise ? Math.floorMod(hoaStart + hourBranch, 12) : Math.floorMod(hoaStart - hourBranch, 12);
        int linhBr = isClockwise ? Math.floorMod(linhStart - hourBranch, 12) : Math.floorMod(linhStart + hourBranch, 12);
        return new int[]{hoaBr, linhBr};
    }

    /**
     * Bảng Tứ Hóa (Hóa Lộc, Hóa Quyền, Hóa Khoa, Hóa Kỵ) theo 10 Thiên Can
     * Chuẩn sách Tử Vi Đẩu Số Tân Biên (Việt Nam) & tùy chọn Toàn Thư:
     * - Giáp: Liêm, Phá, Vũ, Dương
     * - Ất:   Cơ, Lương, Tử, Âm
     * - Bính: Đồng, Cơ, Xương, Liêm
     * - Đinh: Âm, Đồng, Cơ, Cự
     * - Mậu:  Tham, Âm, Bật, Cơ
     * - Kỷ:   Vũ, Tham, Lương, Khúc
     * - Canh: Nhật (Thái Dương), Vũ, Đồng, Âm  (Toàn Thư: Nhật, Vũ, Âm, Đồng)
     * - Tân:  Cự, Dương, Khúc, Xương
     * - Nhâm: Lương, Tử, Phủ (Thiên Phủ), Vũ   (Toàn Thư: Lương, Tử, Tả Phù, Vũ)
     * - Quý:  Phá, Cự, Âm, Tham
     */
    public static String[] getTuHoaTargets(int yearStem, boolean isToanThu) {
        return switch (yearStem) {
            case 0 -> new String[]{"Liêm Trinh", "Phá Quân", "Vũ Khúc", "Thái Dương"};     // Giáp
            case 1 -> new String[]{"Thiên Cơ", "Thiên Lương", "Tử Vi", "Thái Âm"};         // Ất
            case 2 -> new String[]{"Thiên Đồng", "Thiên Cơ", "Văn Xương", "Liêm Trinh"};   // Bính
            case 3 -> new String[]{"Thái Âm", "Thiên Đồng", "Thiên Cơ", "Cự Môn"};         // Đinh
            case 4 -> new String[]{"Tham Lang", "Thái Âm", "Hữu Bật", "Thiên Cơ"};         // Mậu
            case 5 -> new String[]{"Vũ Khúc", "Tham Lang", "Thiên Lương", "Văn Khúc"};     // Kỷ
            case 6 -> isToanThu
                    ? new String[]{"Thái Dương", "Vũ Khúc", "Thái Âm", "Thiên Đồng"}
                    : new String[]{"Thái Dương", "Vũ Khúc", "Thiên Đồng", "Thái Âm"};      // Canh
            case 7 -> new String[]{"Cự Môn", "Thái Dương", "Văn Khúc", "Văn Xương"};       // Tân
            case 8 -> isToanThu
                    ? new String[]{"Thiên Lương", "Tử Vi", "Tả Phù", "Vũ Khúc"}
                    : new String[]{"Thiên Lương", "Tử Vi", "Thiên Phủ", "Vũ Khúc"};        // Nhâm
            default -> new String[]{"Phá Quân", "Cự Môn", "Thái Âm", "Tham Lang"};         // Quý
        };
    }

    public static int[] getTuanBranches(int yearStem, int yearBranch) {
        // Từ cung Địa Chi năm sinh khởi Can năm sinh, đếm thuận đến Can Quý (9 - yearStem bước),
        // 2 cung kế tiếp là Tuần Trung Không Vong
        int b1 = Math.floorMod(yearBranch + (10 - yearStem), 12);
        int b2 = Math.floorMod(b1 + 1, 12);
        return new int[]{b1, b2};
    }

    public static int[] getTrietBranches(int yearStem) {
        // Giáp Kỷ: Thân(8) - Dậu(9); Ất Canh: Ngọ(6) - Mùi(7); Bính Tân: Thìn(4) - Tỵ(5); Đinh Nhâm: Dần(2) - Mão(3); Mậu Quý: Tý(0) - Sửu(1)
        return switch (yearStem % 5) {
            case 0 -> new int[]{8, 9};
            case 1 -> new int[]{6, 7};
            case 2 -> new int[]{4, 5};
            case 3 -> new int[]{2, 3};
            default -> new int[]{0, 1};
        };
    }

    private static int getTieuHanStartBranch(int yearBranch) {
        // Dần Ngọ Tuất khởi Thìn(4); Thân Tý Thìn khởi Tuất(10); Tỵ Dậu Sửu khởi Mùi(7); Hợi Mão Mùi khởi Sửu(1)
        return switch (yearBranch % 4) {
            case 2 -> 4;  // Dần Ngọ Tuất -> Thìn
            case 0 -> 10; // Thân Tý Thìn -> Tuất
            case 1 -> 7;  // Tỵ Dậu Sửu -> Mùi
            default -> 1; // Hợi Mão Mùi -> Sửu
        };
    }

    private static int[] getTamHopYearStars(int yearBranch) {
        // Trả về {Thiên Mã, Đào Hoa, Hoa Cái, Kiếp Sát}
        return switch (yearBranch % 4) {
            case 2 -> new int[]{8, 3, 10, 11}; // Dần Ngọ Tuất: Mã Thân(8), Đào Mão(3), Cái Tuất(10), Kiếp Hợi(11)
            case 0 -> new int[]{2, 9, 4, 5};   // Thân Tý Thìn: Mã Dần(2), Đào Dậu(9), Cái Thìn(4), Kiếp Tỵ(5)
            case 1 -> new int[]{11, 6, 1, 2};  // Tỵ Dậu Sửu: Mã Hợi(11), Đào Ngọ(6), Cái Sửu(1), Kiếp Dần(2)
            default -> new int[]{5, 0, 7, 8};  // Hợi Mão Mùi: Mã Tỵ(5), Đào Tý(0), Cái Mùi(7), Kiếp Thân(8)
        };
    }

    private static int[] getCoThanQuaTuPhaToai(int yearBranch) {
        // Hợi Tý Sửu: Cô Dần(2), Quả Tuất(10)
        // Dần Mão Thìn: Cô Tỵ(5), Quả Sửu(1)
        // Tỵ Ngọ Mùi: Cô Thân(8), Quả Thìn(4)
        // Thân Dậu Tuất: Cô Hợi(11), Quả Mùi(7)
        int coThan, quaTu;
        if (yearBranch == 11 || yearBranch == 0 || yearBranch == 1) {
            coThan = 2; quaTu = 10;
        } else if (yearBranch >= 2 && yearBranch <= 4) {
            coThan = 5; quaTu = 1;
        } else if (yearBranch >= 5 && yearBranch <= 7) {
            coThan = 8; quaTu = 4;
        } else {
            coThan = 11; quaTu = 7;
        }
        // Phá Toái: Tý Ngọ Mão Dậu an tại Tỵ(5); Dần Thân Tỵ Hợi an tại Dậu(9); Thìn Tuất Sửu Mùi an tại Sửu(1)
        int phaToai = switch (yearBranch % 3) {
            case 0 -> 5; // Tý(0), Mão(3), Ngọ(6), Dậu(9) -> Tỵ(5)
            case 2 -> 9; // Dần(2), Tỵ(5), Thân(8), Hợi(11) -> Dậu(9)
            default -> 1; // Sửu(1), Thìn(4), Mùi(7), Tuất(10) -> Sửu(1)
        };
        return new int[]{coThan, quaTu, phaToai};
    }

    /**
     * An Lưu Hà, Thiên Trù, Lưu Niên Văn Tinh theo Thiên Can năm sinh
     * Chuẩn Tử Vi Đẩu Số Tân Biên (Vân Đằng Thái Thứ Lang):
     * - Lưu Hà: Giáp Dậu(9), Ất Tuất(10), Bính Mùi(7), Đinh Thìn(4), Mậu Tỵ(5), Kỷ Ngọ(6), Canh Mão(3), Tân Dần(2), Nhâm Hợi(11), Quý Sửu(1)
     * - Thiên Trù: Giáp Đinh ở Tỵ(5); Ất Mậu Tân ở Ngọ(6); Bính ở Tý(0); Kỷ ở Thân(8); Canh ở Dần(2); Nhâm ở Dậu(9); Quý ở Tuất(10)
     * - Lưu Niên Văn Tinh: Giáp Tỵ(5), Ất Ngọ(6), Bính Mậu Thân(8), Đinh Kỷ Dậu(9), Canh Hợi(11), Tân Tý(0), Nhâm Dần(2), Quý Mão(3)
     */
    private static int[] getLuuHaThienTruVanTinh(int yearStem) {
        int[] luuHa =     {9, 10, 7, 4, 5, 6, 3, 2, 11, 1};
        int[] thienTru =  {5, 6,  0, 5, 6, 8, 2, 6, 9,  10};
        int[] vanTinh =   {5, 6,  8, 9, 8, 9, 11, 0, 2, 3};
        return new int[]{luuHa[yearStem], thienTru[yearStem], vanTinh[yearStem]};
    }

    /**
     * An Thiên Quan Quý Nhân & Thiên Phúc Quý Nhân theo Thiên Can năm sinh
     * Chuẩn Tử Vi Đẩu Số Tân Biên (Thái Thứ Lang):
     * - Thiên Quan: Giáp Mùi(7), Ất Thìn(4), Bính Tỵ(5), Đinh Dần(2), Mậu Mão(3), Kỷ Dậu(9), Canh Hợi(11), Tân Dậu(9), Nhâm Tuất(10), Quý Ngọ(6)
     * - Thiên Phúc: Giáp Dậu(9), Ất Thân(8), Bính Tý(0), Đinh Hợi(11), Mậu Mão(3), Kỷ Dần(2), Canh Ngọ(6), Tân Tỵ(5), Nhâm Ngọ(6), Quý Tỵ(5)
     */
    private static int[] getThienQuanThienPhuc(int yearStem) {
        int[] quan = {7, 4, 5, 2, 3, 9, 11, 9, 10, 6};
        int[] phuc = {9, 8, 0, 11, 3, 2, 6, 5, 6, 5};
        return new int[]{quan[yearStem], phuc[yearStem]};
    }

    private static String getMenhChu(int menhBranch) {
        // Tý: Tham Lang, Sửu Hợi: Cự Môn, Dần Tuất: Lộc Tồn, Mão Dậu: Văn Khúc, Thìn Thân: Liêm Trinh, Tỵ Mùi: Vũ Khúc, Ngọ: Phá Quân
        String[] chu = {
            "Tham Lang", "Cự Môn", "Lộc Tồn", "Văn Khúc",
            "Liêm Trinh", "Vũ Khúc", "Phá Quân", "Vũ Khúc",
            "Liêm Trinh", "Văn Khúc", "Lộc Tồn", "Cự Môn"
        };
        return chu[menhBranch];
    }

    private static String getThanChu(int yearBranch) {
        // Tý: Linh Tinh, Sửu Mùi: Thiên Tướng, Dần Thân: Thiên Lương, Mão Dậu: Thiên Đồng, Thìn Tuất: Văn Xương, Tỵ Hợi: Thiên Cơ, Ngọ: Hỏa Tinh
        String[] chu = {
            "Linh Tinh", "Thiên Tướng", "Thiên Lương", "Thiên Đồng",
            "Văn Xương", "Thiên Cơ", "Hỏa Tinh", "Thiên Tướng",
            "Thiên Lương", "Thiên Đồng", "Văn Xương", "Thiên Cơ"
        };
        return chu[yearBranch];
    }

    /**
     * Bảng 60 Hoa Giáp Nạp Âm Bản Mệnh chuẩn xác
     */
    public static String[] getNapAm60HoaGiap(int stem, int branch) {
        int idx = 0;
        for (int i = 0; i < 60; i++) {
            if (i % 10 == stem && i % 12 == branch) {
                idx = i;
                break;
            }
        }
        int pairIndex = idx / 2;
        String[][] table = {
            {"Hải Trung Kim (Vàng trong biển)", "KIM"},
            {"Lư Trung Hỏa (Lửa trong lò)", "HOA"},
            {"Đại Lâm Mộc (Gỗ rừng già)", "MOC"},
            {"Lộ Bàng Thổ (Đất ven đường)", "THO"},
            {"Kiếm Phong Kim (Vàng mũi kiếm)", "KIM"},
            {"Sơn Đầu Hỏa (Lửa trên núi)", "HOA"},
            {"Giản Hạ Thủy (Nước khe suối)", "THUY"},
            {"Thành Đầu Thổ (Đất tường thành)", "THO"},
            {"Bạch Lạp Kim (Vàng chân đèn)", "KIM"},
            {"Dương Liễu Mộc (Gỗ cây dương)", "MOC"},
            {"Tuyền Trung Thủy (Nước trong suối)", "THUY"},
            {"Ốc Thượng Thổ (Đất nóc nhà)", "THO"},
            {"Tích Lịch Hỏa (Lửa sấm sét)", "HOA"},
            {"Tùng Bách Mộc (Gỗ tùng bách)", "MOC"},
            {"Trường Lưu Thủy (Nước dòng lớn)", "THUY"},
            {"Sa Trung Kim (Vàng trong cát)", "KIM"},
            {"Sơn Hạ Hỏa (Lửa chân núi)", "HOA"},
            {"Bình Địa Mộc (Gỗ đồng bằng)", "MOC"},
            {"Bích Thượng Thổ (Đất tò vò)", "THO"},
            {"Kim Bạch Kim (Vàng pha bạc)", "KIM"},
            {"Phúc Đăng Hỏa (Lửa đèn chụp)", "HOA"},
            {"Thiên Hà Thủy (Nước ngân hà)", "THUY"},
            {"Đại Trạch Thổ (Đất đầm lớn)", "THO"},
            {"Thoa Xuyến Kim (Vàng trang sức)", "KIM"},
            {"Tang Đố Mộc (Gỗ cây dâu)", "MOC"},
            {"Đại Khê Thủy (Nước khe lớn)", "THUY"},
            {"Sa Trung Thổ (Đất pha cát)", "THO"},
            {"Thiên Thượng Hỏa (Lửa trên trời)", "HOA"},
            {"Thạch Lựu Mộc (Gỗ cây lựu)", "MOC"},
            {"Đại Hải Thủy (Nước biển lớn)", "THUY"}
        };
        return table[pairIndex];
    }

    private static String getMenhCucRelation(String menhEl, String cucEl) {
        if (menhEl.equals(cucEl)) return "Mệnh Cục Tỷ Hòa (Thuận lợi, tự chủ vững vàng)";
        Map<String, String> sinh = Map.of("KIM", "THUY", "THUY", "MOC", "MOC", "HOA", "HOA", "THO", "THO", "KIM");
        Map<String, String> khac = Map.of("KIM", "MOC", "MOC", "THO", "THO", "THUY", "THUY", "HOA", "HOA", "KIM");

        if (sinh.get(cucEl).equals(menhEl)) return "Cục Sinh Mệnh (Rất tốt: Hoàn cảnh nâng đỡ bản mệnh)";
        if (sinh.get(menhEl).equals(cucEl)) return "Mệnh Sinh Cục (Bình hòa: Tâm huyết cống hiến cho ngoại cảnh)";
        if (khac.get(menhEl).equals(cucEl)) return "Mệnh Khắc Cục (Chủ động chinh phục hoàn cảnh)";
        if (khac.get(cucEl).equals(menhEl)) return "Cục Khắc Mệnh (Rèn luyện bản lĩnh qua thử thách)";
        return "Mệnh Cục Tương Hòa";
    }

    /**
     * Cân Xương Tính Số Viên Thiên Cang chuẩn bảng 60 Hoa Giáp, 12 Tháng, 30 Ngày, 12 Giờ
     */
    private static String[] calculateCanLuong(int stem, int branch, int month, int day, int hour) {
        // Bảng cân lượng 60 Hoa Giáp chuẩn Viên Thiên Cang (đơn vị: chỉ, ví dụ 12 = 1 lượng 2 chỉ, 16 = 1 lượng 6 chỉ)
        // Thứ tự 0..59: Giáp Tý(0), Ất Sửu(1), Bính Dần(2) ... Bính Tý(12) ... Quý Hợi(59)
        int[] yearWeights60 = {
            12, 9,  6,  7,  12, 5,  9,  8,  7,  8,   // 0..9:   Giáp Tý .. Quý Dậu
            15, 9,  16, 8,  8,  19, 12, 6,  8,  7,   // 10..19: Giáp Tuất, Ất Hợi, Bính Tý(16), Đinh Sửu(8), Mậu Dần(8), Kỷ Mão(19), Canh Thìn(12), Tân Tỵ(6), Nhâm Ngọ(8), Quý Mùi(7)
            5,  15, 6,  16, 15, 7,  9,  12, 10, 7,   // 20..29: Giáp Thân .. Quý Tỵ
            15, 6,  5,  14, 14, 9,  7,  7,  9,  12,  // 30..39: Giáp Ngọ .. Quý Mão
            8,  7,  13, 5,  14, 5,  9,  17, 5,  7,   // 40..49: Giáp Thìn .. Quý Sửu
            12, 8,  8,  6,  19, 6,  8,  16, 10, 7    // 50..59: Giáp Dần .. Quý Hợi
        };
        int idx60 = 0;
        for (int i = 0; i < 60; i++) {
            if (i % 10 == stem && i % 12 == branch) {
                idx60 = i;
                break;
            }
        }
        // Trọng lượng 12 Tháng Âm lịch (Tháng 1..12):
        // Th1: 6, Th2: 7, Th3: 18, Th4: 9, Th5: 5, Th6: 16, Th7: 9, Th8: 15, Th9: 18, Th10: 8, Th11: 9, Th12: 5
        int[] monthWeights = {6, 7, 18, 9, 5, 16, 9, 15, 18, 8, 9, 5};
        // Trọng lượng 30 Ngày Âm lịch (Ngày 1..30):
        int[] dayWeights = {
            5,  10, 8,  15, 16, 15, 8,  16, 8,  16,
            9,  17, 8,  17, 10, 8,  9,  18, 5,  15,
            10, 9,  8,  9,  15, 18, 7,  8,  16, 6
        };
        // Trọng lượng 12 Giờ Địa Chi (Tý..Hợi):
        // Tý:16, Sửu:6, Dần:7, Mão:10, Thìn:9, Tỵ:16, Ngọ:10, Mùi:8, Thân:8, Dậu:9, Tuất:6, Hợi:6
        int[] hourWeights = {16, 6, 7, 10, 9, 16, 10, 8, 8, 9, 6, 6};

        int totalChi = yearWeights60[idx60]
                + monthWeights[Math.clamp(month - 1, 0, 11)]
                + dayWeights[Math.clamp(day - 1, 0, 29)]
                + hourWeights[Math.clamp(hour, 0, 11)];

        int luong = totalChi / 10;
        int chi = totalChi % 10;
        String weightStr = luong + " lượng " + chi + " chỉ";

        String poem;
        if (totalChi < 32) {
            poem = "Số này tiền vận lắm gian truân, tự lực vươn lên lập cơ đồ, hậu vận an nhàn phúc lộc bền.";
        } else if (totalChi < 42) {
            poem = "Tâm tính thông minh, chí khí cao xa, trung vận gặp thời phát đạt, công danh tài lộc hanh thông.";
        } else if (totalChi < 52) {
            poem = "Số có quý nhân phù trợ, tài năng xuất chúng, danh lộc song toàn, gia đạo hưng vượng.";
        } else {
            poem = "Phúc lộc trời ban, mệnh cách thanh cao, quyền quý vinh hiển, một đời phú quý hiển vinh.";
        }
        return new String[]{weightStr, poem};
    }

    public static String elementToVietnamese(String code) {
        return switch (code) {
            case "KIM" -> "Kim";
            case "MOC" -> "Mộc";
            case "THUY" -> "Thủy";
            case "HOA" -> "Hỏa";
            case "THO" -> "Thổ";
            default -> "Thổ";
        };
    }

    public static String brightnessToFull(String code) {
        return switch (code) {
            case "M" -> "Miếu Địa";
            case "V" -> "Vượng Địa";
            case "Đ" -> "Đắc Địa";
            case "B" -> "Bình Hòa";
            case "H" -> "Hãm Địa";
            default -> "";
        };
    }

    public static String formatPalaceTitle(String raw) {
        return switch (raw) {
            case "MỆNH" -> "Mệnh";
            case "PHỤ MẪU" -> "Phụ Mẫu";
            case "PHÚC ĐỨC" -> "Phúc Đức";
            case "ĐIỀN TRẠCH" -> "Điền Trạch";
            case "QUAN LỘC" -> "Quan Lộc";
            case "NÔ BỘC" -> "Nô Bộc";
            case "THIÊN DI" -> "Thiên Di";
            case "TẬT ÁCH" -> "Tật Ách";
            case "TÀI BẠCH" -> "Tài Bạch";
            case "TỬ TỨC" -> "Tử Tức";
            case "PHU THÊ" -> "Phu Thê";
            case "HUYNH ĐỆ" -> "Huynh Đệ";
            default -> raw;
        };
    }
}
