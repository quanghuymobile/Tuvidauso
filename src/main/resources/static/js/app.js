/**
 * Tử Vi Đẩu Số Chân Truyền - Frontend Interactive Application
 * - Quản lý Form lập lá số, Điền dữ liệu mẫu, Lịch sử LocalStorage + Database
 * - Render Lưới 4x4 truyền thống (12 cung địa bàn + Thiên Bàn trung tâm)
 * - Vẽ đường nối Tam Hợp (Mệnh - Tài - Quan...) & Xung Chiếu bằng SVG động
 * - Hiển thị Tuần / Triệt đúng ranh giới 2 cung
 * - Xuất ảnh PNG & PDF chất lượng cao
 */

const BRANCH_GRID_POSITIONS = {
    5:  { row: 1, col: 1 }, // Tỵ (Góc trên trái)
    6:  { row: 1, col: 2 }, // Ngọ
    7:  { row: 1, col: 3 }, // Mùi
    8:  { row: 1, col: 4 }, // Thân (Góc trên phải)
    4:  { row: 2, col: 1 }, // Thìn
    9:  { row: 2, col: 4 }, // Dậu
    3:  { row: 3, col: 1 }, // Mão
    10: { row: 3, col: 4 }, // Tuất
    2:  { row: 4, col: 1 }, // Dần (Góc dưới trái)
    1:  { row: 4, col: 2 }, // Sửu
    0:  { row: 4, col: 3 }, // Tý
    11: { row: 4, col: 4 }  // Hợi (Góc dưới phải)
};

const SAMPLE_PROFILES = [
    {
        fullName: "Đương Số Ất Dậu",
        gender: "NAM",
        day: 27, month: 6, year: 2005,
        isLunar: false, isLeapMonth: false,
        hourBranch: 10, viewYear: 2026
    },
    {
        fullName: "Nguyễn Minh Quân",
        gender: "NAM",
        day: 15, month: 8, year: 1996,
        isLunar: false, isLeapMonth: false,
        hourBranch: 4, viewYear: 2026
    },
    {
        fullName: "Trần Ngọc Bảo Trâm",
        gender: "NU",
        day: 22, month: 11, year: 1998,
        isLunar: false, isLeapMonth: false,
        hourBranch: 6, viewYear: 2026
    },
    {
        fullName: "Lê Hoàng Bách",
        gender: "NAM",
        day: 9, month: 3, year: 1990,
        isLunar: false, isLeapMonth: false,
        hourBranch: 2, viewYear: 2026
    },
    {
        fullName: "Đương Số Đinh Sửu",
        gender: "NAM",
        day: 14, month: 10, year: 1997,
        isLunar: false, isLeapMonth: false,
        hourBranch: 0, viewYear: 2026
    }
];

let currentChartData = null;
let selectedBranchIndex = 0;
let sampleCursor = 0;

document.addEventListener("DOMContentLoaded", () => {
    initEventListeners();
    applyUrlParamsIfPresent();
    // Tự động lập lá số (từ link chia sẻ hoặc mẫu đầu tiên) khi mở trang
    submitChartCalculation(false);
    loadSavedHistory();
});

function applyUrlParamsIfPresent() {
    const params = new URLSearchParams(window.location.search);
    if (!params.has("day") || !params.has("month") || !params.has("year")) return;
    if (params.get("name")) document.getElementById("fullName").value = params.get("name");
    if (params.get("gender")) document.getElementById("gender").value = params.get("gender");
    document.getElementById("birthDay").value = params.get("day");
    document.getElementById("birthMonth").value = params.get("month");
    document.getElementById("birthYear").value = params.get("year");
    if (params.has("hour")) document.getElementById("hourBranch").value = params.get("hour");
    if (params.get("lunar") === "1" || params.get("lunar") === "true") {
        document.getElementById("calendarType").value = "LUNAR";
        const wrap = document.getElementById("leapMonthWrap");
        wrap?.classList.remove("hidden");
        wrap?.classList.add("inline-flex");
    }
    if (params.get("leap") === "1" || params.get("leap") === "true") {
        document.getElementById("isLeapMonth").checked = true;
    }
    if (params.get("viewYear")) document.getElementById("viewYear").value = params.get("viewYear");
    if (params.get("school")) {
        const s = document.getElementById("schoolSelect");
        if (s) s.value = params.get("school");
    }
}

function initEventListeners() {
    const calendarType = document.getElementById("calendarType");
    const leapMonthWrap = document.getElementById("leapMonthWrap");

    calendarType.addEventListener("change", () => {
        if (calendarType.value === "LUNAR") {
            leapMonthWrap.classList.remove("hidden");
            leapMonthWrap.classList.add("inline-flex");
        } else {
            leapMonthWrap.classList.add("hidden");
            leapMonthWrap.classList.remove("inline-flex");
        }
    });

    document.getElementById("chartForm").addEventListener("submit", (e) => {
        e.preventDefault();
        submitChartCalculation(true);
    });

    document.getElementById("btnSampleFill").addEventListener("click", () => {
        sampleCursor = (sampleCursor + 1) % SAMPLE_PROFILES.length;
        document.getElementById("sampleSelect").value = String(sampleCursor);
        applySampleProfile(SAMPLE_PROFILES[sampleCursor]);
        submitChartCalculation(true);
    });

    document.getElementById("sampleSelect").addEventListener("change", (e) => {
        const idx = parseInt(e.target.value, 10) || 0;
        sampleCursor = idx;
        applySampleProfile(SAMPLE_PROFILES[idx]);
        submitChartCalculation(true);
    });

    const schoolSelect = document.getElementById("schoolSelect");
    if (schoolSelect) {
        schoolSelect.addEventListener("change", () => {
            submitChartCalculation(false);
        });
    }

    document.getElementById("btnOverallModal").addEventListener("click", () => {
        document.getElementById("interpretationSection").scrollIntoView({ behavior: "smooth" });
    });

    document.getElementById("btnExportPng").addEventListener("click", exportChartAsPng);
    document.getElementById("btnExportPdf").addEventListener("click", exportChartAsPdf);

    const btnToggleCoreStars = document.getElementById("btnToggleCoreStars");
    if (btnToggleCoreStars) {
        btnToggleCoreStars.addEventListener("click", () => {
            const grid = document.getElementById("tuviGrid");
            const lbl = document.getElementById("lblToggleCoreStars");
            if (!grid) return;
            const active = grid.classList.toggle("core-stars-only");
            if (lbl) lbl.textContent = active ? "Chế độ Gọn: Đang bật" : "Chế độ Gọn: Tắt";
            btnToggleCoreStars.classList.toggle("bg-amber-500/20", active);
            btnToggleCoreStars.classList.toggle("text-amber-300", active);
            btnToggleCoreStars.classList.toggle("border-amber-400/50", active);
            btnToggleCoreStars.classList.toggle("bg-slate-800", !active);
            btnToggleCoreStars.classList.toggle("text-slate-200", !active);
            if (currentChartData) {
                requestAnimationFrame(() => drawSvgLinesAndBadges(selectedBranchIndex));
            }
        });
    }

    window.addEventListener("resize", () => {
        if (currentChartData) {
            requestAnimationFrame(() => drawSvgLinesAndBadges(selectedBranchIndex));
        }
    });

    const tuviGridEl = document.getElementById("tuviGrid");
    if (tuviGridEl && typeof ResizeObserver !== "undefined") {
        const gridObserver = new ResizeObserver(() => {
            if (currentChartData) {
                requestAnimationFrame(() => drawSvgLinesAndBadges(selectedBranchIndex));
            }
        });
        gridObserver.observe(tuviGridEl);
    }
}

function applySampleProfile(p) {
    document.getElementById("fullName").value = p.fullName;
    document.getElementById("gender").value = p.gender;
    document.getElementById("birthDay").value = p.day;
    document.getElementById("birthMonth").value = p.month;
    document.getElementById("birthYear").value = p.year;
    document.getElementById("calendarType").value = p.isLunar ? "LUNAR" : "SOLAR";
    document.getElementById("isLeapMonth").checked = !!p.isLeapMonth;
    document.getElementById("hourBranch").value = String(p.hourBranch);
    document.getElementById("viewYear").value = p.viewYear || 2026;
}

function getFormPayload() {
    return {
        fullName: document.getElementById("fullName").value.trim() || "Đương Số",
        gender: document.getElementById("gender").value,
        day: parseInt(document.getElementById("birthDay").value, 10) || 15,
        month: parseInt(document.getElementById("birthMonth").value, 10) || 8,
        year: parseInt(document.getElementById("birthYear").value, 10) || 1996,
        isLunar: document.getElementById("calendarType").value === "LUNAR",
        isLeapMonth: document.getElementById("isLeapMonth").checked,
        hourBranch: parseInt(document.getElementById("hourBranch").value, 10) || 0,
        viewYear: parseInt(document.getElementById("viewYear").value, 10) || 2026,
        school: document.getElementById("schoolSelect")?.value || "VIETNAM_TAN_BIEN"
    };
}

