/**
 * Tử Vi Đẩu Số Chân Truyền - Module Tính Năng Nâng Cao (features.js)
 * - Bật/tắt Sao Lưu năm xem & chuyển nhanh năm xem
 * - Theme Giấy Dó Cổ Điển (Sáng / In Ấn) <-> Huyền Học Tối
 * - Chia sẻ Link lá số (Shareable URL)
 * - Chế độ xem Mobile 12 cung dạng thẻ
 * - Biểu đồ Timeline Đại Vận 10 năm
 * - Click tra cứu nhanh từng sao (Popup từ điển sao + Hỏi AI)
 * - Công cụ Định Giờ Sinh (đối chiếu 3 giờ liền kề)
 * - So sánh 2 lá số (Hợp tuổi / Phối ngẫu / Đối tác)
 */

const STAR_DICTIONARY = {
    "Tử Vi": "Đế Tinh (Hành Thổ) — Chủ quyền uy, năng lực tổ chức, lãnh đạo và che chở. Đắc vị dễ nắm trọng trách; gặp Tả Hữu, Khôi Việt càng rực rỡ.",
    "Thiên Cơ": "Thiện Tinh (Hành Mộc) — Chủ trí tuệ, mưu lược, sáng tạo và sự linh hoạt. Rất hợp nghề cố vấn, công nghệ, hoạch định chiến lược.",
    "Thái Dương": "Quý Tinh (Hành Hỏa) — Chủ danh vọng, sự quang minh, cống hiến và uy tín xã hội. Miếu/Vượng (Dần–Ngọ) tỏa sáng mạnh mẽ.",
    "Vũ Khúc": "Tài Tinh (Hành Kim) — Chủ tài chính, quyết đoán, thực tế và kỷ luật hành động. Giỏi quản trị dòng tiền và xây dựng sự nghiệp bền vững.",
    "Thiên Đồng": "Phúc Tinh (Hành Thủy) — Chủ nhân hậu, hòa nhã, lạc quan và năng lực hóa giải tai ách. Hậu vận thường an nhàn, giàu phúc khí.",
    "Liêm Trinh": "Tù Tinh / Thứ Đào Hoa (Hành Hỏa) — Chủ kỷ cương, sắc sảo, nhiệt huyết và sức hút cá nhân. Đắc địa giỏi quản lý, pháp lý; hãm địa cần tiết chế nóng nảy.",
    "Thiên Phủ": "Lệnh Tinh / Tài Khố (Hành Thổ) — Chủ kho tàng, tích lũy tài sản, điềm đạm và bảo toàn thành quả vững chắc.",
    "Thái Âm": "Phú Tinh (Hành Thủy) — Chủ tài sản, điền trạch, nội tâm tinh tế và thẩm mỹ. Miếu/Vượng (Dậu–Sửu) rất vượng bất động sản và tài lộc.",
    "Tham Lang": "Đào Hoa / Dục Vọng Tinh (Hành Thủy) — Chủ giao thiệp rộng, đa tài đa nghệ, nhạy bén xu hướng kinh doanh và nghệ thuật.",
    "Cự Môn": "Ám Tinh / Khẩu Tài (Hành Thủy) — Chủ ngôn luận, tư duy phản biện, nghiên cứu sâu. Miếu/Vượng hợp luật sư, giảng dạy, truyền thông.",
    "Thiên Tướng": "Ấn Tinh (Hành Thủy) — Chủ chính trực, chữ tín, phong thái lịch thiệp và tài phò tá, điều phối tổ chức.",
    "Thiên Lương": "Ấm Tinh / Thọ Tinh (Hành Mộc) — Chủ che chở, thanh cao, giải ách và đạo đức. Hợp giáo dục, y dược, cố vấn, thanh tra.",
    "Thất Sát": "Tướng Tinh (Hành Kim) — Chủ tiên phong, bản lĩnh, quyết liệt và chịu áp lực cực tốt. Càng trong môi trường cạnh tranh càng dễ lập công lớn.",
    "Phá Quân": "Hao Tinh / Cách Tân (Hành Thủy) — Chủ đột phá, phá cũ lập mới, khởi nghiệp và tái cấu trúc. Biên độ thăng trầm lớn nhưng dễ tạo kỳ tích.",
    "Tả Phù": "Trợ Tinh (Lục Cát) — Chủ quý nhân hỗ trợ, đồng đội phò tá, giảm gánh nặng và tăng lực cho chính tinh.",
    "Hữu Bật": "Trợ Tinh (Lục Cát) — Chủ sự khéo léo, hỗ trợ thầm lặng, đặc biệt tốt cho ngoại giao và hợp tác.",
    "Văn Xương": "Văn Tinh (Lục Cát) — Chủ học vấn, bằng cấp, tư duy logic mạch lạc và văn chương.",
    "Văn Khúc": "Văn Tinh (Lục Cát) — Chủ tài hoa, nghệ thuật, khẩu tài mềm mại và cảm quan tinh tế.",
    "Thiên Khôi": "Quý Nhân Dương (Lục Cát) — Chủ cơ hội rõ rệt, được cấp trên hoặc bậc trưởng bối nâng đỡ.",
    "Thiên Việt": "Quý Nhân Âm (Lục Cát) — Chủ may mắn bất ngờ, quý nhân giúp đỡ đúng lúc khó khăn.",
    "Lộc Tồn": "Tài Lộc Thiên Ban (Hành Thổ) — Chủ nguồn thu ổn định, tích lũy chắc chắn và có khả năng giải ách.",
    "Thiên Mã": "Động Tinh (Hành Hỏa) — Chủ di chuyển, năng động, bứt phá khi đi xa hoặc thay đổi môi trường.",
    "Hóa Lộc": "Tứ Hóa Cát — Chủ tài lộc dồi dào, cơ hội sinh lời, duyên lành và tinh thần lạc quan.",
    "Hóa Quyền": "Tứ Hóa Cát — Chủ thực quyền, chủ động nắm bắt cơ hội, bản lĩnh lãnh đạo và tăng uy tín.",
    "Hóa Khoa": "Tứ Hóa Cát — Chủ danh tiếng, học thuật, sự minh bạch và khả năng hóa giải rắc rối cực mạnh.",
    "Hóa Kỵ": "Tứ Hóa Trở Ngại — Chủ trăn trở, thị phi, cầu toàn hoặc trục trặc giấy tờ/giao tiếp; cần cẩn trọng và minh bạch.",
    "Kình Dương": "Sát Tinh (Lục Sát) — Chủ sắc bén, quyết liệt, đột phá mạnh nhưng dễ va chạm trực diện nếu nóng vội.",
    "Đà La": "Sát Tinh (Lục Sát) — Chủ chậm trễ, kéo dài, suy tư sâu và sức bền âm thầm; nên tránh do dự quá lâu.",
    "Hỏa Tinh": "Sát Tinh (Lục Sát) — Chủ bùng phát nhanh, nhiệt huyết mạnh nhưng dễ nóng nảy, biến động bất ngờ.",
    "Linh Tinh": "Sát Tinh (Lục Sát) — Chủ nội lực âm ỉ, phản ứng nhạy bén nhưng dễ căng thẳng tinh thần.",
    "Địa Không": "Không Vong Sát Tinh — Chủ tư duy khác biệt, sáng tạo táo bạo nhưng dễ hao hụt tài sản nếu đầu tư mạo hiểm.",
    "Địa Kiếp": "Sát Tinh Biến Động — Chủ biến cố nhanh, dám nghĩ dám làm; nên có kế hoạch dự phòng tài chính chặt chẽ.",
    "Đào Hoa": "Chủ sức hút cá nhân, duyên xã giao, nghệ thuật và tình cảm.",
    "Hồng Loan": "Chủ hỷ sự, duyên đẹp, thẩm mỹ tinh tế và thiện cảm từ người xung quanh.",
    "Thiên Hỷ": "Chủ tin vui, sự phấn chấn, duyên gặp gỡ và không khí gia đạo vui vẻ.",
    "Thiên Hình": "Chủ kỷ luật, pháp lý, nguyên tắc cao; đắc địa hợp ngành luật, y tế, kỹ thuật chính xác.",
    "Thiên Riêu": "Chủ cảm xúc sâu, nhạy bén tâm lý, nghệ thuật; cần giữ ranh giới tỉnh táo trong tình cảm.",
    "Cô Thần": "Chủ tính độc lập, nội tâm kín đáo, đôi khi hơi cô độc trong suy nghĩ.",
    "Quả Tú": "Chủ sự tự lập, cẩn trọng và kỹ tính trong việc mở lòng với người khác."
};

