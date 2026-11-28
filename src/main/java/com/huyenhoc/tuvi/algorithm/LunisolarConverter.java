package com.huyenhoc.tuvi.algorithm;

/**
 * Bộ Chuyển Đổi Lịch Âm Dương (Lunisolar Calendar Converter) chuẩn múi giờ Việt Nam (GMT+7)
 * Dựa trên thuật toán thiên văn tính Điểm Sóc (New Moon) & Trung Khí (Major Solar Term)
 * Xử lý chính xác tháng nhuận và Can Chi của Năm, Tháng, Ngày, Giờ.
 */
public class LunisolarConverter {

    public static final String[] THIEN_CAN = {
        "Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý"
    };

    public static final String[] DIA_CHI = {
        "Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi"
    };

    public static final double LOCAL_TIMEZONE = 7.0; // GMT+7 Việt Nam

    public static class LunarDate {
        public int day;
        public int month;
        public int year;
        public boolean isLeapMonth;
        public int julianDay;

        public LunarDate(int day, int month, int year, boolean isLeapMonth, int julianDay) {
            this.day = day;
            this.month = month;
            this.year = year;
            this.isLeapMonth = isLeapMonth;
            this.julianDay = julianDay;
        }
    }

    public static class SolarDate {
        public int day;
        public int month;
        public int year;
        public int julianDay;

        public SolarDate(int day, int month, int year, int julianDay) {
            this.day = day;
            this.month = month;
            this.year = year;
            this.julianDay = julianDay;
        }
    }

    /**
     * Đổi ngày Dương lịch (dd/mm/yyyy) sang số ngày Julius (Julian Day Number)
     */
    public static int jdFromDate(int dd, int mm, int yy) {
        int a = (14 - mm) / 12;
        int y = yy + 4800 - a;
        int m = mm + 12 * a - 3;
        int jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045;
        if (jd < 2299161) {
            jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - 32083;
        }
        return jd;
    }

    /**
     * Đổi số ngày Julius (JDN) sang ngày Dương lịch {dd, mm, yyyy}
     */
    public static int[] jdToDate(int jd) {
        int a, b, c;
        if (jd > 2299160) {
            a = jd + 32044;
            b = (4 * a + 3) / 146097;
            c = a - (b * 146097) / 4;
        } else {
            b = 0;
            c = jd + 32082;
        }
        int d = (4 * c + 3) / 1461;
        int e = c - (1461 * d) / 4;
        int m = (5 * e + 2) / 153;
        int day = e - (153 * m + 2) / 5 + 1;
        int month = m + 3 - 12 * (m / 10);
        int year = b * 100 + d - 4800 + m / 10;
        return new int[]{day, month, year};
    }

    /**
     * Tính thời điểm Sóc thứ k kể từ ngày Sóc 1/1/1900
     */
    public static double getNewMoonTime(int k) {
        double T = k / 1236.85;
        double T2 = T * T;
        double T3 = T2 * T;
        double dr = Math.PI / 180.0;
        double Jd1 = 2415020.75933 + 29.53058868 * k + 0.0001178 * T2 - 0.000000155 * T3;
        Jd1 = Jd1 + 0.00033 * Math.sin((166.56 + 132.87 * T - 0.009173 * T2) * dr);
        double M = 359.2242 + 29.10535608 * k - 0.0000333 * T2 - 0.00000347 * T3;
        double Mpr = 306.0253 + 385.81691806 * k + 0.0107306 * T2 + 0.00001236 * T3;
        double F = 21.2964 + 390.67050646 * k - 0.0016528 * T2 - 0.00000239 * T3;
        double C1 = (0.1734 - 0.000393 * T) * Math.sin(M * dr) + 0.0021 * Math.sin(2 * dr * M);
        C1 = C1 - 0.4068 * Math.sin(Mpr * dr) + 0.0161 * Math.sin(dr * 2 * Mpr);
        C1 = C1 - 0.0004 * Math.sin(dr * 3 * Mpr);
        C1 = C1 + 0.0104 * Math.sin(dr * 2 * F) - 0.0051 * Math.sin(dr * (M + Mpr));
        C1 = C1 - 0.0074 * Math.sin(dr * (M - Mpr)) + 0.0004 * Math.sin(dr * (2 * F + M));
        C1 = C1 - 0.0004 * Math.sin(dr * (2 * F - M)) - 0.0006 * Math.sin(dr * (2 * F + Mpr));
        C1 = C1 + 0.0010 * Math.sin(dr * (2 * F - Mpr)) + 0.0005 * Math.sin(dr * (2 * Mpr + M));
        double deltat;
        if (T < -11) {
            deltat = 0.001 + 0.000839 * T + 0.0002261 * T2 - 0.00000845 * T3 - 0.000000081 * T * T3;
        } else {
            deltat = -0.000278 + 0.000265 * T + 0.000262 * T2;
        }
        return Jd1 + C1 - deltat;
    }