async function submitChartCalculation(saveHistory = true) {
    const payload = getFormPayload();
    try {
        const res = await fetch(`/api/tuvi/calculate?save=${saveHistory}`, {
            method: "POST",
            headers: typeof getAuthHeaders === "function" ? getAuthHeaders() : { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        if (!res.ok) throw new Error("Failed to calculate chart");
        const data = await res.json();
        currentChartData = data;
        selectedBranchIndex = data.thienBan.menhBranchIndex;

        renderTuViGrid(data);
        selectPalace(selectedBranchIndex);
        renderOverallInterpretation(data);
        renderStrengthFocusPanel(data);
        renderQuickPalaceNavigator(data);
        window.dispatchEvent(new CustomEvent("tuviChartRendered", { detail: data }));

        if (saveHistory) {
            saveToLocalStorageHistory(payload, data.thienBan);
            loadSavedHistory();
        }
    } catch (err) {
        console.error("Error calculating chart:", err);
    }
}

function renderTuViGrid(data) {
    const grid = document.getElementById("tuviGrid");
    const svgOverlay = document.getElementById("chartSvgOverlay");

    // Remove previous cells except svgOverlay
    Array.from(grid.children).forEach(child => {
        if (child.id !== "chartSvgOverlay") child.remove();
    });

    // Render 12 Palaces in their traditional 4x4 grid positions
    data.palaces.forEach(palace => {
        const pos = BRANCH_GRID_POSITIONS[palace.branchIndex];
        const cell = document.createElement("div");
        cell.className = "palace-cell";
        cell.id = `palace-cell-${palace.branchIndex}`;
        cell.dataset.branch = palace.branchIndex;
        cell.style.gridRow = pos.row;
        cell.style.gridColumn = pos.col;

        cell.classList.add("anim-in");
        cell.style.setProperty("--d", `${palace.palaceOrder * 45}ms`);
        cell.innerHTML = buildPalaceCellHtml(palace);
        cell.addEventListener("click", () => selectPalace(palace.branchIndex));
        grid.appendChild(cell);
    });

    // Render Thiên Bàn Center (2x2 center cell)
    const center = document.createElement("div");
    center.className = "thien-ban-center anim-in p-5 flex flex-col justify-between";
    center.id = "thienBanCenter";
    center.innerHTML = buildThienBanHtml(data.thienBan);
    grid.appendChild(center);

    // Ensure SVG overlay stays on top
    grid.appendChild(svgOverlay);
}

function abbreviateStem(stem) {
    const map = {
        "Giáp": "G", "Ất": "Ấ", "Bính": "B", "Đinh": "Đ", "Mậu": "M",
        "Kỷ": "K", "Canh": "C", "Tân": "T", "Nhâm": "N", "Quý": "Q"
    };
    return map[stem] || (stem ? stem.charAt(0) : "");
}

function buildPalaceCellHtml(p) {
    // Header: Can.Chi | TÊN CUNG + [THÂN] | Đại vận
    // Không thêm badge MỆNH thứ hai vì tên cung đã hiển thị nổi bật "MỆNH"
    const menhThanBadge = [];
    if (p.isThan) {
        menhThanBadge.push(`<span class="px-1.5 py-0.5 text-[10px] font-extrabold rounded bg-rose-500/90 text-white">THÂN</span>`);
    }

    // Major stars (14 Chính Tinh)
    let majorHtml = "";
    if (p.majorStars.length === 0) {
        majorHtml = `<div class="text-center py-1.5 text-xs italic text-slate-500 font-medium">Vô Chính Diệu</div>`;
    } else {
        majorHtml = p.majorStars.map(s => {
            const brightTag = s.brightness ? `<span class="text-[11px] font-bold opacity-90 ml-0.5">(${s.brightness})</span>` : "";
            const hoaTag = s.hoaType ? `<span class="ml-1 px-1 py-0.2 text-[9px] rounded bg-amber-500/25 border border-amber-400/50 text-amber-200 font-bold">Hóa ${s.hoaType}</span>` : "";
            return `<div class="star-clickable text-[15px] font-extrabold tracking-wide leading-tight star-${s.element} flex items-center justify-center hover:underline"
                         data-star-name="${escapeHtml(s.name)}" data-star-element="${escapeHtml(s.elementVi)}" data-star-brightness="${escapeHtml(s.brightnessFull || s.brightness || '')}" data-star-auspicious="true" data-star-major="true" data-palace-name="${escapeHtml(p.palaceName)}">
                        <span>${s.name}</span>${brightTag}${hoaTag}
                    </div>`;
        }).join("");
    }

    // Left column: Good stars (Cát tinh)
    const goodStarsHtml = p.goodStars.map(s => {
        const b = s.brightness ? ` (${s.brightness})` : "";
        const isLuu = s.category === "LUU_NIEN";
        const isDvHoa = s.name.startsWith("ĐV.");
        const isHighlight = s.category === "TU_HOA" || s.category === "LUC_CAT" || s.name === "Lộc Tồn" || s.name === "Thiên Mã";
        const minorClass = (!isHighlight && !isLuu) ? "star-minor-extra" : "";
        return `<div class="star-clickable ${isLuu ? 'star-luu-nien italic' : ''} ${isDvHoa ? 'star-dv-hoa' : ''} ${minorClass} text-[11.5px] leading-[1.35] star-${s.element} ${isHighlight || isDvHoa ? 'font-bold' : 'font-normal'} truncate hover:underline"
                     data-star-name="${escapeHtml(s.name)}" data-star-element="${escapeHtml(s.elementVi)}" data-star-brightness="${escapeHtml(s.brightnessFull || s.brightness || '')}" data-star-auspicious="true" data-star-major="false" data-palace-name="${escapeHtml(p.palaceName)}"
                     title="${s.name} - Hành ${s.elementVi} (Click để tra cứu)">
                    ${isHighlight ? '✦ ' : ''}${s.name}${b}
                </div>`;
    }).join("");

    // Right column: Bad/Hung stars (Hung sát tinh)
    const badStarsHtml = p.badStars.map(s => {
        const b = s.brightness ? ` (${s.brightness})` : "";
        const isLuu = s.category === "LUU_NIEN";
        const isDvHoa = s.name.startsWith("ĐV.");
        const isHighlight = s.category === "LUC_SAT" || s.category === "TU_HOA";
        const minorClass = (!isHighlight && !isLuu) ? "star-minor-extra" : "";
        return `<div class="star-clickable ${isLuu ? 'star-luu-nien italic' : ''} ${isDvHoa ? 'star-dv-hoa' : ''} ${minorClass} text-[11.5px] leading-[1.35] star-${s.element} ${isHighlight || isDvHoa ? 'font-bold' : 'font-normal opacity-90'} truncate hover:underline"
                     data-star-name="${escapeHtml(s.name)}" data-star-element="${escapeHtml(s.elementVi)}" data-star-brightness="${escapeHtml(s.brightnessFull || s.brightness || '')}" data-star-auspicious="false" data-star-major="false" data-palace-name="${escapeHtml(p.palaceName)}"
                     title="${s.name} - Hành ${s.elementVi} (Click để tra cứu)">
                    ${isHighlight ? '▴ ' : ''}${s.name}${b}
                </div>`;
    }).join("");

    // Footer badges: Tiểu hạn, Lưu niên 2026, Vòng Trường Sinh, Tháng âm
    const tieuHanHighlight = p.isCurrentYearTieuHan
        ? `<span class="text-[11px] font-bold text-amber-300" title="Cung Tiểu Hạn năm xem (${p.yearAgeAtPalace} tuổi)">${p.minorPeriodBranch}</span>`
        : `<span class="text-[10.5px] text-slate-400">${p.minorPeriodBranch}</span>`;

    const luuNienTag = "";

    const majorPeriodClass = p.isCurrentMajorPeriod
        ? "px-1.5 py-0.5 rounded bg-gold-500/25 border border-gold-400 text-gold-300 font-extrabold text-[11px]"
        : "text-[11px] font-bold text-gold-400/90";

    return `
        <div>
            <!-- Top Row of Palace: 3-column grid so palace name is always dead-center -->
            <div class="grid grid-cols-[1fr_auto_1fr] items-center gap-1 pb-1.5 border-b border-slate-800/90">
                <span class="justify-self-start text-[11px] font-semibold text-slate-400 whitespace-nowrap" title="${p.palaceStem} ${p.branchName} (Hành ${p.branchElement})">
                    ${abbreviateStem(p.palaceStem)}.${p.branchName}
                </span>
                <div class="justify-self-center flex items-center gap-1 flex-wrap justify-center text-center">
                    <span class="text-xs sm:text-[13px] font-extrabold tracking-wider whitespace-nowrap ${p.isMenh ? 'text-gold-300' : 'text-slate-100'}">
                        ${p.palaceName}
                    </span>
                    ${menhThanBadge.join("")}
                </div>
                <span class="justify-self-end ${majorPeriodClass} whitespace-nowrap" title="Đại vận 10 năm (${p.majorPeriodStart} - ${p.majorPeriodEnd} tuổi)">
                    ${p.majorPeriodStart}
                </span>
            </div>

            <!-- Major Stars (14 Chính Tinh) -->
            <div class="my-2 min-h-[38px] flex flex-col justify-center items-center border-b border-slate-800/50 pb-1.5">
                ${majorHtml}
            </div>

            <!-- 2 Columns: Cát Tinh (Left) & Hung/Sát Tinh (Right) -->
            <div class="grid grid-cols-2 gap-1.5 min-h-[122px]">
                <div class="space-y-0.5 pr-1 border-r border-slate-800/40">
                    ${goodStarsHtml}
                </div>
                <div class="space-y-0.5 pl-1">
                    ${badStarsHtml}
                </div>
            </div>
        </div>

        <!-- Bottom Footer of Palace -->
        <div class="mt-2 pt-1.5 border-t border-slate-800/90 flex items-center justify-between text-[10.5px] gap-1">
            <div class="flex items-center gap-1 flex-wrap">
                ${tieuHanHighlight}
                ${luuNienTag}
            </div>
            <span class="font-bold text-slate-300 tracking-wide">${p.trangSinhStar}</span>
            <span class="text-slate-400 font-medium">${p.thangAm}</span>
        </div>
    `;
}

function buildThienBanHtml(tb) {
    return `
        <!-- Top Ornate Header -->
        <div class="text-center border-b border-gold-500/30 pb-3">
            <div class="inline-flex items-center gap-2 px-3 py-0.5 rounded-full bg-gold-500/15 border border-gold-500/40 text-gold-300 text-[11px] font-bold uppercase tracking-widest mb-1.5">
                <span>☯</span> THIÊN BÀN TỬ VI ĐẨU SỐ <span>☯</span>
            </div>
            <h2 class="font-serif text-2xl font-extrabold tracking-wide text-gold-300">${escapeHtml(tb.fullName)}</h2>
            <p class="text-xs text-amber-200/90 font-medium mt-0.5">
                ${tb.amDuongNamNu} • ${tb.amDuongLy} • ${tb.thanCuPalace}
            </p>
        </div>

        <!-- Middle Info Table -->
        <div class="grid grid-cols-2 gap-x-4 gap-y-2 text-xs my-3 px-1">
            <div class="p-2.5 rounded-xl bg-obsidian/70 border border-slate-800 space-y-1.5">
                <div class="flex justify-between">
                    <span class="text-slate-400">Dương lịch:</span>
                    <span class="font-bold text-slate-100">${tb.solarDateStr}</span>
                </div>
                <div class="flex justify-between">
                    <span class="text-slate-400">Âm lịch:</span>
                    <span class="font-bold text-gold-300">${tb.lunarDateStr}</span>
                </div>
                <div class="flex justify-between">
                    <span class="text-slate-400">Năm sinh:</span>
                    <span class="font-semibold text-slate-200">${tb.yearCanChi}</span>
                </div>
                <div class="flex justify-between">
                    <span class="text-slate-400">Tháng / Ngày:</span>
                    <span class="font-semibold text-slate-200">${tb.monthCanChi} / ${tb.dayCanChi}</span>
                </div>
                <div class="flex justify-between">
                    <span class="text-slate-400">Giờ sinh:</span>
                    <span class="font-semibold text-amber-300">${tb.hourCanChi}</span>
                </div>
            </div>

            <div class="p-2.5 rounded-xl bg-obsidian/70 border border-slate-800 space-y-1.5">
                <div class="flex justify-between">
                    <span class="text-slate-400">Bản mệnh:</span>
                    <span class="font-bold star-${tb.banMenhElement} text-right">${tb.banMenhName}</span>
                </div>
                <div class="flex justify-between">
                    <span class="text-slate-400">Cục:</span>
                    <span class="font-bold star-${tb.cucElement}">${tb.cucName}</span>
                </div>
                <div class="flex justify-between">
                    <span class="text-slate-400">Chủ Mệnh / Thân:</span>
                    <span class="font-semibold text-slate-200">${tb.menhChu} / ${tb.thanChu}</span>
                </div>
                <div class="flex justify-between">
                    <span class="text-slate-400">Năm xem (${tb.nominalAge}t):</span>
                    <span class="font-bold text-amber-300">${tb.viewYearCanChi}</span>
                </div>
                <div class="flex justify-between">
                    <span class="text-slate-400">Đại vận hiện tại:</span>
                    <span class="font-semibold text-emerald-300">${tb.currentMajorPeriodRange} (${tb.currentMajorPeriodPalace})</span>
                </div>
            </div>
        </div>

        <!-- Cân Xương & Tuần Triệt Box -->
        <div class="space-y-2 text-xs">
            <div class="p-2.5 rounded-xl bg-obsidian/80 border border-gold-500/25">
                <div class="flex items-center justify-between mb-1">
                    <span class="font-bold text-gold-300">⚖ Cân Xương: ${tb.canLuongWeight}</span>
                    <span class="text-[11px] text-slate-400">Tuần: <strong class="text-amber-300">${tb.tuanPosition}</strong> • Triệt: <strong class="text-rose-300">${tb.trietPosition}</strong></span>
                </div>
                <p class="text-[11.5px] italic text-slate-300 leading-snug">"${tb.canLuongPoem}"</p>
                <p class="text-[11px] text-emerald-400/90 mt-1 font-medium">✦ ${tb.menhCucRelation}</p>
            </div>

            <!-- Interactive Center Controls -->
            <div class="flex items-center justify-between gap-2 pt-1">
                <button type="button" onclick="selectPalace(${tb.menhBranchIndex})"
                        class="flex-1 py-1.5 px-2.5 rounded-lg bg-gold-500/20 hover:bg-gold-500/30 border border-gold-500/40 text-gold-300 font-bold text-[11px] transition">
                    🎯 Chiếu Cung Mệnh
                </button>
                <button type="button" onclick="selectPalace(${tb.thanBranchIndex})"
                        class="flex-1 py-1.5 px-2.5 rounded-lg bg-rose-500/20 hover:bg-rose-500/30 border border-rose-500/40 text-rose-300 font-bold text-[11px] transition">
                    🌟 Chiếu Cung Thân
                </button>
                <button type="button" onclick="document.getElementById('interpretationSection').scrollIntoView({behavior:'smooth'})"
                        class="flex-1 py-1.5 px-2.5 rounded-lg bg-slate-800 hover:bg-slate-700 border border-slate-600 text-slate-200 font-bold text-[11px] transition">
                    📖 Xem Luận Giải
                </button>
            </div>
        </div>
    `;
}

/**
 * Khi người dùng click chọn 1 cung bất kỳ:
 * 1. Highlight cung đó + 2 cung Tam Hợp (+4, +8) + 1 cung Xung Chiếu (+6)
 * 2. Vẽ đường nối SVG Tam Hợp (tam giác vàng kim) & Xung Chiếu (đường xanh lam)
 * 3. Vẽ nhãn TUẦN và TRIỆT đúng trên đường biên giữa 2 cung
 * 4. Cập nhật khung Luận Giải Chi Tiết cho cung đang chọn
 */
function selectPalace(branchIndex) {
    if (!currentChartData) return;
    selectedBranchIndex = branchIndex;

    const tamHop1 = (branchIndex + 4) % 12;
    const tamHop2 = (branchIndex + 8) % 12;
    const xungChieu = (branchIndex + 6) % 12;

    for (let b = 0; b < 12; b++) {
        const cell = document.getElementById(`palace-cell-${b}`);
        if (!cell) continue;
        cell.classList.remove("palace-selected", "palace-tamhop", "palace-xungchieu");
        if (b === branchIndex) {
            cell.classList.add("palace-selected");
        } else if (b === tamHop1 || b === tamHop2) {
            cell.classList.add("palace-tamhop");
        } else if (b === xungChieu) {
            cell.classList.add("palace-xungchieu");
        }
    }

    drawSvgLinesAndBadges(branchIndex);
    renderSelectedPalaceDetails(branchIndex);
    highlightQuickNavigatorButton(branchIndex);
}

function drawSvgLinesAndBadges(branchIndex) {
    const grid = document.getElementById("tuviGrid");
    const svg = document.getElementById("chartSvgOverlay");
    if (!grid || !svg || !currentChartData) return;

    const width = grid.clientWidth || grid.scrollWidth;
    const height = grid.clientHeight || grid.scrollHeight;

    svg.setAttribute("viewBox", `0 0 ${width} ${height}`);
    svg.setAttribute("width", width);
    svg.setAttribute("height", height);

    const tamHop1 = (branchIndex + 4) % 12;
    const tamHop2 = (branchIndex + 8) % 12;
    const xungChieu = (branchIndex + 6) % 12;

    const p0 = getPalaceAnchorPoint(branchIndex, grid);
    const p1 = getPalaceAnchorPoint(tamHop1, grid);
    const p2 = getPalaceAnchorPoint(tamHop2, grid);
    const px = getPalaceAnchorPoint(xungChieu, grid);

    // Build SVG elements for Tam Hợp Triangle & Xung Chiếu Axis + Arrowheads + Animated Energy Orbs + Tuần/Triệt badges
    const pathTamHop1 = `M ${p0.x} ${p0.y} L ${p1.x} ${p1.y}`;
    const pathTamHop2 = `M ${p0.x} ${p0.y} L ${p2.x} ${p2.y}`;
    const pathTamHopBase = `M ${p1.x} ${p1.y} L ${p2.x} ${p2.y}`;
    const pathXung = `M ${p0.x} ${p0.y} L ${px.x} ${px.y}`;

    let svgContent = `
        <defs>
            <filter id="glowGold" x="-30%" y="-30%" width="160%" height="160%">
                <feGaussianBlur stdDeviation="2.8" result="blur" />
                <feComposite in="SourceGraphic" in2="blur" operator="over" />
            </filter>
            <filter id="glowCyan" x="-30%" y="-30%" width="160%" height="160%">
                <feGaussianBlur stdDeviation="3" result="blur" />
                <feComposite in="SourceGraphic" in2="blur" operator="over" />
            </filter>
            <marker id="arrowGold" viewBox="0 0 10 10" refX="8.5" refY="5"
                    markerWidth="6.5" markerHeight="6.5" orient="auto-start-reverse">
                <path d="M 1 1.5 L 9 5 L 1 8.5 L 3 5 Z" fill="#fbbf24" class="svg-arrow-head" />
            </marker>
            <marker id="arrowCyan" viewBox="0 0 10 10" refX="8.5" refY="5"
                    markerWidth="7.5" markerHeight="7.5" orient="auto-start-reverse">
                <path d="M 1 1.5 L 9 5 L 1 8.5 L 3 5 Z" fill="#22d3ee" class="svg-arrow-head" />
            </marker>
        </defs>

        <!-- Vùng sáng nền Tam Hợp -->
        <polygon class="svg-tamhop-fill" points="${p0.x},${p0.y} ${p1.x},${p1.y} ${p2.x},${p2.y}"
                 fill="rgba(251, 191, 36, 0.055)" stroke="none" />

        <!-- Đường Tam Hợp có mũi tên hướng từ bản cung tới 2 cung tam hợp -->
        <path class="svg-tamhop" d="${pathTamHop1}"
              fill="none" stroke="#fbbf24" stroke-width="1.9" stroke-dasharray="7,5"
              marker-end="url(#arrowGold)" filter="url(#glowGold)" />
        <path class="svg-tamhop" d="${pathTamHop2}"
              fill="none" stroke="#fbbf24" stroke-width="1.9" stroke-dasharray="7,5"
              marker-end="url(#arrowGold)" filter="url(#glowGold)" />
        <path class="svg-tamhop svg-tamhop-base" d="${pathTamHopBase}"
              fill="none" stroke="rgba(251, 191, 36, 0.72)" stroke-width="1.5" stroke-dasharray="5,5" />

        <!-- Đường Xung Chiếu có mũi tên cyan phát sáng -->
        <path class="svg-xung" d="${pathXung}"
              fill="none" stroke="#22d3ee" stroke-width="2.1" stroke-dasharray="6,4"
              marker-end="url(#arrowCyan)" filter="url(#glowCyan)" />

        <!-- Hạt sáng (energy orb) chạy dọc theo đường mũi tên Tam Hợp & Xung Chiếu -->
        <circle class="svg-orb" r="3.2" fill="#fef08a" filter="url(#glowGold)">
            <animateMotion dur="2.1s" repeatCount="indefinite" path="${pathTamHop1}" />
        </circle>
        <circle class="svg-orb" r="3.2" fill="#fef08a" filter="url(#glowGold)">
            <animateMotion dur="2.1s" begin="0.35s" repeatCount="indefinite" path="${pathTamHop2}" />
        </circle>
        <circle class="svg-orb" r="3.6" fill="#a5f3fc" filter="url(#glowCyan)">
            <animateMotion dur="1.75s" repeatCount="indefinite" path="${pathXung}" />
        </circle>

        <!-- Vòng sóng tỏa ra từ bản cung đang chọn -->
        <circle class="svg-ripple" cx="${p0.x}" cy="${p0.y}" r="5" fill="none" stroke="#fbbf24" stroke-width="1.6" />
        <circle class="svg-ripple svg-ripple-cyan" cx="${px.x}" cy="${px.y}" r="4.5" fill="none" stroke="#22d3ee" stroke-width="1.4" />

        <!-- Điểm nút tại các cung -->
        <circle class="svg-node svg-node-main" cx="${p0.x}" cy="${p0.y}" r="5.2" fill="#fbbf24" stroke="#000" stroke-width="1.5" />
        <circle class="svg-node" cx="${p1.x}" cy="${p1.y}" r="4" fill="#fbbf24" stroke="#000" stroke-width="1.5" />
        <circle class="svg-node" cx="${p2.x}" cy="${p2.y}" r="4" fill="#fbbf24" stroke="#000" stroke-width="1.5" />
        <circle class="svg-node" cx="${px.x}" cy="${px.y}" r="4.2" fill="#22d3ee" stroke="#000" stroke-width="1.5" />
    `;

    // Vẽ nhãn TUẦN và TRIỆT đúng trên ranh giới 2 cung theo bảng màu Sapphire Nightfall Whisper
    const tb = currentChartData.thienBan;
    const samePair = (tb.tuanBranch1 === tb.trietBranch1 && tb.tuanBranch2 === tb.trietBranch2);

    if (samePair) {
        const mid = getBoundaryMidpoint(tb.tuanBranch1, tb.tuanBranch2, grid);
        svgContent += renderSvgPill(mid.x, mid.y, "TUẦN - TRIỆT", "#bae6fd", "#000000", 96);
    } else {
        const tuanMid = getBoundaryMidpoint(tb.tuanBranch1, tb.tuanBranch2, grid);
        const trietMid = getBoundaryMidpoint(tb.trietBranch1, tb.trietBranch2, grid);
        svgContent += renderSvgPill(tuanMid.x, tuanMid.y, "TUẦN", "#bae6fd", "#000000", 54);
        svgContent += renderSvgPill(trietMid.x, trietMid.y, "TRIỆT", "#fca5a5", "#000000", 54);
    }

    svg.innerHTML = svgContent;
}

/**
 * Lấy tọa độ điểm neo chính xác trên mép tiếp giáp với Thiên Bàn trung tâm (không lấn vào tiêu đề cung)
 */
function getPalaceAnchorPoint(branchIndex, grid) {
    const cell = document.getElementById(`palace-cell-${branchIndex}`);
    if (!cell) return { x: 0, y: 0 };

    const x = cell.offsetLeft;
    const y = cell.offsetTop;
    const w = cell.offsetWidth;
    const h = cell.offsetHeight;
    const pos = BRANCH_GRID_POSITIONS[branchIndex];

    // Neo chính xác tại mép trong tiếp giáp Thiên Bàn (0px inset) để không đè lên tên cung
    let ax = x + w / 2;
    let ay = y + h / 2;

    if (pos.row === 1) ay = y + h;
    else if (pos.row === 4) ay = y;

    if (pos.col === 1) ax = x + w;
    else if (pos.col === 4) ax = x;

    return { x: ax, y: ay };
}

/**
 * Tính tọa độ chính xác trên ranh giới 2 cung liên tiếp (mép tiếp giáp Thiên Bàn) để đặt nhãn TUẦN / TRIỆT
 */
function getBoundaryMidpoint(b1, b2, grid) {
    const c1 = document.getElementById(`palace-cell-${b1}`);
    const c2 = document.getElementById(`palace-cell-${b2}`);
    if (!c1 || !c2) return { x: 0, y: 0 };

    const p1 = BRANCH_GRID_POSITIONS[b1];
    const p2 = BRANCH_GRID_POSITIONS[b2];

    // Cặp nằm cùng hàng (Tý-Sửu ở hàng 4, Ngọ-Mùi ở hàng 1): đặt ngay đường viền tiếp giáp Thiên Bàn
    if (p1.row === p2.row) {
        const leftCell = p1.col < p2.col ? c1 : c2;
        const rightCell = p1.col < p2.col ? c2 : c1;
        const mx = (leftCell.offsetLeft + leftCell.offsetWidth + rightCell.offsetLeft) / 2;
        const my = (p1.row === 1) ? (c1.offsetTop + c1.offsetHeight) : (c1.offsetTop - 2);
        return { x: mx, y: my };
    }

    // Cặp nằm cùng cột (Dần-Mão, Thìn-Tỵ ở cột 1; Thân-Dậu, Tuất-Hợi ở cột 4):
    // đặt chính giữa đường ranh giới ngang của 2 cung để không tràn sang góc Thiên Bàn hay đè chữ cung kế bên
    const topCell = p1.row < p2.row ? c1 : c2;
    const bottomCell = p1.row < p2.row ? c2 : c1;
    const my = (topCell.offsetTop + topCell.offsetHeight + bottomCell.offsetTop) / 2;
    const mx = c1.offsetLeft + c1.offsetWidth / 2;
    return { x: mx, y: my };
}

function renderSvgPill(cx, cy, label, textColor, bgColor, width) {
    const height = 18;
    const rx = 9;
    return `
        <g class="svg-pill" transform="translate(${cx - width / 2}, ${cy - height / 2})">
            <rect width="${width}" height="${height}" rx="${rx}"
                  fill="${bgColor}" stroke="${textColor}" stroke-width="1.4" />
            <text x="${width / 2}" y="${height / 2 + 3.2}"
                  text-anchor="middle" fill="${textColor}"
                  font-size="9.5" font-weight="800" font-family="Be Vietnam Pro, sans-serif">
                ${label}
            </text>
        </g>
    `;
}

function renderSelectedPalaceDetails(branchIndex) {
    const p = currentChartData.palaces[branchIndex];
    const p1 = currentChartData.palaces[(branchIndex + 4) % 12];
    const p2 = currentChartData.palaces[(branchIndex + 8) % 12];
    const px = currentChartData.palaces[(branchIndex + 6) % 12];

    document.getElementById("selectedPalaceTitle").textContent =
        `Luận Giải Cung ${p.palaceName} (${p.palaceStem} ${p.branchName} - Hành ${p.branchElement})`;

    document.getElementById("selectedPalaceBadge").textContent =
        `Độ cát lợi: ${p.auspiciousScore}/100`;

    document.getElementById("selectedPalaceSubtitle").textContent =
        `Đại vận: ${p.majorPeriodStart} - ${p.majorPeriodEnd} tuổi • Vòng Tràng Sinh: ${p.trangSinhStar} • Xung chiếu: Cung ${px.palaceName} (${px.branchName})`;

    document.getElementById("tamHopInfoTag").textContent =
        `Tam hợp: ${p.palaceName} (${p.branchName}) - ${p1.palaceName} (${p1.branchName}) - ${p2.palaceName} (${p2.branchName})`;

    document.getElementById("selectedPalaceSummary").textContent = p.interpretationSummary;

    const ul = document.getElementById("selectedPalaceBullets");
    ul.innerHTML = p.detailedBullets.map((item, i) => `
        <li class="bullet-in flex items-start gap-2.5 p-2.5 rounded-lg bg-obsidian/60 border border-slate-800/80" style="--d:${i * 70}ms">
            <span class="text-gold-400 mt-0.5">❖</span>
            <span>${escapeHtml(item)}</span>
        </li>
    `).join("");
}

function renderOverallInterpretation(data) {
    const ov = data.overallInterpretation;
    if (!ov) return;

    document.getElementById("overallPatternTitle").textContent = ov.patternTitle;
    document.getElementById("overallPatternDesc").textContent = ov.patternDescription;

    const pills = document.getElementById("specialPatternsContainer");
    pills.innerHTML = (ov.specialPatterns || []).map(pat => `
        <span class="px-3 py-1 rounded-full text-xs font-semibold bg-gold-500/15 border border-gold-500/35 text-gold-300">
            ✦ ${escapeHtml(pat)}
        </span>
    `).join("");

    document.getElementById("ovPersonality").innerHTML = formatBoldMarkdown(ov.personalityAnalysis);
    document.getElementById("ovCareer").innerHTML = formatBoldMarkdown(ov.careerAnalysis);
    document.getElementById("ovWealth").innerHTML = formatBoldMarkdown(ov.wealthAnalysis);
    document.getElementById("ovLove").innerHTML = formatBoldMarkdown(ov.loveAnalysis);
    document.getElementById("ovHealth").innerHTML = formatBoldMarkdown(ov.healthAnalysis);
    document.getElementById("ovYear2026").innerHTML = formatBoldMarkdown(ov.year2026Analysis);
}

function renderStrengthFocusPanel(data) {
    const scoreBoxEl = document.getElementById("chartOverallScoreBox");
    const barsEl = document.getElementById("strengthBarsContainer");
    const focusEl = document.getElementById("strengthFocusList");
    const post30El = document.getElementById("strengthPost30Box");
    const watchoutEl = document.getElementById("strengthWatchoutBox");
    const badgeEl = document.getElementById("strengthTopBadge");
    if (!barsEl || !focusEl || !post30El || !watchoutEl) return;

    const findPalace = (name) => data.palaces.find(p => p.palaceName === name);

    // Tính điểm trung bình 12 cung và điểm tổng quát có trọng số (theo Hàm số Tử Vi: Mệnh-Phúc-Quan-Tài trọng số cao hơn)
    const palaceWeights = {
        "MỆNH": 0.18, "PHÚC ĐỨC": 0.15, "QUAN LỘC": 0.14, "TÀI BẠCH": 0.14,
        "THIÊN DI": 0.09, "ĐIỀN TRẠCH": 0.09, "PHU THÊ": 0.07, "TẬT ÁCH": 0.05,
        "PHỤ MẪU": 0.0225, "NÔ BỘC": 0.0225, "TỬ TỨC": 0.0225, "HUYNH ĐỆ": 0.0225
    };
    const total12 = data.palaces.reduce((sum, p) => sum + (p.auspiciousScore || 65), 0);
    const avg12 = Math.round((total12 / Math.max(1, data.palaces.length)) * 10) / 10;
    const weightedRaw = data.palaces.reduce((sum, p) => sum + (p.auspiciousScore || 65) * (palaceWeights[p.palaceName] || 0.02), 0);
    const overallScore = Math.round(weightedRaw);

    let rankLabel, rankColor, rankDesc;
    if (overallScore >= 85) {
        rankLabel = "Thượng Cách • Rất Cát Lợi";
        rankColor = "text-emerald-300 bg-emerald-500/15 border-emerald-400/40";
        rankDesc = "Nền tảng Mệnh – Phúc – Tài – Quan đồng bộ vững mạnh, nhiều cát tinh trợ lực và dư địa bứt phá rất lớn trong sự nghiệp lẫn tích sản.";
    } else if (overallScore >= 76) {
        rankLabel = "Khá Vượng • Cát Lợi Ổn Định";
        rankColor = "text-sky-300 bg-sky-500/15 border-sky-400/40";
        rankDesc = "Đa số các trục cốt lõi đều sáng sủa, có thế mạnh nổi bật rõ ràng; biết tập trung đúng mũi nhọn sẽ tạo dựng thành tựu vững bền.";
    } else if (overallScore >= 67) {
        rankLabel = "Trung Bình Khá • Cân Bằng";
        rankColor = "text-amber-300 bg-amber-500/15 border-amber-400/40";
        rankDesc = "Cơ hội và thử thách đan xen hài hòa; lá số phát huy tốt nhất khi đi theo chiến lược chuyên sâu, kỷ luật và tận dụng đúng đại vận thuận.";
    } else if (overallScore >= 58) {
        rankLabel = "Biến Động • Rèn Luyện Thành Tài";
        rankColor = "text-orange-300 bg-orange-500/15 border-orange-400/40";
        rankDesc = "Biên độ thăng trầm cao tạo nhiều bước ngoặt rèn bản lĩnh; chủ động quản trị rủi ro và chọn đúng môi trường sẽ chuyển áp lực thành sức bật.";
    } else {
        rankLabel = "Thử Thách Cao • Cần Thủ Thế";
        rankColor = "text-rose-300 bg-rose-500/15 border-rose-400/40";
        rankDesc = "Giai đoạn đầu có nhiều lực cản đòi hỏi sự bền bỉ; nên ưu tiên an toàn tài chính, giữ sức khỏe và bồi đắp 'Phúc đức thực tại' từng bước chắc chắn.";
    }

    const sortedAll12 = [...data.palaces].sort((a, b) => b.auspiciousScore - a.auspiciousScore);
    const bestPalace = sortedAll12[0];
    const worstPalace = sortedAll12[sortedAll12.length - 1];
    const scoreColorClass = overallScore >= 80 ? "text-emerald-300" : (overallScore >= 68 ? "text-sky-300" : "text-amber-300");

    if (scoreBoxEl) {
        const patternShort = (data.overallInterpretation && data.overallInterpretation.patternTitle)
            ? data.overallInterpretation.patternTitle.replace("Cách Cục: ", "")
            : "Tử Vi Đẩu Số";
        scoreBoxEl.innerHTML = `
            <div class="flex items-center justify-between gap-3">
                <div>
                    <div class="text-[10.5px] uppercase tracking-wider text-slate-400 font-semibold">Điểm Tổng Quát Lá Số</div>
                    <div class="flex items-baseline gap-2 mt-0.5">
                        <span class="text-2xl font-extrabold ${scoreColorClass}">${overallScore}<span class="text-xs font-semibold text-slate-400">/100</span></span>
                        <span class="text-[11px] text-slate-400">(TB 12 cung: <strong class="text-slate-200">${avg12.toFixed(1)}</strong>)</span>
                    </div>
                </div>
                <span class="text-[10.5px] font-bold px-2.5 py-1 rounded-full border ${rankColor} text-right leading-tight">
                    ${rankLabel}
                </span>
            </div>
            <div class="w-full h-2 rounded-full bg-slate-800/90 overflow-hidden">
                <div class="h-full rounded-full bg-gradient-to-r from-sky-400 via-emerald-400 to-amber-300" style="width: ${Math.max(10, Math.min(100, overallScore))}%"></div>
            </div>
            <p class="text-[11.5px] text-slate-200 leading-relaxed">
                <strong>Đánh giá tổng quát:</strong> Thuộc cách <strong>${escapeHtml(patternShort)}</strong> (${escapeHtml(data.thienBan.menhCucRelation)}). ${rankDesc}
                Điểm sáng lớn nhất nằm ở cung <strong>${bestPalace.palaceName} (${bestPalace.auspiciousScore}đ)</strong>, cần lưu tâm nhiều hơn ở cung <strong>${worstPalace.palaceName} (${worstPalace.auspiciousScore}đ)</strong>.
            </p>
        `;
    }

    const coreAxes = [
        {
            palaceName: "QUAN LỘC",
            label: "Sự nghiệp & Chuyên môn",
            icon: "💼",
            action: "Đầu tư chiều sâu chuyên môn, xây dựng uy tín nghề nghiệp và nắm vai trò dẫn dắt/quản trị."
        },
        {
            palaceName: "TÀI BẠCH",
            label: "Tài chính & Kiếm tiền",
            icon: "💰",
            action: "Phát huy tư duy kinh doanh, tối ưu dòng tiền và mở rộng thêm nguồn thu chủ động."
        },
        {
            palaceName: "ĐIỀN TRẠCH",
            label: "Tích sản & Bất động sản",
            icon: "🏠",
            action: "Ưu tiên tích lũy tài sản cố định, bất động sản hoặc đầu tư giá trị dài hạn để giữ chặt thành quả."
        },
        {
            palaceName: "THIÊN DI",
            label: "Ngoại giao & Mở rộng",
            icon: "🌏",
            action: "Chủ động bước ra môi trường lớn, xây dựng mạng lưới đối tác, làm việc đa vùng hoặc hướng ngoại."
        },
        {
            palaceName: "MỆNH",
            label: "Nội lực & Thương hiệu cá nhân",
            icon: "⭐",
            action: "Lấy bản lĩnh tự thân, tư duy độc lập và dấu ấn cá nhân làm lợi thế cạnh tranh cốt lõi."
        },
        {
            palaceName: "PHÚC ĐỨC",
            label: "Phúc ấm & Sức bền tinh thần",
            icon: "🪷",
            action: "Giữ tâm thế vững vàng, tận dụng nền tảng gia đạo/quý nhân và tích lũy phúc đức thực tại."
        }
    ].map(axis => {
        const p = findPalace(axis.palaceName);
        const score = p ? p.auspiciousScore : 65;
        const isThan = p ? p.isThan : false;
        const majorStr = p && p.majorStars && p.majorStars.length > 0
            ? p.majorStars.map(s => `${s.name}${s.brightness ? `(${s.brightness})` : ""}`).join(", ")
            : "Vô Chính Diệu";
        return { ...axis, palace: p, score, isThan, majorStr };
    });

    // Render 6 clickable horizontal score bars
    barsEl.innerHTML = coreAxes.map(item => {
        const barGradient = item.score >= 80
            ? "from-emerald-400 to-teal-500"
            : (item.score >= 68 ? "from-sky-400 to-blue-500" : "from-amber-400 to-orange-500");
        const scoreTextColor = item.score >= 80
            ? "text-emerald-300"
            : (item.score >= 68 ? "text-sky-300" : "text-amber-300");
        const branchIdx = item.palace ? item.palace.branchIndex : 0;

        return `
            <button type="button" onclick="selectPalace(${branchIdx})"
                    class="w-full text-left group p-2 rounded-xl bg-obsidian/70 hover:bg-palaceHover border border-slate-800/80 hover:border-gold-500/40 transition">
                <div class="flex items-center justify-between text-xs mb-1">
                    <span class="font-semibold text-slate-200 group-hover:text-gold-300 transition flex items-center gap-1.5">
                        <span>${item.icon}</span>
                        <span>${item.label}</span>
                        ${item.isThan ? `<span class="text-[9px] px-1.5 py-0.2 rounded bg-sky-500/20 text-sky-300 border border-sky-400/40">THÂN CƯ</span>` : ""}
                    </span>
                    <span class="font-bold ${scoreTextColor}">${item.score}/100</span>
                </div>
                <div class="w-full h-1.5 rounded-full bg-slate-800 overflow-hidden">
                    <div class="h-full rounded-full bg-gradient-to-r ${barGradient}" style="width: ${Math.max(10, Math.min(100, item.score))}%"></div>
                </div>
            </button>
        `;
    }).join("");

    // Top 3 strengths (slight priority boost +2 if Thân cư falls on that axis)
    const rankedStrengths = [...coreAxes].sort((a, b) => (b.score + (b.isThan ? 2 : 0)) - (a.score + (a.isThan ? 2 : 0)));
    const top3 = rankedStrengths.slice(0, 3);

    if (badgeEl && top3.length > 0) {
        badgeEl.textContent = `Mạnh nhất: ${top3[0].palaceName}`;
    }

    focusEl.innerHTML = top3.map((item, idx) => `
        <div onclick="selectPalace(${item.palace ? item.palace.branchIndex : 0})"
             class="cursor-pointer p-2.5 rounded-xl bg-obsidian/90 border border-emerald-500/25 hover:border-emerald-400/50 transition">
            <div class="flex items-center justify-between gap-2 mb-1">
                <span class="text-xs font-bold text-emerald-300">#${idx + 1} ${item.label} (${item.palaceName})</span>
                <span class="text-[10px] font-semibold px-1.5 py-0.5 rounded bg-emerald-500/15 text-emerald-200">${item.score}đ</span>
            </div>
            <p class="text-[11px] text-slate-300 leading-relaxed">${item.action}</p>
            <p class="text-[10px] text-slate-400 mt-1">Chính tinh: <span class="text-gold-300">${escapeHtml(item.majorStr)}</span></p>
        </div>
    `).join("");

    // Post-30 Focus based on Thân Cư
    const thanPalace = data.palaces.find(p => p.isThan);
    const thanAdviceMap = {
        "MỆNH": "Tự lực cánh sinh, kiên định lập trường và tự quyết định vận mệnh bản thân.",
        "PHÚC ĐỨC": "Đời sống tinh thần, gia tộc, uy tín đạo đức và các giá trị bền vững.",
        "QUAN LỘC": "Sự nghiệp, danh vị, chuyên môn sâu và tầm ảnh hưởng trong công việc.",
        "THIÊN DI": "Di chuyển, mở rộng quan hệ xã hội, phát triển ở môi trường mới hoặc phương xa.",
        "TÀI BẠCH": "Kinh doanh, quản trị tài chính, dòng tiền và độc lập về kinh tế.",
        "PHU THÊ": "Hôn nhân, hậu phương gia đình và sự đồng hành cùng người bạn đời."
    };
    const thanKey = thanPalace ? thanPalace.palaceName : "MỆNH";
    const thanAdvice = thanAdviceMap[thanKey] || "Cân bằng sự nghiệp và phát triển bản thân bền vững.";
    post30El.innerHTML = `
        <div class="font-bold text-sky-300 mb-1">⏳ Trọng tâm Hậu vận (sau tuổi 30): ${escapeHtml(data.thienBan.thanCuPalace)}</div>
        <p class="text-[11px] text-slate-300">Từ trung vận trở đi, năng lượng và thành quả thực tế của bạn đổ mạnh nhất vào: <strong>${thanAdvice}</strong></p>
    `;

    // Watchout: 2 lowest-scoring palaces across all 12 palaces
    const weakest = [...data.palaces]
        .sort((a, b) => a.auspiciousScore - b.auspiciousScore)
        .slice(0, 2);
    const watchoutHtml = weakest.map(p =>
        `<span onclick="selectPalace(${p.branchIndex})" class="cursor-pointer underline decoration-amber-400/60 hover:text-amber-200 font-semibold">${p.palaceName} (${p.auspiciousScore}/100)</span>`
    ).join(" và ");
    watchoutEl.innerHTML = `
        <div class="font-bold text-amber-300 mb-1">⚠️ Điểm cần quản trị rủi ro</div>
        <p class="text-[11px] text-slate-300">Hai cung có biên độ áp lực cao hơn mặt bằng chung là ${watchoutHtml}. Nên chủ động phòng ngừa, đi chắc từng bước và không quyết định cảm tính ở các mảng này.</p>
    `;
}

function renderQuickPalaceNavigator(data) {
    const container = document.getElementById("quickPalaceButtons");
    // Sort by standard palaceOrder (0: Mệnh .. 11: Huynh Đệ)
    const sorted = [...data.palaces].sort((a, b) => a.palaceOrder - b.palaceOrder);
    container.innerHTML = sorted.map(p => `
        <button type="button"
                id="quick-btn-${p.branchIndex}"
                onclick="selectPalace(${p.branchIndex})"
                class="quick-palace-btn px-2.5 py-2 rounded-lg text-xs font-semibold border transition text-left flex flex-col justify-between bg-obsidian border-slate-800 hover:border-gold-500/50">
            <span class="text-gold-300 font-bold truncate">${p.palaceName}</span>
            <span class="text-[10px] text-slate-400">${p.branchName} • ĐV ${p.majorPeriodStart}</span>
        </button>
    `).join("");
    highlightQuickNavigatorButton(selectedBranchIndex);
}

function highlightQuickNavigatorButton(branchIndex) {
    document.querySelectorAll(".quick-palace-btn").forEach(btn => {
        btn.classList.remove("border-gold-400", "bg-gold-500/15");
    });
    const active = document.getElementById(`quick-btn-${branchIndex}`);
    if (active) {
        active.classList.add("border-gold-400", "bg-gold-500/15");
    }
}

async function loadSavedHistory() {
    try {
        const res = await fetch("/api/tuvi/history", {
            headers: typeof getAuthHeaders === "function" ? getAuthHeaders() : {}
        });
        if (!res.ok) return;
        const dbList = await res.json();
        const container = document.getElementById("historyList");
        document.getElementById("historyCountBadge").textContent = dbList.length;

        if (dbList.length === 0) {
            container.innerHTML = `<p class="text-xs text-slate-500 italic">Chưa có lá số nào được lưu.</p>`;
            return;
        }

        container.innerHTML = dbList.map(item => {
            const reqStr = encodeURIComponent(item.REQUEST_JSON || "{}");
            return `
                <div class="p-3 rounded-xl bg-obsidian/90 border border-slate-800 hover:border-gold-500/40 transition flex items-center justify-between gap-2">
                    <div class="cursor-pointer flex-1" onclick="restoreChartFromHistory('${reqStr}')">
                        <div class="flex items-center gap-2">
                            <span class="font-bold text-xs text-gold-300">${escapeHtml(item.FULL_NAME)}</span>
                            <span class="text-[10px] px-1.5 py-0.2 rounded bg-slate-800 text-slate-300">${escapeHtml(item.GENDER)}</span>
                        </div>
                        <p class="text-[11px] text-slate-400 mt-0.5">
                            DL: ${item.SOLAR_DATE} • ÂL: ${item.LUNAR_DATE} (${item.HOUR_CAN_CHI})
                        </p>
                        <p class="text-[10.5px] text-amber-300/80">${escapeHtml(item.BAN_MENH)} • ${escapeHtml(item.CUC_NAME)}</p>
                    </div>
                    <button type="button" onclick="deleteHistoryItem(${item.ID})"
                            class="text-slate-500 hover:text-rose-400 text-xs px-2 py-1" title="Xóa lá số">
                        ✕
                    </button>
                </div>
            `;
        }).join("");
    } catch (e) {
        console.error("Failed to load history:", e);
    }
}

function restoreChartFromHistory(encodedJson) {
    try {
        const req = JSON.parse(decodeURIComponent(encodedJson));
        applySampleProfile(req);
        submitChartCalculation(false);
        window.scrollTo({ top: 0, behavior: "smooth" });
    } catch (e) {
        console.error(e);
    }
}

async function deleteHistoryItem(id) {
    try {
        await fetch(`/api/tuvi/history/${id}`, {
            method: "DELETE",
            headers: typeof getAuthHeaders === "function" ? getAuthHeaders() : {}
        });
        loadSavedHistory();
    } catch (e) {
        console.error(e);
    }
}

function saveToLocalStorageHistory(payload, thienBan) {
    try {
        const raw = localStorage.getItem("tuvi_saved_charts");
        const arr = raw ? JSON.parse(raw) : [];
        arr.unshift({
            timestamp: new Date().toISOString(),
            payload,
            summary: `${thienBan.fullName} (${thienBan.solarDateStr} - ${thienBan.banMenhName})`
        });
        localStorage.setItem("tuvi_saved_charts", JSON.stringify(arr.slice(0, 20)));
    } catch (e) {
        // Ignore storage errors
    }
}

async function exportChartAsPng() {
    const target = document.getElementById("tuviChartExportArea");
    const btn = document.getElementById("btnExportPng");
    const oldText = btn.innerHTML;
    btn.innerHTML = "<span>⏳</span> Đang kết xuất...";
    try {
        const canvas = await html2canvas(target, {
            backgroundColor: "#07090e",
            scale: 2,
            useCORS: true
        });
        const link = document.createElement("a");
        const nameSlug = (currentChartData?.thienBan?.fullName || "la-so-tu-vi").replace(/\s+/g, "-");
        link.download = `La-So-Tu-Vi-${nameSlug}.png`;
        link.href = canvas.toDataURL("image/png");
        link.click();
    } catch (e) {
        console.error("Export PNG failed:", e);
    } finally {
        btn.innerHTML = oldText;
    }
}

async function exportChartAsPdf() {
    const target = document.getElementById("tuviChartExportArea");
    const btn = document.getElementById("btnExportPdf");
    const oldText = btn.innerHTML;
    btn.innerHTML = "<span>⏳</span> Đang tạo PDF...";
    try {
        const canvas = await html2canvas(target, {
            backgroundColor: "#07090e",
            scale: 2,
            useCORS: true
        });
        const imgData = canvas.toDataURL("image/png");
        const { jsPDF } = window.jspdf;
        const pdf = new jsPDF({
            orientation: "landscape",
            unit: "px",
            format: [canvas.width / 2, canvas.height / 2]
        });
        pdf.addImage(imgData, "PNG", 0, 0, canvas.width / 2, canvas.height / 2);
        const nameSlug = (currentChartData?.thienBan?.fullName || "la-so-tu-vi").replace(/\s+/g, "-");
        pdf.save(`La-So-Tu-Vi-${nameSlug}.pdf`);
    } catch (e) {
        console.error("Export PDF failed:", e);
    } finally {
        btn.innerHTML = oldText;
    }
}

function formatBoldMarkdown(text) {
    if (!text) return "";
    return escapeHtml(text).replace(/\*\*(.+?)\*\*/g, '<strong class="text-gold-300 font-semibold">$1</strong>');
}

function escapeHtml(str) {
    if (!str) return "";
    return String(str)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;");
}


/* ================= AUTHENTICATION (ĐĂNG NHẬP / ĐĂNG KÝ) ================= */

let currentAuthUser = null;

document.addEventListener("DOMContentLoaded", () => {
    initAuthSystem();
});

function getAuthToken() {
    return localStorage.getItem("tuvi_auth_token") || "";
}

function getAuthHeaders() {
    const token = getAuthToken();
    const headers = { "Content-Type": "application/json" };
    if (token) {
        headers["Authorization"] = `Bearer ${token}`;
    }
    return headers;
}

function initAuthSystem() {
    const modal = document.getElementById("authModal");
    const btnOpenLogin = document.getElementById("btnOpenLogin");
    const btnOpenRegister = document.getElementById("btnOpenRegister");
    const btnClose = document.getElementById("btnCloseAuthModal");
    const tabLoginBtn = document.getElementById("tabLoginBtn");
    const tabRegisterBtn = document.getElementById("tabRegisterBtn");
    const loginForm = document.getElementById("loginForm");
    const registerForm = document.getElementById("registerForm");
    const btnLogout = document.getElementById("btnLogout");

    if (!modal) return;

    btnOpenLogin?.addEventListener("click", () => openAuthModal("LOGIN"));
    btnOpenRegister?.addEventListener("click", () => openAuthModal("REGISTER"));
    btnClose?.addEventListener("click", closeAuthModal);

    modal.addEventListener("click", (e) => {
        if (e.target === modal) closeAuthModal();
    });

    tabLoginBtn?.addEventListener("click", () => switchAuthTab("LOGIN"));
    tabRegisterBtn?.addEventListener("click", () => switchAuthTab("REGISTER"));

    document.getElementById("btnFillDemoUser")?.addEventListener("click", () => {
        document.getElementById("loginUsername").value = "minhquan";
        document.getElementById("loginPassword").value = "123456";
    });

    document.getElementById("btnFillDemoAdmin")?.addEventListener("click", () => {
        document.getElementById("loginUsername").value = "admin";
        document.getElementById("loginPassword").value = "admin123";
    });

    loginForm?.addEventListener("submit", handleLoginSubmit);
    registerForm?.addEventListener("submit", handleRegisterSubmit);
    btnLogout?.addEventListener("click", handleLogout);

    checkExistingSession();
}

function openAuthModal(mode = "LOGIN") {
    const modal = document.getElementById("authModal");
    modal.classList.remove("hidden");
    modal.classList.add("flex");
    hideAuthAlert();
    switchAuthTab(mode);
}

function closeAuthModal() {
    const modal = document.getElementById("authModal");
    modal.classList.add("hidden");
    modal.classList.remove("flex");
}

function switchAuthTab(mode) {
    const tabLoginBtn = document.getElementById("tabLoginBtn");
    const tabRegisterBtn = document.getElementById("tabRegisterBtn");
    const loginForm = document.getElementById("loginForm");
    const registerForm = document.getElementById("registerForm");
    hideAuthAlert();

    if (mode === "REGISTER") {
        loginForm.classList.add("hidden");
        registerForm.classList.remove("hidden");
        tabRegisterBtn.className = "py-3 text-center border-b-2 border-sky-400 text-sky-300 bg-sky-500/10 transition";
        tabLoginBtn.className = "py-3 text-center border-b-2 border-transparent text-slate-400 hover:text-slate-200 transition";
    } else {
        registerForm.classList.add("hidden");
        loginForm.classList.remove("hidden");
        tabLoginBtn.className = "py-3 text-center border-b-2 border-sky-400 text-sky-300 bg-sky-500/10 transition";
        tabRegisterBtn.className = "py-3 text-center border-b-2 border-transparent text-slate-400 hover:text-slate-200 transition";
    }
}

function showAuthAlert(msg, isSuccess = false) {
    const box = document.getElementById("authAlertBox");
    box.textContent = msg;
    box.className = isSuccess
        ? "p-3 rounded-lg text-xs font-semibold border bg-emerald-500/15 border-emerald-500/40 text-emerald-300"
        : "p-3 rounded-lg text-xs font-semibold border bg-rose-500/15 border-rose-500/40 text-rose-300";
}

function hideAuthAlert() {
    const box = document.getElementById("authAlertBox");
    if (box) box.className = "hidden";
}

async function handleLoginSubmit(e) {
    e.preventDefault();
    const usernameOrEmail = document.getElementById("loginUsername").value.trim();
    const password = document.getElementById("loginPassword").value;

    try {
        const res = await fetch("/api/auth/login", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ usernameOrEmail, password })
        });
        const data = await res.json();
        if (!res.ok || !data.success) {
            showAuthAlert(data.message || "Đăng nhập thất bại.");
            return;
        }
        onAuthSuccess(data.user);
        showAuthAlert("Đăng nhập thành công!", true);
        setTimeout(closeAuthModal, 400);
    } catch (err) {
        showAuthAlert("Lỗi kết nối máy chủ khi đăng nhập.");
    }
}

