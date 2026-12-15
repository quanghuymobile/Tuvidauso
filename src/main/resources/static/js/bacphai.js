/**
 * Tử Vi Bắc Phái (Phi Tinh Tứ Hóa 3 Tầng) & Khâm Thiên Môn (Khâm Thiên Tứ Hóa)
 * Tách riêng hoàn toàn 2 trường phái, chuẩn học thuật:
 *  - TAB 1: Bắc Phái — Phi Tinh Tứ Hóa (Lương Phái):
 *      + 3 Tầng Thiên – Địa – Nhân: Bản Mệnh (12 cung), Đại Vận (chọn 12 đại vận), Lưu Niên (năm xem)
 *      + Bắn 4 mũi tên Phi Tinh SVG + Kỵ Xung đối cung
 *      + Tự động phát hiện cách cục Lương Phái: Song Kỵ Xung, Song Lộc, Lộc Phùng Xung Phá, Ngã Đắc / Tha Tổn
 *      + Chuyển Kỵ (Lạc Điểm Kỵ), Truy Lộc (Lộc Tùy Kỵ) & Bảng cung Phi Lộc/Kỵ tới Mệnh–Tài–Quan
 *  - TAB 2: Khâm Thiên Môn (Khâm Thiên Tứ Hóa):
 *      + Bàn 18 sao chuẩn Nam Tinh (♂) / Nữ Tinh (♀) theo Thái Minh Hoành (Tham Lang = Nữ Tinh)
 *      + Lai Nhân Cung (Dần–Hợi), Sinh Niên A–B–C–D, Ly Tâm (↓) & Hướng Tâm (→) Tự Hóa
 *      + Vẽ dây Pháp Tượng (Tự Hóa nối về Sinh Niên gốc) + Xâu Chuỗi Tự Hóa đồng loại
 *      + Lưỡng Nghi (A–D / B–C), Song/Tam Tượng, Hà Đồ 1–6 Cộng Tông chuẩn khoảng cách 1–6 & Ứng Kỳ Đại Vận / Lưu Niên
 */