    /**
     * Tính ngày Julius của điểm Sóc thứ k theo múi giờ địa phương
     */
    public static int getNewMoonDay(int k, double timeZone) {
        return (int) Math.floor(getNewMoonTime(k) + 0.5 + timeZone / 24.0);
    }

    /**
     * Tính kinh độ Mặt Trời tại thời điểm jdn
     */
    public static double getSunLongitude(double jdn) {
        double T = (jdn - 2451545.0) / 36525.0;
        double T2 = T * T;
        double dr = Math.PI / 180.0;
        double M = 357.52910 + 35999.05030 * T - 0.0001559 * T2 - 0.00000048 * T * T2;
        double L0 = 280.46645 + 36000.76983 * T + 0.0003032 * T2;
        double DL = (1.914600 - 0.004817 * T - 0.000014 * T2) * Math.sin(dr * M);
        DL = DL + (0.019993 - 0.000101 * T) * Math.sin(dr * 2 * M) + 0.000290 * Math.sin(dr * 3 * M);
        double L = L0 + DL;
        L = L * dr;
        L = L - Math.PI * 2 * Math.floor(L / (Math.PI * 2));
        return L;
    }

    /**
     * Xác định cung Hoàng Đạo (0..11) tại thời điểm 00:00 múi giờ địa phương
     */
    public static int getSunLongitudeSector(int dayNumber, double timeZone) {
        return (int) Math.floor(getSunLongitude(dayNumber - 0.5 - timeZone / 24.0) / Math.PI * 6.0);
    }

    /**
     * Tìm ngày Mồng 1 tháng 11 Âm lịch của năm yy
     */
    public static int getLunarMonth11(int yy, double timeZone) {
        int off = jdFromDate(31, 12, yy) - 2415021;
        int k = (int) Math.floor(off / 29.530588853);
        int nm = getNewMoonDay(k, timeZone);
        int sunLong = getSunLongitudeSector(nm, timeZone);
        if (sunLong >= 9) {
            nm = getNewMoonDay(k - 1, timeZone);
        }
        return nm;
    }

    /**
     * Xác định vị trí tháng nhuận sau tháng 11 Âm lịch
     */
    public static int getLeapMonthOffset(int a11, double timeZone) {
        int k = (int) Math.floor((a11 - 2415021.076998695) / 29.530588853 + 0.5);
        int last;
        int i = 1;
        int arc = getSunLongitudeSector(getNewMoonDay(k + i, timeZone), timeZone);
        do {
            last = arc;
            i++;
            arc = getSunLongitudeSector(getNewMoonDay(k + i, timeZone), timeZone);
        } while (arc != last && i < 14);
        return i - 1;
    }

    /**
     * Đổi từ Dương lịch sang Âm lịch chuẩn GMT+7
     */
    public static LunarDate solarToLunar(int dd, int mm, int yy) {
        int dayNumber = jdFromDate(dd, mm, yy);
        int k = (int) Math.floor((dayNumber - 2415021.076998695) / 29.530588853);
        int monthStart = getNewMoonDay(k + 1, LOCAL_TIMEZONE);
        if (monthStart > dayNumber) {
            monthStart = getNewMoonDay(k, LOCAL_TIMEZONE);
        }
        int a11 = getLunarMonth11(yy, LOCAL_TIMEZONE);
        int b11 = a11;
        int lunarYear;
        if (a11 >= monthStart) {
            lunarYear = yy;
            a11 = getLunarMonth11(yy - 1, LOCAL_TIMEZONE);
        } else {
            lunarYear = yy + 1;
            b11 = getLunarMonth11(yy + 1, LOCAL_TIMEZONE);
        }
        int lunarDay = dayNumber - monthStart + 1;
        int diff = (int) Math.floor((monthStart - a11) / 29.0);
        boolean lunarLeap = false;
        int lunarMonth = diff + 11;
        if (b11 - a11 > 365) {
            int leapMonthDiff = getLeapMonthOffset(a11, LOCAL_TIMEZONE);
            if (diff >= leapMonthDiff) {
                lunarMonth = diff + 10;
                if (diff == leapMonthDiff) {
                    lunarLeap = true;
                }
            }
        }
        if (lunarMonth > 12) {
            lunarMonth = lunarMonth - 12;
        }
        if (lunarMonth >= 11 && diff < 4) {
            lunarYear -= 1;
        }
        return new LunarDate(lunarDay, lunarMonth, lunarYear, lunarLeap, dayNumber);
    }