async function handleRegisterSubmit(e) {
    e.preventDefault();
    const fullName = document.getElementById("regFullName").value.trim();
    const username = document.getElementById("regUsername").value.trim();
    const email = document.getElementById("regEmail").value.trim();
    const password = document.getElementById("regPassword").value;

    try {
        const res = await fetch("/api/auth/register", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ fullName, username, email, password })
        });
        const data = await res.json();
        if (!res.ok || !data.success) {
            showAuthAlert(data.message || "Đăng ký thất bại.");
            return;
        }
        onAuthSuccess(data.user);
        showAuthAlert("Đăng ký tài khoản thành công!", true);
        setTimeout(closeAuthModal, 400);
    } catch (err) {
        showAuthAlert("Lỗi kết nối máy chủ khi đăng ký.");
    }
}

async function checkExistingSession() {
    const token = getAuthToken();
    if (!token) {
        updateAuthHeaderUI(null);
        return;
    }
    try {
        const res = await fetch("/api/auth/me", {
            headers: getAuthHeaders()
        });
        if (!res.ok) {
            localStorage.removeItem("tuvi_auth_token");
            updateAuthHeaderUI(null);
            return;
        }
        const data = await res.json();
        if (data.authenticated && data.user) {
            currentAuthUser = data.user;
            updateAuthHeaderUI(data.user);
            loadSavedHistory();
        }
    } catch (e) {
        updateAuthHeaderUI(null);
    }
}