(function () {
    const CORE_AUX_STARS = new Set(["Tả Phù", "Hữu Bật", "Văn Xương", "Văn Khúc"]);
    const NGA_CUNG_ORDERS = new Set([0, 2, 3, 4, 7, 8]); // Mệnh, Phúc, Điền, Quan, Tật, Tài

    // Nam Tinh (♂) / Nữ Tinh (♀) chuẩn Khâm Thiên Môn (Thái Minh Hoành)
    // Nam tinh: Thái Dương, Thiên Cơ, Thiên Đồng, Liêm Trinh, Thiên Lương, Tả Phù, Văn Xương, Tử Vi
    // Nữ tinh:  Thái Âm, Vũ Khúc, Cự Môn, Tham Lang, Phá Quân, Hữu Bật, Văn Khúc, Thiên Phủ
    const KT_STAR_GENDER = {
        "Thái Dương":  { code: "M", symbol: "♂", label: "Nam Tinh" },
        "Thiên Cơ":    { code: "M", symbol: "♂", label: "Nam Tinh" },
        "Thiên Đồng":  { code: "M", symbol: "♂", label: "Nam Tinh" },
        "Liêm Trinh":  { code: "M", symbol: "♂", label: "Nam Tinh" },
        "Thiên Lương": { code: "M", symbol: "♂", label: "Nam Tinh" },
        "Tả Phù":      { code: "M", symbol: "♂", label: "Nam Tinh" },
        "Văn Xương":   { code: "M", symbol: "♂", label: "Nam Tinh" },
        "Tử Vi":       { code: "M", symbol: "♂", label: "Nam Tinh (Đế)" },
        "Thái Âm":     { code: "F", symbol: "♀", label: "Nữ Tinh" },
        "Vũ Khúc":     { code: "F", symbol: "♀", label: "Nữ Tinh" },
        "Cự Môn":      { code: "F", symbol: "♀", label: "Nữ Tinh" },
        "Tham Lang":   { code: "F", symbol: "♀", label: "Nữ Tinh" },
        "Phá Quân":    { code: "F", symbol: "♀", label: "Nữ Tinh" },
        "Hữu Bật":     { code: "F", symbol: "♀", label: "Nữ Tinh" },
        "Văn Khúc":    { code: "F", symbol: "♀", label: "Nữ Tinh" },
        "Thiên Phủ":   { code: "F", symbol: "♀", label: "Nữ Tinh (Lệnh)" },
        "Thiên Tướng": { code: "N", symbol: "☯", label: "Trung Tính" },
        "Thất Sát":    { code: "N", symbol: "☯", label: "Trung Tính" }
    };

    const HOA_META = [
        { code: "A", name: "Hóa Lộc",   short: "Lộc",   color: "#34d399", badgeClass: "bp-badge-A", targetClass: "bp-target-A", meaning: "Tài lộc, duyên lành, cảm xúc tích cực và sự khởi phát." },
        { code: "B", name: "Hóa Quyền", short: "Quyền", color: "#fb923c", badgeClass: "bp-badge-B", targetClass: "bp-target-B", meaning: "Năng lực thực thi, chủ động, quyền uy và sức bứt phá." },
        { code: "C", name: "Hóa Khoa",  short: "Khoa",  color: "#38bdf8", badgeClass: "bp-badge-C", targetClass: "bp-target-C", meaning: "Quý nhân, danh tiếng, học thuật, hòa giải và bình ổn." },
        { code: "D", name: "Hóa Kỵ",    short: "Kỵ",    color: "#fb7185", badgeClass: "bp-badge-D", targetClass: "bp-target-D", meaning: "Chấp niệm, nợ duyên, thu liễm, kết quả cuối hoặc thử thách." }
    ];

    const TU_HOA_TABLES = {
        BAC_PHAI: {
            label: "Bắc Phái / Khâm Thiên Chuẩn (Toàn Thư)",
            map: {
                "Giáp": ["Liêm Trinh", "Phá Quân", "Vũ Khúc", "Thái Dương"],
                "Ất":   ["Thiên Cơ", "Thiên Lương", "Tử Vi", "Thái Âm"],
                "Bính": ["Thiên Đồng", "Thiên Cơ", "Văn Xương", "Liêm Trinh"],
                "Đinh": ["Thái Âm", "Thiên Đồng", "Thiên Cơ", "Cự Môn"],
                "Mậu":  ["Tham Lang", "Thái Âm", "Hữu Bật", "Thiên Cơ"],
                "Kỷ":   ["Vũ Khúc", "Tham Lang", "Thiên Lương", "Văn Khúc"],
                "Canh": ["Thái Dương", "Vũ Khúc", "Thái Âm", "Thiên Đồng"],
                "Tân":  ["Cự Môn", "Thái Dương", "Văn Khúc", "Văn Xương"],
                "Nhâm": ["Thiên Lương", "Tử Vi", "Tả Phù", "Vũ Khúc"],
                "Quý":  ["Phá Quân", "Cự Môn", "Thái Âm", "Tham Lang"]
            }
        },
        TRUNG_CHAU: {
            label: "Trung Châu Phái (Vương Đình Chi)",
            map: {
                "Giáp": ["Liêm Trinh", "Phá Quân", "Vũ Khúc", "Thái Dương"],
                "Ất":   ["Thiên Cơ", "Thiên Lương", "Tử Vi", "Thái Âm"],
                "Bính": ["Thiên Đồng", "Thiên Cơ", "Văn Xương", "Liêm Trinh"],
                "Đinh": ["Thái Âm", "Thiên Đồng", "Thiên Cơ", "Cự Môn"],
                "Mậu":  ["Tham Lang", "Thái Âm", "Hữu Bật", "Thiên Cơ"],
                "Kỷ":   ["Vũ Khúc", "Tham Lang", "Thiên Lương", "Văn Khúc"],
                "Canh": ["Thái Dương", "Vũ Khúc", "Thiên Phủ", "Thiên Đồng"],
                "Tân":  ["Cự Môn", "Thái Dương", "Văn Khúc", "Văn Xương"],
                "Nhâm": ["Thiên Lương", "Tử Vi", "Tả Phù", "Vũ Khúc"],
                "Quý":  ["Phá Quân", "Cự Môn", "Thái Âm", "Tham Lang"]
            }
        },
        VIETNAM: {
            label: "Tử Vi Việt Nam (Tân Biên)",
            map: {
                "Giáp": ["Liêm Trinh", "Phá Quân", "Vũ Khúc", "Thái Dương"],
                "Ất":   ["Thiên Cơ", "Thiên Lương", "Tử Vi", "Thái Âm"],
                "Bính": ["Thiên Đồng", "Thiên Cơ", "Văn Xương", "Liêm Trinh"],
                "Đinh": ["Thái Âm", "Thiên Đồng", "Thiên Cơ", "Cự Môn"],
                "Mậu":  ["Tham Lang", "Thái Âm", "Hữu Bật", "Thiên Cơ"],
                "Kỷ":   ["Vũ Khúc", "Tham Lang", "Thiên Lương", "Văn Khúc"],
                "Canh": ["Thái Dương", "Vũ Khúc", "Thiên Đồng", "Thái Âm"],
                "Tân":  ["Cự Môn", "Thái Dương", "Văn Khúc", "Văn Xương"],
                "Nhâm": ["Thiên Lương", "Tử Vi", "Thiên Phủ", "Vũ Khúc"],
                "Quý":  ["Phá Quân", "Cự Môn", "Thái Âm", "Tham Lang"]
            }
        }
    };

    const GRID_POS = {
        5:  { row: 1, col: 1 }, 6:  { row: 1, col: 2 }, 7:  { row: 1, col: 3 }, 8:  { row: 1, col: 4 },
        4:  { row: 2, col: 1 },                                                 9:  { row: 2, col: 4 },
        3:  { row: 3, col: 1 },                                                 10: { row: 3, col: 4 },
        2:  { row: 4, col: 1 }, 1:  { row: 4, col: 2 }, 0:  { row: 4, col: 3 }, 11: { row: 4, col: 4 }
    };

    const LAI_NHAN_MEANINGS = {
        0:  "Lai Nhân tại Mệnh (Ngã cung): Tự lập cánh sinh, vận mệnh do chính bản thân quyết định, mọi nhân duyên cát hung xoay quanh ý chí cá nhân.",
        1:  "Lai Nhân tại Phụ Mẫu (Tha cung): Nhân duyên gắn với cha mẹ, trưởng bối, cấp trên, cơ quan tổ chức hoặc văn bằng/giấy tờ.",
        2:  "Lai Nhân tại Phúc Đức (Ngã cung): Trọng đời sống tinh thần, phúc ấm tổ tiên, sở thích cá nhân và cách thụ hưởng cuộc sống.",
        3:  "Lai Nhân tại Điền Trạch (Ngã cung): Gắn sâu với gia đình, tổ nghiệp, bất động sản, môi trường sống và kho tích lũy tài sản.",
        4:  "Lai Nhân tại Quan Lộc (Ngã cung): Trọng tâm cuộc đời xoay quanh công danh, sự nghiệp, chuyên môn và địa vị nghề nghiệp.",
        5:  "Lai Nhân tại Nô Bộc (Tha cung): Duyên nghiệp gắn với bạn bè, đồng nghiệp, khách hàng, cộng sự và mạng lưới xã hội.",
        6:  "Lai Nhân tại Thiên Di (Tha cung): Hợp xuất ngoại, lập nghiệp phương xa; cơ hội lớn thường đến từ môi trường bên ngoài.",
        7:  "Lai Nhân tại Tật Ách (Ngã cung): Liên quan trực tiếp đến thể chất, tâm lý, nội lực bản thân và môi trường làm việc thực tế.",
        8:  "Lai Nhân tại Tài Bạch (Ngã cung): Trọng tâm đời người xoay quanh tài chính, dòng tiền, năng lực kiếm tiền và độc lập kinh tế.",
        9:  "Lai Nhân tại Tử Tức (Tha cung): Gắn với con cái, học trò, đối tác hợp tác, đầu tư chung hoặc đời sống tình cảm/đào hoa.",
        10: "Lai Nhân tại Phu Thê (Tha cung): Nhân duyên trọng yếu gắn liền với hôn nhân, bạn đời và mối quan hệ song hành.",
        11: "Lai Nhân tại Huynh Đệ (Tha cung): Gắn với anh chị em, mẹ, bạn thân, đội nhóm thân cận và quỹ tiền mặt lưu động."
    };

    // Chuẩn Hà Đồ 1–6 Cộng Tông: mỗi cặp đều cách đúng 5 bước nghịch (tổng 6 cung tính cả cung đầu):
    // palaceOrder: 0=Mệnh(1), 11=Huynh(2), 10=Phu(3), 9=Tử(4), 8=Tài(5), 7=Tật(6), 6=Di(7), 5=Nô(8), 4=Quan(9), 3=Điền(10), 2=Phúc(11), 1=Phụ(12)
    // => (o1 - o2) mod 12 == 5 cho MỌI cặp!
    const HADO_1_6_PAIRS = [
        { o1: 0,  o2: 7,  label: "1–6: Mệnh – Tật Ách",      note: "Thể & Dụng bản thân (ý chí & sức khỏe/nội tâm)" },
        { o1: 11, o2: 6,  label: "2–7: Huynh Đệ – Thiên Di", note: "Nội lực hậu phương & Không gian phát triển bên ngoài" },
        { o1: 10, o2: 5,  label: "3–8: Phu Thê – Nô Bộc",    note: "Hôn nhân song hành & Duyên giao tế xã hội" },
        { o1: 9,  o2: 4,  label: "4–9: Tử Tức – Quan Lộc",   note: "Đối tác hợp tác / con cái & Sự nghiệp công danh" },
        { o1: 8,  o2: 3,  label: "5–10: Tài Bạch – Điền Trạch", note: "Dòng tiền kiếm được & Kho tài sản tích lũy" },
        { o1: 7,  o2: 2,  label: "6–11: Tật Ách – Phúc Đức", note: "Tâm thân thực tại & Phúc khí tinh thần gốc rễ" },
        { o1: 6,  o2: 1,  label: "7–12: Thiên Di – Phụ Mẫu", note: "Hình ảnh ra ngoài xã hội & Trưởng bối / Văn thư" }
    ];

    const state = {
        chartData: null,
        tableKey: "BAC_PHAI",
        activeTab: "NAM_PHAI",   // "NAM_PHAI" | "PHI_TINH" | "KHAM_THIEN"
        phiLayer: "BAN_MENH",    // "BAN_MENH" | "DAI_VAN" | "LUU_NIEN"
        activeSourceBranch: 0,
        selectedDaiVanBranch: 0,
        ktFilter: "ALL",         // "ALL" | "A" | "B" | "C" | "D" | "AD" | "BC"
        model: null
    };

    document.addEventListener("DOMContentLoaded", () => {
        document.getElementById("bpTuHoaTableSelect")?.addEventListener("change", (e) => {
            state.tableKey = e.target.value || "BAC_PHAI";
            if (state.chartData) rebuildAll(state.chartData, state.activeSourceBranch);
        });

        document.getElementById("topTabNamPhai")?.addEventListener("click", () => switchTab("NAM_PHAI"));
        document.getElementById("topTabPhiTinh")?.addEventListener("click", () => switchTab("PHI_TINH"));
        document.getElementById("topTabKhamThien")?.addEventListener("click", () => switchTab("KHAM_THIEN"));

        document.querySelectorAll(".bp-layer-btn").forEach((btn) => {
            btn.addEventListener("click", () => {
                const layer = btn.getAttribute("data-phi-layer") || "BAN_MENH";
                setPhiLayer(layer);
            });
        });

        document.getElementById("bpDaiVanSelect")?.addEventListener("change", (e) => {
            const br = parseInt(e.target.value, 10);
            if (!isNaN(br)) {
                state.selectedDaiVanBranch = br;
                if (state.phiLayer === "DAI_VAN") renderActivePhiTinh();
            }
        });

        document.querySelectorAll(".kt-filter-btn").forEach((btn) => {
            btn.addEventListener("click", () => {
                state.ktFilter = btn.getAttribute("data-kt-filter") || "ALL";
                document.querySelectorAll(".kt-filter-btn").forEach((b) => {
                    b.classList.toggle("kt-filter-active", b === btn);
                });
                if (state.model) drawKtPhapTuongSvg();
            });
        });

        window.addEventListener("tuviChartRendered", (e) => {
            if (!e.detail) return;
            state.chartData = e.detail;
            const defaultBranch = e.detail.thienBan ? e.detail.thienBan.menhBranchIndex : 0;
            rebuildAll(e.detail, defaultBranch);
        });

        window.addEventListener("resize", () => {
            if (state.model) redrawActiveTabSvg();
        });

        if (typeof currentChartData !== "undefined" && currentChartData) {
            state.chartData = currentChartData;
            rebuildAll(currentChartData, currentChartData.thienBan?.menhBranchIndex ?? 0);
        }
    });

    function switchTab(tab) {
        state.activeTab = tab;
        const isNam = tab === "NAM_PHAI";
        const isPhi = tab === "PHI_TINH";
        const isKt = tab === "KHAM_THIEN";

        // Ẩn/hiện Nam Phái vs Bắc Phái để trang luôn gọn gàng, chỉ hiện 1 phái mỗi lúc
        document.getElementById("namPhaiChartSection")?.classList.toggle("hidden", !isNam);
        document.getElementById("interpretationSection")?.classList.toggle("hidden", !isNam);
        document.getElementById("bacPhaiSection")?.classList.toggle("hidden", isNam);

        document.getElementById("panelPhiTinh")?.classList.toggle("hidden", !isPhi);
        document.getElementById("panelKhamThien")?.classList.toggle("hidden", !isKt);

        document.getElementById("topTabNamPhai")?.classList.toggle("nam-tab-active", isNam);
        document.getElementById("topTabPhiTinh")?.classList.toggle("bp-tab-active", isPhi);
        document.getElementById("topTabKhamThien")?.classList.toggle("kt-tab-active", isKt);

        const heading = document.getElementById("bpSectionHeading");
        const subheading = document.getElementById("bpSectionSubheading");
        if (isPhi) {
            if (heading) heading.textContent = "BẮC PHÁI — PHI TINH TỨ HÓA (18 SAO)";
            if (subheading) subheading.textContent = "Bắn mũi tên Phi Tinh 3 tầng (Bản Mệnh • Đại Vận • Lưu Niên), Kỵ Xung, Chuyển Kỵ, Truy Lộc & Cách Cục Lương Phái.";
        } else if (isKt) {
            if (heading) heading.textContent = "KHÂM THIÊN MÔN — KHÂM THIÊN TỨ HÓA (18 SAO)";
            if (subheading) subheading.textContent = "Lai Nhân Cung, Nam/Nữ Tinh, Sinh Niên A–B–C–D, Ly Tâm / Hướng Tâm Tự Hóa, Pháp Tượng, Hà Đồ 1–6 & Ứng Kỳ.";
        }

        requestAnimationFrame(() => {
            if (isNam) {
                if (typeof drawSvgLinesAndBadges === "function" && typeof selectedBranchIndex !== "undefined") {
                    drawSvgLinesAndBadges(selectedBranchIndex);
                }
            } else if (state.model) {
                redrawActiveTabSvg();
            }
        });
    }

    function setPhiLayer(layer) {
        state.phiLayer = layer;
        document.querySelectorAll(".bp-layer-btn").forEach((b) => {
            b.classList.toggle("kt-filter-active", b.getAttribute("data-phi-layer") === layer);
        });
        const dvSel = document.getElementById("bpDaiVanSelect");
        if (dvSel) dvSel.classList.toggle("hidden", layer !== "DAI_VAN");
        if (state.model) renderActivePhiTinh();
    }

    function redrawActiveTabSvg() {
        if (state.activeTab === "PHI_TINH") {
            const activePhi = getActivePhiObject();
            if (activePhi) drawBpPhiTinhSvg(activePhi);
        } else {
            drawKtPhapTuongSvg();
        }
    }

    /* ==================== CORE MODEL BUILDER ==================== */
    function parseViewYearCanChi(viewYearCanChi) {
        // Ví dụ: "2026 (Bính Ngọ)" -> { year: "2026", stem: "Bính", branch: "Ngọ" }
        const m = String(viewYearCanChi || "").match(/(\d{4})\s*\(([^\s)]+)\s+([^\s)]+)\)/);
        if (m) return { year: m[1], stem: m[2], branch: m[3] };
        return { year: "2026", stem: "Bính", branch: "Ngọ" };
    }

    function buildModel(data, tableKey) {
        const table = TU_HOA_TABLES[tableKey] || TU_HOA_TABLES.BAC_PHAI;
        const yearStem = (data.thienBan?.yearCanChi || "").trim().split(/\s+/)[0] || "Giáp";
        const viewInfo = parseViewYearCanChi(data.thienBan?.viewYearCanChi);

        const starToBranch = {};
        const palaces18 = data.palaces.map((p) => {
            const majors = (p.majorStars || []).map((s) => ({
                name: s.name,
                element: s.element,
                isMajor: true,
                gender: KT_STAR_GENDER[s.name] || { code: "N", symbol: "☯", label: "Trung Tính" },
                sinhNienHoa: null,
                lyTamHoa: [],
                huongTamFromOpp: []
            }));
            const aux = (p.goodStars || [])
                .filter((s) => CORE_AUX_STARS.has(s.name))
                .map((s) => ({
                    name: s.name,
                    element: s.element,
                    isMajor: false,
                    gender: KT_STAR_GENDER[s.name] || { code: "N", symbol: "☯", label: "Trung Tính" },
                    sinhNienHoa: null,
                    lyTamHoa: [],
                    huongTamFromOpp: []
                }));
            const all18 = [...majors, ...aux];
            all18.forEach((st) => { starToBranch[st.name] = p.branchIndex; });
            return {
                branchIndex: p.branchIndex,
                branchName: p.branchName,
                palaceStem: p.palaceStem,
                palaceName: p.palaceName,
                palaceOrder: p.palaceOrder,
                isMenh: p.isMenh,
                isThan: p.isThan,
                isNgaCung: NGA_CUNG_ORDERS.has(p.palaceOrder),
                majorPeriodStart: p.majorPeriodStart,
                majorPeriodEnd: p.majorPeriodEnd,
                isCurrentMajorPeriod: p.isCurrentMajorPeriod,
                isCurrentYearLuuNien: p.isCurrentYearLuuNien,
                isCurrentYearTieuHan: p.isCurrentYearTieuHan,
                stars: all18,
                isLaiNhan: false,
                lyTamList: [],
                huongTamList: []
            };
        });

        let laiNhanPalace = palaces18.find((p) => p.branchIndex >= 2 && p.palaceStem === yearStem);
        if (!laiNhanPalace) laiNhanPalace = palaces18.find((p) => p.palaceStem === yearStem) || palaces18[0];
        if (laiNhanPalace) laiNhanPalace.isLaiNhan = true;

        const snStars = table.map[yearStem] || table.map["Giáp"];
        const sinhNien = snStars.map((starName, idx) => {
            const br = starToBranch[starName];
            const meta = HOA_META[idx];
            let starObj = null;
            if (br !== undefined && palaces18[br]) {
                starObj = palaces18[br].stars.find((s) => s.name === starName) || null;
                if (starObj) starObj.sinhNienHoa = meta.code;
            }
            return {
                ...meta,
                starName,
                gender: starObj?.gender || KT_STAR_GENDER[starName] || { code: "N", symbol: "☯", label: "Trung Tính" },
                branchIndex: br,
                palace: br !== undefined ? palaces18[br] : null
            };
        });

        const allTuHoaEvents = [];
        palaces18.forEach((p) => {
            const targets = table.map[p.palaceStem];
            if (!targets) return;
            const oppBranch = (p.branchIndex + 6) % 12;
            targets.forEach((starName, idx) => {
                const targetBr = starToBranch[starName];
                const meta = HOA_META[idx];
                if (targetBr === p.branchIndex) {
                    p.lyTamList.push({ code: meta.code, starName });
                    const stObj = p.stars.find((s) => s.name === starName);
                    if (stObj) stObj.lyTamHoa.push(meta.code);
                    allTuHoaEvents.push({
                        type: "LY_TAM",
                        branchIndex: p.branchIndex,
                        palace: p,
                        oppPalace: palaces18[oppBranch],
                        code: meta.code,
                        hoaName: meta.name,
                        starName,
                        gender: stObj?.gender || KT_STAR_GENDER[starName],
                        sameAsSinhNien: stObj?.sinhNienHoa === meta.code,
                        sinhNienOnStar: stObj?.sinhNienHoa || null
                    });
                } else if (targetBr === oppBranch) {
                    p.huongTamList.push({ code: meta.code, starName, oppBranch });
                    const oppSt = palaces18[oppBranch].stars.find((s) => s.name === starName);
                    if (oppSt) oppSt.huongTamFromOpp.push(meta.code);
                    allTuHoaEvents.push({
                        type: "HUONG_TAM",
                        branchIndex: p.branchIndex,
                        palace: p,
                        oppPalace: palaces18[oppBranch],
                        code: meta.code,
                        hoaName: meta.name,
                        starName,
                        gender: oppSt?.gender || KT_STAR_GENDER[starName],
                        sameAsSinhNien: oppSt?.sinhNienHoa === meta.code,
                        sinhNienOnStar: oppSt?.sinhNienHoa || null
                    });
                }
            });
        });

        const currentDaiVan = palaces18.find((p) => p.isCurrentMajorPeriod) || palaces18[0];
        const luuNienPalace = palaces18.find((p) => p.isCurrentYearLuuNien)
            || palaces18.find((p) => p.branchName === viewInfo.branch)
            || palaces18[0];

        return {
            tableKey,
            tableLabel: table.label,
            tableMap: table.map,
            yearStem,
            viewInfo,
            thienBan: data.thienBan,
            palaces: palaces18,
            starToBranch,
            laiNhanPalace,
            sinhNien,
            allTuHoaEvents,
            currentDaiVan,
            luuNienPalace
        };
    }

    function rebuildAll(data, sourceBranch) {
        const model = buildModel(data, state.tableKey);
        state.model = model;
        state.activeSourceBranch = (sourceBranch !== null && sourceBranch !== undefined)
            ? sourceBranch
            : (data.thienBan?.menhBranchIndex ?? 0);
        state.selectedDaiVanBranch = model.currentDaiVan ? model.currentDaiVan.branchIndex : 0;

        populateDaiVanSelector(model);
        renderPhiTinhQuickBar(model);
        renderPhiTinhGrid(model);
        renderPhiTinhSidePanels(model);
        renderActivePhiTinh();

        renderKtGrid(model);
        renderKtPanels(model);
        if (state.activeTab === "KHAM_THIEN") {
            requestAnimationFrame(() => drawKtPhapTuongSvg());
        }
    }

    function populateDaiVanSelector(model) {
        const sel = document.getElementById("bpDaiVanSelect");
        if (!sel) return;
        const ordered = [...model.palaces].sort((a, b) => a.majorPeriodStart - b.majorPeriodStart);
        sel.innerHTML = ordered.map((p) => `
            <option value="${p.branchIndex}" ${p.branchIndex === state.selectedDaiVanBranch ? "selected" : ""}>
                ĐV ${p.majorPeriodStart}–${p.majorPeriodEnd}t: ${p.palaceName} (Can ${p.palaceStem})${p.isCurrentMajorPeriod ? " ★ Hiện tại" : ""}
            </option>
        `).join("");
    }

    /* ========================================================================
     * TAB 1: BẮC PHÁI — PHI TINH TỨ HÓA 3 TẦNG (BẢN MỆNH / ĐẠI VẬN / LƯU NIÊN)
     * ======================================================================== */
    function computePhiTinh(model, sourceBranch, overrideStem, layerPrefix, layerTitle) {
        const src = model.palaces[sourceBranch];
        if (!src) return null;
        const stem = overrideStem || src.palaceStem;
        const targets = model.tableMap[stem] || [];
        const flights = targets.map((starName, idx) => {
            const meta = HOA_META[idx];
            const targetBranch = model.starToBranch[starName];
            const targetPalace = targetBranch !== undefined ? model.palaces[targetBranch] : null;
            const xungBranch = targetBranch !== undefined ? (targetBranch + 6) % 12 : null;
            const xungPalace = xungBranch !== null ? model.palaces[xungBranch] : null;
            const targetStarObj = targetPalace?.stars.find((s) => s.name === starName);
            return {
                ...meta,
                prefixShort: (layerPrefix ? `${layerPrefix}.` : "") + meta.short,
                starName,
                targetBranch,
                targetPalace,
                xungBranch,
                xungPalace,
                isTuHoa: targetBranch === sourceBranch,
                isChieuDoi: targetBranch === (sourceBranch + 6) % 12,
                sinhNienOnStar: targetStarObj?.sinhNienHoa || null
            };
        });

        const kyFlight = flights[3];
        let chuyenKy = null;
        if (kyFlight?.targetPalace) {
            const kyRecv = kyFlight.targetPalace;
            const nextKyStar = (model.tableMap[kyRecv.palaceStem] || [])[3];
            const nextKyBr = model.starToBranch[nextKyStar];
            chuyenKy = {
                fromPalace: kyRecv,
                starName: nextKyStar,
                toPalace: nextKyBr !== undefined ? model.palaces[nextKyBr] : null,
                xungPalace: nextKyBr !== undefined ? model.palaces[(nextKyBr + 6) % 12] : null
            };
        }

        const locFlight = flights[0];
        let truyLoc = null;
        if (locFlight?.targetPalace) {
            const locRecv = locFlight.targetPalace;
            const locToKyStar = (model.tableMap[locRecv.palaceStem] || [])[3];
            const locToKyBr = model.starToBranch[locToKyStar];
            truyLoc = {
                fromPalace: locRecv,
                starName: locToKyStar,
                toPalace: locToKyBr !== undefined ? model.palaces[locToKyBr] : null
            };
        }

        // Phát hiện Cách Cục Phi Tinh chuẩn Lương Phái
        const patterns = detectPhiTinhPatterns(model, src, flights);

        return { source: src, stem, layerPrefix, layerTitle, flights, chuyenKy, truyLoc, patterns };
    }

    function detectPhiTinhPatterns(model, src, flights) {
        const pats = [];
        const [fA, fB, fC, fD] = flights;
        const snLocBr = model.sinhNien[0]?.branchIndex;
        const snKyBr = model.sinhNien[3]?.branchIndex;

        if (fA?.targetBranch === snLocBr) {
            pats.push({ type: "GOOD", label: "✦ Song Lộc Hội Tụ", desc: `Lộc nhập đúng cung ${fA.targetPalace.palaceName} đã có Sinh Niên Lộc — tăng cường mạnh tài vận & cơ hội.` });
        }
        if (fD?.targetBranch === snKyBr) {
            pats.push({ type: "WARN", label: "⚠ Song Kỵ Xung Đối Cung", desc: `Kỵ nhập ${fD.targetPalace.palaceName} gặp sẵn Sinh Niên Kỵ tạo Song Kỵ xung mạnh sang ${fD.xungPalace?.palaceName || "đối cung"}!` });
        }
        if (fD?.xungBranch === snLocBr) {
            pats.push({ type: "WARN", label: "⚠ Lộc Phùng Xung Phá", desc: `Kỵ xung thẳng vào cung ${fD.xungPalace?.palaceName} đang chứa Sinh Niên Lộc — dễ hao hụt hoặc trục trặc tài lộc.` });
        }
        if ((fB?.sinhNienOnStar === "C") || (fC?.sinhNienOnStar === "B")) {
            pats.push({ type: "GOOD", label: "✦ Quyền Khoa Hội Tụ", desc: "Quyền và Khoa giao hội tạo danh tiếng, chuyên môn và sức ảnh hưởng vững." });
        }
        if (fA?.targetPalace && fD?.targetPalace) {
            if (fA.targetPalace.isNgaCung && fD.targetPalace.isNgaCung) {
                pats.push({ type: "GOOD", label: "✦ Lộc Kỵ Đều Nhập Ngã Cung (Đắc)", desc: "Cả Lộc lẫn Kỵ đều quy về Ngã Cung — làm được giữ được, tự chủ thành quả." });
            } else if (!fD.targetPalace.isNgaCung) {
                pats.push({ type: "INFO", label: "ℹ Kỵ Nhập Tha Cung", desc: `Kỵ nhập ${fD.targetPalace.palaceName} (Tha cung) — dễ vướng bận hoặc chịu áp lực từ đối tượng bên ngoài.` });
            }
        }
        return pats;
    }

    function getActivePhiObject() {
        const model = state.model;
        if (!model) return null;
        if (state.phiLayer === "DAI_VAN") {
            const dv = model.palaces[state.selectedDaiVanBranch] || model.currentDaiVan;
            return computePhiTinh(model, dv.branchIndex, dv.palaceStem, "ĐV", `Đại Vận ${dv.majorPeriodStart}–${dv.majorPeriodEnd}t (${dv.palaceName})`);
        }
        if (state.phiLayer === "LUU_NIEN") {
            const ln = model.luuNienPalace;
            return computePhiTinh(model, ln.branchIndex, model.viewInfo.stem, "LN", `Lưu Niên ${model.viewInfo.year} (${model.viewInfo.stem} ${model.viewInfo.branch} • ${ln.palaceName})`);
        }
        const p = model.palaces[state.activeSourceBranch] || model.palaces[0];
        return computePhiTinh(model, p.branchIndex, p.palaceStem, "", `Cung ${p.palaceName} (${p.palaceStem} ${p.branchName})`);
    }

    function renderPhiTinhQuickBar(model) {
        const bar = document.getElementById("bpQuickPalaceBar");
        if (!bar) return;
        const ordered = [...model.palaces].sort((a, b) => a.palaceOrder - b.palaceOrder);
        bar.innerHTML = ordered.map((p) => `
            <button type="button" data-bp-branch="${p.branchIndex}"
                    class="bp-quick-btn px-2.5 py-1.5 rounded-lg text-[11px] font-semibold border border-slate-700/80 bg-obsidian/80 text-slate-300 hover:border-violet-400/60 hover:text-violet-200 transition">
                ${p.palaceName} <span class="opacity-65">(${p.palaceStem})</span>
            </button>
        `).join("");

        bar.querySelectorAll(".bp-quick-btn").forEach((btn) => {
            btn.addEventListener("click", () => {
                const br = parseInt(btn.getAttribute("data-bp-branch"), 10);
                if (!isNaN(br)) {
                    state.activeSourceBranch = br;
                    if (state.phiLayer !== "BAN_MENH") {
                        setPhiLayer("BAN_MENH");
                    } else {
                        renderActivePhiTinh();
                    }
                }
            });
        });
    }

    function renderPhiTinhGrid(model) {
        const grid = document.getElementById("bpGrid");
        const svg = document.getElementById("bpSvgOverlay");
        if (!grid || !svg) return;

        Array.from(grid.children).forEach((ch) => { if (ch.id !== "bpSvgOverlay") ch.remove(); });

        model.palaces.forEach((p) => {
            const pos = GRID_POS[p.branchIndex];
            const cell = document.createElement("div");
            cell.id = `bp-cell-${p.branchIndex}`;
            cell.className = "bp-cell";
            cell.dataset.branch = p.branchIndex;
            cell.style.gridRow = pos.row;
            cell.style.gridColumn = pos.col;
            cell.innerHTML = buildPhiTinhCellHtml(p);
            cell.addEventListener("click", () => {
                state.activeSourceBranch = p.branchIndex;
                if (state.phiLayer !== "BAN_MENH") {
                    setPhiLayer("BAN_MENH");
                } else {
                    renderActivePhiTinh();
                }
            });
            grid.appendChild(cell);
        });

        const center = document.createElement("div");
        center.id = "bpCenterPanel";
        center.className = "bp-center p-4 flex flex-col justify-between";
        center.innerHTML = buildPhiTinhCenterHtml(model);
        grid.appendChild(center);
        grid.appendChild(svg);
    }

    function buildPhiTinhCellHtml(p) {
        const starsHtml = p.stars.length === 0
            ? `<div class="text-center py-2 text-[11px] italic text-slate-500">Vô Chính Diệu</div>`
            : p.stars.map((s) => {
                const meta = s.sinhNienHoa ? HOA_META.find((m) => m.code === s.sinhNienHoa) : null;
                const snBadge = meta ? `<span class="bp-badge ${meta.badgeClass}">${meta.short}</span>` : "";
                return `
                    <div class="flex items-center justify-between gap-1 py-0.5">
                        <span class="${s.isMajor ? "text-[13px] font-extrabold" : "text-[11.5px] font-semibold opacity-90"} star-${s.element} truncate">
                            ${s.isMajor ? "" : "◦ "}${s.name}
                        </span>
                        <span class="flex items-center gap-0.5 shrink-0">${snBadge}</span>
                    </div>
                `;
            }).join("");

        const dvLnTag = [
            p.isCurrentMajorPeriod ? `<span class="px-1 rounded bg-amber-500/25 text-amber-200 text-[9px] font-bold">ĐV</span>` : "",
            p.isCurrentYearLuuNien ? `<span class="px-1 rounded bg-sky-500/25 text-sky-200 text-[9px] font-bold">LN</span>` : ""
        ].join("");

        return `
            <div>
                <div class="flex items-center justify-between gap-1 pb-1.5 border-b border-slate-800/80">
                    <span class="text-[11px] font-extrabold text-violet-300 whitespace-nowrap">${p.palaceStem} ${p.branchName}</span>
                    <div class="flex items-center gap-1">
                        <span class="text-[11.5px] font-extrabold tracking-wide ${p.isMenh ? "text-gold-300" : "text-slate-100"}">${p.palaceName}</span>
                        ${dvLnTag}
                    </div>
                    <span class="text-[10px] font-bold ${p.isCurrentMajorPeriod ? "text-amber-300" : "text-slate-400"}">${p.majorPeriodStart}t</span>
                </div>
                <div class="mt-1.5 space-y-0.5">${starsHtml}</div>
            </div>
            <div class="mt-2 pt-1 border-t border-slate-800/70 flex items-center justify-between gap-1 text-[10px]">
                <span class="text-[9.5px] ${p.isNgaCung ? "text-emerald-400/80" : "text-slate-400"} font-semibold">${p.isNgaCung ? "Ngã cung" : "Tha cung"}</span>
                <div class="bp-phi-recv-tags flex items-center gap-0.5" data-recv-branch="${p.branchIndex}"></div>
            </div>
        `;
    }

    function buildPhiTinhCenterHtml(model) {
        const tb = model.thienBan;
        const snPills = model.sinhNien.map((item) => `
            <div class="flex items-center justify-between gap-1.5 px-2 py-1 rounded-lg bg-obsidian/75 border border-slate-800 text-[11px]">
                <span class="bp-badge ${item.badgeClass}">${item.short}</span>
                <span class="font-bold text-slate-200 truncate">${item.starName}</span>
                <span class="text-slate-400 text-[10.5px] whitespace-nowrap">${item.palace ? item.palace.palaceName : "—"}</span>
            </div>
        `).join("");

        return `
            <div class="text-center border-b border-violet-500/25 pb-2.5">
                <div class="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full bg-violet-500/15 border border-violet-400/40 text-violet-200 text-[10px] font-bold uppercase tracking-widest mb-1">
                    BẮC PHÁI PHI TINH 3 TẦNG • 18 SAO
                </div>
                <div class="font-serif text-lg font-extrabold text-violet-200">${escapeHtmlBp(tb.fullName)}</div>
                <div class="text-[11px] text-slate-300 mt-0.5">
                    Can Năm: <strong class="text-amber-300">${tb.yearCanChi}</strong> • ĐV: <strong class="text-emerald-300">${tb.currentMajorPeriodRange}</strong> • LN: <strong class="text-sky-300">${tb.viewYearCanChi}</strong>
                </div>
            </div>

            <div class="my-2.5 space-y-1.5">
                <div class="text-[10px] uppercase tracking-wider text-slate-400 font-bold text-center">Sinh Niên Tứ Hóa (${model.yearStem})</div>
                <div class="grid grid-cols-2 gap-1.5">${snPills}</div>
            </div>

            <div id="bpCenterActiveSummary" class="p-2.5 rounded-xl bg-violet-950/35 border border-violet-400/35 text-[11px] text-slate-200 leading-snug text-center">
                Bấm vào bất kỳ cung nào hoặc chuyển tầng Đại Vận / Lưu Niên để bắn mũi tên Phi Tinh.
            </div>
        `;
    }

    function renderActivePhiTinh() {
        const phi = getActivePhiObject();
        if (!phi) return;
        const srcBranch = phi.source.branchIndex;

        for (let b = 0; b < 12; b++) {
            const cell = document.getElementById(`bp-cell-${b}`);
            if (cell) cell.classList.remove("bp-source", "bp-target-A", "bp-target-B", "bp-target-C", "bp-target-D", "bp-target-DX");
            const recvBox = document.querySelector(`.bp-phi-recv-tags[data-recv-branch="${b}"]`);
            if (recvBox) recvBox.innerHTML = "";
        }

        document.getElementById(`bp-cell-${srcBranch}`)?.classList.add("bp-source");

        phi.flights.forEach((f) => {
            if (f.targetBranch === undefined) return;
            if (f.targetBranch !== srcBranch) {
                document.getElementById(`bp-cell-${f.targetBranch}`)?.classList.add(f.targetClass);
            }
            const recvBox = document.querySelector(`.bp-phi-recv-tags[data-recv-branch="${f.targetBranch}"]`);
            if (recvBox) {
                recvBox.innerHTML += `<span class="bp-badge ${f.badgeClass}" style="padding:0 4px;font-size:9px;">+${f.prefixShort}</span>`;
            }
        });

        const kyFlight = phi.flights[3];
        if (kyFlight && kyFlight.xungBranch !== null && kyFlight.xungBranch !== srcBranch) {
            document.getElementById(`bp-cell-${kyFlight.xungBranch}`)?.classList.add("bp-target-DX");
            const xBox = document.querySelector(`.bp-phi-recv-tags[data-recv-branch="${kyFlight.xungBranch}"]`);
            if (xBox) xBox.innerHTML += `<span class="px-1 rounded bg-rose-500/25 border border-rose-400/70 text-rose-200 text-[8.5px] font-extrabold">XUNG</span>`;
        }

        document.querySelectorAll(".bp-quick-btn").forEach((btn) => {
            const br = parseInt(btn.getAttribute("data-bp-branch"), 10);
            const isAct = state.phiLayer === "BAN_MENH" && br === srcBranch;
            btn.classList.toggle("bg-violet-500/30", isAct);
            btn.classList.toggle("border-violet-400", isAct);
            btn.classList.toggle("text-violet-100", isAct);
        });

        const centerBox = document.getElementById("bpCenterActiveSummary");
        if (centerBox) {
            centerBox.innerHTML = `
                Phi Tinh <strong class="text-violet-300">${phi.layerTitle}</strong> (Can <strong>${phi.stem}</strong>) •
                Lộc nhập <strong class="text-emerald-300">${phi.flights[0]?.targetPalace?.palaceName || "—"}</strong> •
                Kỵ nhập <strong class="text-rose-300">${kyFlight?.targetPalace?.palaceName || "—"}</strong> (xung <strong class="text-rose-200">${kyFlight?.xungPalace?.palaceName || "—"}</strong>)
            `;
        }

        renderPhiTinhDetails(phi);
        renderPhiTinhScoreCard(state.model, phi);
        if (state.activeTab === "PHI_TINH") {
            requestAnimationFrame(() => drawBpPhiTinhSvg(phi));
        }
    }

    function drawBpPhiTinhSvg(phi) {
        const grid = document.getElementById("bpGrid");
        const svg = document.getElementById("bpSvgOverlay");
        if (!grid || !svg || !phi) return;

        const gridRect = grid.getBoundingClientRect();
        if (gridRect.width === 0 || gridRect.height === 0) return;

        const srcBranch = phi.source.branchIndex;
        const anchor = (br) => getInnerAnchor("bp-cell", br, gridRect);
        const cx = gridRect.width / 2;
        const cy = gridRect.height / 2;
        const pSrc = anchor(srcBranch);

        let defs = `<defs>`;
        HOA_META.forEach((m) => {
            defs += `<marker id="bp-arrow-${m.code}" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6.5" markerHeight="6.5" orient="auto-start-reverse"><path d="M 0 1.5 L 10 5 L 0 8.5 z" fill="${m.color}" /></marker>`;
        });
        defs += `<marker id="bp-arrow-XUNG" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse"><path d="M 0 1.5 L 10 5 L 0 8.5 z" fill="#f43f5e" /></marker></defs>`;

        let paths = "";
        const curveOffsets = [-26, -9, 9, 26];

        phi.flights.forEach((f, idx) => {
            if (f.targetBranch === undefined || f.targetBranch === srcBranch) return;
            const pDst = anchor(f.targetBranch);
            const midX = (pSrc.x + pDst.x) / 2;
            const midY = (pSrc.y + pDst.y) / 2;
            const dx = pDst.x - pSrc.x;
            const dy = pDst.y - pSrc.y;
            const len = Math.hypot(dx, dy) || 1;
            const ctrlX = midX + (cx - midX) * 0.22 + (-dy / len) * curveOffsets[idx];
            const ctrlY = midY + (cy - midY) * 0.22 + (dx / len) * curveOffsets[idx];

            const t = 0.62;
            const lx = (1 - t) * (1 - t) * pSrc.x + 2 * (1 - t) * t * ctrlX + t * t * pDst.x;
            const ly = (1 - t) * (1 - t) * pSrc.y + 2 * (1 - t) * t * ctrlY + t * t * pDst.y;
            const pillW = f.prefixShort.length > 5 ? 42 : 34;

            paths += `
                <path d="M ${pSrc.x.toFixed(1)} ${pSrc.y.toFixed(1)} Q ${ctrlX.toFixed(1)} ${ctrlY.toFixed(1)} ${pDst.x.toFixed(1)} ${pDst.y.toFixed(1)}"
                      fill="none" stroke="${f.color}" stroke-width="${f.code === "D" ? "2.4" : "2"}"
                      stroke-dasharray="7 4" stroke-opacity="0.9"
                      marker-end="url(#bp-arrow-${f.code})" class="bp-arrow-path" />
                <g transform="translate(${lx.toFixed(1)}, ${ly.toFixed(1)})">
                    <rect x="${-pillW / 2}" y="-8.5" width="${pillW}" height="17" rx="8.5" class="bp-svg-pill-bg" stroke="${f.color}" stroke-width="1.3" />
                    <text y="3" text-anchor="middle" fill="${f.color}" font-size="8.5" font-weight="800">${f.prefixShort}</text>
                </g>
            `;
        });

        const kyFlight = phi.flights[3];
        if (kyFlight && kyFlight.targetBranch !== undefined && kyFlight.xungBranch !== null) {
            const pKy = anchor(kyFlight.targetBranch);
            const pXung = anchor(kyFlight.xungBranch);
            paths += `<line x1="${pKy.x.toFixed(1)}" y1="${pKy.y.toFixed(1)}" x2="${pXung.x.toFixed(1)}" y2="${pXung.y.toFixed(1)}" stroke="#f43f5e" stroke-width="1.6" stroke-dasharray="4 5" stroke-opacity="0.72" marker-end="url(#bp-arrow-XUNG)" class="bp-arrow-xung" />`;
        }

        paths += `<circle cx="${pSrc.x.toFixed(1)}" cy="${pSrc.y.toFixed(1)}" r="5" fill="#c084fc" stroke="#ffffff" stroke-width="1.5" />`;
        svg.setAttribute("viewBox", `0 0 ${gridRect.width} ${gridRect.height}`);
        svg.innerHTML = defs + paths;
    }

    function renderPhiTinhDetails(phi) {
        const src = phi.source;
        const titleEl = document.getElementById("bpPhiTinhTitle");
        const subEl = document.getElementById("bpPhiTinhSubtitle");
        const stemBadge = document.getElementById("bpPhiTinhStemBadge");
        const patEl = document.getElementById("bpPhiTinhPatterns");
        const cardsEl = document.getElementById("bpPhiTinhCards");
        const chainEl = document.getElementById("bpChainBox");
        const narrEl = document.getElementById("bpPhiTinhNarrative");

        if (titleEl) titleEl.textContent = `Phi Tinh ${phi.layerTitle}`;
        if (subEl) subEl.textContent = `${src.isNgaCung ? "Thuộc Ngã Cung" : "Thuộc Tha Cung"} • Can phát hóa: ${phi.stem} • Đại vận ${src.majorPeriodStart}–${src.majorPeriodEnd} tuổi`;
        if (stemBadge) stemBadge.textContent = `Can ${phi.stem} Phi Hóa`;

        if (patEl) {
            patEl.innerHTML = phi.patterns.map((p) => {
                const cls = p.type === "GOOD"
                    ? "bg-emerald-500/15 border-emerald-400/50 text-emerald-200"
                    : p.type === "WARN"
                        ? "bg-rose-500/20 border-rose-400/60 text-rose-200"
                        : "bg-amber-500/15 border-amber-400/45 text-amber-200";
                return `<span class="px-2.5 py-1 rounded-full text-[11px] font-bold border ${cls}" title="${escapeHtmlBp(p.desc)}">${p.label}</span>`;
            }).join("");
        }

        if (cardsEl) {
            cardsEl.innerHTML = phi.flights.map((f) => {
                const recv = f.targetPalace;
                const xung = f.xungPalace;
                const tag = f.isTuHoa
                    ? `<span class="bp-self-lytam">Tự Hóa ${f.short}</span>`
                    : f.isChieuDoi
                        ? `<span class="bp-self-huongtam">Chiếu Đối Cung</span>`
                        : `<span class="text-[10px] px-1.5 py-0.5 rounded bg-slate-800 text-slate-300">${recv?.isNgaCung ? "Nhập Ngã Cung" : "Nhập Tha Cung"}</span>`;
                return `
                    <div class="p-3 rounded-xl bg-slate-950/90 border border-slate-800 space-y-1.5">
                        <div class="flex items-center justify-between gap-1.5">
                            <span class="bp-badge ${f.badgeClass}">${f.prefixShort}</span>
                            ${tag}
                        </div>
                        <div class="text-xs text-slate-200">
                            Sao <strong class="text-white">${f.starName}</strong> tại cung
                            <strong class="text-violet-300">${recv ? recv.palaceName : "—"}</strong>
                            ${recv ? `<span class="text-slate-400">(${recv.palaceStem} ${recv.branchName})</span>` : ""}
                        </div>
                        <div class="text-[11px] text-slate-400">
                            ${f.code === "D" ? "⚠ Kỵ xung cung: " : "Chiếu đối cung: "}
                            <strong class="${f.code === "D" ? "text-rose-300" : "text-slate-300"}">${xung ? xung.palaceName : "—"}</strong>
                        </div>
                    </div>
                `;
            }).join("");
        }

        if (chainEl) {
            const ck = phi.chuyenKy;
            const tl = phi.truyLoc;
            const kyRecvName = phi.flights[3]?.targetPalace?.palaceName || "—";
            const locRecvName = phi.flights[0]?.targetPalace?.palaceName || "—";
            chainEl.innerHTML = `
                <div class="font-bold text-fuchsia-300 uppercase tracking-wider text-[11px] mb-1">
                    🔀 Chuyển Kỵ (Lạc Điểm Kỵ) &amp; Truy Lộc (Lộc Tùy Kỵ Tẩu)
                </div>
                <div class="text-slate-200">
                    • <strong>Chuyển Kỵ:</strong>
                    <span class="text-violet-300 font-semibold">${phi.layerTitle}</span>
                    → <span class="text-rose-300 font-bold">Kỵ</span> nhập <strong>${kyRecvName}</strong>
                    ${ck?.toPalace ? `→ Can <strong>${ck.fromPalace.palaceStem}</strong> chuyển Kỵ sang <strong class="text-rose-300">${ck.toPalace.palaceName}</strong> (${ck.starName}), xung <strong class="text-amber-300">${ck.xungPalace?.palaceName || "—"}</strong>.` : "."}
                </div>
                <div class="text-slate-200">
                    • <strong>Truy Lộc:</strong>
                    <span class="text-violet-300 font-semibold">${phi.layerTitle}</span>
                    → <span class="text-emerald-300 font-bold">Lộc</span> nhập <strong>${locRecvName}</strong>
                    ${tl?.toPalace ? `→ Can <strong>${tl.fromPalace.palaceStem}</strong> hóa Kỵ về <strong class="text-emerald-300">${tl.toPalace.palaceName}</strong> (${tl.starName}) — nơi tài lộc/thành quả cuối cùng quy tụ.` : "."}
                </div>
            `;
        }

        if (narrEl) {
            const bullets = phi.patterns.map((p) => `<strong>${p.label}:</strong> ${p.desc}`);
            const [fA, fB, fC, fD] = phi.flights;
            if (fA?.targetPalace) {
                bullets.push(fA.isTuHoa
                    ? `<strong>Tự Hóa Lộc:</strong> Tự sinh cơ hội và lạc quan nhưng dễ tiêu tán nhanh nếu không giữ kỷ luật tích lũy.`
                    : `<strong>${fA.prefixShort} nhập ${fA.targetPalace.palaceName}:</strong> Tài lộc, nhân duyên và cơ hội chảy ${fA.targetPalace.isNgaCung ? "về Ngã Cung (thu lợi cho bản thân)" : "sang Tha Cung (trao duyên/chi ra bên ngoài)"}.`);
            }
            if (fB?.targetPalace && fC?.targetPalace) {
                bullets.push(`<strong>${fB.prefixShort} nhập ${fB.targetPalace.palaceName} — ${fC.prefixShort} nhập ${fC.targetPalace.palaceName}:</strong> Năng lực hành động tập trung vào <strong>${fB.targetPalace.palaceName}</strong>, đồng thời có quý nhân & sự hanh thông hỗ trợ tại <strong>${fC.targetPalace.palaceName}</strong>.`);
            }
            if (fD?.targetPalace) {
                const xungName = fD.xungPalace?.palaceName || "đối cung";
                bullets.push(fD.isTuHoa
                    ? `<strong>Tự Hóa Kỵ:</strong> Dễ tự tạo áp lực hoặc đột ngột thay đổi hướng đi khi gặp trở ngại.`
                    : `<strong>${fD.prefixShort} nhập ${fD.targetPalace.palaceName} — Xung ${xungName}:</strong> Đặt nhiều tâm sức/chấp niệm vào <strong>${fD.targetPalace.palaceName}</strong> và tạo lực xung kích lên <strong>${xungName}</strong>.`);
            }
            narrEl.innerHTML = bullets.map((b) => `
                <div class="flex items-start gap-2 p-2.5 rounded-lg bg-slate-900/60 border border-slate-800/80">
                    <span class="text-violet-400 mt-0.5">✦</span><span>${b}</span>
                </div>
            `).join("");
        }
    }

    function renderPhiTinhSidePanels(model) {
        const yrBadge = document.getElementById("bpSinhNienYearBadge");
        if (yrBadge) yrBadge.textContent = `Can ${model.yearStem}`;

        const snEl = document.getElementById("bpPhiTinhSinhNienList");
        if (snEl) {
            snEl.innerHTML = model.sinhNien.map((item) => `
                <div class="p-2.5 rounded-xl bg-slate-950/90 border border-slate-800 flex items-center justify-between gap-2 cursor-pointer hover:border-violet-400/50 transition"
                     data-bp-jump="${item.branchIndex ?? 0}">
                    <div class="flex items-center gap-2">
                        <span class="bp-badge ${item.badgeClass}">${item.name}</span>
                        <span class="font-bold text-slate-200">${item.starName}</span>
                    </div>
                    <span class="text-[11px] font-bold text-violet-300">${item.palace ? item.palace.palaceName : "—"}</span>
                </div>
            `).join("");
            snEl.querySelectorAll("[data-bp-jump]").forEach((el) => {
                el.addEventListener("click", () => {
                    state.activeSourceBranch = parseInt(el.getAttribute("data-bp-jump"), 10);
                    setPhiLayer("BAN_MENH");
                });
            });
        }

        const impEl = document.getElementById("bpKeyImpactList");
        if (!impEl) return;
        const keyOrders = new Set([0, 4, 8]);
        const rows = [];
        model.palaces.forEach((p) => {
            const phi = computePhiTinh(model, p.branchIndex, p.palaceStem, "", p.palaceName);
            if (!phi) return;
            const loc = phi.flights[0];
            const ky = phi.flights[3];
            const hits = [];
            if (loc?.targetPalace && keyOrders.has(loc.targetPalace.palaceOrder)) {
                hits.push(`<span class="text-emerald-300 font-bold">Lộc nhập ${loc.targetPalace.palaceName}</span>`);
            }
            if (ky?.targetPalace && keyOrders.has(ky.targetPalace.palaceOrder)) {
                hits.push(`<span class="text-amber-300 font-bold">Kỵ nhập ${ky.targetPalace.palaceName}</span>`);
            }
            if (ky?.xungPalace && keyOrders.has(ky.xungPalace.palaceOrder)) {
                hits.push(`<span class="text-rose-300 font-bold">Kỵ XUNG ${ky.xungPalace.palaceName}</span>`);
            }
            if (hits.length > 0) {
                rows.push({ branch: p.branchIndex, name: p.palaceName, stem: p.palaceStem, hits });
            }
        });

        impEl.innerHTML = rows.map((r) => `
            <div class="p-2.5 rounded-xl bg-slate-950/90 border border-slate-800 hover:border-rose-400/45 cursor-pointer transition flex items-center justify-between gap-2 flex-wrap"
                 data-bp-imp="${r.branch}">
                <span class="font-bold text-slate-200">${r.name} <span class="text-slate-400 font-normal">(${r.stem})</span></span>
                <span class="text-[11px] flex items-center gap-2 flex-wrap">${r.hits.join(" • ")}</span>
            </div>
        `).join("");

        impEl.querySelectorAll("[data-bp-imp]").forEach((el) => {
            el.addEventListener("click", () => {
                state.activeSourceBranch = parseInt(el.getAttribute("data-bp-imp"), 10);
                setPhiLayer("BAN_MENH");
                document.getElementById("bpGrid")?.scrollIntoView({ behavior: "smooth", block: "center" });
            });
        });
    }

    /* ========================================================================
     * TAB 2: KHÂM THIÊN MÔN (KHÂM THIÊN TỨ HÓA)
     * ======================================================================== */
    function renderKtGrid(model) {
        const grid = document.getElementById("ktGrid");
        const svg = document.getElementById("ktSvgOverlay");
        if (!grid || !svg) return;

        Array.from(grid.children).forEach((ch) => { if (ch.id !== "ktSvgOverlay") ch.remove(); });

        model.palaces.forEach((p) => {
            const pos = GRID_POS[p.branchIndex];
            const cell = document.createElement("div");
            cell.id = `kt-cell-${p.branchIndex}`;
            cell.className = `bp-cell ${p.isLaiNhan ? "bp-lainhan" : ""}`;
            cell.dataset.branch = p.branchIndex;
            cell.style.gridRow = pos.row;
            cell.style.gridColumn = pos.col;
            cell.innerHTML = buildKtCellHtml(p);
            cell.addEventListener("click", () => handleKtCellClick(p));
            grid.appendChild(cell);
        });

        const center = document.createElement("div");
        center.id = "ktCenterPanel";
        center.className = "bp-center p-4 flex flex-col justify-between";
        center.innerHTML = buildKtCenterHtml(model);
        grid.appendChild(center);
        grid.appendChild(svg);
    }

    function buildKtCellHtml(p) {
        const starsHtml = p.stars.length === 0
            ? `<div class="text-center py-2 text-[11px] italic text-slate-500">Vô Chính Diệu</div>`
            : p.stars.map((s) => {
                const gCls = s.gender.code === "M" ? "kt-gender-M" : s.gender.code === "F" ? "kt-gender-F" : "kt-gender-N";
                const snBadge = s.sinhNienHoa ? `<span class="bp-badge bp-badge-${s.sinhNienHoa}">${s.sinhNienHoa}</span>` : "";
                const ltBadges = s.lyTamHoa.map((c) => `<span class="bp-self-lytam" title="Ly Tâm Tự Hóa ${c}">↓${c}</span>`).join("");
                const htBadges = s.huongTamFromOpp.map((c) => `<span class="bp-self-huongtam" title="Nhận Hướng Tâm Tự Hóa ${c} từ đối cung">←${c}</span>`).join("");
                return `
                    <div class="flex items-center justify-between gap-1 py-0.5">
                        <span class="${s.isMajor ? "text-[12.5px] font-extrabold" : "text-[11px] font-semibold opacity-90"} star-${s.element} truncate">
                            <span class="${gCls}" title="${s.gender.label}">${s.gender.symbol}</span> ${s.name}
                        </span>
                        <span class="flex items-center gap-0.5 shrink-0">${snBadge}${ltBadges}${htBadges}</span>
                    </div>
                `;
            }).join("");

        const laiNhanTag = p.isLaiNhan
            ? `<span class="px-1.5 py-0.2 rounded bg-amber-500/25 border border-amber-400/70 text-amber-200 text-[9px] font-extrabold tracking-wide">LAI NHÂN</span>`
            : "";
        const dvLnTag = [
            p.isCurrentMajorPeriod ? `<span class="px-1 rounded bg-emerald-500/25 text-emerald-200 text-[8.5px] font-bold">ĐV</span>` : "",
            p.isCurrentYearLuuNien ? `<span class="px-1 rounded bg-sky-500/25 text-sky-200 text-[8.5px] font-bold">LN</span>` : ""
        ].join("");
        const huongTamFooter = p.huongTamList.map((h) => `<span class="bp-self-huongtam" title="Hướng Tâm Tự Hóa ${h.code} chiếu sang đối cung">→${h.code}</span>`).join(" ");

        return `
            <div>
                <div class="flex items-center justify-between gap-1 pb-1.5 border-b border-slate-800/80">
                    <span class="text-[11px] font-extrabold text-amber-300 whitespace-nowrap">${p.palaceStem} ${p.branchName}</span>
                    <div class="flex items-center gap-1 flex-wrap justify-center">
                        <span class="text-[11.5px] font-extrabold tracking-wide ${p.isMenh ? "text-gold-300" : "text-slate-100"}">${p.palaceName}</span>
                        ${laiNhanTag}${dvLnTag}
                    </div>
                    <span class="text-[10px] font-bold ${p.isCurrentMajorPeriod ? "text-amber-300" : "text-slate-400"}">${p.majorPeriodStart}t</span>
                </div>
                <div class="mt-1.5 space-y-0.5">${starsHtml}</div>
            </div>
            <div class="mt-2 pt-1 border-t border-slate-800/70 flex items-center justify-between gap-1 text-[10px]">
                <span class="text-[9.5px] ${p.isNgaCung ? "text-emerald-400/80" : "text-slate-400"} font-semibold">${p.isNgaCung ? "Ngã" : "Tha"}</span>
                <div class="flex items-center gap-1">${huongTamFooter}</div>
            </div>
        `;
    }

    function buildKtCenterHtml(model) {
        const tb = model.thienBan;
        const ln = model.laiNhanPalace;
        const snPills = model.sinhNien.map((item) => {
            const gCls = item.gender.code === "M" ? "kt-gender-M" : item.gender.code === "F" ? "kt-gender-F" : "kt-gender-N";
            return `
                <div class="flex items-center justify-between gap-1 px-2 py-1 rounded-lg bg-obsidian/75 border border-slate-800 text-[11px]">
                    <span class="bp-badge ${item.badgeClass}">${item.code}</span>
                    <span class="font-bold text-slate-200 truncate"><span class="${gCls}">${item.gender.symbol}</span> ${item.starName}</span>
                    <span class="text-slate-400 text-[10px] whitespace-nowrap">${item.palace ? item.palace.palaceName : "—"}</span>
                </div>
            `;
        }).join("");

        return `
            <div class="text-center border-b border-amber-500/25 pb-2.5">
                <div class="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full bg-amber-500/15 border border-amber-400/45 text-amber-200 text-[10px] font-bold uppercase tracking-widest mb-1">
                    KHÂM THIÊN MÔN • TỨ HÓA TƯỢNG SỐ
                </div>
                <div class="font-serif text-lg font-extrabold text-amber-200">${escapeHtmlBp(tb.fullName)}</div>
                <div class="text-[11px] text-amber-200 font-semibold mt-1">
                    ★ Lai Nhân Cung: <strong>${ln.palaceName} (${ln.palaceStem} ${ln.branchName})</strong> — ${ln.isNgaCung ? "Ngã Cung" : "Tha Cung"}
                </div>
            </div>

            <div class="my-2.5 space-y-1.5">
                <div class="text-[10px] uppercase tracking-wider text-slate-400 font-bold text-center">Tiên Thiên Tứ Hóa (${model.yearStem}) • ♂ Nam / ♀ Nữ Tinh</div>
                <div class="grid grid-cols-2 gap-1.5">${snPills}</div>
            </div>

            <div class="p-2 rounded-xl bg-amber-950/25 border border-amber-400/30 text-[10.5px] text-slate-300 leading-snug text-center">
                Đường nối biểu thị <strong>Pháp Tượng</strong> (Tự Hóa nối về Sinh Niên gốc đồng loại). Bấm vào cung hoặc bộ lọc để soi riêng từng tuyến A / B / C / D.
            </div>
        `;
    }

    function handleKtCellClick(palace) {
        const codes = new Set();
        palace.stars.forEach((s) => {
            if (s.sinhNienHoa) codes.add(s.sinhNienHoa);
            s.lyTamHoa.forEach((c) => codes.add(c));
        });
        palace.huongTamList.forEach((h) => codes.add(h.code));

        const firstCode = Array.from(codes)[0];
        const nextFilter = (firstCode && state.ktFilter !== firstCode) ? firstCode : "ALL";
        state.ktFilter = nextFilter;
        document.querySelectorAll(".kt-filter-btn").forEach((b) => {
            b.classList.toggle("kt-filter-active", b.getAttribute("data-kt-filter") === nextFilter);
        });
        drawKtPhapTuongSvg();
    }

    function drawKtPhapTuongSvg() {
        const grid = document.getElementById("ktGrid");
        const svg = document.getElementById("ktSvgOverlay");
        const model = state.model;
        if (!grid || !svg || !model) return;

        const gridRect = grid.getBoundingClientRect();
        if (gridRect.width === 0 || gridRect.height === 0) return;

        const allowed = new Set(
            state.ktFilter === "ALL" ? ["A", "B", "C", "D"]
                : state.ktFilter === "AD" ? ["A", "D"]
                    : state.ktFilter === "BC" ? ["B", "C"]
                        : [state.ktFilter]
        );

        const anchor = (br) => getInnerAnchor("kt-cell", br, gridRect);
        const cx = gridRect.width / 2;
        const cy = gridRect.height / 2;

        let defs = `<defs>`;
        HOA_META.forEach((m) => {
            defs += `<marker id="kt-arrow-${m.code}" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse"><path d="M 0 1.5 L 10 5 L 0 8.5 z" fill="${m.color}" /></marker>`;
        });
        defs += `</defs>`;

        let paths = "";
        model.allTuHoaEvents.forEach((ev, idx) => {
            if (!allowed.has(ev.code)) return;
            const sn = model.sinhNien.find((s) => s.code === ev.code);
            if (!sn || sn.branchIndex === undefined) return;
            const meta = HOA_META.find((m) => m.code === ev.code);

            if (ev.branchIndex === sn.branchIndex) {
                const p = anchor(ev.branchIndex);
                paths += `<circle cx="${p.x.toFixed(1)}" cy="${p.y.toFixed(1)}" r="8" fill="none" stroke="${meta.color}" stroke-width="2" stroke-dasharray="3 2" />`;
                return;
            }

            const pSrc = anchor(ev.branchIndex);
            const pDst = anchor(sn.branchIndex);
            const midX = (pSrc.x + pDst.x) / 2;
            const midY = (pSrc.y + pDst.y) / 2;
            const bend = ((idx % 2 === 0) ? 1 : -1) * 16;
            const ctrlX = midX + (cx - midX) * 0.28 + bend;
            const ctrlY = midY + (cy - midY) * 0.28 - bend;

            const t = 0.52;
            const lx = (1 - t) * (1 - t) * pSrc.x + 2 * (1 - t) * t * ctrlX + t * t * pDst.x;
            const ly = (1 - t) * (1 - t) * pSrc.y + 2 * (1 - t) * t * ctrlY + t * t * pDst.y;

            paths += `
                <path d="M ${pSrc.x.toFixed(1)} ${pSrc.y.toFixed(1)} Q ${ctrlX.toFixed(1)} ${ctrlY.toFixed(1)} ${pDst.x.toFixed(1)} ${pDst.y.toFixed(1)}"
                      fill="none" stroke="${meta.color}" stroke-width="2"
                      stroke-dasharray="${ev.type === "LY_TAM" ? "6 4" : "none"}" stroke-opacity="0.88"
                      marker-end="url(#kt-arrow-${meta.code})" class="bp-arrow-path" />
                <g transform="translate(${lx.toFixed(1)}, ${ly.toFixed(1)})">
                    <circle r="9" class="bp-svg-pill-bg" stroke="${meta.color}" stroke-width="1.4" />
                    <text y="3.5" text-anchor="middle" fill="${meta.color}" font-size="9" font-weight="800">${ev.type === "LY_TAM" ? "↓" : "→"}${ev.code}</text>
                </g>
            `;
        });

        svg.setAttribute("viewBox", `0 0 ${gridRect.width} ${gridRect.height}`);
        svg.innerHTML = defs + paths;
    }

    function renderKtPanels(model) {
        renderKtScoreCard(model);

        // 1. Lai Nhân Cung & Sinh Niên A-B-C-D (Nam/Nữ Tinh)
        const ln = model.laiNhanPalace;
        const lnBadge = document.getElementById("ktLaiNhanBadge");
        const lnSummary = document.getElementById("ktLaiNhanSummary");
        const snList = document.getElementById("ktSinhNienList");

        if (lnBadge && ln) lnBadge.textContent = `${ln.palaceName} (${ln.palaceStem} ${ln.branchName})`;
        if (lnSummary && ln) {
            lnSummary.innerHTML = `<div class="p-2.5 rounded-xl bg-amber-500/10 border border-amber-400/30 text-amber-100/95">${LAI_NHAN_MEANINGS[ln.palaceOrder] || ""}</div>`;
        }
        if (snList) {
            snList.innerHTML = model.sinhNien.map((item) => {
                const p = item.palace;
                const gCls = item.gender.code === "M" ? "kt-gender-M" : item.gender.code === "F" ? "kt-gender-F" : "kt-gender-N";
                const genderHint = item.gender.code === "M" ? "Ứng tượng Nam giới / Nhân sự dương tính"
                    : item.gender.code === "F" ? "Ứng tượng Nữ giới / Nhân sự âm tính" : "Ứng tượng trung tính";
                return `
                    <div class="p-2.5 rounded-xl bg-slate-950/90 border border-slate-800 space-y-1">
                        <div class="flex items-center justify-between gap-2 flex-wrap">
                            <div class="flex items-center gap-1.5">
                                <span class="bp-badge ${item.badgeClass}">${item.code} • ${item.name}</span>
                                <strong class="text-white">${item.starName}</strong>
                                <span class="${gCls}">(${item.gender.symbol} ${item.gender.label})</span>
                            </div>
                            <span class="text-[11px] font-bold text-amber-300">${p ? `${p.palaceName} • ${p.isNgaCung ? "Ngã" : "Tha"}` : "—"}</span>
                        </div>
                        <div class="text-[11px] text-slate-400">${genderHint} — ${item.meaning}</div>
                    </div>
                `;
            }).join("");
        }

        // 2. Pháp Tượng & Xâu Chuỗi Tự Hóa Đồng Loại
        const countBadge = document.getElementById("ktTuHoaCountBadge");
        const chainList = document.getElementById("ktChainList");
        if (countBadge) countBadge.textContent = `${model.allTuHoaEvents.length} Tự Hóa`;

        if (chainList) {
            chainList.innerHTML = HOA_META.map((meta) => {
                const sn = model.sinhNien.find((s) => s.code === meta.code);
                const evs = model.allTuHoaEvents.filter((e) => e.code === meta.code);
                const snLoc = sn?.palace ? `${sn.palace.palaceName} (${sn.starName})` : "—";
                const evHtml = evs.length === 0
                    ? `<div class="text-[11px] text-slate-500 italic">Không có cung nào Tự Hóa ${meta.code} — tượng Sinh Niên ${meta.code} ổn định.</div>`
                    : evs.map((ev) => {
                        const tag = ev.type === "LY_TAM"
                            ? `<span class="bp-self-lytam">↓ Ly Tâm ${ev.code}</span>`
                            : `<span class="bp-self-huongtam">→ Hướng Tâm ${ev.code}</span>`;
                        const clash = ev.sameAsSinhNien
                            ? `<span class="text-rose-300 font-bold"> • Trùng Sinh Niên ${ev.code} (Xả khí / Phá tượng)</span>`
                            : ev.sinhNienOnStar
                                ? `<span class="text-amber-300 font-semibold"> • Giao Sinh Niên ${ev.sinhNienOnStar}</span>`
                                : "";
                        return `
                            <div class="text-[11px] text-slate-200 flex items-center gap-1.5 flex-wrap">
                                ${tag}
                                <strong>${ev.palace.palaceName}</strong> (${ev.starName}${ev.type === "HUONG_TAM" ? ` tại ${ev.oppPalace.palaceName}` : ""})
                                <span class="text-cyan-300">⟶ Pháp tượng về ${sn?.palace?.palaceName || "—"}</span>
                                ${clash}
                            </div>
                        `;
                    }).join("");

                const chainNote = evs.length >= 2
                    ? `<div class="text-[10.5px] text-fuchsia-300 font-semibold mt-1">⛓ Xâu chuỗi liên đới (${evs.length} cung): ${evs.map((e) => e.palace.palaceName).join(" ↔ ")} cùng quy về gốc ${sn?.palace?.palaceName || "—"}.</div>`
                    : "";

                return `
                    <div class="p-3 rounded-xl bg-slate-950/90 border border-slate-800 space-y-1.5">
                        <div class="flex items-center justify-between gap-2">
                            <span class="bp-badge ${meta.badgeClass}">Tuyến ${meta.code} • ${meta.name}</span>
                            <span class="text-[11px] text-slate-300">Gốc Sinh Niên: <strong class="text-amber-300">${snLoc}</strong></span>
                        </div>
                        <div class="space-y-1">${evHtml}</div>
                        ${chainNote}
                    </div>
                `;
            }).join("");
        }

        // 3. Lưỡng Nghi & Song/Tam Tượng
        const lnBox = document.getElementById("ktLuongNghiBox");
        if (lnBox) {
            const notes = [];
            const [snA, snB, snC, snD] = model.sinhNien;
            if (snA?.palace && snD?.palace) {
                const sameAxis = snA.branchIndex === snD.branchIndex || (snA.branchIndex + 6) % 12 === snD.branchIndex;
                notes.push(`
                    <div class="p-2.5 rounded-xl bg-slate-950/90 border ${sameAxis ? "border-rose-400/50" : "border-slate-800"}">
                        <div class="font-bold text-emerald-300 mb-0.5">Lưỡng Nghi A–D (Lộc – Kỵ: Vật chất / Duyên nợ)</div>
                        <div class="text-slate-300">
                            Sinh Niên <strong>A</strong> tại <strong>${snA.palace.palaceName}</strong> • Sinh Niên <strong>D</strong> tại <strong>${snD.palace.palaceName}</strong>.
                            ${sameAxis ? `<span class="text-rose-300 font-bold">✦ Lộc–Kỵ đồng cung/đối cung (Song Tượng A–D): Biến động mạnh, được mất đi liền nhau!</span>` : "Phân bố hai trục khác nhau — tách biệt nguồn phát tài lộc và điểm thu liễm/áp lực."}
                        </div>
                    </div>
                `);
            }
            if (snB?.palace && snC?.palace) {
                const sameAxis = snB.branchIndex === snC.branchIndex || (snB.branchIndex + 6) % 12 === snC.branchIndex;
                notes.push(`
                    <div class="p-2.5 rounded-xl bg-slate-950/90 border ${sameAxis ? "border-sky-400/50" : "border-slate-800"}">
                        <div class="font-bold text-sky-300 mb-0.5">Lưỡng Nghi B–C (Quyền – Khoa: Danh vị / Phương pháp)</div>
                        <div class="text-slate-300">
                            Sinh Niên <strong>B</strong> tại <strong>${snB.palace.palaceName}</strong> • Sinh Niên <strong>C</strong> tại <strong>${snC.palace.palaceName}</strong>.
                            ${sameAxis ? `<span class="text-sky-300 font-bold">✦ Quyền–Khoa đồng cung/đối cung (Song Tượng B–C): Danh quyền song toàn, chuyên môn nổi bật!</span>` : "Quyền và Khoa hỗ trợ ở hai lĩnh vực riêng biệt."}
                        </div>
                    </div>
                `);
            }
            const multiPalaces = model.palaces.filter((p) => (p.stars.filter((s) => s.sinhNienHoa).length + p.lyTamList.length + p.huongTamList.length) >= 2);
            if (multiPalaces.length > 0) {
                notes.push(`
                    <div class="p-2.5 rounded-xl bg-slate-950/90 border border-fuchsia-500/35">
                        <div class="font-bold text-fuchsia-300 mb-1">Cung Hội Song Tượng / Đa Tượng (Điểm Trọng Yếu)</div>
                        <div class="text-slate-300 leading-relaxed">
                            ${multiPalaces.map((p) => {
                                const tags = [
                                    ...p.stars.filter((s) => s.sinhNienHoa).map((s) => `SN-${s.sinhNienHoa}`),
                                    ...p.lyTamList.map((t) => `↓${t.code}`),
                                    ...p.huongTamList.map((t) => `→${t.code}`)
                                ];
                                return `<span class="inline-block mr-2 mb-1 px-2 py-0.5 rounded bg-fuchsia-500/15 border border-fuchsia-400/35 text-fuchsia-200"><strong>${p.palaceName}</strong>: ${tags.join(", ")}</span>`;
                            }).join("")}
                        </div>
                    </div>
                `);
            }
            lnBox.innerHTML = notes.join("");
        }

        // 4. Hà Đồ 1–6 Cộng Tông (chuẩn khoảng cách 1–6)
        const hadoBox = document.getElementById("ktHaDoBox");
        if (hadoBox) {
            hadoBox.innerHTML = HADO_1_6_PAIRS.map((pair) => {
                const p1 = model.palaces.find((p) => p.palaceOrder === pair.o1);
                const p2 = model.palaces.find((p) => p.palaceOrder === pair.o2);
                const collectTags = (p) => {
                    if (!p) return [];
                    return [
                        ...p.stars.filter((s) => s.sinhNienHoa).map((s) => `<span class="bp-badge bp-badge-${s.sinhNienHoa}">${s.sinhNienHoa}</span>`),
                        ...p.lyTamList.map((t) => `<span class="bp-self-lytam">↓${t.code}</span>`),
                        ...p.huongTamList.map((t) => `<span class="bp-self-huongtam">→${t.code}</span>`)
                    ];
                };
                const t1 = collectTags(p1);
                const t2 = collectTags(p2);
                const active = (t1.length + t2.length) > 0;
                return `
                    <div class="p-2.5 rounded-xl bg-slate-950/90 border ${active ? "border-sky-400/45" : "border-slate-800/80"} space-y-1">
                        <div class="font-bold ${active ? "text-sky-300" : "text-slate-300"}">${pair.label}</div>
                        <div class="text-[10.5px] text-slate-400">${pair.note}</div>
                        <div class="flex items-center gap-1 flex-wrap pt-0.5">
                            ${t1.length ? `<span class="text-[10px] text-slate-400">${p1.palaceName}:</span> ${t1.join(" ")}` : ""}
                            ${t2.length ? `<span class="text-[10px] text-slate-400 ml-1">${p2.palaceName}:</span> ${t2.join(" ")}` : ""}
                            ${!active ? `<span class="text-[10px] text-slate-500 italic">Bình hòa</span>` : ""}
                        </div>
                    </div>
                `;
            }).join("");
        }

        // 5. Ứng Kỳ Khâm Thiên (Đại Vận hiện tại & Lưu Niên năm xem kích hoạt tuyến nào)
        const ukBox = document.getElementById("ktUngKyBox");
        if (ukBox) {
            const describeActivation = (label, palace, stemForHoa) => {
                const triggers = [];
                if (palace.isLaiNhan) triggers.push(`<strong class="text-amber-300">Đạp Lai Nhân Cung</strong> (kích hoạt toàn bộ nhân duyên gốc!)`);
                const snIn = palace.stars.filter((s) => s.sinhNienHoa).map((s) => `Sinh Niên <strong>${s.sinhNienHoa}</strong> (${s.name})`);
                if (snIn.length) triggers.push(`Đạp ${snIn.join(", ")}`);
                if (palace.lyTamList.length) triggers.push(`Đạp Ly Tâm <strong>${palace.lyTamList.map((t) => `↓${t.code}`).join(", ")}</strong> (dễ ứng nghiệm biến động!)`);
                if (palace.huongTamList.length) triggers.push(`Đạp Hướng Tâm <strong>${palace.huongTamList.map((t) => `→${t.code}`).join(", ")}</strong>`);

                const hoaStars = model.tableMap[stemForHoa] || [];
                const kyStar = hoaStars[3];
                const kyBr = model.starToBranch[kyStar];
                const kyPalace = kyBr !== undefined ? model.palaces[kyBr] : null;
                const locStar = hoaStars[0];
                const locBr = model.starToBranch[locStar];
                const locPalace = locBr !== undefined ? model.palaces[locBr] : null;

                return `
                    <div class="p-3 rounded-xl bg-slate-950/90 border border-emerald-500/30 space-y-1">
                        <div class="font-bold text-emerald-300">${label}: Cung ${palace.palaceName} (${palace.palaceStem} ${palace.branchName})</div>
                        <div class="text-slate-200">
                            • <strong>Trạng thái đạp cung:</strong> ${triggers.length ? triggers.join(" • ") : "Cung bình hòa (chưa đạp trực tiếp Sinh Niên / Tự Hóa)."}
                        </div>
                        <div class="text-slate-300">
                            • <strong>Can ${stemForHoa} kích hoạt:</strong> Lộc nhập <strong class="text-emerald-300">${locPalace?.palaceName || "—"}</strong> (${locStar}) • Kỵ nhập <strong class="text-rose-300">${kyPalace?.palaceName || "—"}</strong> (${kyStar}).
                        </div>
                    </div>
                `;
            };

            const dv = model.currentDaiVan;
            const lnP = model.luuNienPalace;
            ukBox.innerHTML = [
                describeActivation(`Đại Vận Hiện Tại (${dv.majorPeriodStart}–${dv.majorPeriodEnd}t)`, dv, dv.palaceStem),
                describeActivation(`Lưu Niên Năm ${model.viewInfo.year} (${model.viewInfo.stem} ${model.viewInfo.branch})`, lnP, model.viewInfo.stem)
            ].join("");
        }
    }

    /* ==================== HỆ THỐNG CHẤM ĐIỂM ĐỊNH LƯỢNG (0–100) ==================== */
    function clampScore(v) {
        return Math.max(25, Math.min(98, Math.round(v)));
    }

    function scoreGrade(total) {
        if (total >= 85) return { label: "Đại Cát", cls: "bg-emerald-500/20 border-emerald-400/60 text-emerald-200", bar: "from-emerald-400 to-sky-400" };
        if (total >= 74) return { label: "Cát Lợi", cls: "bg-sky-500/20 border-sky-400/60 text-sky-200", bar: "from-sky-400 to-violet-400" };
        if (total >= 62) return { label: "Cân Bằng", cls: "bg-amber-500/20 border-amber-400/60 text-amber-200", bar: "from-amber-400 to-orange-400" };
        return { label: "Cần Thận Trọng", cls: "bg-rose-500/20 border-rose-400/60 text-rose-200", bar: "from-rose-500 to-amber-500" };
    }

    function renderScoreWidget(summaryEl, badgeEl, total, subtitle, dims, verdict) {
        if (!summaryEl) return;
        const g = scoreGrade(total);
        if (badgeEl) {
            badgeEl.textContent = `${total}/100 • ${g.label}`;
            badgeEl.className = `px-2.5 py-0.5 rounded-full text-[11px] font-extrabold border ${g.cls}`;
        }
        summaryEl.innerHTML = `
            <div class="flex items-center justify-between gap-3 p-3 rounded-xl bg-slate-950/90 border border-slate-800">
                <div>
                    <div class="text-[11px] text-slate-400">${subtitle}</div>
                    <div class="text-xs font-semibold text-slate-200 mt-0.5">${verdict}</div>
                </div>
                <div class="text-right shrink-0">
                    <div class="text-2xl font-extrabold bg-gradient-to-r ${g.bar} bg-clip-text text-transparent leading-none">${total}</div>
                    <div class="text-[10px] text-slate-400 font-semibold mt-0.5">/ 100 điểm</div>
                </div>
            </div>
            <div class="space-y-2">
                ${dims.map((d) => {
                    const barClr = d.score >= 80 ? "from-emerald-500 to-sky-400"
                        : d.score >= 65 ? "from-sky-500 to-violet-400"
                            : "from-rose-500 to-amber-500";
                    return `
                        <div class="space-y-1">
                            <div class="flex items-center justify-between text-[11px]">
                                <span class="font-semibold text-slate-200">${d.label}</span>
                                <span class="font-bold text-slate-300">${d.score}/100 <span class="font-normal text-slate-400">(${d.note})</span></span>
                            </div>
                            <div class="w-full h-1.5 rounded-full bg-slate-800 overflow-hidden">
                                <div class="h-full rounded-full bg-gradient-to-r ${barClr} transition-all duration-300" style="width:${d.score}%"></div>
                            </div>
                        </div>
                    `;
                }).join("")}
            </div>
        `;
    }

    function renderPhiTinhScoreCard(model, phi) {
        if (!model || !phi) return;
        const [fA, fB, fC, fD] = phi.flights;
        const snLocBr = model.sinhNien[0]?.branchIndex;
        const snKyBr = model.sinhNien[3]?.branchIndex;
        const keyOrders = new Set([0, 4, 8]); // Mệnh, Quan, Tài

        // 1. Tụ Tài & Nhân Duyên (Lộc - Truy Lộc)
        let sLoc = 68;
        if (fA?.targetPalace?.isNgaCung) sLoc += 14;
        if (fA?.targetBranch === snLocBr) sLoc += 10; // Song Lộc
        if (phi.truyLoc?.toPalace?.isNgaCung) sLoc += 8;
        if (fA?.isTuHoa) sLoc -= 7; // Tự hóa Lộc xuất nhẹ
        sLoc = clampScore(sLoc);

        // 2. Quyền Lực & Quý Nhân (Quyền - Khoa)
        let sQK = 66;
        if (fB?.targetPalace?.isNgaCung) sQK += 10;
        if (fC?.targetPalace?.isNgaCung) sQK += 10;
        if (fB?.targetPalace && keyOrders.has(fB.targetPalace.palaceOrder)) sQK += 6;
        if ((fB?.sinhNienOnStar === "C") || (fC?.sinhNienOnStar === "B")) sQK += 8;
        sQK = clampScore(sQK);

        // 3. Thế Ngã - Tha (Chủ Động / Đắc - Tổn)
        let sNgaTha = 70;
        if (phi.source.isNgaCung) sNgaTha += 6;
        if (fA?.targetPalace?.isNgaCung && fD?.targetPalace?.isNgaCung) sNgaTha += 14;
        else if (fD?.targetPalace?.isNgaCung) sNgaTha += 6;
        else if (fD?.targetPalace && !fD.targetPalace.isNgaCung) sNgaTha -= 10;
        sNgaTha = clampScore(sNgaTha);

        // 4. Độ An Toàn (Phòng Kỵ Xung)
        let sSafe = 86;
        if (fD?.targetBranch === snKyBr) sSafe -= 18; // Song Kỵ Xung
        if (fD?.xungBranch === snLocBr) sSafe -= 14;  // Lộc Phùng Xung Phá
        if (fD?.xungPalace && keyOrders.has(fD.xungPalace.palaceOrder)) sSafe -= 10;
        if (phi.chuyenKy?.xungPalace && phi.chuyenKy.xungPalace.palaceOrder === 0) sSafe -= 8;
        if (fD?.isTuHoa) sSafe -= 6;
        sSafe = clampScore(sSafe);

        const total = clampScore(sLoc * 0.28 + sQK * 0.22 + sNgaTha * 0.22 + sSafe * 0.28);
        const verdict = total >= 82
            ? "Mạch Phi Tinh tụ cát mạnh về Ngã Cung, thuận lợi triển khai mục tiêu."
            : total >= 70
                ? "Khí tượng Phi Tinh khá tốt, tận dụng tốt điểm rơi Hóa Lộc – Hóa Khoa."
                : "Có lực Kỵ Xung hoặc tán khí sang Tha Cung — nên phòng rủi ro ở cung bị xung.";

        renderScoreWidget(
            document.getElementById("bpScoreSummary"),
            document.getElementById("bpScoreGradeBadge"),
            total,
            `Đang chấm: ${phi.layerTitle} (Can ${phi.stem})`,
            [
                { label: "Tụ Tài & Duyên (Lộc – Truy Lộc)", score: sLoc, note: fA?.targetPalace?.palaceName || "—" },
                { label: "Thực Thi & Quý Nhân (Quyền – Khoa)", score: sQK, note: `${fB?.targetPalace?.palaceName || "—"} / ${fC?.targetPalace?.palaceName || "—"}` },
                { label: "Thế Ngã – Tha (Đắc / Tổn)", score: sNgaTha, note: fD?.targetPalace?.isNgaCung ? "Kỵ tụ Ngã" : "Kỵ nhập Tha" },
                { label: "Độ An Toàn (Phòng Kỵ Xung)", score: sSafe, note: `Xung ${fD?.xungPalace?.palaceName || "—"}` }
            ],
            verdict
        );
    }

    function renderKtScoreCard(model) {
        if (!model) return;
        const ln = model.laiNhanPalace;
        const [snA, snB, snC, snD] = model.sinhNien;

        // 1. Thế Lai Nhân Cung
        let sLaiNhan = ln?.isNgaCung ? 88 : 70;
        if (ln?.palaceOrder === 0 || ln?.palaceOrder === 8 || ln?.palaceOrder === 4) sLaiNhan += 4;
        sLaiNhan = clampScore(sLaiNhan);

        // 2. Độ Vượng Sinh Niên (A-B-C-D)
        let sSN = 64;
        if (snA?.palace?.isNgaCung) sSN += 10;
        if (snB?.palace?.isNgaCung) sSN += 8;
        if (snC?.palace?.isNgaCung) sSN += 8;
        if (snD?.palace?.isNgaCung) sSN += 6; else sSN -= 6;
        if (snB?.palace && snC?.palace && (snB.branchIndex === snC.branchIndex || (snB.branchIndex + 6) % 12 === snC.branchIndex)) sSN += 6;
        sSN = clampScore(sSN);

        // 3. Độ Bền Tượng (Kiểm soát Tự Hóa xả khí / phá tượng)
        let sTuHoa = 88;
        const clashCount = model.allTuHoaEvents.filter((e) => e.sameAsSinhNien).length;
        const lyTamCount = model.allTuHoaEvents.filter((e) => e.type === "LY_TAM").length;
        const huongTamCat = model.allTuHoaEvents.filter((e) => e.type === "HUONG_TAM" && e.code !== "D").length;
        sTuHoa -= clashCount * 12;
        sTuHoa -= Math.max(0, lyTamCount - 2) * 4;
        sTuHoa += Math.min(8, huongTamCat * 3);
        sTuHoa = clampScore(sTuHoa);

        // 4. Khí Vận Ứng Kỳ (Đại Vận hiện tại & Lưu Niên năm xem)
        let sUngKy = 72;
        const dv = model.currentDaiVan;
        const lnP = model.luuNienPalace;
        [dv, lnP].forEach((p) => {
            if (!p) return;
            if (p.isLaiNhan) sUngKy += 8;
            p.stars.forEach((st) => {
                if (st.sinhNienHoa === "A" || st.sinhNienHoa === "B" || st.sinhNienHoa === "C") sUngKy += 6;
                if (st.sinhNienHoa === "D") sUngKy -= 4;
            });
            if (p.lyTamList.some((t) => t.code === "D")) sUngKy -= 6;
            if (p.huongTamList.some((t) => t.code === "A" || t.code === "C")) sUngKy += 4;
        });
        sUngKy = clampScore(sUngKy);

        const total = clampScore(sLaiNhan * 0.25 + sSN * 0.30 + sTuHoa * 0.25 + sUngKy * 0.20);
        const verdict = total >= 82
            ? "Cách tượng Khâm Thiên vững vàng, Sinh Niên đắc vị và ít bị Tự Hóa xả khí."
            : total >= 70
                ? "Tượng số cân bằng, chú ý giữ nhịp ổn định tại các cung có Tự Hóa."
                : "Nhiều điểm Tự Hóa biến động hoặc Lai Nhân cư Tha Cung — nên thận trọng khi Đại Vận/Lưu Niên kích hoạt.";

        renderScoreWidget(
            document.getElementById("ktScoreSummary"),
            document.getElementById("ktScoreGradeBadge"),
            total,
            `Lai Nhân: ${ln?.palaceName || "—"} (${ln?.isNgaCung ? "Ngã Cung" : "Tha Cung"}) • ${model.allTuHoaEvents.length} Tự Hóa`,
            [
                { label: "Thế Lai Nhân Cung (Gốc Tự Chủ)", score: sLaiNhan, note: ln?.isNgaCung ? "Ngã Cung" : "Tha Cung" },
                { label: "Độ Vượng Sinh Niên (A–B–C–D)", score: sSN, note: `Can ${model.yearStem}` },
                { label: "Độ Bền Tượng (Kiểm Soát Tự Hóa)", score: sTuHoa, note: clashCount ? `${clashCount} điểm xả khí` : "Không phá tượng" },
                { label: "Khí Vận Ứng Kỳ (ĐV & Lưu Niên)", score: sUngKy, note: `ĐV ${dv?.palaceName || "—"} / LN ${lnP?.palaceName || "—"}` }
            ],
            verdict
        );
    }

    /* ==================== SHARED HELPERS ==================== */
    function getInnerAnchor(prefix, br, gridRect) {
        const el = document.getElementById(`${prefix}-${br}`);
        if (!el) return { x: 0, y: 0 };
        const r = el.getBoundingClientRect();
        const pos = GRID_POS[br];
        let x = r.left - gridRect.left + r.width * 0.5;
        let y = r.top - gridRect.top + r.height * 0.5;
        if (pos.row === 1) y = r.bottom - gridRect.top - 8;
        if (pos.row === 4) y = r.top - gridRect.top + 8;
        if (pos.col === 1) x = r.right - gridRect.left - 8;
        if (pos.col === 4) x = r.left - gridRect.left + 8;
        return { x, y };
    }

    function escapeHtmlBp(str) {
        return String(str || "")
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;");
    }
})();
