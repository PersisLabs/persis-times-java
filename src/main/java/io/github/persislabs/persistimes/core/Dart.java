package io.github.persislabs.persistimes.core;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 03.44
 */
/**
 * Helper semantik Dart agar hasil port identik dengan package Dart {@code persis_times}.
 *
 * <p>Perbedaan Dart vs Java yang ditangani:
 * <ul>
 *   <li>{@code a % b} Dart = modulo Euclidean (hasil selalu &ge; 0). {@code %} Java untuk double = remainder
 *       bertanda (sama dengan JS {@code %} / Dart {@code remainder}).</li>
 *   <li>{@code x.round()} Dart membulatkan .5 menjauhi nol; {@link Math#round(double)} Java ke arah +&infin;
 *       dan mengembalikan {@code long}.</li>
 *   <li>{@code double.toString()} Dart mencetak representasi terpendek ({@code 2.0}, {@code 0.1}, {@code 1e-7},
 *       {@code 1.5e+21}); {@link Double#toString(double)} Java memakai format lain ({@code 1.0E-7}) dan di Java 17
 *       belum tentu terpendek.</li>
 *   <li>{@code toStringAsFixed(n)} dibulatkan dari nilai biner eksak; jangan pakai {@code String.format}
 *       (bergantung locale dan memakai HALF_UP pada nilai yang sudah dibulatkan).</li>
 *   <li>{@code a ~/ b} memotong ke arah nol.</li>
 * </ul>
 */
public final class Dart {
    private Dart() {
    }

    /** Dart {@code a % b} (Euclidean modulo, hasil selalu &ge; 0). */
    public static double mod(double a, double b) {
        double r = a % b;
        return r < 0 ? r + Math.abs(b) : r;
    }

    /** Dart {@code x.round()} / {@code roundToDouble()}: .5 menjauhi nol. */
    public static double round(double x) {
        if (Double.isNaN(x) || Double.isInfinite(x)) {
            return x;
        }
        if (x >= 0) {
            double f = Math.floor(x);
            return x - f >= 0.5 ? f + 1.0 : f;
        }
        double c = Math.ceil(x);
        return c - x >= 0.5 ? c - 1.0 : c;
    }

    /** Dart {@code a ~/ b} sebagai double (dipotong ke arah nol; ±&infin;/NaN bila b = 0). */
    public static double idiv(double a, double b) {
        return trunc(a / b);
    }

    /** Dart {@code x.truncate()} / {@code toInt()} sebagai double (dipotong ke arah nol). */
    public static double trunc(double x) {
        return x < 0 ? Math.ceil(x) : Math.floor(x);
    }

    /**
     * Dart {@code x.toInt()} / {@code truncate()} sebagai int: dipotong ke arah nol; melempar
     * {@link UnsupportedOperationException} untuk NaN/&plusmn;&infin; (seperti Dart). Dipakai untuk indeks array.
     */
    public static int toInt(double x) {
        if (!Double.isFinite(x)) {
            throw new UnsupportedOperationException("Infinity or NaN toInt: " + x);
        }
        return (int) x;
    }

    /** Dart {@code int.toString()}. */
    public static String str(long x) {
        return Long.toString(x);
    }

    /** Dart {@code double.toString()} (juga interpolasi string {@code "$x"} untuk double). */
    public static String str(double x) {
        if (Double.isNaN(x)) {
            return "NaN";
        }
        if (Double.isInfinite(x)) {
            return x > 0 ? "Infinity" : "-Infinity";
        }
        if (x == 0.0) {
            return 1.0 / x < 0 ? "-0.0" : "0.0";
        }
        boolean neg = x < 0;
        BigDecimal s = shortest(Math.abs(x));
        String digits = s.unscaledValue().toString();
        int k = digits.length();
        int n = k - s.scale(); // x = 0.digits × 10^n
        String out;
        if (k <= n && n <= 21) {
            out = digits + "0".repeat(n - k) + ".0";
        } else if (0 < n && n <= 21) {
            out = digits.substring(0, n) + "." + digits.substring(n);
        } else if (-6 < n && n <= 0) {
            out = "0." + "0".repeat(-n) + digits;
        } else {
            int e = n - 1;
            out = digits.charAt(0) + (k > 1 ? "." + digits.substring(1) : "") + "e" + (e >= 0 ? "+" : "-")
                    + Math.abs(e);
        }
        return neg ? "-" + out : out;
    }