let showLuuNienLayer = true;
let isMobileCardView = false;
let currentInspectedStar = null;

document.addEventListener("DOMContentLoaded", () => {
    initAuthConfigCheck();
    initToolbarFeatures();
    initCustomHourPicker();
    initCustomSelects();
    initAdminRbacPanel();
    initStarPopupEvents();
    initHourFinderModal();
    initCompareModal();

    // Khôi phục theme đã lưu
    if (localStorage.getItem("tuvi_theme") === "paper") {
        applyThemeMode(true);
    }
    // Tự động chuyển sang Mobile View nếu màn hình nhỏ hơn 768px
    if (window.innerWidth < 768) {
        setMobileViewMode(true);
    }

    // Lắng nghe mỗi khi lá số mới được render
    window.addEventListener("tuviChartRendered", (e) => {
        const data = e.detail;
        if (!data) return;
        updateToolbarYearLabel(data);
        renderMajorPeriodTimeline(data);
        renderMobilePalacesView(data);
        if (typeof syncAiChartContext === "function") {
            syncAiChartContext();
        }
    });
});

/* 1. Ẩn / Hiện khung tài khoản demo theo cấu hình backend */
async function initAuthConfigCheck() {
    try {
        const res = await fetch("/api/auth/config");
        if (!res.ok) return;
        const cfg = await res.json();
        const box = document.getElementById("demoAccountsHintBox");
        if (box && cfg.demoUsersEnabled) {
            box.classList.remove("hidden");
            box.classList.add("flex");
        }
    } catch (e) {
        // Mặc định luôn ẩn
    }
}

/* 2. Thanh công cụ: Sao Lưu, Chuyển Năm Nhanh, Giấy Dó, Mobile View, Share URL */
function initToolbarFeatures() {
    document.getElementById("btnToggleLuuNien")?.addEventListener("click", () => {
        showLuuNienLayer = !showLuuNienLayer;
        const grid = document.getElementById("tuviGrid");
        const mobile = document.getElementById("mobilePalacesView");
        const lbl = document.getElementById("lblToggleLuuNien");
        grid?.classList.toggle("hide-luu-nien", !showLuuNienLayer);
        mobile?.classList.toggle("hide-luu-nien", !showLuuNienLayer);
        if (lbl) lbl.textContent = showLuuNienLayer ? "Sao Lưu: Đang hiện" : "Sao Lưu: Đang ẩn";
    });

    document.getElementById("btnPrevViewYear")?.addEventListener("click", () => shiftViewYear(-1));
    document.getElementById("btnNextViewYear")?.addEventListener("click", () => shiftViewYear(1));

    document.getElementById("btnToggleTheme")?.addEventListener("click", () => {
        const isPaper = !document.body.classList.contains("theme-paper");
        applyThemeMode(isPaper);
        localStorage.setItem("tuvi_theme", isPaper ? "paper" : "dark");
    });

    document.getElementById("btnToggleMobileView")?.addEventListener("click", () => {
        setMobileViewMode(!isMobileCardView);
    });

    document.getElementById("btnShareUrl")?.addEventListener("click", shareCurrentChartUrl);
}

function shiftViewYear(delta) {
    const input = document.getElementById("viewYear");
    if (!input) return;
    const next = Math.min(2099, Math.max(1950, (parseInt(input.value, 10) || 2026) + delta));
    input.value = String(next);
    if (typeof submitChartCalculation === "function") {
        submitChartCalculation(false);
    }
}

function updateToolbarYearLabel(data) {
    const lbl = document.getElementById("toolbarViewYearLabel");
    if (lbl && data?.thienBan) {
        lbl.textContent = `Năm ${data.thienBan.viewYearCanChi}`;
    }
}

function applyThemeMode(isPaper) {
    document.body.classList.toggle("theme-paper", isPaper);
    const lbl = document.getElementById("lblToggleTheme");
    if (lbl) lbl.textContent = isPaper ? "Huyền Học (Tối)" : "Giấy Dó (In ấn)";
}

function setMobileViewMode(enableMobile) {
    isMobileCardView = enableMobile;
    const gridWrap = document.getElementById("tuviChartExportArea");
    const mobileWrap = document.getElementById("mobilePalacesView");
    const lbl = document.getElementById("lblToggleMobileView");
    if (enableMobile) {
        gridWrap?.classList.add("hidden");
        mobileWrap?.classList.remove("hidden");
        if (lbl) lbl.textContent = "Xem Lưới 4x4";
    } else {
        gridWrap?.classList.remove("hidden");
        mobileWrap?.classList.add("hidden");
        if (lbl) lbl.textContent = "Xem Mobile (Thẻ)";
        if (currentChartData && typeof drawSvgLinesAndBadges === "function") {
            requestAnimationFrame(() => drawSvgLinesAndBadges(selectedBranchIndex));
        }
    }
}