function onAuthSuccess(user) {
    currentAuthUser = user;
    if (user.token) {
        localStorage.setItem("tuvi_auth_token", user.token);
    }
    updateAuthHeaderUI(user);
    loadSavedHistory();
}

async function handleLogout() {
    try {
        await fetch("/api/auth/logout", {
            method: "POST",
            headers: getAuthHeaders()
        });
    } catch (e) {
        // ignore
    }
    currentAuthUser = null;
    localStorage.removeItem("tuvi_auth_token");
    updateAuthHeaderUI(null);
    loadSavedHistory();
}

function updateAuthHeaderUI(user) {
    const guestArea = document.getElementById("authGuestArea");
    const userArea = document.getElementById("authUserArea");
    if (!guestArea || !userArea) return;

    if (user) {
        guestArea.classList.add("hidden");
        guestArea.classList.remove("flex");
        userArea.classList.remove("hidden");
        userArea.classList.add("flex");
        document.getElementById("headerUserName").textContent = user.fullName || user.username;
        document.getElementById("headerUserRole").textContent =
            user.role === "ADMIN" ? "Quản trị viên • @" + user.username : "Thành viên • @" + user.username;
    } else {
        userArea.classList.add("hidden");
        userArea.classList.remove("flex");
        guestArea.classList.remove("hidden");
        guestArea.classList.add("flex");
    }
}