    /**
     * JS {@code String(x)} / template {@code `${x}`}: seperti {@link #str(double)} tetapi bilangan bulat
     * tanpa ".0".
     */
    public static String jsStr(double x) {
        String s = str(x);
        if (s.equals("-0.0")) {
            return "0";
        }
        return s.endsWith(".0") ? s.substring(0, s.length() - 2) : s;
    }

    /** Bukan null, bukan NaN, bukan ±&infin;. */
    public static boolean isFiniteNum(Double x) {
        return x != null && Double.isFinite(x);
    }

    /**
     * Dart {@code x.toStringAsFixed(n)} (= JS {@code toFixed}): pembulatan setengah menjauhi nol dari nilai biner
     * eksak; notasi eksponen untuk |x| &ge; 1e21.
     */
    public static String toFixed(double x, int n) {
        if (Double.isNaN(x)) {
            return "NaN";
        }
        if (Double.isInfinite(x)) {
            return x > 0 ? "Infinity" : "-Infinity";
        }
        if (Math.abs(x) >= 1e21) {
            return str(x);
        }
        String s = new BigDecimal(Math.abs(x)).setScale(n, RoundingMode.HALF_UP).toPlainString();
        return x < 0 ? "-" + s : s;
    }

    /** JS {@code s.padStart(width, pad)} (untuk teks ASCII). */
    public static String padStart(String s, int width, char pad) {
        return s.length() >= width ? s : String.valueOf(pad).repeat(width - s.length()) + s;
    }

    /**
     * JS {@code Number.parseFloat(s)} / Dart {@code double.parse} untuk keluaran {@link #toFixed}/{@link #str}
     * ({@code "NaN"}, {@code "Infinity"}, desimal biasa); NaN bila tidak bisa di-parse.
     */
    public static double parseFloat(String s) {
        try {
            return Double.parseDouble(s.trim());
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }

    /** Dart {@code NaN.clamp(lo, hi)} menghasilkan {@code hi}; selain itu clamp biasa. */
    public static double clamp(double x, double lo, double hi) {
        if (Double.isNaN(x)) {
            return hi;
        }
        return x < lo ? lo : (x > hi ? hi : x);
    }

    /** Dart {@code int.clamp(lo, hi)}. */
    public static int clamp(int x, int lo, int hi) {
        return x < lo ? lo : (x > hi ? hi : x);
    }

    /**
     * Digit desimal terpendek yang round-trip ke {@code ax} (&gt; 0), seperti ECMAScript Number::toString: jumlah
     * digit sekecil mungkin; bila ada beberapa kandidat, ambil yang paling dekat dengan nilai eksak.
     * Hasilnya tanpa nol di belakang.
     */
    static BigDecimal shortest(double ax) {
        BigDecimal exact = new BigDecimal(ax);
        for (int p = 1; p <= 17; p++) {
            BigDecimal best = null;
            for (RoundingMode mode : new RoundingMode[] {RoundingMode.HALF_EVEN, RoundingMode.FLOOR,
                RoundingMode.CEILING}) {
                BigDecimal c = exact.round(new MathContext(p, mode));
                if (c.doubleValue() != ax) {
                    continue;
                }
                if (best == null || c.subtract(exact).abs().compareTo(best.subtract(exact).abs()) < 0) {
                    best = c;
                }
            }
            if (best != null) {
                // Skala boleh negatif (mis. 1E+3); n = jumlah digit - skala tetap benar.
                return best.stripTrailingZeros();
            }
        }
        // Tidak terjangkau: 17 digit selalu cukup untuk double.
        return exact.round(MathContext.DECIMAL64).stripTrailingZeros();
    }
}