async function shareCurrentChartUrl() {
    if (typeof getFormPayload !== "function") return;
    const p = getFormPayload();
    const params = new URLSearchParams({
        name: p.fullName,
        gender: p.gender,
        day: String(p.day),
        month: String(p.month),
        year: String(p.year),
        hour: String(p.hourBranch),
        lunar: p.isLunar ? "1" : "0",
        leap: p.isLeapMonth ? "1" : "0",
        viewYear: String(p.viewYear),
        school: p.school || "VIETNAM_TAN_BIEN"
    });
    const url = `${window.location.origin}${window.location.pathname}?${params.toString()}`;
    window.history.replaceState({}, "", `?${params.toString()}`);

    const lbl = document.getElementById("lblShareUrl");
    try {
        await navigator.clipboard.writeText(url);
        if (lbl) {
            lbl.textContent = "✓ Đã copy link!";
            setTimeout(() => { lbl.textContent = "Chia Sẻ Link"; }, 2200);
        }
    } catch (e) {
        window.prompt("Copy đường dẫn chia sẻ lá số:", url);
    }
}

/* 3. Biểu Đồ Timeline Đại Vận 10 Năm */
function renderMajorPeriodTimeline(data) {
    const container = document.getElementById("majorPeriodTimeline");
    if (!container || !data?.palaces) return;

    const ordered = [...data.palaces].sort((a, b) => a.majorPeriodStart - b.majorPeriodStart);
    container.innerHTML = ordered.map(p => {
        const score = Math.max(20, Math.min(100, p.auspiciousScore || 60));
        const heightPx = Math.round(score * 0.9);
        const barColor = p.isCurrentMajorPeriod
            ? "from-amber-400 via-sky-400 to-cyan-300 ring-2 ring-amber-300"
            : score >= 75
                ? "from-emerald-500 to-sky-400"
                : score >= 60
                    ? "from-sky-500 to-blue-500"
                    : "from-rose-500 to-amber-500";
        return `
            <button type="button" data-branch="${p.branchIndex}"
                    class="timeline-bar-btn group flex flex-col items-center gap-1 p-1.5 rounded-xl hover:bg-slate-800/70 transition ${p.isCurrentMajorPeriod ? 'bg-amber-500/15 border border-amber-400/45' : 'border border-transparent'}"
                    title="Đại vận ${p.majorPeriodStart}-${p.majorPeriodEnd} tuổi tại cung ${p.palaceName} (${p.branchName}) — Điểm: ${score}/100">
                <span class="text-[10px] font-bold ${p.isCurrentMajorPeriod ? 'text-amber-300' : 'text-slate-300'}">${score}</span>
                <div class="w-full h-[92px] flex items-end justify-center">
                    <div class="w-5 sm:w-6 rounded-t-md bg-gradient-to-t ${barColor} transition-all duration-300 group-hover:brightness-125" style="height:${heightPx}px"></div>
                </div>
                <span class="text-[10px] font-extrabold ${p.isCurrentMajorPeriod ? 'text-amber-300' : 'text-gold-300'}">${p.majorPeriodStart}-${p.majorPeriodEnd}t</span>
                <span class="text-[9.5px] text-slate-400 truncate max-w-full">${p.palaceName}</span>
            </button>
        `;
    }).join("");

    container.querySelectorAll(".timeline-bar-btn").forEach(btn => {
        btn.addEventListener("click", () => {
            const br = parseInt(btn.getAttribute("data-branch"), 10);
            if (!isNaN(br) && typeof selectPalace === "function") {
                selectPalace(br);
                document.getElementById("interpretationSection")?.scrollIntoView({ behavior: "smooth", block: "start" });
            }
        });
    });
}

/* 4. Chế Độ Xem Mobile (Danh sách 12 cung gọn nhẹ) */
function renderMobilePalacesView(data) {
    const container = document.getElementById("mobilePalacesView");
    if (!container || !data?.palaces) return;

    const tb = data.thienBan;
    const sorted = [...data.palaces].sort((a, b) => a.palaceOrder - b.palaceOrder);

    const headerHtml = `
        <div class="mystic-card rounded-2xl p-4 border border-gold-500/35 bg-mystic/95 space-y-1.5 text-xs">
            <div class="font-serif text-lg font-bold text-gold-300">${escapeHtml(tb.fullName)}</div>
            <div class="text-amber-200">${tb.amDuongNamNu} • ${tb.banMenhName} • ${tb.cucName}</div>
            <div class="text-slate-400">DL: ${tb.solarDateStr} | ÂL: ${tb.lunarDateStr} | Giờ ${tb.hourCanChi}</div>
            <div class="text-emerald-300">Đại vận: ${tb.currentMajorPeriodRange} (${tb.currentMajorPeriodPalace}) • Năm ${tb.viewYearCanChi}</div>
        </div>
    `;

    const cardsHtml = sorted.map(p => {
        const majors = p.majorStars.length === 0
            ? `<span class="italic text-slate-500 text-xs">Vô Chính Diệu</span>`
            : p.majorStars.map(s => `<span class="star-clickable font-extrabold text-sm star-${s.element} mr-2" data-star-name="${escapeHtml(s.name)}" data-star-element="${escapeHtml(s.elementVi)}" data-star-brightness="${escapeHtml(s.brightnessFull || s.brightness || '')}" data-star-auspicious="true" data-palace-name="${escapeHtml(p.palaceName)}">${s.name}${s.brightness ? "(" + s.brightness + ")" : ""}</span>`).join("");
        const goods = p.goodStars.map(s => `<span class="star-clickable ${s.category === "LUU_NIEN" ? "star-luu-nien italic" : ""} text-[11px] star-${s.element} mr-1.5" data-star-name="${escapeHtml(s.name)}" data-star-element="${escapeHtml(s.elementVi)}" data-star-brightness="${escapeHtml(s.brightnessFull || s.brightness || '')}" data-star-auspicious="true" data-palace-name="${escapeHtml(p.palaceName)}">${s.name}</span>`).join("");
        const bads = p.badStars.map(s => `<span class="star-clickable ${s.category === "LUU_NIEN" ? "star-luu-nien italic" : ""} text-[11px] star-${s.element} mr-1.5" data-star-name="${escapeHtml(s.name)}" data-star-element="${escapeHtml(s.elementVi)}" data-star-brightness="${escapeHtml(s.brightnessFull || s.brightness || '')}" data-star-auspicious="false" data-palace-name="${escapeHtml(p.palaceName)}">${s.name}</span>`).join("");

        return `
            <div class="mystic-card rounded-xl p-3.5 border ${p.isMenh ? 'border-gold-400/70' : 'border-slate-800'} bg-mystic/90 space-y-2" data-mobile-branch="${p.branchIndex}">
                <div class="flex items-center justify-between gap-2 border-b border-slate-800/80 pb-1.5">
                    <div class="flex items-center gap-1.5">
                        <span class="font-extrabold text-sm ${p.isMenh ? 'text-gold-300' : 'text-slate-100'}">${p.palaceName}</span>
                        <span class="text-[11px] text-slate-400">(${p.palaceStem} ${p.branchName})</span>
                        ${p.isThan ? '<span class="px-1.5 py-0.5 text-[9px] font-bold rounded bg-rose-500 text-white">THÂN</span>' : ''}
                        ${p.hasTuan ? '<span class="px-1.5 py-0.5 text-[9px] font-bold rounded bg-sky-500/25 text-sky-300">TUẦN</span>' : ''}
                        ${p.hasTriet ? '<span class="px-1.5 py-0.5 text-[9px] font-bold rounded bg-amber-500/25 text-amber-300">TRIỆT</span>' : ''}
                    </div>
                    <span class="text-[11px] font-bold text-gold-300">ĐV ${p.majorPeriodStart}-${p.majorPeriodEnd}t • ${p.auspiciousScore}/100</span>
                </div>
                <div>${majors}</div>
                <div class="grid grid-cols-2 gap-2 text-[11px] pt-1 border-t border-slate-800/50">
                    <div><div class="text-[10px] text-emerald-400 font-semibold mb-0.5">Cát tinh</div><div class="flex flex-wrap">${goods || '-'}</div></div>
                    <div><div class="text-[10px] text-rose-400 font-semibold mb-0.5">Hung / Sát</div><div class="flex flex-wrap">${bads || '-'}</div></div>
                </div>
            </div>
        `;
    }).join("");

    container.innerHTML = headerHtml + `<div class="grid grid-cols-1 sm:grid-cols-2 gap-3">${cardsHtml}</div>`;
    container.querySelectorAll("[data-mobile-branch]").forEach(card => {
        card.addEventListener("click", () => {
            const br = parseInt(card.getAttribute("data-mobile-branch"), 10);
            if (!isNaN(br) && typeof selectPalace === "function") {
                selectPalace(br);
            }
        });
    });
}