/* ================= BẢN COPY LÁ SỐ BẰNG CHỮ (TEXT / MARKDOWN) ================= */

document.addEventListener("DOMContentLoaded", () => {
    const btnCopyText = document.getElementById("btnCopyTextChart");
    const modal = document.getElementById("textChartModal");
    const btnClose = document.getElementById("btnCloseTextChartModal");
    const btnCopyAgain = document.getElementById("btnCopyAgainTextChart");
    const btnDownloadTxt = document.getElementById("btnDownloadTxtChart");

    btnCopyText?.addEventListener("click", openAndCopyTextChart);
    btnClose?.addEventListener("click", () => {
        modal.classList.add("hidden");
        modal.classList.remove("flex");
    });
    modal?.addEventListener("click", (e) => {
        if (e.target === modal) {
            modal.classList.add("hidden");
            modal.classList.remove("flex");
        }
    });

    btnCopyAgain?.addEventListener("click", () => {
        const ta = document.getElementById("textChartTextarea");
        copyStringToClipboard(ta.value);
    });

    btnDownloadTxt?.addEventListener("click", () => {
        const ta = document.getElementById("textChartTextarea");
        const blob = new Blob([ta.value], { type: "text/plain;charset=utf-8" });
        const link = document.createElement("a");
        const nameSlug = (currentChartData?.thienBan?.fullName || "la-so-tu-vi").replace(/\s+/g, "-");
        link.download = `La-So-Tu-Vi-${nameSlug}.txt`;
        link.href = URL.createObjectURL(blob);
        link.click();
    });
});