    /**
     * Đổi từ Âm lịch sang Dương lịch chuẩn GMT+7
     */
    public static SolarDate lunarToSolar(int lunarDay, int lunarMonth, int lunarYear, boolean lunarLeap) {
        int a11, b11;
        if (lunarMonth < 11) {
            a11 = getLunarMonth11(lunarYear - 1, LOCAL_TIMEZONE);
            b11 = getLunarMonth11(lunarYear, LOCAL_TIMEZONE);
        } else {
            a11 = getLunarMonth11(lunarYear, LOCAL_TIMEZONE);
            b11 = getLunarMonth11(lunarYear + 1, LOCAL_TIMEZONE);
        }
        int k = (int) Math.floor(0.5 + (a11 - 2415021.076998695) / 29.530588853);
        int off = lunarMonth - 11;
        if (off < 0) {
            off += 12;
        }
        if (b11 - a11 > 365) {
            int leapOff = getLeapMonthOffset(a11, LOCAL_TIMEZONE);
            int leapMonth = leapOff - 2;
            if (leapMonth < 0) {
                leapMonth += 12;
            }
            if (lunarLeap && lunarMonth != leapMonth) {
                lunarLeap = false;
            }
            if (lunarLeap || off >= leapOff) {
                off += 1;
            }
        }
        int monthStart = getNewMoonDay(k + off, LOCAL_TIMEZONE);
        int jd = monthStart + lunarDay - 1;
        int[] solar = jdToDate(jd);
        return new SolarDate(solar[0], solar[1], solar[2], jd);
    }

    /**
     * Tính chỉ số Thiên Can (0: Giáp .. 9: Quý) của năm Âm lịch
     */
    public static int getYearStemIndex(int lunarYear) {
        return Math.floorMod(lunarYear + 6, 10);
    }

    /**
     * Tính chỉ số Địa Chi (0: Tý .. 11: Hợi) của năm Âm lịch
     */
    public static int getYearBranchIndex(int lunarYear) {
        return Math.floorMod(lunarYear + 8, 12);
    }

    /**
     * Chuỗi Can Chi của năm Âm lịch (ví dụ: Giáp Tý)
     */
    public static String getYearCanChi(int lunarYear) {
        return THIEN_CAN[getYearStemIndex(lunarYear)] + " " + DIA_CHI[getYearBranchIndex(lunarYear)];
    }

    /**
     * Tính Can Chi của tháng Âm lịch (Tháng 1 là tháng Dần - chỉ số chi = 2)
     * Công thức Ngũ Hổ Độn: Giáp Kỷ chi niên Bính tác thủ (Năm Giáp/Kỷ tháng Giêng khởi Bính Dần)
     */
    public static String getMonthCanChi(int lunarMonth, int lunarYear) {
        int yearStem = getYearStemIndex(lunarYear);
        int startMonthStem = ((yearStem % 5) * 2 + 2) % 10; // Bính = 2, Mậu = 4, Canh = 6, Nhâm = 8, Giáp = 0
        int monthStem = (startMonthStem + (lunarMonth - 1)) % 10;
        int monthBranch = (lunarMonth + 1) % 12; // Tháng 1 -> Dần (2)
        return THIEN_CAN[monthStem] + " " + DIA_CHI[monthBranch];
    }

    /**
     * Tính Thiên Can của một cung trên Địa Bàn theo phép Ngũ Hổ Độn từ Can năm sinh.
     * Quy tắc chuẩn Tử Vi Đẩu Số:
     * Khởi từ cung Dần (2), đếm thuận 10 cung đến Hợi (11);
     * Hai cung Tý (0) và Sửu (1) lặp lại Thiên Can của hai cung Dần (2) và Mão (3)!
     * Ví dụ năm Bính (2): Canh Dần, Tân Mão, Nhâm Thìn, Quý Tỵ, Giáp Ngọ, Ất Mùi,
     * Bính Thân, Đinh Dậu, Mậu Tuất, Kỷ Hợi, Canh Tý (lặp lại Canh), Tân Sửu (lặp lại Tân).
     */
    public static String getPalaceStem(int branchIndex, int yearStemIndex) {
        int startDanStem = ((yearStemIndex % 5) * 2 + 2) % 10;
        int offsetFromDan = (branchIndex >= 2) ? (branchIndex - 2) : branchIndex;
        int stemIdx = (startDanStem + offsetFromDan) % 10;
        return THIEN_CAN[stemIdx];
    }

    /**
     * Tính Can Chi của ngày theo Julian Day Number
     */
    public static int getDayStemIndex(int jd) {
        return Math.floorMod(jd + 9, 10);
    }

    public static int getDayBranchIndex(int jd) {
        return Math.floorMod(jd + 1, 12);
    }

    public static String getDayCanChi(int jd) {
        return THIEN_CAN[getDayStemIndex(jd)] + " " + DIA_CHI[getDayBranchIndex(jd)];
    }

    /**
     * Tính Can Chi của Giờ sinh theo Can ngày (Phép Ngũ Thử Độn: Giáp Kỷ hoàn gia Giáp)
     */
    public static String getHourCanChi(int hourBranchIndex, int jd) {
        int dayStem = getDayStemIndex(jd);
        int startTyStem = (dayStem % 5) * 2; // Giáp=0, Bính=2, Mậu=4, Canh=6, Nhâm=8
        int hourStem = (startTyStem + hourBranchIndex) % 10;
        return THIEN_CAN[hourStem] + " " + DIA_CHI[hourBranchIndex];
    }
}