/* 5. Click vào bất kỳ tên sao nào để tra cứu nhanh */
function initStarPopupEvents() {
    const modal = document.getElementById("starInfoModal");
    const btnClose = document.getElementById("btnCloseStarModal");
    const btnAskAi = document.getElementById("btnAskAiAboutStar");

    document.addEventListener("click", (e) => {
        const starEl = e.target.closest(".star-clickable");
        if (!starEl) return;
        e.stopPropagation();

        const rawName = starEl.getAttribute("data-star-name") || "";
        const element = starEl.getAttribute("data-star-element") || "";
        const brightness = starEl.getAttribute("data-star-brightness") || "";
        const isAuspicious = starEl.getAttribute("data-star-auspicious") === "true";
        const palaceName = starEl.getAttribute("data-palace-name") || "";

        openStarInfoModal({ name: rawName, element, brightness, isAuspicious, palaceName });
    });

    const closeModal = () => {
        modal?.classList.add("hidden");
        modal?.classList.remove("flex");
    };
    btnClose?.addEventListener("click", closeModal);
    modal?.addEventListener("click", (e) => { if (e.target === modal) closeModal(); });

    btnAskAi?.addEventListener("click", () => {
        closeModal();
        if (!currentInspectedStar) return;
        const drawer = document.getElementById("aiChatDrawer");
        drawer?.classList.remove("hidden");
        drawer?.classList.add("flex");
        if (typeof requestAiResponse === "function") {
            const q = `Hãy giải thích chi tiết tác động của sao **${currentInspectedStar.name}**${currentInspectedStar.brightness ? " (" + currentInspectedStar.brightness + ")" : ""} khi đóng tại cung **${currentInspectedStar.palaceName}** trên lá số này và lời khuyên thực tế.`;
            requestAiResponse({ mode: "chat", question: q });
        }
    });
}

function openStarInfoModal(info) {
    currentInspectedStar = info;
    const modal = document.getElementById("starInfoModal");
    const baseName = info.name.replace(/^L\./, "");
    const isLuu = info.name.startsWith("L.");
    const desc = STAR_DICTIONARY[baseName] || (isLuu
        ? `Sao Lưu niên (${info.name}) tác động trực tiếp trong năm xem hạn tại cung ${info.palaceName}, kích hoạt các sự kiện ứng với tính chất của sao ${baseName}.`
        : `Phụ tinh hành ${info.element || "Thổ"} đóng tại cung ${info.palaceName}, góp phần bổ trợ sắc thái cát/hung cho bộ chính tinh tại cung này.`);

    document.getElementById("starModalName").textContent = info.name;
    document.getElementById("starModalBadges").innerHTML = `
        <span class="px-2.5 py-0.5 rounded-full text-[11px] font-semibold bg-sky-500/15 border border-sky-400/40 text-sky-300">Hành ${escapeHtml(info.element || "Thổ")}</span>
        <span class="px-2.5 py-0.5 rounded-full text-[11px] font-semibold ${info.isAuspicious ? 'bg-emerald-500/15 border-emerald-400/40 text-emerald-300' : 'bg-rose-500/15 border-rose-400/40 text-rose-300'} border">${info.isAuspicious ? 'Cát / Trợ Tinh' : 'Hung / Sát / Bại Tinh'}</span>
        ${info.brightness ? `<span class="px-2.5 py-0.5 rounded-full text-[11px] font-semibold bg-amber-500/15 border border-amber-400/40 text-amber-200">${escapeHtml(info.brightness)}</span>` : ''}
        <span class="px-2.5 py-0.5 rounded-full text-[11px] font-semibold bg-slate-800 border border-slate-700 text-slate-300">Cung ${escapeHtml(info.palaceName)}</span>
    `;
    document.getElementById("starModalMeaning").textContent = (isLuu ? "[Sao Lưu Năm Xem] " : "") + desc;

    modal?.classList.remove("hidden");
    modal?.classList.add("flex");
}