function buildTextChartContent(data) {
    if (!data || !data.thienBan) return "";
    const tb = data.thienBan;
    const lines = [];

    lines.push("======================================================================");
    lines.push("                 LÁ SỐ TỬ VI ĐẨU SỐ (BẢN VĂN BẢN)                    ");
    lines.push("======================================================================");
    lines.push("");
    lines.push("I. THÔNG TIN THIÊN BÀN");
    lines.push("----------------------------------------------------------------------");
    lines.push(`- Họ và Tên       : ${tb.fullName}`);
    lines.push(`- Âm Dương / Phái : ${tb.amDuongNamNu} (${tb.amDuongLy})`);
    lines.push(`- Dương lịch      : ${tb.solarDateStr}`);
    lines.push(`- Âm lịch         : ${tb.lunarDateStr}`);
    lines.push(`- Bát tự Can Chi  : Năm ${tb.yearCanChi} | Tháng ${tb.monthCanChi} | Ngày ${tb.dayCanChi} | Giờ ${tb.hourCanChi}`);
    lines.push(`- Bản mệnh        : ${tb.banMenhName}`);
    lines.push(`- Cục             : ${tb.cucName} (${tb.menhCucRelation})`);
    lines.push(`- Mệnh / Thân     : Mệnh tại ${ data.palaces[tb.menhBranchIndex].palaceStem } ${ data.palaces[tb.menhBranchIndex].branchName } | ${tb.thanCuPalace} (${ data.palaces[tb.thanBranchIndex].palaceStem } ${ data.palaces[tb.thanBranchIndex].branchName })`);
    lines.push(`- Chủ Mệnh / Thân : Mệnh chủ ${tb.menhChu} | Thân chủ ${tb.thanChu}`);
    lines.push(`- Tuần / Triệt    : Tuần tại [${tb.tuanPosition}] | Triệt tại [${tb.trietPosition}]`);
    lines.push(`- Cân Xương       : ${tb.canLuongWeight} ("${tb.canLuongPoem}")`);
    lines.push(`- Năm xem hạn     : ${tb.viewYearCanChi} (${tb.nominalAge} tuổi âm) | Đại vận hiện tại: ${tb.currentMajorPeriodRange} tại ${tb.currentMajorPeriodPalace}`);
    lines.push("");
    lines.push("II. CHI TIẾT 12 CUNG ĐỊA BÀN");
    lines.push("----------------------------------------------------------------------");

    // Sắp xếp theo thứ tự 12 cung chuẩn từ Mệnh (palaceOrder 0..11)
    const sortedPalaces = [...data.palaces].sort((a, b) => a.palaceOrder - b.palaceOrder);

    sortedPalaces.forEach((p, idx) => {
        const tags = [];
        if (p.isMenh) tags.push("MỆNH");
        if (p.isThan) tags.push("THÂN");
        if (p.hasTuan) tags.push("TUẦN");
        if (p.hasTriet) tags.push("TRIỆT");
        const tagStr = tags.length > 0 ? ` [${tags.join(" - ")}]` : "";

        const majorStr = p.majorStars.length === 0
            ? "Vô Chính Diệu"
            : p.majorStars.map(s => `${s.name}${s.brightness ? "(" + s.brightness + ")" : ""}${s.hoaType ? " [Hóa " + s.hoaType + "]" : ""}`).join(", ");

        const goodStr = p.goodStars.map(s => `${s.name}${s.brightness ? "(" + s.brightness + ")" : ""}`).join(", ") || "(Không có)";
        const badStr = p.badStars.map(s => `${s.name}${s.brightness ? "(" + s.brightness + ")" : ""}`).join(", ") || "(Không có)";

        lines.push(`${idx + 1}. CUNG ${p.palaceName}${tagStr} — Tại ${p.palaceStem} ${p.branchName} (Hành ${p.branchElement})`);
        lines.push(`   • Đại vận: ${p.majorPeriodStart} - ${p.majorPeriodEnd} tuổi | Tiểu hạn: ${p.minorPeriodBranch}${p.isCurrentYearTieuHan ? " (Tiểu hạn năm xem " + p.yearAgeAtPalace + "t)" : ""} | Vòng Trường Sinh: ${p.trangSinhStar} | Nguyệt hạn: ${p.thangAm}`);
        lines.push(`   • Chính tinh : ${majorStr}`);
        lines.push(`   • Cát tinh   : ${goodStr}`);
        lines.push(`   • Hung/Sát   : ${badStr}`);
        lines.push("");
    });

    return lines.join("\n");
}

