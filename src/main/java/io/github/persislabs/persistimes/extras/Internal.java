package io.github.persislabs.persistimes.extras;

import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 04.11
 */
/**
 * Port {@code extras/internal.ts}: semantik Dart tambahan yang tidak ada di {@code core.Dart} serta utilitas
 * tanggal sipil (bebas zona waktu mesin; semua lewat {@link LocalDate}, tanpa zona).
 */
public final class Internal {
    /** Kelas karakter {@code \s} JavaScript/Dart (Java {@code \s} hanya ASCII). */
    static final String JS_WS = "[\\t\\n\\u000B\\f\\r \\u00A0\\u1680\\u2000-\\u200A\\u2028\\u2029\\u202F\\u205F"
            + "\\u3000\\uFEFF]";

    private static final Pattern JS_TRIM = Pattern.compile("^" + JS_WS + "+|" + JS_WS + "+$");
    private static final Pattern JS_INT = Pattern.compile("^" + JS_WS + "*([+-]?\\d+)");

    /** Selisih CJDN terhadap hari epoch Unix (1 Jan 1970 = 2440588). */
    private static final int CJDN_EPOCH = 2440588;

    private Internal() {
    }

    /**
     * Dart {@code num.clamp(lo, hi)}. Perhatikan: di Dart {@code NaN.clamp(lo, hi)} menghasilkan {@code hi}
     * (karena {@code NaN.compareTo(x) > 0}), berbeda dengan {@code Math.min(Math.max(...))} yang menghasilkan NaN.
     */
    public static double dclamp(double x, double lo, double hi) {
        if (Double.isNaN(lo)) {
            return lo;
        }
        if (x < lo) {
            return lo;
        }
        if (x > hi || Double.isNaN(x)) {
            return hi;
        }
        return x;
    }

    /** Tanggal sipil dari (tahun, bulan, tanggal) dengan nilai di luar rentang dinormalkan (seperti JS/Dart). */
    private static LocalDate utcDate(int tahun, int bulan, int tanggal) {
        return LocalDate.of(tahun, 1, 1).plusMonths(bulan - 1L).plusDays(tanggal - 1L);
    }

    private static TanggalSipil sipil(LocalDate d) {
        return new TanggalSipil(d.getYear(), d.getMonthValue(), d.getDayOfMonth());
    }

    /**
     * Normalisasi tanggal sipil (mis. 32 Januari → 1 Februari), setara konstruktor {@code DateTime(y, m, d)} Dart.
     */
    public static TanggalSipil normalisasiTanggal(int tahun, int bulan, int tanggal) {
        return sipil(utcDate(tahun, bulan, tanggal));
    }

    /** Tanggal sipil → CJDN (Chronological Julian Day Number; 1 Jan 1970 = 2440588). */
    public static int tanggalKeCjdn(int tahun, int bulan, int tanggal) {
        return Math.toIntExact(utcDate(tahun, bulan, tanggal).toEpochDay() + CJDN_EPOCH);
    }

    /** CJDN → tanggal sipil. */
    public static TanggalSipil cjdnKeTanggalSipil(int cjdn) {
        return sipil(LocalDate.ofEpochDay((long) cjdn - CJDN_EPOCH));
    }

    /** Format seperti {@code DateTime(y, m, d).toIso8601String()} Dart: {@code yyyy-MM-ddT00:00:00.000}. */
    public static String isoTanggal(TanggalSipil t) {
        int y = t.tahun();
        // Dart: tahun 0..9999 → 4 digit; di luar itu bertanda dan 6 digit.
        String ys = y >= 0 && y <= 9999 ? pad(y, 4) : (y < 0 ? "-" : "+") + pad(Math.abs(y), 6);
        return ys + "-" + pad(t.bulan(), 2) + "-" + pad(t.tanggal(), 2) + "T00:00:00.000";
    }

    private static String pad(int n, int width) {
        StringBuilder sb = new StringBuilder(Integer.toString(n));
        while (sb.length() < width) {
            sb.insert(0, '0');
        }
        return sb.toString();
    }

    /** {@code String.prototype.trim()} JavaScript (membuang whitespace Unicode, mis. NBSP). */
    static String jsTrim(String s) {
        return JS_TRIM.matcher(s).replaceAll("");
    }

    /** {@code Number.parseInt(s, 10)} JavaScript: awalan bilangan bulat, NaN bila tidak ada. */
    static double parseIntJs(String s) {
        Matcher m = JS_INT.matcher(s);
        return m.find() ? Double.parseDouble(m.group(1)) : Double.NaN;
    }
}