/* 6. Công Cụ Định Giờ Sinh (Đối chiếu 3 giờ liền kề) */
function initHourFinderModal() {
    const modal = document.getElementById("hourFinderModal");
    const btnOpen = document.getElementById("btnOpenHourFinder");
    const btnClose = document.getElementById("btnCloseHourFinder");
    const content = document.getElementById("hourFinderContent");

    const closeModal = () => {
        modal?.classList.add("hidden");
        modal?.classList.remove("flex");
    };
    btnClose?.addEventListener("click", closeModal);
    modal?.addEventListener("click", (e) => { if (e.target === modal) closeModal(); });

    btnOpen?.addEventListener("click", async () => {
        modal?.classList.remove("hidden");
        modal?.classList.add("flex");
        content.innerHTML = `<div class="col-span-3 text-center py-8 text-xs text-sky-300">Đang lập 3 lá số đối chiếu...</div>`;
        try {
            const res = await fetch("/api/tuvi/hour-candidates", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(getFormPayload())
            });
            const list = await res.json();
            content.innerHTML = list.map(item => `
                <div class="p-4 rounded-xl bg-slate-950/90 border ${item.isCurrent ? 'border-indigo-400 ring-1 ring-indigo-400/50' : 'border-slate-800'} flex flex-col justify-between gap-3 text-xs">
                    <div class="space-y-2">
                        <div class="flex items-center justify-between gap-1">
                            <span class="font-bold text-indigo-300">${escapeHtml(item.hourLabel)}</span>
                            ${item.isCurrent ? '<span class="px-2 py-0.5 rounded-full text-[10px] bg-indigo-500/25 text-indigo-200 font-bold">Đang chọn</span>' : ''}
                        </div>
                        <div class="p-2.5 rounded-lg bg-black/70 border border-slate-800 space-y-1">
                            <div><span class="text-slate-400">Mệnh tại:</span> <strong class="text-gold-300">${escapeHtml(item.menhPalace)}</strong> (${item.menhScore}/100)</div>
                            <div><span class="text-slate-400">Chính tinh:</span> <strong class="text-amber-200">${escapeHtml(item.menhMajorStars)}</strong></div>
                            <div><span class="text-slate-400">Thân & Cục:</span> ${escapeHtml(item.thanCuPalace)} • ${escapeHtml(item.cucName)}</div>
                        </div>
                        <div class="text-slate-300 leading-relaxed"><strong>Tính cách Mệnh:</strong> ${escapeHtml(item.menhHint)}</div>
                        <div class="text-slate-400 leading-relaxed"><strong>Phụ Mẫu:</strong> ${escapeHtml(item.phuMauHint)}</div>
                        <div class="text-slate-400 leading-relaxed"><strong>Quan Lộc:</strong> ${escapeHtml(item.quanHint)}</div>
                    </div>
                    <button type="button" data-pick-hour="${item.hourBranch}"
                            class="w-full py-2 rounded-lg font-bold text-xs ${item.isCurrent ? 'bg-slate-800 text-slate-300' : 'bg-indigo-500 hover:bg-indigo-400 text-black'} transition">
                        ${item.isCurrent ? 'Giữ giờ sinh này' : 'Chọn giờ ' + escapeHtml(item.hourChi) + ' này'}
                    </button>
                </div>
            `).join("");

            content.querySelectorAll("[data-pick-hour]").forEach(btn => {
                btn.addEventListener("click", () => {
                    const hr = btn.getAttribute("data-pick-hour");
                    document.getElementById("hourBranch").value = hr;
                    closeModal();
                    if (typeof submitChartCalculation === "function") {
                        submitChartCalculation(true);
                    }
                });
            });
        } catch (err) {
            content.innerHTML = `<div class="col-span-3 text-center py-6 text-rose-300 text-xs">Lỗi tải dữ liệu định giờ: ${escapeHtml(err.message)}</div>`;
        }
    });
}

/* 7. So Sánh 2 Lá Số (Hợp Tuổi / Phối Ngẫu / Đối Tác) */
function initCompareModal() {
    const modal = document.getElementById("compareModal");
    const btnOpen = document.getElementById("btnOpenCompareModal");
    const btnClose = document.getElementById("btnCloseCompareModal");
    const form = document.getElementById("compareForm");
    const resultBox = document.getElementById("compareResultBox");

    const closeModal = () => {
        modal?.classList.add("hidden");
        modal?.classList.remove("flex");
    };
    btnOpen?.addEventListener("click", () => {
        modal?.classList.remove("hidden");
        modal?.classList.add("flex");
    });
    btnClose?.addEventListener("click", closeModal);
    modal?.addEventListener("click", (e) => { if (e.target === modal) closeModal(); });

    form?.addEventListener("submit", async (e) => {
        e.preventDefault();
        resultBox.innerHTML = `<div class="text-center py-6 text-sky-300">Đang đối chiếu 2 lá số...</div>`;

        const person1 = getFormPayload();
        const person2 = {
            fullName: document.getElementById("cmpName2").value.trim() || "Người 2",
            gender: document.getElementById("cmpGender2").value,
            day: parseInt(document.getElementById("cmpDay2").value, 10) || 22,
            month: parseInt(document.getElementById("cmpMonth2").value, 10) || 11,
            year: parseInt(document.getElementById("cmpYear2").value, 10) || 1998,
            isLunar: false,
            isLeapMonth: false,
            hourBranch: parseInt(document.getElementById("cmpHour2").value, 10) || 6,
            viewYear: person1.viewYear || 2026,
            school: person1.school || "VIETNAM_TAN_BIEN"
        };
        const relationType = document.getElementById("cmpRelationType").value;

        try {
            const res = await fetch("/api/tuvi/compare", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ person1, person2, relationType })
            });
            const data = await res.json();
            const scoreColor = data.overallScore >= 80 ? "text-emerald-300" : data.overallScore >= 65 ? "text-amber-300" : "text-rose-300";

            resultBox.innerHTML = `
                <div class="p-4 rounded-xl bg-gradient-to-r from-rose-950/40 via-slate-950 to-sky-950/40 border border-rose-400/35 flex flex-wrap items-center justify-between gap-3">
                    <div>
                        <div class="text-[11px] uppercase tracking-wider text-slate-400">Kết Quả Đối Chiếu Hòa Hợp</div>
                        <div class="font-serif text-lg font-bold text-amber-200">${escapeHtml(data.verdict)}</div>
                    </div>
                    <div class="text-right">
                        <div class="text-3xl font-extrabold ${scoreColor}">${data.overallScore}<span class="text-sm text-slate-400">/100</span></div>
                    </div>
                </div>
                <div class="grid grid-cols-1 sm:grid-cols-2 gap-3">
                    ${[data.person1, data.person2].map((p, i) => `
                        <div class="p-3 rounded-xl bg-slate-900/80 border border-slate-800 space-y-1">
                            <div class="font-bold text-sky-300">Người ${i + 1}: ${escapeHtml(p.fullName)} (${escapeHtml(p.genderVi)})</div>
                            <div class="text-slate-400">Ngày sinh: ${escapeHtml(p.solarDateStr)} • ${escapeHtml(p.cucName)}</div>
                            <div>Bản mệnh: <strong class="text-amber-200">${escapeHtml(p.banMenhName)}</strong></div>
                            <div>Mệnh tại ${escapeHtml(p.menhPalace)}: <strong>${escapeHtml(p.menhMajorStars)}</strong> (${p.menhScore}/100)</div>
                        </div>
                    `).join("")}
                </div>
                <div class="space-y-2">
                    ${data.dimensions.map(d => `
                        <div class="p-3 rounded-xl bg-black/70 border border-slate-800 space-y-1">
                            <div class="flex items-center justify-between">
                                <strong class="text-slate-100">${escapeHtml(d.name)}</strong>
                                <span class="font-bold text-sky-300">${d.score}/100</span>
                            </div>
                            <div class="w-full h-1.5 rounded-full bg-slate-800 overflow-hidden">
                                <div class="h-full bg-gradient-to-r from-sky-400 to-amber-400" style="width:${d.score}%"></div>
                            </div>
                            <p class="text-slate-300 leading-relaxed">${d.detail.replace(/\*\*([^*]+)\*\*/g, "<strong>$1</strong>")}</p>
                        </div>
                    `).join("")}
                </div>
                <div class="p-3 rounded-xl bg-emerald-500/10 border border-emerald-400/30 text-emerald-200 leading-relaxed">
                    <strong>💡 Lời khuyên đồng hành:</strong> ${escapeHtml(data.advice)}
                </div>
            `;
        } catch (err) {
            resultBox.innerHTML = `<div class="text-center py-6 text-rose-300">Lỗi so sánh lá số: ${escapeHtml(err.message)}</div>`;
        }
    });
}