async function openAndCopyTextChart() {
    if (!currentChartData) return;
    const text = buildTextChartContent(currentChartData);
    const modal = document.getElementById("textChartModal");
    const ta = document.getElementById("textChartTextarea");
    ta.value = text;

    modal.classList.remove("hidden");
    modal.classList.add("flex");
    await copyStringToClipboard(text);
}

async function copyStringToClipboard(text) {
    const badge = document.getElementById("copyStatusBadge");
    try {
        await navigator.clipboard.writeText(text);
        if (badge) {
            badge.textContent = "✓ Đã copy toàn bộ lá số vào Clipboard!";
            badge.className = "px-3 py-1 rounded-full text-xs font-bold bg-emerald-500/20 border border-emerald-400/50 text-emerald-300";
        }
    } catch (e) {
        const ta = document.getElementById("textChartTextarea");
        ta.select();
        document.execCommand("copy");
        if (badge) {
            badge.textContent = "✓ Đã chọn & copy toàn bộ văn bản lá số!";
        }
    }
}


/* ================= TRỢ LÝ AI TỬ VI (GOOGLE GEMINI) ================= */

let aiChatHistory = [];
let aiLastChartSignature = "";
let aiIsLoading = false;

document.addEventListener("DOMContentLoaded", () => {
    const drawer = document.getElementById("aiChatDrawer");
    const btnFloat = document.getElementById("btnFloatingAiChat");
    const btnHeaderDeep = document.getElementById("btnOpenAiDeep");
    const btnClose = document.getElementById("btnCloseAiDrawer");
    const btnClear = document.getElementById("btnClearAiChat");
    const btnRunDeep = document.getElementById("btnRunDeepAnalysis");
    const btnAskSelected = document.getElementById("btnAskSelectedPalace");
    const form = document.getElementById("aiChatForm");
    const input = document.getElementById("aiQuestionInput");

    const openDrawer = () => {
        syncAiChartContext();
        drawer.classList.remove("hidden");
        drawer.classList.add("flex");
        input?.focus();
    };

    const closeDrawer = () => {
        drawer.classList.add("hidden");
        drawer.classList.remove("flex");
    };

    btnFloat?.addEventListener("click", openDrawer);
    btnClose?.addEventListener("click", closeDrawer);
    drawer?.addEventListener("click", (e) => {
        if (e.target === drawer) closeDrawer();
    });

    btnHeaderDeep?.addEventListener("click", () => {
        openDrawer();
        requestAiResponse({ mode: "deep", displayLabel: "📜 Yêu cầu AI Luận Giải Chuyên Sâu 6 Trụ Cột cho toàn lá số" });
    });

    btnRunDeep?.addEventListener("click", () => {
        requestAiResponse({ mode: "deep", displayLabel: "📜 Yêu cầu AI Luận Giải Chuyên Sâu 6 Trụ Cột cho toàn lá số" });
    });

    btnClear?.addEventListener("click", () => {
        aiChatHistory = [];
        resetAiMessagesBox();
    });

    document.querySelectorAll(".ai-chip").forEach((chip) => {
        chip.addEventListener("click", () => {
            const prompt = chip.getAttribute("data-prompt");
            if (prompt) {
                requestAiResponse({ mode: "chat", question: prompt });
            }
        });
    });

    btnAskSelected?.addEventListener("click", () => {
        if (!currentChartData || !currentChartData.palaces) return;
        const p = currentChartData.palaces[selectedBranchIndex];
        if (!p) return;
        const q = `Hãy phân tích thật chi tiết cung ${p.palaceName} (tại ${p.palaceStem} ${p.branchName}) trên lá số này, bao gồm chính tinh, phụ tinh, ảnh hưởng của Tam Hợp / Xung Chiếu và lời khuyên thực tế.`;
        requestAiResponse({ mode: "chat", question: q });
    });

    input?.addEventListener("keydown", (e) => {
        if (e.key === "Enter" && !e.shiftKey) {
            e.preventDefault();
            form?.requestSubmit();
        }
    });

    form?.addEventListener("submit", (e) => {
        e.preventDefault();
        const q = (input?.value || "").trim();
        if (!q || aiIsLoading) return;
        input.value = "";
        requestAiResponse({ mode: "chat", question: q });
    });
});

function getCurrentChartSignature() {
    if (!currentChartData?.thienBan) return "";
    const tb = currentChartData.thienBan;
    const school = document.getElementById("schoolSelect")?.value || "VIETNAM_TAN_BIEN";
    return `${tb.fullName}|${tb.solarDateStr}|${tb.hourCanChi}|${tb.viewYearCanChi}|${school}`;
}

function syncAiChartContext() {
    const label = document.getElementById("aiChartContextLabel");
    if (!currentChartData?.thienBan) {
        if (label) label.textContent = "Chưa có lá số nào được lập.";
        return;
    }
    const tb = currentChartData.thienBan;
    if (label) {
        label.textContent = `${tb.fullName} • ${tb.banMenhName} • Năm ${tb.viewYearCanChi}`;
    }
    const sig = getCurrentChartSignature();
    if (aiLastChartSignature && aiLastChartSignature !== sig) {
        aiChatHistory = [];
        resetAiMessagesBox();
    }
    aiLastChartSignature = sig;
}

function resetAiMessagesBox() {
    const box = document.getElementById("aiChatMessages");
    if (!box) return;
    const tb = currentChartData?.thienBan;
    const nameStr = tb ? `của <strong>${escapeHtmlSafe(tb.fullName)}</strong>` : "đang hiển thị";
    box.innerHTML = `
        <div class="p-3.5 rounded-xl bg-slate-900/90 border border-sky-500/25 text-xs text-slate-200 leading-relaxed">
            <div class="font-bold text-sky-300 mb-1">✦ Trợ Lý AI Tử Vi (Gemini) đã sẵn sàng</div>
            Tôi đang đọc trực tiếp toàn bộ 12 cung, chính tinh, phụ tinh, Tứ Hóa và Đại Tiểu Vận ${nameStr}.<br/>
            Bạn có thể bấm <strong>Luận Chuyên Sâu</strong> hoặc đặt câu hỏi cụ thể bên dưới!
        </div>
    `;
}