/* 8. Custom Giờ Sinh Picker (12 Địa Chi — đồng bộ 2 chiều với #hourBranch) */
const HOUR_BRANCH_ITEMS = [
    { val: "0",  name: "Giờ Tý",   range: "23:00 - 00:59", icon: "🌙" },
    { val: "1",  name: "Giờ Sửu",  range: "01:00 - 02:59", icon: "🌙" },
    { val: "2",  name: "Giờ Dần",  range: "03:00 - 04:59", icon: "🌅" },
    { val: "3",  name: "Giờ Mão",  range: "05:00 - 06:59", icon: "🌅" },
    { val: "4",  name: "Giờ Thìn", range: "07:00 - 08:59", icon: "☀️" },
    { val: "5",  name: "Giờ Tỵ",   range: "09:00 - 10:59", icon: "☀️" },
    { val: "6",  name: "Giờ Ngọ",  range: "11:00 - 12:59", icon: "☀️" },
    { val: "7",  name: "Giờ Mùi",  range: "13:00 - 14:59", icon: "🌤️" },
    { val: "8",  name: "Giờ Thân", range: "15:00 - 16:59", icon: "🌤️" },
    { val: "9",  name: "Giờ Dậu",  range: "17:00 - 18:59", icon: "🌆" },
    { val: "10", name: "Giờ Tuất", range: "19:00 - 20:59", icon: "🌙" },
    { val: "11", name: "Giờ Hợi",  range: "21:00 - 22:59", icon: "🌙" }
];

function initCustomHourPicker() {
    const selectEl = document.getElementById("hourBranch");
    const btn = document.getElementById("hourPickerBtn");
    const menu = document.getElementById("hourPickerMenu");
    const grid = document.getElementById("hourPickerGrid");
    const labelEl = document.getElementById("hourPickerLabel");
    const iconEl = document.getElementById("hourPickerIcon");
    const chevron = document.getElementById("hourPickerChevron");
    const wrap = document.getElementById("hourPickerWrap");

    if (!selectEl || !btn || !menu || !grid) return;

    const syncUI = () => {
        const cur = String(selectEl.value || "0");
        const found = HOUR_BRANCH_ITEMS.find(i => i.val === cur) || HOUR_BRANCH_ITEMS[0];
        if (labelEl) labelEl.textContent = `${found.name} (${found.range})`;
        if (iconEl) iconEl.textContent = found.icon;
        grid.querySelectorAll(".hour-picker-item").forEach(item => {
            const isAct = item.getAttribute("data-hour-val") === cur;
            item.classList.toggle("active", isAct);
        });
    };

    const closeMenu = () => {
        menu.classList.add("hidden");
        chevron?.classList.remove("rotate-180");
    };

    grid.innerHTML = HOUR_BRANCH_ITEMS.map(item => `
        <button type="button" class="hour-picker-item" data-hour-val="${item.val}">
            <div class="flex items-center gap-1.5 min-w-0">
                <span class="text-xs shrink-0">${item.icon}</span>
                <div class="min-w-0">
                    <div class="text-xs font-bold leading-tight truncate">${item.name}</div>
                    <div class="text-[10px] opacity-75 leading-tight">${item.range}</div>
                </div>
            </div>
        </button>
    `).join("");

    grid.querySelectorAll(".hour-picker-item").forEach(item => {
        item.addEventListener("click", () => {
            const v = item.getAttribute("data-hour-val");
            selectEl.value = v;
            selectEl.dispatchEvent(new Event("change", { bubbles: true }));
            syncUI();
            closeMenu();
        });
    });

    btn.addEventListener("click", (e) => {
        e.stopPropagation();
        const willOpen = menu.classList.contains("hidden");
        if (willOpen) {
            syncUI();
            menu.classList.remove("hidden");
            chevron?.classList.add("rotate-180");
        } else {
            closeMenu();
        }
    });

    document.addEventListener("click", (e) => {
        if (wrap && !wrap.contains(e.target)) closeMenu();
    });
    document.addEventListener("keydown", (e) => {
        if (e.key === "Escape") closeMenu();
    });

    selectEl.addEventListener("change", syncUI);
    window.addEventListener("tuviChartRendered", syncUI);
    syncUI();
}