async function requestAiResponse({ mode, question, displayLabel }) {
    if (aiIsLoading) return;
    if (!currentChartData) {
        appendAiBubble("error", "Vui lòng lập một lá số trước khi hỏi AI.");
        return;
    }

    syncAiChartContext();
    aiIsLoading = true;
    const sendBtn = document.getElementById("btnSendAiQuestion");
    if (sendBtn) {
        sendBtn.disabled = true;
        sendBtn.textContent = "...";
    }

    const userVisibleText = displayLabel || question;
    appendAiBubble("user", userVisibleText);
    const loadingEl = appendAiLoadingBubble();

    const model = document.getElementById("aiModelSelect")?.value || "gemini-3.5-flash-lite";

    try {
        const res = await fetch("/api/tuvi/ai/ask-stream", {
            method: "POST",
            headers: { "Content-Type": "application/json", ...getAuthHeaders() },
            body: JSON.stringify({
                chartRequest: getFormPayload(),
                mode: mode || "chat",
                question: question || "",
                model,
                selectedPalaceBranch: selectedBranchIndex,
                history: aiChatHistory.slice(-8)
            })
        });

        if (!res.ok || !res.body) {
            let errText = "Không thể kết nối Gemini AI. Vui lòng thử lại.";
            try {
                const errJson = await res.json();
                if (errJson?.error) errText = errJson.error;
            } catch (_) {}
            loadingEl.remove();
            appendAiBubble("error", errText);
            return;
        }

        const reader = res.body.getReader();
        const decoder = new TextDecoder("utf-8");
        let buffer = "";
        let fullText = "";
        let modelUsed = model;
        let notice = "";
        let streamBubble = null;
        let streamError = "";

        const ensureStreamBubble = () => {
            if (!streamBubble) {
                loadingEl.remove();
                streamBubble = createStreamingAiBubble(modelUsed, notice);
            }
            return streamBubble;
        };

        const processEventBlock = (block) => {
            let eventName = "message";
            const dataLines = [];
            for (const rawLine of block.split(/\r?\n/)) {
                if (rawLine.startsWith("event:")) eventName = rawLine.slice(6).trim();
                else if (rawLine.startsWith("data:")) dataLines.push(rawLine.slice(5).trim());
            }
            if (!dataLines.length) return;
            const payloadStr = dataLines.join("\n");
            let payload;
            try { payload = JSON.parse(payloadStr); } catch (_) { return; }

            if (eventName === "meta") {
                if (payload.modelUsed) modelUsed = payload.modelUsed;
                if (payload.notice) notice = payload.notice;
                if (streamBubble) updateStreamingAiBubbleMeta(streamBubble, modelUsed, notice);
            } else if (eventName === "chunk" && payload.text) {
                fullText += payload.text;
                const b = ensureStreamBubble();
                b.markdownEl.innerHTML = renderSimpleMarkdown(fullText);
                const box = document.getElementById("aiChatMessages");
                if (box) box.scrollTop = box.scrollHeight;
            } else if (eventName === "error") {
                streamError = payload.error || "Gemini AI gặp lỗi khi phản hồi.";
            }
        };

        while (true) {
            const { value, done } = await reader.read();
            if (done) break;
            buffer += decoder.decode(value, { stream: true });
            const blocks = buffer.split(/\r?\n\r?\n/);
            buffer = blocks.pop() || "";
            for (const block of blocks) {
                if (block.trim()) processEventBlock(block);
            }
        }
        if (buffer.trim()) processEventBlock(buffer);

        if (streamError) {
            if (!streamBubble) loadingEl.remove();
            appendAiBubble("error", streamError);
            return;
        }

        if (!fullText) {
            if (!streamBubble) loadingEl.remove();
            appendAiBubble("error", "Nội dung phản hồi từ Gemini AI bị trống.");
            return;
        }

        if (streamBubble) {
            streamBubble.finalize(fullText);
        }

        if (mode === "chat" && question) {
            aiChatHistory.push({ role: "user", text: question });
            aiChatHistory.push({ role: "model", text: fullText });
        } else if (mode === "deep") {
            aiChatHistory.push({ role: "user", text: "Luận giải chuyên sâu toàn lá số 6 trụ cột." });
            aiChatHistory.push({ role: "model", text: fullText });
        }
    } catch (err) {
        loadingEl.remove();
        appendAiBubble("error", "Lỗi kết nối máy chủ AI: " + err.message);
    } finally {
        aiIsLoading = false;
        if (sendBtn) {
            sendBtn.disabled = false;
            sendBtn.textContent = "Gửi";
        }
    }
}

function createStreamingAiBubble(modelUsed, notice) {
    const box = document.getElementById("aiChatMessages");
    const wrap = document.createElement("div");
    wrap.className = "p-3.5 rounded-2xl rounded-bl-sm bg-slate-900/95 border border-slate-700/80 text-xs sm:text-[13px] text-slate-200 leading-relaxed space-y-2";
    wrap.innerHTML = `
        <div class="flex items-center justify-between gap-2 pb-1.5 mb-1 border-b border-slate-800 text-[10px] text-slate-400">
            <span class="ai-model-badge text-sky-300 font-semibold">✨ ${escapeHtmlSafe(modelUsed || "")} • Đang trả lời...</span>
            <button type="button" class="btn-copy-ai-msg hidden text-slate-400 hover:text-sky-300 transition">📋 Copy</button>
        </div>
        <div class="ai-notice-slot ${notice ? "" : "hidden"} p-2 rounded-lg bg-amber-500/10 border border-amber-400/30 text-[11px] text-amber-200">${escapeHtmlSafe(notice || "")}</div>
        <div class="ai-markdown"></div>
    `;
    box.appendChild(wrap);
    box.scrollTop = box.scrollHeight;
    const markdownEl = wrap.querySelector(".ai-markdown");
    const badgeEl = wrap.querySelector(".ai-model-badge");
    const noticeEl = wrap.querySelector(".ai-notice-slot");
    const copyBtn = wrap.querySelector(".btn-copy-ai-msg");
    return {
        wrap,
        markdownEl,
        badgeEl,
        noticeEl,
        finalize(finalText) {
            if (badgeEl) badgeEl.textContent = `✨ ${modelUsed || "Gemini AI"}`;
            if (copyBtn) {
                copyBtn.classList.remove("hidden");
                copyBtn.addEventListener("click", () => {
                    navigator.clipboard?.writeText(finalText);
                    copyBtn.textContent = "✓ Đã copy";
                    setTimeout(() => { copyBtn.textContent = "📋 Copy"; }, 1800);
                });
            }
        }
    };
}

function updateStreamingAiBubbleMeta(bubble, modelUsed, notice) {
    if (bubble.badgeEl && modelUsed) {
        bubble.badgeEl.textContent = `✨ ${modelUsed} • Đang trả lời...`;
    }
    if (bubble.noticeEl && notice) {
        bubble.noticeEl.textContent = notice;
        bubble.noticeEl.classList.remove("hidden");
    }
}

function appendAiLoadingBubble() {
    const box = document.getElementById("aiChatMessages");
    const div = document.createElement("div");
    div.className = "p-3.5 rounded-xl bg-slate-900/90 border border-sky-500/25 text-xs text-sky-300 flex items-center gap-2";
    div.innerHTML = `
        <span>Đang phân tích tinh bàn bằng Gemini AI</span>
        <span class="inline-flex gap-1 items-center"><span class="ai-dot"></span><span class="ai-dot"></span><span class="ai-dot"></span></span>
    `;
    box.appendChild(div);
    box.scrollTop = box.scrollHeight;
    return div;
}

function appendAiBubble(type, content, modelUsed, notice) {
    const box = document.getElementById("aiChatMessages");
    const wrap = document.createElement("div");

    if (type === "user") {
        wrap.className = "flex justify-end";
        wrap.innerHTML = `
            <div class="max-w-[85%] px-3.5 py-2.5 rounded-2xl rounded-br-sm bg-sky-500/20 border border-sky-400/40 text-xs sm:text-sm text-sky-100 leading-relaxed">
                ${escapeHtmlSafe(content).replace(/\n/g, "<br/>")}
            </div>
        `;
    } else if (type === "error") {
        wrap.className = "p-3 rounded-xl bg-rose-950/60 border border-rose-500/40 text-xs text-rose-200 leading-relaxed";
        wrap.textContent = "⚠️ " + content;
    } else {
        wrap.className = "p-3.5 rounded-2xl rounded-bl-sm bg-slate-900/95 border border-slate-700/80 text-xs sm:text-[13px] text-slate-200 leading-relaxed space-y-2";
        const badgeHtml = modelUsed
            ? `<div class="flex items-center justify-between gap-2 pb-1.5 mb-1 border-b border-slate-800 text-[10px] text-slate-400">
                   <span class="text-sky-300 font-semibold">✨ ${escapeHtmlSafe(modelUsed)}</span>
                   <button type="button" class="btn-copy-ai-msg text-slate-400 hover:text-sky-300 transition">📋 Copy</button>
               </div>`
            : "";
        const noticeHtml = notice
            ? `<div class="p-2 rounded-lg bg-amber-500/10 border border-amber-400/30 text-[11px] text-amber-200">${escapeHtmlSafe(notice)}</div>`
            : "";
        wrap.innerHTML = `${badgeHtml}${noticeHtml}<div class="ai-markdown">${renderSimpleMarkdown(content)}</div>`;

        const copyBtn = wrap.querySelector(".btn-copy-ai-msg");
        copyBtn?.addEventListener("click", () => {
            navigator.clipboard?.writeText(content);
            copyBtn.textContent = "✓ Đã copy";
            setTimeout(() => { copyBtn.textContent = "📋 Copy"; }, 1800);
        });
    }

    box.appendChild(wrap);
    box.scrollTop = box.scrollHeight;
}

function escapeHtmlSafe(str) {
    return String(str || "")
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;");
}

function renderSimpleMarkdown(md) {
    const escaped = escapeHtmlSafe(md);
    const lines = escaped.split(/\r?\n/);
    let html = "";
    let inUl = false;
    let inOl = false;

    const closeLists = () => {
        if (inUl) { html += "</ul>"; inUl = false; }
        if (inOl) { html += "</ol>"; inOl = false; }
    };

    const formatInline = (text) => text
        .replace(/`([^`]+)`/g, "<code>$1</code>")
        .replace(/\*\*([^*]+)\*\*/g, "<strong>$1</strong>")
        .replace(/\*([^*]+)\*/g, "<em>$1</em>");

    for (const rawLine of lines) {
        const line = rawLine.trim();
        if (!line) {
            closeLists();
            continue;
        }
        const hMatch = line.match(/^(#{1,4})\s+(.+)$/);
        if (hMatch) {
            closeLists();
            const level = hMatch[1].length;
            html += `<h${level}>${formatInline(hMatch[2])}</h${level}>`;
            continue;
        }
        const ulMatch = line.match(/^[-*•]\s+(.+)$/);
        if (ulMatch) {
            if (inOl) { html += "</ol>"; inOl = false; }
            if (!inUl) { html += "<ul>"; inUl = true; }
            html += `<li>${formatInline(ulMatch[1])}</li>`;
            continue;
        }
        const olMatch = line.match(/^\d+\.\s+(.+)$/);
        if (olMatch) {
            if (inUl) { html += "</ul>"; inUl = false; }
            if (!inOl) { html += "<ol>"; inOl = true; }
            html += `<li>${formatInline(olMatch[1])}</li>`;
            continue;
        }
        closeLists();
        html += `<p>${formatInline(line)}</p>`;
    }
    closeLists();
    return html;
}