/* 9. Nâng cấp đồng bộ toàn bộ <select> trên trang sang Custom Dropdown đẹp (Tối & Giấy Dó) */
function initCustomSelects() {
    const targetIds = [
        "gender",
        "calendarType",
        "schoolSelect",
        "sampleSelect",
        "bpTuHoaTableSelect",
        "bpDaiVanSelect",
        "cmpGender2",
        "cmpHour2",
        "cmpRelationType"
    ];

    const instances = [];

    const closeAllExcept = (keepMenu) => {
        instances.forEach(inst => {
            if (inst.menu !== keepMenu) {
                inst.menu.classList.add("hidden");
                inst.btn.classList.remove("open");
                inst.chevron.classList.remove("rotate-180");
            }
        });
    };

    targetIds.forEach(id => {
        const sel = document.getElementById(id);
        if (!sel || sel.dataset.cselectInit === "1") return;
        sel.dataset.cselectInit = "1";

        const isCompact = sel.classList.contains("text-xs") || sel.classList.contains("text-[11px]");
        const isInline = !sel.classList.contains("w-full");
        const wasHidden = sel.classList.contains("hidden");

        const wrap = document.createElement("div");
        wrap.className = `cselect-wrap ${isInline ? "cselect-inline" : ""} ${wasHidden ? "hidden" : ""}`;
        sel.parentNode.insertBefore(wrap, sel);
        wrap.appendChild(sel);
        sel.classList.add("hidden");

        const btn = document.createElement("button");
        btn.type = "button";
        btn.className = `cselect-btn ${isCompact ? "cselect-sm" : ""}`;
        btn.innerHTML = `
            <span class="cselect-label truncate font-medium"></span>
            <svg class="cselect-chevron w-4 h-4 shrink-0 opacity-70 transition-transform duration-200" viewBox="0 0 20 20" fill="currentColor">
                <path fill-rule="evenodd" d="M5.23 7.21a.75.75 0 011.06.02L10 11.168l3.71-3.938a.75.75 0 111.08 1.04l-4.25 4.5a.75.75 0 01-1.08 0l-4.25-4.5a.75.75 0 01.02-1.06z" clip-rule="evenodd" />
            </svg>
        `;

        const menu = document.createElement("div");
        menu.className = "cselect-menu hidden";

        wrap.appendChild(btn);
        wrap.appendChild(menu);

        const labelEl = btn.querySelector(".cselect-label");
        const chevron = btn.querySelector(".cselect-chevron");

        const renderOptions = () => {
            const opts = Array.from(sel.options);
            const curVal = sel.value;
            const activeOpt = opts.find(o => o.value === curVal) || opts[0];
            if (labelEl) labelEl.textContent = activeOpt ? activeOpt.textContent.trim() : "";

            menu.innerHTML = opts.map(o => {
                const isAct = o.value === curVal;
                return `
                    <button type="button" class="cselect-item ${isAct ? "active" : ""}" data-val="${escapeHtml(o.value)}">
                        <span class="truncate">${escapeHtml(o.textContent.trim())}</span>
                        ${isAct ? `<span class="text-xs shrink-0">✓</span>` : ""}
                    </button>
                `;
            }).join("");

            menu.querySelectorAll(".cselect-item").forEach(item => {
                item.addEventListener("click", (e) => {
                    e.stopPropagation();
                    const v = item.getAttribute("data-val");
                    sel.value = v;
                    sel.dispatchEvent(new Event("change", { bubbles: true }));
                    renderOptions();
                    closeAllExcept(null);
                });
            });
        };

        btn.addEventListener("click", (e) => {
            e.stopPropagation();
            const willOpen = menu.classList.contains("hidden");
            closeAllExcept(willOpen ? menu : null);
            if (willOpen) {
                renderOptions();
                menu.classList.remove("hidden");
                btn.classList.add("open");
                chevron.classList.add("rotate-180");
            } else {
                menu.classList.add("hidden");
                btn.classList.remove("open");
                chevron.classList.remove("rotate-180");
            }
        });

        sel.addEventListener("change", renderOptions);

        // Đồng bộ khi JS bên ngoài thay đổi danh sách option (VD: bpDaiVanSelect) hoặc ẩn/hiện
        const obs = new MutationObserver(() => {
            renderOptions();
        });
        obs.observe(sel, { childList: true, attributes: true, attributeFilter: ["class"] });

        // Đồng bộ hiển thị riêng cho #bpDaiVanSelect khi chuyển tầng Phi Tinh
        if (id === "bpDaiVanSelect") {
            document.querySelectorAll(".bp-layer-btn").forEach(b => {
                b.addEventListener("click", () => {
                    const layer = b.getAttribute("data-phi-layer");
                    wrap.classList.toggle("hidden", layer !== "DAI_VAN");
                });
            });
        }

        renderOptions();
        instances.push({ sel, wrap, btn, menu, chevron, renderOptions });
    });

    document.addEventListener("click", () => closeAllExcept(null));
    document.addEventListener("keydown", (e) => {
        if (e.key === "Escape") closeAllExcept(null);
    });
    window.addEventListener("tuviChartRendered", () => {
        instances.forEach(inst => inst.renderOptions());
    });
}

/* 10. Bảng Quản Trị RBAC / ABAC & Audit Log (chỉ hiện khi đăng nhập ADMIN) */
function initAdminRbacPanel() {
    const btnOpen = document.getElementById("btnOpenAdminPanel");
    const modal = document.getElementById("adminPanelModal");
    const btnClose = document.getElementById("btnCloseAdminPanel");
    const btnRefresh = document.getElementById("btnRefreshAdminData");
    if (!btnOpen || !modal) return;

    const syncAdminButtonVisibility = async () => {
        try {
            const headers = (typeof getAuthHeaders === "function") ? getAuthHeaders() : {};
            const res = await fetch("/api/auth/access", { headers });
            if (!res.ok) return;
            const access = await res.json();
            const isAdmin = access.role === "ADMIN";
            btnOpen.classList.toggle("hidden", !isAdmin);
        } catch (e) {
            btnOpen.classList.add("hidden");
        }
    };

    const loadAdminData = async () => {
        const usersBox = document.getElementById("adminUsersTableBox");
        const logsBox = document.getElementById("adminAuditLogsBox");
        const headers = (typeof getAuthHeaders === "function") ? getAuthHeaders() : {};
        if (usersBox) usersBox.innerHTML = `<div class="p-4 text-center text-slate-400">Đang tải danh sách tài khoản...</div>`;
        if (logsBox) logsBox.innerHTML = `<div class="p-3 text-center text-slate-400">Đang tải nhật ký bảo mật...</div>`;

        try {
            const [uRes, lRes] = await Promise.all([
                fetch("/api/admin/users", { headers }),
                fetch("/api/admin/audit-logs?limit=40", { headers })
            ]);
            const uData = await uRes.json();
            const lData = await lRes.json();

            if (!uRes.ok || !uData.success) {
                if (usersBox) usersBox.innerHTML = `<div class="p-4 text-rose-300">${escapeHtml(uData.message || "Không có quyền truy cập.")}</div>`;
                return;
            }

            if (usersBox) {
                usersBox.innerHTML = `
                    <table class="w-full text-left border-collapse">
                        <thead class="bg-slate-900/90 text-[11px] uppercase text-slate-400">
                            <tr>
                                <th class="px-3 py-2">ID</th>
                                <th class="px-3 py-2">Tài khoản</th>
                                <th class="px-3 py-2">Email</th>
                                <th class="px-3 py-2">Vai trò (RBAC)</th>
                                <th class="px-3 py-2">Trạng thái (ABAC)</th>
                                <th class="px-3 py-2 text-right">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-slate-800">
                            ${(uData.users || []).map(u => {
                                const isLocked = String(u.status).toUpperCase() === "LOCKED";
                                return `
                                    <tr class="hover:bg-slate-900/40">
                                        <td class="px-3 py-2 font-mono text-slate-400">#${u.id}</td>
                                        <td class="px-3 py-2 font-bold text-slate-200">${escapeHtml(u.username)} <span class="font-normal text-slate-400">(${escapeHtml(u.fullName || "")})</span></td>
                                        <td class="px-3 py-2 text-slate-400">${escapeHtml(u.email || "")}</td>
                                        <td class="px-3 py-2">
                                            <select data-admin-role-id="${u.id}" class="bg-obsidian border border-slate-700 rounded px-2 py-1 text-xs text-amber-300 font-bold">
                                                <option value="USER" ${u.role === "USER" ? "selected" : ""}>USER</option>
                                                <option value="VIP" ${u.role === "VIP" ? "selected" : ""}>VIP</option>
                                                <option value="ADMIN" ${u.role === "ADMIN" ? "selected" : ""}>ADMIN</option>
                                            </select>
                                        </td>
                                        <td class="px-3 py-2">
                                            <span class="px-2 py-0.5 rounded-full text-[10px] font-bold ${isLocked ? "bg-rose-500/20 text-rose-300 border border-rose-400/50" : "bg-emerald-500/20 text-emerald-300 border border-emerald-400/50"}">
                                                ${isLocked ? "LOCKED" : "ACTIVE"}
                                            </span>
                                        </td>
                                        <td class="px-3 py-2 text-right">
                                            <button type="button" data-admin-toggle-status="${u.id}" data-next-status="${isLocked ? "ACTIVE" : "LOCKED"}"
                                                    class="px-2.5 py-1 rounded-lg text-[11px] font-bold border ${isLocked ? "bg-emerald-500/20 text-emerald-300 border-emerald-400/40" : "bg-rose-500/20 text-rose-300 border-rose-400/40"}">
                                                ${isLocked ? "Mở khóa" : "Khóa"}
                                            </button>
                                        </td>
                                    </tr>
                                `;
                            }).join("")}
                        </tbody>
                    </table>
                `;

                usersBox.querySelectorAll("[data-admin-role-id]").forEach(sel => {
                    sel.addEventListener("change", async () => {
                        const uid = sel.getAttribute("data-admin-role-id");
                        const res = await fetch(`/api/admin/users/${uid}/role`, {
                            method: "PUT",
                            headers: { "Content-Type": "application/json", ...headers },
                            body: JSON.stringify({ role: sel.value })
                        });
                        if (!res.ok) {
                            const err = await res.json().catch(() => ({}));
                            alert(err.message || "Không thể đổi vai trò.");
                        }
                        loadAdminData();
                    });
                });

                usersBox.querySelectorAll("[data-admin-toggle-status]").forEach(btn => {
                    btn.addEventListener("click", async () => {
                        const uid = btn.getAttribute("data-admin-toggle-status");
                        const nextStatus = btn.getAttribute("data-next-status");
                        const res = await fetch(`/api/admin/users/${uid}/status`, {
                            method: "PUT",
                            headers: { "Content-Type": "application/json", ...headers },
                            body: JSON.stringify({ status: nextStatus })
                        });
                        if (!res.ok) {
                            const err = await res.json().catch(() => ({}));
                            alert(err.message || "Không thể đổi trạng thái.");
                        }
                        loadAdminData();
                    });
                });
            }

            if (logsBox && lData.success) {
                const logs = lData.logs || [];
                logsBox.innerHTML = logs.length === 0
                    ? `<div class="p-3 text-slate-400 italic">Chưa có bản ghi Audit Log nào.</div>`
                    : logs.map(l => {
                        const isDeny = String(l.decision || l.DECISION) === "DENY";
                        const actor = l.actor_username || l.ACTOR_USERNAME || "GUEST";
                        const role = l.actor_role || l.ACTOR_ROLE || "GUEST";
                        const action = l.action || l.ACTION || "";
                        const target = l.target || l.TARGET || "";
                        const reason = l.reason || l.REASON || "";
                        const ip = l.ip_address || l.IP_ADDRESS || "";
                        return `
                            <div class="p-2.5 rounded-lg bg-slate-950/90 border ${isDeny ? "border-rose-500/40" : "border-slate-800"} flex items-center justify-between gap-2 flex-wrap">
                                <div>
                                    <span class="px-1.5 py-0.5 rounded text-[10px] font-extrabold ${isDeny ? "bg-rose-500/20 text-rose-300" : "bg-emerald-500/20 text-emerald-300"}">${isDeny ? "DENY" : "ALLOW"}</span>
                                    <strong class="text-slate-200 ml-1">${escapeHtml(action)}</strong>
                                    <span class="text-slate-400">(${escapeHtml(target)})</span>
                                    <div class="text-[11px] text-slate-400 mt-0.5">${escapeHtml(actor)} [${escapeHtml(role)}] • IP: ${escapeHtml(ip)} — ${escapeHtml(reason)}</div>
                                </div>
                            </div>
                        `;
                    }).join("");
            }
        } catch (err) {
            if (usersBox) usersBox.innerHTML = `<div class="p-4 text-rose-300">Lỗi tải dữ liệu quản trị: ${escapeHtml(err.message)}</div>`;
        }
    };

    btnOpen.addEventListener("click", () => {
        modal.classList.remove("hidden");
        modal.classList.add("flex");
        loadAdminData();
    });
    btnClose?.addEventListener("click", () => {
        modal.classList.add("hidden");
        modal.classList.remove("flex");
    });
    btnRefresh?.addEventListener("click", loadAdminData);
    modal.addEventListener("click", (e) => {
        if (e.target === modal) {
            modal.classList.add("hidden");
            modal.classList.remove("flex");
        }
    });

    // Đồng bộ nút Quản Trị khi đăng nhập / đăng xuất / tải trang
    syncAdminButtonVisibility();
    document.getElementById("loginForm")?.addEventListener("submit", () => setTimeout(syncAdminButtonVisibility, 600));
    document.getElementById("btnLogout")?.addEventListener("click", () => btnOpen.classList.add("hidden"));
}
