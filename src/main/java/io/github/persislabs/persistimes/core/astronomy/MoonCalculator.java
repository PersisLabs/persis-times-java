package io.github.persislabs.persistimes.core.astronomy;

import io.github.persislabs.persistimes.core.Dart;
import io.github.persislabs.persistimes.core.math.MathFunction;
import java.util.Locale;
import java.util.Objects;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 03.54
 */
/**
 * Port {@code MoonCalculator} (persis_times/lib/src/core/astronomy/moon_function_meeus.dart):
 * posisi Bulan (Meeus bab 47, 49, 54).
 */
public class MoonCalculator {
    public final MathFunction mf = new MathFunction();
    public final SunCalculator sn = new SunCalculator();
    public final NutationCalculator nt = new NutationCalculator();
    public final JulianDay jd = new JulianDay();
    public final DynamicalTime dt = new DynamicalTime();

    // ═══════════════════════════════════════════════════════════════
    // ── CACHE ─────────────────────────────────────────────────────
    // moonGeocentricLongitude, moonGeocentricLatitude, dan
    // moonGeocentricDistance masing-masing hanya bergantung pada `jd`
    // (deltaT tidak dipakai dalam rumus, dan optResult/opt mengubah
    // hasil akhir -> key cache menyertakan opt).
    //
    // Method2 lain (RightAscension, Declination, GreenwichHourAngle,
    // Elongation, PhaseAngle, IlluminatedFraction, BrightLimbAngle,
    // Topocentric*, dst) semuanya memanggil 1 atau lebih dari 3 method
    // ini dengan `jd` yang sama dalam satu iterasi -> cache berbasis
    // (jd, opt) sudah cukup efektif.
    // ═══════════════════════════════════════════════════════════════
    private Double cacheJdLon = null;
    private String cacheOptLon = null;
    private Double cacheLon = null;

    private Double cacheJdLat = null;
    private String cacheOptLat = null;
    private Double cacheLat = null;

    private Double cacheJdDist = null;
    private String cacheOptDist = null;
    private Double cacheDist = null;

    // ==================================================
    // MoonGeocentricLongitude (λ) — DENGAN CACHE
    // ==================================================
    public double moonGeocentricLongitude(double jd, double deltaT, String opt) {
        // ✅ Cek cache dulu
        if (cacheJdLon != null && cacheJdLon == jd && Objects.equals(cacheOptLon, opt) && cacheLon != null) {
            return cacheLon;
        }

        double t = (jd - 2451545.0) / 36525.0;

        // Fundamental arguments (dalam derajat)
        double lPrime =
                218.3164477 +
                481267.88123421 * t -
                0.0015786 * Math.pow(t, 2) +
                Math.pow(t, 3) / 538841 -
                Math.pow(t, 4) / 65194000;
        double d =
                297.8501921 +
                445267.1114034 * t -
                0.0018819 * Math.pow(t, 2) +
                Math.pow(t, 3) / 545868 -
                Math.pow(t, 4) / 113065000;
        double m =
                357.5291092 +
                35999.0502909 * t -
                0.0001536 * Math.pow(t, 2) +
                Math.pow(t, 3) / 24490000;
        double mPrime =
                134.9633964 +
                477198.8675055 * t +
                0.0087414 * Math.pow(t, 2) +
                Math.pow(t, 3) / 69699 -
                Math.pow(t, 4) / 14712000;
        double f =
                93.272095 +
                483202.0175233 * t -
                0.0036539 * Math.pow(t, 2) -
                Math.pow(t, 3) / 3526000 +
                Math.pow(t, 4) / 863310000;
        double a1 = 119.75 + 131.849 * t;
        double a2 = 53.09 + 479264.29 * t;
        double a3 = 313.45 + 481266.484 * t;
        double e = 1 - 0.002516 * t - 0.0000074 * Math.pow(t, 2);

        // Konversi ke radian
        lPrime = mf.rad(mf.mod(lPrime, 360.0));
        d = mf.rad(mf.mod(d, 360.0));
        m = mf.rad(mf.mod(m, 360.0));
        mPrime = mf.rad(mf.mod(mPrime, 360.0));
        f = mf.rad(mf.mod(f, 360.0));
        a1 = mf.rad(mf.mod(a1, 360.0));
        a2 = mf.rad(mf.mod(a2, 360.0));
        a3 = mf.rad(mf.mod(a3, 360.0));

        // Perhitungan Longitude (dalam satuan 0.000001 derajat)
        double lM = 0.0;
        lM += 6288774 * Math.pow(e, 0) * Math.sin(0 * d + 0 * m + 1 * mPrime + 0 * f);
        lM += 1274027 * Math.pow(e, 0) * Math.sin(2 * d + 0 * m + -1 * mPrime + 0 * f);
        lM += 658314 * Math.pow(e, 0) * Math.sin(2 * d + 0 * m + 0 * mPrime + 0 * f);
        lM += 213618 * Math.pow(e, 0) * Math.sin(0 * d + 0 * m + 2 * mPrime + 0 * f);
        lM += -185116 * Math.pow(e, 1) * Math.sin(0 * d + 1 * m + 0 * mPrime + 0 * f);
        lM += -114332 * Math.pow(e, 0) * Math.sin(0 * d + 0 * m + 0 * mPrime + 2 * f);
        lM += 58793 * Math.pow(e, 0) * Math.sin(2 * d + 0 * m + -2 * mPrime + 0 * f);
        lM += 57066 * Math.pow(e, 1) * Math.sin(2 * d + -1 * m + -1 * mPrime + 0 * f);
        lM += 53322 * Math.pow(e, 0) * Math.sin(2 * d + 0 * m + 1 * mPrime + 0 * f);
        lM += 45758 * Math.pow(e, 1) * Math.sin(2 * d + -1 * m + 0 * mPrime + 0 * f);
        lM += -40923 * Math.pow(e, 1) * Math.sin(0 * d + 1 * m + -1 * mPrime + 0 * f);
        lM += -34720 * Math.pow(e, 0) * Math.sin(1 * d + 0 * m + 0 * mPrime + 0 * f);
        lM += -30383 * Math.pow(e, 1) * Math.sin(0 * d + 1 * m + 1 * mPrime + 0 * f);
        lM += 15327 * Math.pow(e, 0) * Math.sin(2 * d + 0 * m + 0 * mPrime + -2 * f);
        lM += -12528 * Math.pow(e, 0) * Math.sin(0 * d + 0 * m + 1 * mPrime + 2 * f);
        lM += 10980 * Math.pow(e, 0) * Math.sin(0 * d + 0 * m + 1 * mPrime + -2 * f);
        lM += 10675 * Math.pow(e, 0) * Math.sin(4 * d + 0 * m + -1 * mPrime + 0 * f);
        lM += 10034 * Math.pow(e, 0) * Math.sin(0 * d + 0 * m + 3 * mPrime + 0 * f);
        lM += 8548 * Math.pow(e, 0) * Math.sin(4 * d + 0 * m + -2 * mPrime + 0 * f);
        lM += -7888 * Math.pow(e, 1) * Math.sin(2 * d + 1 * m + -1 * mPrime + 0 * f);
        lM += -6766 * Math.pow(e, 1) * Math.sin(2 * d + 1 * m + 0 * mPrime + 0 * f);
        lM += -5163 * Math.pow(e, 0) * Math.sin(1 * d + 0 * m + -1 * mPrime + 0 * f);
        lM += 4987 * Math.pow(e, 1) * Math.sin(1 * d + 1 * m + 0 * mPrime + 0 * f);
        lM += 4036 * Math.pow(e, 1) * Math.sin(2 * d + -1 * m + 1 * mPrime + 0 * f);
        lM += 3994 * Math.pow(e, 0) * Math.sin(2 * d + 0 * m + 2 * mPrime + 0 * f);
        lM += 3861 * Math.pow(e, 0) * Math.sin(4 * d + 0 * m + 0 * mPrime + 0 * f);
        lM += 3665 * Math.pow(e, 0) * Math.sin(2 * d + 0 * m + -3 * mPrime + 0 * f);
        lM += -2689 * Math.pow(e, 1) * Math.sin(0 * d + 1 * m + -2 * mPrime + 0 * f);
        lM += -2602 * Math.pow(e, 0) * Math.sin(2 * d + 0 * m + -1 * mPrime + 2 * f);
        lM += 2390 * Math.pow(e, 1) * Math.sin(2 * d + -1 * m + -2 * mPrime + 0 * f);
        lM += -2348 * Math.pow(e, 0) * Math.sin(1 * d + 0 * m + 1 * mPrime + 0 * f);
        lM += 2236 * Math.pow(e, 2) * Math.sin(2 * d + -2 * m + 0 * mPrime + 0 * f);
        lM += -2120 * Math.pow(e, 1) * Math.sin(0 * d + 1 * m + 2 * mPrime + 0 * f);
        lM += -2069 * Math.pow(e, 2) * Math.sin(0 * d + 2 * m + 0 * mPrime + 0 * f);
        lM += 2048 * Math.pow(e, 2) * Math.sin(2 * d + -2 * m + -1 * mPrime + 0 * f);
        lM += -1773 * Math.pow(e, 0) * Math.sin(2 * d + 0 * m + 1 * mPrime + -2 * f);
        lM += -1595 * Math.pow(e, 0) * Math.sin(2 * d + 0 * m + 0 * mPrime + 2 * f);
        lM += 1215 * Math.pow(e, 1) * Math.sin(4 * d + -1 * m + -1 * mPrime + 0 * f);
        lM += -1110 * Math.pow(e, 0) * Math.sin(0 * d + 0 * m + 2 * mPrime + 2 * f);
        lM += -892 * Math.pow(e, 0) * Math.sin(3 * d + 0 * m + -1 * mPrime + 0 * f);
        lM += -810 * Math.pow(e, 1) * Math.sin(2 * d + 1 * m + 1 * mPrime + 0 * f);
        lM += 759 * Math.pow(e, 1) * Math.sin(4 * d + -1 * m + -2 * mPrime + 0 * f);
        lM += -713 * Math.pow(e, 2) * Math.sin(0 * d + 2 * m + -1 * mPrime + 0 * f);
        lM += -700 * Math.pow(e, 2) * Math.sin(2 * d + 2 * m + -1 * mPrime + 0 * f);
        lM += 691 * Math.pow(e, 1) * Math.sin(2 * d + 1 * m + -2 * mPrime + 0 * f);
        lM += 596 * Math.pow(e, 1) * Math.sin(2 * d + -1 * m + 0 * mPrime + -2 * f);
        lM += 549 * Math.pow(e, 0) * Math.sin(4 * d + 0 * m + 1 * mPrime + 0 * f);
        lM += 537 * Math.pow(e, 0) * Math.sin(0 * d + 0 * m + 4 * mPrime + 0 * f);
        lM += 520 * Math.pow(e, 1) * Math.sin(4 * d + -1 * m + 0 * mPrime + 0 * f);
        lM += -487 * Math.pow(e, 0) * Math.sin(1 * d + 0 * m + -2 * mPrime + 0 * f);
        lM += -399 * Math.pow(e, 1) * Math.sin(2 * d + 1 * m + 0 * mPrime + -2 * f);
        lM += -381 * Math.pow(e, 0) * Math.sin(0 * d + 0 * m + 2 * mPrime + -2 * f);
        lM += 351 * Math.pow(e, 1) * Math.sin(1 * d + 1 * m + 1 * mPrime + 0 * f);
        lM += -340 * Math.pow(e, 0) * Math.sin(3 * d + 0 * m + -2 * mPrime + 0 * f);
        lM += 330 * Math.pow(e, 0) * Math.sin(4 * d + 0 * m + -3 * mPrime + 0 * f);
        lM += 327 * Math.pow(e, 1) * Math.sin(2 * d + -1 * m + 2 * mPrime + 0 * f);
        lM += -323 * Math.pow(e, 2) * Math.sin(0 * d + 2 * m + 1 * mPrime + 0 * f);
        lM += 299 * Math.pow(e, 1) * Math.sin(1 * d + 1 * m + -1 * mPrime + 0 * f);
        lM += 294 * Math.pow(e, 0) * Math.sin(2 * d + 0 * m + 3 * mPrime + 0 * f);
        // Baris berikut bernilai 0, tetap disertakan untuk konsistensi
        lM += 0 * Math.sin(2 * d + 0 * m + -1 * mPrime + -2 * f);

        // Tambahan periodik
        lM += (3958 * Math.sin(a1) + 1962 * Math.sin(lPrime - f) + 318 * Math.sin(a2));

        // Longitude geometrik (derajat)
        double lMTrue = mf.deg(lPrime) + lM / 1000000.0;
        lMTrue = mf.mod(lMTrue, 360.0);

        // Longitude apparent (dengan nutasi)
        double lMAppa = lMTrue + nt.nutationInLongitude(jd);
        lMAppa = mf.mod(lMAppa, 360.0);

        double result;
        switch (opt) {
            case "":
            case "True":
                result = lMTrue;
                break;
            case "Appa":
                result = lMAppa;
                break;
            default:
                result = lMAppa;
        }

        // ✅ Simpan ke cache sebelum return
        cacheJdLon = jd;
        cacheOptLon = opt;
        cacheLon = result;
        return result;
    }

    // ==================================================
    // MoonGeocentricLatitude (β) — DENGAN CACHE
    // ==================================================
    public double moonGeocentricLatitude(double jd, double deltaT, String opt) {
        // ✅ Cek cache dulu
        if (cacheJdLat != null && cacheJdLat == jd && Objects.equals(cacheOptLat, opt) && cacheLat != null) {
            return cacheLat;
        }

        double t = (jd - 2451545.0) / 36525.0;

        // Fundamental arguments
        double lPrime =
                218.3164477 +
                481267.88123421 * t -
                0.0015786 * Math.pow(t, 2) +
                Math.pow(t, 3) / 538841 -
                Math.pow(t, 4) / 65194000;
        double d =
                297.8501921 +
                445267.1114034 * t -
                0.0018819 * Math.pow(t, 2) +
                Math.pow(t, 3) / 545868 -
                Math.pow(t, 4) / 113065000;
        double m =
                357.5291092 +
                35999.0502909 * t -
                0.0001536 * Math.pow(t, 2) +
                Math.pow(t, 3) / 24490000;
        double mPrime =
                134.9633964 +
                477198.8675055 * t +
                0.0087414 * Math.pow(t, 2) +
                Math.pow(t, 3) / 69699 -
                Math.pow(t, 4) / 14712000;
        double f =
                93.272095 +
                483202.0175233 * t -
                0.0036539 * Math.pow(t, 2) -
                Math.pow(t, 3) / 3526000 +
                Math.pow(t, 4) / 863310000;
        double a1 = 119.75 + 131.849 * t;
        double a2 = 53.09 + 479264.29 * t;
        double a3 = 313.45 + 481266.484 * t;
        double e = 1 - 0.002516 * t - 0.0000074 * Math.pow(t, 2);

        // Konversi ke radian
        lPrime = mf.rad(mf.mod(lPrime, 360.0));
        d = mf.rad(mf.mod(d, 360.0));
        m = mf.rad(mf.mod(m, 360.0));
        mPrime = mf.rad(mf.mod(mPrime, 360.0));
        f = mf.rad(mf.mod(f, 360.0));
        a1 = mf.rad(mf.mod(a1, 360.0));
        a2 = mf.rad(mf.mod(a2, 360.0));
        a3 = mf.rad(mf.mod(a3, 360.0));

        // Perhitungan Latitude (dalam satuan 0.000001 derajat)
        double bM = 0.0;
        bM += 5128122 * Math.pow(e, 0) * Math.sin(0 * d + 0 * m + 0 * mPrime + 1 * f);
        bM += 280602 * Math.pow(e, 0) * Math.sin(0 * d + 0 * m + 1 * mPrime + 1 * f);
        bM += 277693 * Math.pow(e, 0) * Math.sin(0 * d + 0 * m + 1 * mPrime + -1 * f);
        bM += 173237 * Math.pow(e, 0) * Math.sin(2 * d + 0 * m + 0 * mPrime + -1 * f);
        bM += 55413 * Math.pow(e, 0) * Math.sin(2 * d + 0 * m + -1 * mPrime + 1 * f);
        bM += 46271 * Math.pow(e, 0) * Math.sin(2 * d + 0 * m + -1 * mPrime + -1 * f);
        bM += 32573 * Math.pow(e, 0) * Math.sin(2 * d + 0 * m + 0 * mPrime + 1 * f);
        bM += 17198 * Math.pow(e, 0) * Math.sin(0 * d + 0 * m + 2 * mPrime + 1 * f);
        bM += 9266 * Math.pow(e, 0) * Math.sin(2 * d + 0 * m + 1 * mPrime + -1 * f);
        bM += 8822 * Math.pow(e, 0) * Math.sin(0 * d + 0 * m + 2 * mPrime + -1 * f);
        bM += 8216 * Math.pow(e, 1) * Math.sin(2 * d + -1 * m + 0 * mPrime + -1 * f);
        bM += 4324 * Math.pow(e, 0) * Math.sin(2 * d + 0 * m + -2 * mPrime + -1 * f);
        bM += 4200 * Math.pow(e, 0) * Math.sin(2 * d + 0 * m + 1 * mPrime + 1 * f);
        bM += -3359 * Math.pow(e, 1) * Math.sin(2 * d + 1 * m + 0 * mPrime + -1 * f);
        bM += 2463 * Math.pow(e, 1) * Math.sin(2 * d + -1 * m + -1 * mPrime + 1 * f);
        bM += 2211 * Math.pow(e, 1) * Math.sin(2 * d + -1 * m + 0 * mPrime + 1 * f);
        bM += 2065 * Math.pow(e, 1) * Math.sin(2 * d + -1 * m + -1 * mPrime + -1 * f);
        bM += -1870 * Math.pow(e, 1) * Math.sin(0 * d + 1 * m + -1 * mPrime + -1 * f);
        bM += 1828 * Math.pow(e, 0) * Math.sin(4 * d + 0 * m + -1 * mPrime + -1 * f);
        bM += -1794 * Math.pow(e, 1) * Math.sin(0 * d + 1 * m + 0 * mPrime + 1 * f);
        bM += -1749 * Math.pow(e, 0) * Math.sin(0 * d + 0 * m + 0 * mPrime + 3 * f);
        bM += -1565 * Math.pow(e, 1) * Math.sin(0 * d + 1 * m + -1 * mPrime + 1 * f);
        bM += -1491 * Math.pow(e, 0) * Math.sin(1 * d + 0 * m + 0 * mPrime + 1 * f);
        bM += -1475 * Math.pow(e, 1) * Math.sin(0 * d + 1 * m + 1 * mPrime + 1 * f);
        bM += -1410 * Math.pow(e, 1) * Math.sin(0 * d + 1 * m + 1 * mPrime + -1 * f);
        bM += -1344 * Math.pow(e, 1) * Math.sin(0 * d + 1 * m + 0 * mPrime + -1 * f);
        bM += -1335 * Math.pow(e, 0) * Math.sin(1 * d + 0 * m + 0 * mPrime + -1 * f);
        bM += 1107 * Math.pow(e, 0) * Math.sin(0 * d + 0 * m + 3 * mPrime + 1 * f);
        bM += 1021 * Math.pow(e, 0) * Math.sin(4 * d + 0 * m + 0 * mPrime + -1 * f);
        bM += 833 * Math.pow(e, 0) * Math.sin(4 * d + 0 * m + -1 * mPrime + 1 * f);
        bM += 777 * Math.pow(e, 0) * Math.sin(0 * d + 0 * m + 1 * mPrime + -3 * f);
        bM += 671 * Math.pow(e, 0) * Math.sin(4 * d + 0 * m + -2 * mPrime + 1 * f);
        bM += 607 * Math.pow(e, 0) * Math.sin(2 * d + 0 * m + 0 * mPrime + -3 * f);
        bM += 596 * Math.pow(e, 0) * Math.sin(2 * d + 0 * m + 2 * mPrime + -1 * f);
        bM += 491 * Math.pow(e, 1) * Math.sin(2 * d + -1 * m + 1 * mPrime + -1 * f);
        bM += -451 * Math.pow(e, 0) * Math.sin(2 * d + 0 * m + -2 * mPrime + 1 * f);
        bM += 439 * Math.pow(e, 0) * Math.sin(0 * d + 0 * m + 3 * mPrime + -1 * f);
        bM += 422 * Math.pow(e, 0) * Math.sin(2 * d + 0 * m + 2 * mPrime + 1 * f);
        bM += 421 * Math.pow(e, 0) * Math.sin(2 * d + 0 * m + -3 * mPrime + -1 * f);
        bM += -366 * Math.pow(e, 1) * Math.sin(2 * d + 1 * m + -1 * mPrime + 1 * f);
        bM += -351 * Math.pow(e, 1) * Math.sin(2 * d + 1 * m + 0 * mPrime + 1 * f);
        bM += 331 * Math.pow(e, 0) * Math.sin(4 * d + 0 * m + 0 * mPrime + 1 * f);
        bM += 315 * Math.pow(e, 1) * Math.sin(2 * d + -1 * m + 1 * mPrime + 1 * f);
        bM += 302 * Math.pow(e, 2) * Math.sin(2 * d + -2 * m + 0 * mPrime + -1 * f);
        bM += -283 * Math.pow(e, 0) * Math.sin(0 * d + 0 * m + 1 * mPrime + 3 * f);
        bM += -229 * Math.pow(e, 1) * Math.sin(2 * d + 1 * m + 1 * mPrime + -1 * f);
        bM += 223 * Math.pow(e, 1) * Math.sin(1 * d + 1 * m + 0 * mPrime + -1 * f);
        bM += 223 * Math.pow(e, 1) * Math.sin(1 * d + 1 * m + 0 * mPrime + 1 * f);
        bM += -220 * Math.pow(e, 1) * Math.sin(0 * d + 1 * m + -2 * mPrime + -1 * f);
        bM += -220 * Math.pow(e, 1) * Math.sin(2 * d + 1 * m + -1 * mPrime + -1 * f);
        bM += -185 * Math.pow(e, 0) * Math.sin(1 * d + 0 * m + 1 * mPrime + 1 * f);
        bM += 181 * Math.pow(e, 1) * Math.sin(2 * d + -1 * m + -2 * mPrime + -1 * f);
        bM += -177 * Math.pow(e, 1) * Math.sin(0 * d + 1 * m + 2 * mPrime + 1 * f);
        bM += 176 * Math.pow(e, 0) * Math.sin(4 * d + 0 * m + -2 * mPrime + -1 * f);
        bM += 166 * Math.pow(e, 1) * Math.sin(4 * d + -1 * m + -1 * mPrime + -1 * f);
        bM += -164 * Math.pow(e, 0) * Math.sin(1 * d + 0 * m + 1 * mPrime + -1 * f);
        bM += 132 * Math.pow(e, 0) * Math.sin(4 * d + 0 * m + 1 * mPrime + -1 * f);
        bM += -119 * Math.pow(e, 0) * Math.sin(1 * d + 0 * m + -1 * mPrime + -1 * f);
        bM += 115 * Math.pow(e, 1) * Math.sin(4 * d + -1 * m + 0 * mPrime + -1 * f);
        bM += 107 * Math.pow(e, 2) * Math.sin(2 * d + -2 * m + 0 * mPrime + 1 * f);

        // Tambahan periodik
        bM +=
                (-2235 * Math.sin(lPrime) +
                382 * Math.sin(a3) +
                175 * Math.sin(a1 - f) +
                175 * Math.sin(a1 + f) +
                127 * Math.sin(lPrime - mPrime) -
                115 * Math.sin(lPrime + mPrime));

        bM = bM / 1000000.0;

        double result;
        switch (opt) {
            case "":
            case "True":
                result = bM;
                break;
            case "Appa":
                result = bM;
                break;
            default:
                result = bM;
        }

        // ✅ Simpan ke cache sebelum return
        cacheJdLat = jd;
        cacheOptLat = opt;
        cacheLat = result;
        return result;
    }

    // ==================================================
    // MoonGeocentricDistance (r) — DENGAN CACHE
    // ==================================================
    public double moonGeocentricDistance(double jd) {
        return moonGeocentricDistance(jd, "");
    }

    /** {@code optResult}: {@code "KM"} (bawaan), {@code "AU"}, atau {@code "ER"} (spasi diabaikan, huruf bebas). */
    public double moonGeocentricDistance(double jd, String optResult) {
        String cleanOpt = optResult.replace(" ", "").toUpperCase(Locale.ROOT);

        // ✅ Cek cache dulu
        if (cacheJdDist != null && cacheJdDist == jd && Objects.equals(cacheOptDist, cleanOpt)
                && cacheDist != null) {
            return cacheDist;
        }

        double t = (jd - 2451545.0) / 36525.0;

        // Fundamental arguments
        double lPrime =
                218.3164477 +
                481267.88123421 * t -
                0.0015786 * Math.pow(t, 2) +
                Math.pow(t, 3) / 538841 -
                Math.pow(t, 4) / 65194000;
        double d =
                297.8501921 +
                445267.1114034 * t -
                0.0018819 * Math.pow(t, 2) +
                Math.pow(t, 3) / 545868 -
                Math.pow(t, 4) / 113065000;
        double m =
                357.5291092 +
                35999.0502909 * t -
                0.0001536 * Math.pow(t, 2) +
                Math.pow(t, 3) / 24490000;
        double mPrime =
                134.9633964 +
                477198.8675055 * t +
                0.0087414 * Math.pow(t, 2) +
                Math.pow(t, 3) / 69699 -
                Math.pow(t, 4) / 14712000;
        double f =
                93.272095 +
                483202.0175233 * t -
                0.0036539 * Math.pow(t, 2) -
                Math.pow(t, 3) / 3526000 +
                Math.pow(t, 4) / 863310000;
        double a1 = 119.75 + 131.849 * t;
        double a2 = 53.09 + 479264.29 * t;
        double a3 = 313.45 + 481266.484 * t;
        double e = 1 - 0.002516 * t - 0.0000074 * Math.pow(t, 2);

        // Konversi ke radian
        lPrime = mf.rad(mf.mod(lPrime, 360.0));
        d = mf.rad(mf.mod(d, 360.0));
        m = mf.rad(mf.mod(m, 360.0));
        mPrime = mf.rad(mf.mod(mPrime, 360.0));
        f = mf.rad(mf.mod(f, 360.0));
        a1 = mf.rad(mf.mod(a1, 360.0));
        a2 = mf.rad(mf.mod(a2, 360.0));
        a3 = mf.rad(mf.mod(a3, 360.0));

        // Perhitungan Distance (dalam satuan 0.001 km)
        double rM = 0.0;
        rM += -20905355 * Math.pow(e, 0) * Math.cos(0 * d + 0 * m + 1 * mPrime + 0 * f);
        rM += -3699111 * Math.pow(e, 0) * Math.cos(2 * d + 0 * m + -1 * mPrime + 0 * f);
        rM += -2955968 * Math.pow(e, 0) * Math.cos(2 * d + 0 * m + 0 * mPrime + 0 * f);
        rM += -569925 * Math.pow(e, 0) * Math.cos(0 * d + 0 * m + 2 * mPrime + 0 * f);
        rM += 48888 * Math.pow(e, 1) * Math.cos(0 * d + 1 * m + 0 * mPrime + 0 * f);
        rM += -3149 * Math.pow(e, 0) * Math.cos(0 * d + 0 * m + 0 * mPrime + 2 * f);
        rM += 246158 * Math.pow(e, 0) * Math.cos(2 * d + 0 * m + -2 * mPrime + 0 * f);
        rM += -152138 * Math.pow(e, 1) * Math.cos(2 * d + -1 * m + -1 * mPrime + 0 * f);
        rM += -170733 * Math.pow(e, 0) * Math.cos(2 * d + 0 * m + 1 * mPrime + 0 * f);
        rM += -204586 * Math.pow(e, 1) * Math.cos(2 * d + -1 * m + 0 * mPrime + 0 * f);
        rM += -129620 * Math.pow(e, 1) * Math.cos(0 * d + 1 * m + -1 * mPrime + 0 * f);
        rM += 108743 * Math.pow(e, 0) * Math.cos(1 * d + 0 * m + 0 * mPrime + 0 * f);
        rM += 104755 * Math.pow(e, 1) * Math.cos(0 * d + 1 * m + 1 * mPrime + 0 * f);
        rM += 10321 * Math.pow(e, 0) * Math.cos(2 * d + 0 * m + 0 * mPrime + -2 * f);
        rM += 0 * Math.cos(0 * d + 0 * m + 1 * mPrime + 2 * f);
        rM += 79661 * Math.pow(e, 0) * Math.cos(0 * d + 0 * m + 1 * mPrime + -2 * f);
        rM += -34782 * Math.pow(e, 0) * Math.cos(4 * d + 0 * m + -1 * mPrime + 0 * f);
        rM += -23210 * Math.pow(e, 0) * Math.cos(0 * d + 0 * m + 3 * mPrime + 0 * f);
        rM += -21636 * Math.pow(e, 0) * Math.cos(4 * d + 0 * m + -2 * mPrime + 0 * f);
        rM += 24208 * Math.pow(e, 1) * Math.cos(2 * d + 1 * m + -1 * mPrime + 0 * f);
        rM += 30824 * Math.pow(e, 1) * Math.cos(2 * d + 1 * m + 0 * mPrime + 0 * f);
        rM += -8379 * Math.pow(e, 0) * Math.cos(1 * d + 0 * m + -1 * mPrime + 0 * f);
        rM += -16675 * Math.pow(e, 1) * Math.cos(1 * d + 1 * m + 0 * mPrime + 0 * f);
        rM += -12831 * Math.pow(e, 1) * Math.cos(2 * d + -1 * m + 1 * mPrime + 0 * f);
        rM += -10445 * Math.pow(e, 0) * Math.cos(2 * d + 0 * m + 2 * mPrime + 0 * f);
        rM += -11650 * Math.pow(e, 0) * Math.cos(4 * d + 0 * m + 0 * mPrime + 0 * f);
        rM += 14403 * Math.pow(e, 0) * Math.cos(2 * d + 0 * m + -3 * mPrime + 0 * f);
        rM += -7003 * Math.pow(e, 1) * Math.cos(0 * d + 1 * m + -2 * mPrime + 0 * f);
        rM += 0 * Math.cos(2 * d + 0 * m + -1 * mPrime + 2 * f);
        rM += 10056 * Math.pow(e, 1) * Math.cos(2 * d + -1 * m + -2 * mPrime + 0 * f);
        rM += 6322 * Math.pow(e, 0) * Math.cos(1 * d + 0 * m + 1 * mPrime + 0 * f);
        rM += -9884 * Math.pow(e, 2) * Math.cos(2 * d + -2 * m + 0 * mPrime + 0 * f);
        rM += 5751 * Math.pow(e, 1) * Math.cos(0 * d + 1 * m + 2 * mPrime + 0 * f);
        rM += 0 * Math.cos(0 * d + 2 * m + 0 * mPrime + 0 * f);
        rM += -4950 * Math.pow(e, 2) * Math.cos(2 * d + -2 * m + -1 * mPrime + 0 * f);
        rM += 4130 * Math.pow(e, 0) * Math.cos(2 * d + 0 * m + 1 * mPrime + -2 * f);
        rM += 0 * Math.cos(2 * d + 0 * m + 0 * mPrime + 2 * f);
        rM += -3958 * Math.pow(e, 1) * Math.cos(4 * d + -1 * m + -1 * mPrime + 0 * f);
        rM += 0 * Math.cos(0 * d + 0 * m + 2 * mPrime + 2 * f);
        rM += 3258 * Math.pow(e, 0) * Math.cos(3 * d + 0 * m + -1 * mPrime + 0 * f);
        rM += 2616 * Math.pow(e, 1) * Math.cos(2 * d + 1 * m + 1 * mPrime + 0 * f);
        rM += -1897 * Math.pow(e, 1) * Math.cos(4 * d + -1 * m + -2 * mPrime + 0 * f);
        rM += -2117 * Math.pow(e, 2) * Math.cos(0 * d + 2 * m + -1 * mPrime + 0 * f);
        rM += 2354 * Math.pow(e, 2) * Math.cos(2 * d + 2 * m + -1 * mPrime + 0 * f);
        rM += 0 * Math.cos(2 * d + 1 * m + -2 * mPrime + 0 * f);
        rM += 0 * Math.cos(2 * d + -1 * m + 0 * mPrime + -2 * f);
        rM += -1423 * Math.pow(e, 0) * Math.cos(4 * d + 0 * m + 1 * mPrime + 0 * f);
        rM += -1117 * Math.pow(e, 0) * Math.cos(0 * d + 0 * m + 4 * mPrime + 0 * f);
        rM += -1571 * Math.pow(e, 1) * Math.cos(4 * d + -1 * m + 0 * mPrime + 0 * f);
        rM += -1739 * Math.pow(e, 0) * Math.cos(1 * d + 0 * m + -2 * mPrime + 0 * f);
        rM += 0 * Math.cos(2 * d + 1 * m + 0 * mPrime + -2 * f);
        rM += -4421 * Math.pow(e, 0) * Math.cos(0 * d + 0 * m + 2 * mPrime + -2 * f);
        rM += 0 * Math.cos(1 * d + 1 * m + 1 * mPrime + 0 * f);
        rM += 0 * Math.cos(3 * d + 0 * m + -2 * mPrime + 0 * f);
        rM += 0 * Math.cos(4 * d + 0 * m + -3 * mPrime + 0 * f);
        rM += 0 * Math.cos(2 * d + -1 * m + 2 * mPrime + 0 * f);
        rM += 1165 * Math.pow(e, 2) * Math.cos(0 * d + 2 * m + 1 * mPrime + 0 * f);
        rM += 0 * Math.cos(1 * d + 1 * m + -1 * mPrime + 0 * f);
        rM += 0 * Math.cos(2 * d + 0 * m + 3 * mPrime + 0 * f);
        rM += 8752 * Math.pow(e, 0) * Math.cos(2 * d + 0 * m + -1 * mPrime + -2 * f);

        // Jarak dalam km
        rM = 385000.56 + rM / 1000.0;

        // Pemilihan hasil
        double result;
        switch (cleanOpt) {
            case "AU":
                result = rM / 149597870.7;
                break;
            case "KM":
                result = rM;
                break;
            case "ER":
                result = rM / 6371.0;
                break;
            default:
                result = rM;
        }

        // ✅ Simpan ke cache sebelum return
        cacheJdDist = jd;
        cacheOptDist = cleanOpt;
        cacheDist = result;
        return result;
    }

    /// Moon Geocentric Right Ascension
    public double moonGeocentricRightAscension(double jd, double deltaT) {
        double lmbd = moonGeocentricLongitude(jd, deltaT, "Appa");
        double beta = moonGeocentricLatitude(jd, deltaT, "Appa");
        double epsln = nt.obliquityOfEcliptic(jd);

        double alpha = mf.mod(
            mf.deg(
                Math.atan2(
                    Math.sin(mf.rad(lmbd)) * Math.cos(mf.rad(epsln)) -
                            Math.tan(mf.rad(beta)) * Math.sin(mf.rad(epsln)),
                    Math.cos(mf.rad(lmbd))
                )
            ),
            360.0
        );
        return alpha;
    }

    /// Moon Geocentric Declination
    public double moonGeocentricDeclination(double jd, double deltaT) {
        double lmbd = moonGeocentricLongitude(jd, deltaT, "Appa");
        double beta = moonGeocentricLatitude(jd, deltaT, "Appa");
        double epsln = nt.obliquityOfEcliptic(jd);

        double delta = mf.deg(
            Math.asin(
                Math.sin(mf.rad(beta)) * Math.cos(mf.rad(epsln)) +
                        Math.cos(mf.rad(beta)) * Math.sin(mf.rad(epsln)) * Math.sin(mf.rad(lmbd))
            )
        );
        return delta;
    }

    public double moonGeocentricGreenwichHourAngle(double jd, double deltaT) {
        double gast = sn.greenwichApparentSiderialTime(jd, deltaT);
        double alpha = moonGeocentricRightAscension(jd, deltaT);
        double gha = mf.mod(gast - alpha, 360);
        return gha;
    }

    public double moonGeocentricLocalHourAngel(double jd, double deltaT, double gLon) {
        double gast = sn.greenwichApparentSiderialTime(jd, deltaT);
        double alpha = moonGeocentricRightAscension(jd, deltaT);
        double lhaFK5 = mf.mod(gast + gLon - alpha, 360);
        return lhaFK5;
    }

    public double moonGeocentricAzimuth(double jd, double deltaT, double gLon, double gLat) {
        double lha = moonGeocentricLocalHourAngel(jd, deltaT, gLon);
        double dec = moonGeocentricDeclination(jd, deltaT);
        double azm = mf.mod(
            mf.deg(
                        Math.atan2(
                            Math.sin(mf.rad(lha)),
                            Math.cos(mf.rad(lha)) * Math.sin(mf.rad(gLat)) -
                                    Math.tan(mf.rad(dec)) * Math.cos(mf.rad(gLat))
                        )
                    ) +
                    180,
            360
        );
        return azm;
    }

    public double moonGeocentricAltitude(double jd, double deltaT, double gLon, double gLat) {
        double lha = moonGeocentricLocalHourAngel(jd, deltaT, gLon);
        double dec = moonGeocentricDeclination(jd, deltaT);
        double alt = mf.deg(
            Math.asin(
                Math.sin(mf.rad(gLat)) * Math.sin(mf.rad(dec)) +
                        Math.cos(mf.rad(gLat)) * Math.cos(mf.rad(dec)) * Math.cos(mf.rad(lha))
            )
        );
        return alt;
    }

    /// Moon Equatorial Horizontal Parallax
    public double moonEquatorialHorizontalParallax(double jd, double deltaT) {
        double distance = moonGeocentricDistance(jd, "KM");
        double pi = mf.deg(Math.asin(6378.14 / distance));
        return pi;
    }

    public double moonGeocentricSemidiameter(double jd, double deltaT) {
        double k = 0.272481;
        double pi = moonEquatorialHorizontalParallax(jd, deltaT);
        double s = mf.deg(Math.asin(k * Math.sin(mf.rad(pi))));
        return s;
    }

    public double moonSunGeocentricElongation(double jd, double deltaT) {
        double deltaSun = sn.sunGeocentricDeclination(jd, deltaT);
        double alphaSun = sn.sunGeocentricRightAscension(jd, deltaT);
        double deltaMoon = moonGeocentricDeclination(jd, deltaT);
        double alphaMoon = moonGeocentricRightAscension(jd, deltaT);

        double d = mf.deg(
            Math.acos(
                Math.sin(mf.rad(deltaSun)) * Math.sin(mf.rad(deltaMoon)) +
                        Math.cos(mf.rad(deltaSun)) *
                                Math.cos(mf.rad(deltaMoon)) *
                                Math.cos(mf.rad(alphaSun - alphaMoon))
            )
        );
        return d;
    }

    public double moonGeocentricPhaseAngle(double jd, double deltaT) {
        double rSun = sn.sunGeocentricDistance(jd, "KM");
        double rMoon = moonGeocentricDistance(jd, "KM");
        double d = moonSunGeocentricElongation(jd, deltaT);
        double i = mf.deg(
            Math.atan2(rSun * Math.sin(mf.rad(d)), rMoon - rSun * Math.cos(mf.rad(d)))
        );
        return i;
    }

    public double moonGeocentricDiskIlluminatedFraction(double jd, double deltaT) {
        double rSun = sn.sunGeocentricDistance(jd, "KM");
        double rMoon = moonGeocentricDistance(jd, "KM");
        double d = moonSunGeocentricElongation(jd, deltaT);
        double i = mf.deg(
            Math.atan2(rSun * Math.sin(mf.rad(d)), rMoon - rSun * Math.cos(mf.rad(d)))
        );
        double k = ((1 + Math.cos(mf.rad(i))) / 2) * 100;
        return k;
    }

    public double moonGeocentricBrightLimbAngle(double jd, double deltaT) {
        double deltaSun = sn.sunGeocentricDeclination(jd, deltaT);
        double alphaSun = sn.sunGeocentricRightAscension(jd, deltaT);
        double deltaMoon = moonGeocentricDeclination(jd, deltaT);
        double alphaMoon = moonGeocentricRightAscension(jd, deltaT);

        double x = mf.mod(
            mf.deg(
                Math.atan2(
                    Math.cos(mf.rad(deltaSun)) * Math.sin(mf.rad(alphaSun - alphaMoon)),
                    Math.sin(mf.rad(deltaSun)) * Math.cos(mf.rad(deltaMoon)) -
                            Math.cos(mf.rad(deltaSun)) *
                                    Math.sin(mf.rad(deltaMoon)) *
                                    Math.cos(mf.rad(alphaSun - alphaMoon))
                )
            ),
            360
        );
        return x;
    }

    public double termN(double jd, double deltaT, double gLon, double gLat, double elev) {
        double lambda = moonGeocentricLongitude(jd, deltaT, "Appa");
        double beta = moonGeocentricLatitude(jd, deltaT, "Appa");
        double thta = sn.localApparentSiderialTime(jd, deltaT, gLon);
        double x = sn.termX(gLat, elev);
        double phi = moonEquatorialHorizontalParallax(jd, deltaT);

        double n =
                Math.cos(mf.rad(lambda)) * Math.cos(mf.rad(beta)) -
                x * Math.sin(mf.rad(phi)) * Math.cos(mf.rad(thta));
        return n;
    }

    public double parallaxInTheMoonRightAscension(double jd, double deltaT, double gLon, double gLat, double elev) {
        double x = sn.termX(gLat, elev);
        double phi = moonEquatorialHorizontalParallax(jd, deltaT);
        double ha = moonGeocentricLocalHourAngel(jd, deltaT, gLon);
        double dec = moonGeocentricDeclination(jd, deltaT);

        double dAlpha = mf.deg(
            Math.atan2(
                -x * Math.sin(mf.rad(phi)) * Math.sin(mf.rad(ha)),
                Math.cos(mf.rad(dec)) - x * Math.sin(mf.rad(phi)) * Math.cos(mf.rad(ha))
            )
        );
        return dAlpha;
    }

    public double atmosphericRefractionFromApparentAltitude(double apparentAltitude, double pres, double temp) {
        double h = apparentAltitude;
        double P = pres;
        double T = temp;

        return (1 / Math.tan(mf.rad(h + 7.31 / (h + 4.4))) * P / 1010 * 283 / (273 + T) +
                        0.0013515216737560731) /
                60;
    }

    public double parallaxInTheMoonAltitude(double jd, double deltaT, double gLon, double gLat, double elev) {
        double h = moonGeocentricAltitude(jd, deltaT, gLon, gLat);
        double y = sn.termY(gLat, elev);
        double x = sn.termX(gLat, elev);
        double phi = moonEquatorialHorizontalParallax(jd, deltaT);

        double par = mf.deg(
            Math.asin(Math.sqrt(y * y + x * x) * Math.sin(mf.rad(phi)) * Math.cos(mf.rad(h)))
        );
        return par;
    }

    public double moonTopocentricLongitude(double jd, double deltaT, double gLon, double gLat, double elev) {
        double lmbd = moonGeocentricLongitude(jd, deltaT, "Appa");
        double beta = moonGeocentricLatitude(jd, deltaT, "Appa");
        double phi = moonEquatorialHorizontalParallax(jd, deltaT);
        double thta = sn.localApparentSiderialTime(jd, deltaT, gLon);
        double eps = nt.obliquityOfEcliptic(jd);
        double x = sn.termX(gLat, elev);
        double y = sn.termY(gLat, elev);
        double n = termN(jd, deltaT, gLon, gLat, elev);

        double lmbdP = mf.mod(
            mf.deg(
                Math.atan2(
                    (Math.sin(mf.rad(lmbd)) * Math.cos(mf.rad(beta)) -
                            Math.sin(mf.rad(phi)) *
                                    (y * Math.sin(mf.rad(eps)) +
                                            x * Math.cos(mf.rad(eps)) * Math.sin(mf.rad(thta)))),
                    n
                )
            ),
            360
        );

        return lmbdP;
    }

    public double moonTopocentricLatitude(double jd, double deltaT, double gLon, double gLat, double elev) {
        double lmbdP = moonTopocentricLongitude(jd, deltaT, gLon, gLat, elev);
        double beta = moonGeocentricLatitude(jd, deltaT, "Appa");
        double phi = moonEquatorialHorizontalParallax(jd, deltaT);
        double thta = sn.localApparentSiderialTime(jd, deltaT, gLon);
        double eps = nt.obliquityOfEcliptic(jd);
        double x = sn.termX(gLat, elev);
        double y = sn.termY(gLat, elev);
        double n = termN(jd, deltaT, gLon, gLat, elev);

        double betaP = mf.deg(
            Math.atan(
                Math.cos(mf.rad(lmbdP)) *
                        (Math.sin(mf.rad(beta)) -
                                Math.sin(mf.rad(phi)) *
                                        (y * Math.cos(mf.rad(eps)) -
                                                x * Math.sin(mf.rad(eps)) * Math.sin(mf.rad(thta)))) /
                        n
            )
        );

        return betaP;
    }

    public double moonTopocentricRightAscension(double jd, double deltaT, double gLon, double gLat, double elev) {
        double alpha = moonGeocentricRightAscension(jd, deltaT);
        double dAlph = parallaxInTheMoonRightAscension(jd, deltaT, gLon, gLat, elev);
        double alphP = alpha + dAlph;
        return alphP;
    }

    public double moonTopocentricDeclination(double jd, double deltaT, double gLon, double gLat, double elev) {
        double dec = moonGeocentricDeclination(jd, deltaT);
        double y = sn.termY(gLat, elev);
        double x = sn.termX(gLat, elev);
        double phi = moonEquatorialHorizontalParallax(jd, deltaT);
        double dAlph = parallaxInTheMoonRightAscension(jd, deltaT, gLon, gLat, elev);
        double ha = moonGeocentricLocalHourAngel(jd, deltaT, gLon);

        double dltaP = mf.deg(
            Math.atan2(
                (Math.sin(mf.rad(dec)) - y * Math.sin(mf.rad(phi))) * Math.cos(mf.rad(dAlph)),
                Math.cos(mf.rad(dec)) - x * Math.sin(mf.rad(phi)) * Math.cos(mf.rad(ha))
            )
        );
        return dltaP;
    }

    public double moonTopocentricGreenwichHourAngle(double jd, double deltaT, double gLon, double gLat, double elev) {
        double gast = sn.greenwichApparentSiderialTime(jd, deltaT);
        double alph = moonTopocentricRightAscension(jd, deltaT, gLon, gLat, elev);
        double gha = mf.mod(gast - alph, 360.0);
        return gha;
    }

    public double moonTopocentricLocalHourAngel(double jd, double deltaT, double gLon, double gLat, double elev) {
        double lha = moonGeocentricLocalHourAngel(jd, deltaT, gLon);
        double dAlph = parallaxInTheMoonRightAscension(jd, deltaT, gLon, gLat, elev);
        double lhaP = lha - dAlph;
        return lhaP;
    }

    public double moonTopocentricSemidiameter(double jd, double deltaT, double gLon, double gLat, double elev) {
        double lmbdP = moonTopocentricLongitude(jd, deltaT, gLon, gLat, elev);
        double betaP = moonTopocentricLatitude(jd, deltaT, gLon, gLat, elev);
        double s = moonGeocentricSemidiameter(jd, deltaT);
        double n = termN(jd, deltaT, gLon, gLat, elev);

        double sP = mf.deg(
            Math.asin(Math.cos(mf.rad(lmbdP)) * Math.cos(mf.rad(betaP)) * Math.sin(mf.rad(s)) / n)
        );
        return sP;
    }

    public double moonTopocentricAzimuth(double jd, double deltaT, double gLon, double gLat, double elev) {
        double lhaP = moonTopocentricLocalHourAngel(jd, deltaT, gLon, gLat, elev);
        double dltP = moonTopocentricDeclination(jd, deltaT, gLon, gLat, elev);

        double azmP = mf.mod(
            mf.deg(
                        Math.atan2(
                            Math.sin(mf.rad(lhaP)),
                            Math.cos(mf.rad(lhaP)) * Math.sin(mf.rad(gLat)) -
                                    Math.tan(mf.rad(dltP)) * Math.cos(mf.rad(gLat))
                        )
                    ) +
                    180,
            360
        );

        return azmP;
    }

    public double moonTopocentricAltitude(double jd, double deltaT, double gLon, double gLat, double elev, double pres,
            double temp, String opt) {
        double dec = moonTopocentricDeclination(jd, deltaT, gLon, gLat, elev);
        double lHA = moonTopocentricLocalHourAngel(jd, deltaT, gLon, gLat, elev);

        double htc = mf.deg(
            Math.asin(
                Math.sin(mf.rad(gLat)) * Math.sin(mf.rad(dec)) +
                        Math.cos(mf.rad(gLat)) * Math.cos(mf.rad(dec)) * Math.cos(mf.rad(lHA))
            )
        );

        double dip = 1.75 / 60 * Math.sqrt(elev);
        double sdc = moonTopocentricSemidiameter(jd, deltaT, gLon, gLat, elev);

        double htu = htc + sdc;
        double htl = htc - sdc;

        double rhtu = sn.atmosphericRefractionFromAirlessAltitude(htu, pres, temp);
        double rhtc = sn.atmosphericRefractionFromAirlessAltitude(htc, pres, temp);
        double rhtl = sn.atmosphericRefractionFromAirlessAltitude(htl, pres, temp);

        double htau = htu + rhtu;
        double htac = htc + rhtc;
        double htal = htl + rhtl;

        double htoc = htac + dip;
        double htou = htau + dip;
        double htol = htal + dip;

        double ht;
        switch (opt) {
            //Airless Altitude
            case "htu":
                ht = htu;
                break;
            case "htc":
                ht = htc;
                break;
            case "htl":
                ht = htl;
                break;
            //Apparent Altitude
            case "htau":
                ht = htau;
                break;
            case "htac":
                ht = htac;
                break;
            case "htal":
                ht = htal;
                break;
            //Observered Altitude
            case "htou":
                ht = htou;
                break;
            case "htoc":
                ht = htoc;
                break;
            case "htol":
                ht = htol;
                break;
            //Refraksi
            case "Rhtc":
                ht = rhtc;
                break;
            case "Rhtu":
                ht = rhtu;
                break;
            case "Rhtl":
                ht = rhtl;
                break;
            //Dip
            case "Dip":
                ht = dip;
                break;
            default:
                ht = htc;
        }

        return ht;
    }

    //Keterangan:

    //htu  = Airles topocentric altitude of The Moon's Upper Limb
    //htc  = Airless topocentric altitude of The Moon's Center Limb
    //htl  = Airles topocentric altitude of The Moon's Lower Limb

    //htal = Apparent topocentric altitude of The Moon's Lower Limb
    //htac = Apparent topocentric altitude of The Moon's Center Limb
    //htau = Apparent topocentric altitude of The Moon's Upper Limb

    //htou = Observed altitude of The Moon's Upper Limb
    //htoc = Observed altitude of The Moon's Center Limb
    //htol = Observed altitude of The Moon's Lower Limb

    public double moonSunTopocentricElongation(double jd, double deltaT, double gLon, double gLat, double elev) {
        double dltaS = sn.sunTopocentricDeclination(
            jd,
            deltaT,
            gLon,
            gLat,
            elev
        );
        double alphS = sn.sunTopocentricRightAscension(
            jd,
            deltaT,
            gLon,
            gLat,
            elev
        );
        double dltaM = moonTopocentricDeclination(
            jd,
            deltaT,
            gLon,
            gLat,
            elev
        );
        double alphM = moonTopocentricRightAscension(
            jd,
            deltaT,
            gLon,
            gLat,
            elev
        );

        double d = mf.deg(
            Math.acos(
                Math.sin(mf.rad(dltaS)) * Math.sin(mf.rad(dltaM)) +
                        Math.cos(mf.rad(dltaS)) *
                                Math.cos(mf.rad(dltaM)) *
                                Math.cos(mf.rad(alphS - alphM))
            )
        );

        return d;
    }

    public double moonTopocentricPhaseAngle(double jd, double deltaT, double gLon, double gLat, double elev) {
        double rSn = sn.sunGeocentricDistance(jd, "KM");
        double rMn = moonGeocentricDistance(jd, "KM");
        double d = moonSunTopocentricElongation(jd, deltaT, gLon, gLat, elev);

        double i = mf.deg(Math.atan2(rSn * Math.sin(mf.rad(d)), rMn - rSn * Math.cos(mf.rad(d))));
        return i;
    }

    public double moonTopocentricDiskIlluminatedFraction(double jd, double deltaT, double gLon, double gLat,
            double elev) {
        double rSn = sn.sunGeocentricDistance(jd, "KM");
        double rMn = moonGeocentricDistance(jd, "KM");
        double d = moonSunTopocentricElongation(jd, deltaT, gLon, gLat, elev);

        double i = mf.deg(Math.atan2(rSn * Math.sin(mf.rad(d)), rMn - rSn * Math.cos(mf.rad(d))));
        double k = ((1 + Math.cos(mf.rad(i))) / 2) * 100;
        return k;
    }

    public double moonTopocentricBrightLimbAngle(double jd, double deltaT, double gLon, double gLat, double elev) {
        double dltaSn = sn.sunTopocentricDeclination(jd, deltaT, gLon, gLat, elev);
        double alphSn = sn.sunTopocentricRightAscension(
            jd,
            deltaT,
            gLon,
            gLat,
            elev
        );
        double dltaMn = moonTopocentricDeclination(jd, deltaT, gLon, gLat, elev);
        double alphMn = moonTopocentricRightAscension(jd, deltaT, gLon, gLat, elev);

        double x = mf.mod(
            mf.deg(
                Math.atan2(
                    Math.cos(mf.rad(dltaSn)) * Math.sin(mf.rad(alphSn - alphMn)),
                    Math.sin(mf.rad(dltaSn)) * Math.cos(mf.rad(dltaMn)) -
                            Math.cos(mf.rad(dltaSn)) *
                                    Math.sin(mf.rad(dltaMn)) *
                                    Math.cos(mf.rad(alphSn - alphMn))
                )
            ),
            360
        );
        return x;
    }

    public double moonPhasesModified(int hijriMonth, int hijriYear, int moonPhaseKind) {
        double k = hijriMonth + 12 * hijriYear - 17050;

        double kII;
        switch (moonPhaseKind) {
            case 1:
                kII = 0.0;
                break;
            case 2:
                kII = 0.25;
                break;
            case 3:
                kII = 0.5;
                break;
            case 4:
                kII = 0.75;
                break;
            default:
                kII = 0.0;
        }

        k = mf.floor(k) + kII;

        double t = k / 1236.85;
        double t2 = t * t;
        double t3 = t2 * t;
        double t4 = t3 * t;

        double jdeMMP =
                2451550.09766 +
                29.530588861 * k +
                0.00015437 * t2 -
                0.00000015 * t3 +
                0.00000000073 * t4;

        double e = 1 - 0.002516 * t - 0.0000074 * t2;

        double m = 2.5534 + 29.1053567 * k - 0.0000014 * t2 - 0.00000011 * t3;
        m = mf.rad(mf.mod(m, 360));

        double mp =
                201.5643 +
                385.81693528 * k +
                0.0107582 * t2 +
                0.00001238 * t3 -
                0.000000058 * t4;
        mp = mf.rad(mf.mod(mp, 360));

        double f =
                160.7108 +
                390.67050284 * k -
                0.0016118 * t2 -
                0.00000227 * t3 +
                0.000000011 * t4;
        f = mf.rad(mf.mod(f, 360));

        double om = 124.7746 - 1.56375588 * k + 0.0020672 * t2 + 0.00000215 * t3;
        om = mf.rad(mf.mod(om, 360));

        double a1 = mf.rad(mf.mod(299.77 + 0.107408 * k - 0.009173 * t * t, 360));
        double a2 = mf.rad(mf.mod(251.88 + 0.016321 * k, 360));
        double a3 = mf.rad(mf.mod(251.83 + 26.651886 * k, 360));
        double a4 = mf.rad(mf.mod(349.42 + 36.412478 * k, 360));
        double a5 = mf.rad(mf.mod(84.66 + 18.206239 * k, 360));
        double a6 = mf.rad(mf.mod(141.74 + 53.303771 * k, 360));
        double a7 = mf.rad(mf.mod(207.14 + 2.453732 * k, 360));
        double a8 = mf.rad(mf.mod(154.84 + 7.30686 * k, 360));
        double a9 = mf.rad(mf.mod(34.52 + 27.261239 * k, 360));
        double a10 = mf.rad(mf.mod(207.19 + 0.121824 * k, 360));
        double a11 = mf.rad(mf.mod(291.34 + 1.844379 * k, 360));
        double a12 = mf.rad(mf.mod(161.72 + 24.198154 * k, 360));
        double a13 = mf.rad(mf.mod(239.56 + 25.513099 * k, 360));
        double a14 = mf.rad(mf.mod(331.55 + 3.592518 * k, 360));

        double jdeCorr1;
        switch (moonPhaseKind) {
            case 1:
                jdeCorr1 =
                        -0.4072 * Math.sin(mp) +
                        0.17241 * e * Math.sin(m) +
                        0.01608 * Math.sin(2 * mp) +
                        0.01039 * Math.sin(2 * f) +
                        0.00739 * e * Math.sin(mp - m) -
                        0.00514 * e * Math.sin(mp + m) +
                        0.00208 * e * e * Math.sin(2 * m) -
                        0.00111 * Math.sin(mp - 2 * f) -
                        0.00057 * Math.sin(mp + 2 * f) +
                        0.00056 * e * Math.sin(2 * mp + m) -
                        0.00042 * Math.sin(3 * mp) +
                        0.00042 * e * Math.sin(m + 2 * f) +
                        0.00038 * e * Math.sin(m - 2 * f) -
                        0.00024 * e * Math.sin(2 * mp - m) -
                        0.00017 * Math.sin(om) -
                        0.00007 * Math.sin(mp + 2 * m) +
                        0.00004 * Math.sin(2 * mp - 2 * f) +
                        0.00004 * Math.sin(3 * m) +
                        0.00003 * Math.sin(mp + m - 2 * f) +
                        0.00003 * Math.sin(2 * mp + 2 * f) -
                        0.00003 * Math.sin(mp + m + 2 * f) +
                        0.00003 * Math.sin(mp - m + 2 * f) -
                        0.00002 * Math.sin(mp - m - 2 * f) -
                        0.00002 * Math.sin(3 * mp + m) +
                        0.00002 * Math.sin(4 * mp);
                break;

            case 3:
                jdeCorr1 =
                        -0.40614 * Math.sin(mp) +
                        0.17302 * e * Math.sin(m) +
                        0.01614 * Math.sin(2 * mp) +
                        0.01043 * Math.sin(2 * f) +
                        0.00734 * e * Math.sin(mp - m) -
                        0.00514 * e * Math.sin(mp + m) +
                        0.00209 * e * e * Math.sin(2 * m) -
                        0.00111 * Math.sin(mp - 2 * f) -
                        0.00057 * Math.sin(mp + 2 * f) +
                        0.00056 * e * Math.sin(2 * mp + m) -
                        0.00042 * Math.sin(3 * mp) +
                        0.00042 * e * Math.sin(m + 2 * f) +
                        0.00038 * e * Math.sin(m - 2 * f) -
                        0.00024 * e * Math.sin(2 * mp - m) -
                        0.00017 * Math.sin(om) -
                        0.00007 * Math.sin(mp + 2 * m) +
                        0.00004 * Math.sin(2 * mp - 2 * f) +
                        0.00004 * Math.sin(3 * m) +
                        0.00003 * Math.sin(mp + m - 2 * f) +
                        0.00003 * Math.sin(2 * mp + 2 * f) -
                        0.00003 * Math.sin(mp + m + 2 * f) +
                        0.00003 * Math.sin(mp - m + 2 * f) -
                        0.00002 * Math.sin(mp - m - 2 * f) -
                        0.00002 * Math.sin(3 * mp + m) +
                        0.00002 * Math.sin(4 * mp);
                break;

            case 2:
            case 4:
                jdeCorr1 =
                        -0.62801 * Math.sin(mp) +
                        0.17172 * e * Math.sin(m) -
                        0.01183 * e * Math.sin(mp + m) +
                        0.00862 * Math.sin(2 * mp) +
                        0.00804 * Math.sin(2 * f) +
                        0.00454 * e * Math.sin(mp - m) +
                        0.00204 * e * e * Math.sin(2 * m) -
                        0.0018 * Math.sin(mp - 2 * f) -
                        0.0007 * Math.sin(mp + 2 * f) -
                        0.0004 * Math.sin(3 * mp) -
                        0.00034 * e * Math.sin(2 * mp - m) +
                        0.00032 * e * Math.sin(m + 2 * f) +
                        0.00032 * e * Math.sin(m - 2 * f) -
                        0.00028 * e * e * Math.sin(mp + 2 * m) +
                        0.00027 * e * Math.sin(2 * mp + m) -
                        0.00017 * Math.sin(om) -
                        0.00005 * Math.sin(mp - m - 2 * f) +
                        0.00004 * Math.sin(2.0 * mp + 2 * f) -
                        0.00004 * Math.sin(mp + m + 2 * f) +
                        0.00004 * Math.sin(mp - 2 * m) +
                        0.00003 * Math.sin(mp + m - 2 * f) +
                        0.00003 * Math.sin(3 * m) +
                        0.00002 * Math.sin(2 * mp - 2 * f) +
                        0.00002 * Math.sin(mp - m + 2 * f) -
                        0.00002 * Math.sin(3 * mp + m);
                break;

            default:
                jdeCorr1 = 0.0;
        }

        // Extra correction for Quarter phases
        if (moonPhaseKind == 2 || moonPhaseKind == 4) {
            double w =
                    0.00306 -
                    0.00038 * e * Math.cos(m) +
                    0.00026 * Math.cos(mp) -
                    0.00002 * Math.cos(mp - m) +
                    0.00002 * Math.cos(mp + m) +
                    0.00002 * Math.cos(2 * f);
            if (moonPhaseKind == 2) {
                jdeCorr1 += w;
            } else if (moonPhaseKind == 4) {
                jdeCorr1 -= w;
            }
        }

        double jdeCorr2 =
                0.000325 * Math.sin(a1) +
                0.000165 * Math.sin(a2) +
                0.000164 * Math.sin(a3) +
                0.000126 * Math.sin(a4) +
                0.00011 * Math.sin(a5) +
                0.000062 * Math.sin(a6) +
                0.00006 * Math.sin(a7) +
                0.000056 * Math.sin(a8) +
                0.000047 * Math.sin(a9) +
                0.000042 * Math.sin(a10) +
                0.00004 * Math.sin(a11) +
                0.000037 * Math.sin(a12) +
                0.000035 * Math.sin(a13) +
                0.000023 * Math.sin(a14);

        double result = jdeMMP + jdeCorr1 + jdeCorr2;
        return result;
    }

    public double jdeEclipseModified(int hijriMonth, int hijriYear, int eclipseKind) {
        double k;

        switch (eclipseKind) {
            case 1:
                k =
                        mf.floor(
                            hijriMonth + 12 * hijriYear - 17048.5
                        ) +
                        0.0;
                break;
            case 2:
                k =
                        Math.floor(hijriMonth + 12 * hijriYear - 17049.5) +
                        0.5;
                break;
            default:
                k =
                        Math.floor(hijriMonth + 12 * hijriYear - 17048.5) +
                        0.0;
                break;
        }

        double t = k / 1236.85;
        double t2 = t * t;
        double t3 = t2 * t;
        double t4 = t3 * t;

        double jdeMMP =
                2451550.09766 +
                29.530588861 * k +
                0.00015437 * t2 -
                0.000000150 * t3 +
                0.00000000073 * t4;

        double e = 1 - 0.002516 * t - 0.0000074 * t2;

        double m = 2.5534 + 29.1053567 * k - 0.0000014 * t2 - 0.00000011 * t3;
        m = mf.rad(mf.mod(m, 360));

        double mp =
                201.5643 +
                385.81693528 * k +
                0.0107582 * t2 +
                0.00001238 * t3 -
                0.000000058 * t4;
        mp = mf.rad(mf.mod(mp, 360));

        double f =
                160.7108 +
                390.67050284 * k -
                0.0016118 * t2 -
                0.00000227 * t3 +
                0.000000011 * t4;
        f = mf.rad(mf.mod(f, 360));

        double omg = 124.7746 - 1.56375588 * k + 0.0020672 * t2 + 0.00000215 * t3;
        omg = mf.rad(mf.mod(omg, 360));

        if (mf.abs(Math.sin(f)) > 0.36) {
            return 0.0;
        } else {
            double f1 = mf.deg(f) - 0.02665 * Math.sin(omg);
            f1 = mf.rad(mf.mod(f1, 360));

            double a1 = 299.77 + 0.107408 * k - 0.009173 * t2;
            a1 = mf.rad(mf.mod(a1, 360));

            double jdeCorr;
            switch (eclipseKind) {
                case 1:
                    jdeCorr = -0.4075 * Math.sin(mp) + 0.1721 * e * Math.sin(m);
                    break;
                case 2:
                    jdeCorr = -0.4065 * Math.sin(mp) + 0.1727 * e * Math.sin(m);
                    break;
                default:
                    jdeCorr = -0.4075 * Math.sin(mp) + 0.1721 * e * Math.sin(m);
                    break;
            }

            jdeCorr =
                    jdeCorr +
                    0.0161 * Math.sin(2 * mp) -
                    0.0097 * Math.sin(2 * f1) +
                    0.0073 * e * Math.sin(mp - m) -
                    0.0050 * e * Math.sin(mp + m) -
                    0.0023 * Math.sin(mp - 2 * f1) +
                    0.0021 * e * Math.sin(2 * m) +
                    0.0012 * Math.sin(mp + 2 * f1) +
                    0.0006 * e * Math.sin(2 * mp + m) -
                    0.0004 * Math.sin(3 * mp) -
                    0.0003 * e * Math.sin(m + 2 * f1) +
                    0.0003 * Math.sin(a1) -
                    0.0002 * e * Math.sin(m - 2 * f1) -
                    0.0002 * e * Math.sin(2 * mp - m) -
                    0.0002 * Math.sin(omg);

            return jdeMMP + jdeCorr;
        }
    }

    public double moonPhasesModifiedJD(double jd, int moonPhaseKind) {
        // Perhitungan nilai k (nomor fase bulan sejak Januari 2000)
        // k = 0 adalah nomor fase bulan baru pada 6 Januari 2000
        double k = mf.floor((jd - 2451548) / 29.530589);

        double kII;
        switch (moonPhaseKind) {
            case 1:
                kII = 0.0;
                break;
            case 2:
                kII = 0.25;
                break;
            case 3:
                kII = 0.5;
                break;
            case 4:
                kII = 0.75;
                break;
            default:
                kII = 0.0;
        }

        k = mf.floor(k) + kII;

        double t = k / 1236.85;
        double t2 = t * t;
        double t3 = t2 * t;
        double t4 = t3 * t;

        double jdeMMP =
                2451550.09766 +
                29.530588861 * k +
                0.00015437 * t2 -
                0.00000015 * t3 +
                0.00000000073 * t4;

        double e = 1 - 0.002516 * t - 0.0000074 * t2;

        double m = 2.5534 + 29.1053567 * k - 0.0000014 * t2 - 0.00000011 * t3;
        m = mf.rad(mf.mod(m, 360));

        double mp =
                201.5643 +
                385.81693528 * k +
                0.0107582 * t2 +
                0.00001238 * t3 -
                0.000000058 * t4;
        mp = mf.rad(mf.mod(mp, 360));

        double f =
                160.7108 +
                390.67050284 * k -
                0.0016118 * t2 -
                0.00000227 * t3 +
                0.000000011 * t4;
        f = mf.rad(mf.mod(f, 360));

        double om = 124.7746 - 1.56375588 * k + 0.0020672 * t2 + 0.00000215 * t3;
        om = mf.rad(mf.mod(om, 360));

        double a1 = mf.rad(mf.mod(299.77 + 0.107408 * k - 0.009173 * t * t, 360));
        double a2 = mf.rad(mf.mod(251.88 + 0.016321 * k, 360));
        double a3 = mf.rad(mf.mod(251.83 + 26.651886 * k, 360));
        double a4 = mf.rad(mf.mod(349.42 + 36.412478 * k, 360));
        double a5 = mf.rad(mf.mod(84.66 + 18.206239 * k, 360));
        double a6 = mf.rad(mf.mod(141.74 + 53.303771 * k, 360));
        double a7 = mf.rad(mf.mod(207.14 + 2.453732 * k, 360));
        double a8 = mf.rad(mf.mod(154.84 + 7.30686 * k, 360));
        double a9 = mf.rad(mf.mod(34.52 + 27.261239 * k, 360));
        double a10 = mf.rad(mf.mod(207.19 + 0.121824 * k, 360));
        double a11 = mf.rad(mf.mod(291.34 + 1.844379 * k, 360));
        double a12 = mf.rad(mf.mod(161.72 + 24.198154 * k, 360));
        double a13 = mf.rad(mf.mod(239.56 + 25.513099 * k, 360));
        double a14 = mf.rad(mf.mod(331.55 + 3.592518 * k, 360));

        double jdeCorr1;
        switch (moonPhaseKind) {
            case 1:
                jdeCorr1 =
                        -0.4072 * Math.sin(mp) +
                        0.17241 * e * Math.sin(m) +
                        0.01608 * Math.sin(2 * mp) +
                        0.01039 * Math.sin(2 * f) +
                        0.00739 * e * Math.sin(mp - m) -
                        0.00514 * e * Math.sin(mp + m) +
                        0.00208 * e * e * Math.sin(2 * m) -
                        0.00111 * Math.sin(mp - 2 * f) -
                        0.00057 * Math.sin(mp + 2 * f) +
                        0.00056 * e * Math.sin(2 * mp + m) -
                        0.00042 * Math.sin(3 * mp) +
                        0.00042 * e * Math.sin(m + 2 * f) +
                        0.00038 * e * Math.sin(m - 2 * f) -
                        0.00024 * e * Math.sin(2 * mp - m) -
                        0.00017 * Math.sin(om) -
                        0.00007 * Math.sin(mp + 2 * m) +
                        0.00004 * Math.sin(2 * mp - 2 * f) +
                        0.00004 * Math.sin(3 * m) +
                        0.00003 * Math.sin(mp + m - 2 * f) +
                        0.00003 * Math.sin(2 * mp + 2 * f) -
                        0.00003 * Math.sin(mp + m + 2 * f) +
                        0.00003 * Math.sin(mp - m + 2 * f) -
                        0.00002 * Math.sin(mp - m - 2 * f) -
                        0.00002 * Math.sin(3 * mp + m) +
                        0.00002 * Math.sin(4 * mp);
                break;

            case 3:
                jdeCorr1 =
                        -0.40614 * Math.sin(mp) +
                        0.17302 * e * Math.sin(m) +
                        0.01614 * Math.sin(2 * mp) +
                        0.01043 * Math.sin(2 * f) +
                        0.00734 * e * Math.sin(mp - m) -
                        0.00514 * e * Math.sin(mp + m) +
                        0.00209 * e * e * Math.sin(2 * m) -
                        0.00111 * Math.sin(mp - 2 * f) -
                        0.00057 * Math.sin(mp + 2 * f) +
                        0.00056 * e * Math.sin(2 * mp + m) -
                        0.00042 * Math.sin(3 * mp) +
                        0.00042 * e * Math.sin(m + 2 * f) +
                        0.00038 * e * Math.sin(m - 2 * f) -
                        0.00024 * e * Math.sin(2 * mp - m) -
                        0.00017 * Math.sin(om) -
                        0.00007 * Math.sin(mp + 2 * m) +
                        0.00004 * Math.sin(2 * mp - 2 * f) +
                        0.00004 * Math.sin(3 * m) +
                        0.00003 * Math.sin(mp + m - 2 * f) +
                        0.00003 * Math.sin(2 * mp + 2 * f) -
                        0.00003 * Math.sin(mp + m + 2 * f) +
                        0.00003 * Math.sin(mp - m + 2 * f) -
                        0.00002 * Math.sin(mp - m - 2 * f) -
                        0.00002 * Math.sin(3 * mp + m) +
                        0.00002 * Math.sin(4 * mp);
                break;

            case 2:
            case 4:
                jdeCorr1 =
                        -0.62801 * Math.sin(mp) +
                        0.17172 * e * Math.sin(m) -
                        0.01183 * e * Math.sin(mp + m) +
                        0.00862 * Math.sin(2 * mp) +
                        0.00804 * Math.sin(2 * f) +
                        0.00454 * e * Math.sin(mp - m) +
                        0.00204 * e * e * Math.sin(2 * m) -
                        0.0018 * Math.sin(mp - 2 * f) -
                        0.0007 * Math.sin(mp + 2 * f) -
                        0.0004 * Math.sin(3 * mp) -
                        0.00034 * e * Math.sin(2 * mp - m) +
                        0.00032 * e * Math.sin(m + 2 * f) +
                        0.00032 * e * Math.sin(m - 2 * f) -
                        0.00028 * e * e * Math.sin(mp + 2 * m) +
                        0.00027 * e * Math.sin(2 * mp + m) -
                        0.00017 * Math.sin(om) -
                        0.00005 * Math.sin(mp - m - 2 * f) +
                        0.00004 * Math.sin(2.0 * mp + 2 * f) -
                        0.00004 * Math.sin(mp + m + 2 * f) +
                        0.00004 * Math.sin(mp - 2 * m) +
                        0.00003 * Math.sin(mp + m - 2 * f) +
                        0.00003 * Math.sin(3 * m) +
                        0.00002 * Math.sin(2 * mp - 2 * f) +
                        0.00002 * Math.sin(mp - m + 2 * f) -
                        0.00002 * Math.sin(3 * mp + m);
                break;

            default:
                jdeCorr1 = 0.0;
        }

        // Koreksi tambahan untuk Kuartal (First/Last Quarter)
        if (moonPhaseKind == 2 || moonPhaseKind == 4) {
            double w =
                    0.00306 -
                    0.00038 * e * Math.cos(m) +
                    0.00026 * Math.cos(mp) -
                    0.00002 * Math.cos(mp - m) +
                    0.00002 * Math.cos(mp + m) +
                    0.00002 * Math.cos(2 * f);
            if (moonPhaseKind == 2) {
                jdeCorr1 += w;
            } else if (moonPhaseKind == 4) {
                jdeCorr1 -= w;
            }
        }

        double jdeCorr2 =
                0.000325 * Math.sin(a1) +
                0.000165 * Math.sin(a2) +
                0.000164 * Math.sin(a3) +
                0.000126 * Math.sin(a4) +
                0.00011 * Math.sin(a5) +
                0.000062 * Math.sin(a6) +
                0.00006 * Math.sin(a7) +
                0.000056 * Math.sin(a8) +
                0.000047 * Math.sin(a9) +
                0.000042 * Math.sin(a10) +
                0.00004 * Math.sin(a11) +
                0.000037 * Math.sin(a12) +
                0.000035 * Math.sin(a13) +
                0.000023 * Math.sin(a14);

        double result = jdeMMP + jdeCorr1 + jdeCorr2;
        return result;
    }

    // CATATAN: interpolasi 3 titik atas selisih bujur Matahari−Bulan tidak menangani loncatan 0°/360°
    // (bila salah satu bujur melewati 0° di sekitar ijtimak hasilnya bisa meleset) — perilaku Dart dipertahankan.
    public double geocentricConjunction(int hijriMonth, int hijriYear, double deltaT, String optR) {
        double jdNMGeo = 0.0;
        double jdNM = moonPhasesModified(hijriMonth, hijriYear, 1);

        double x1 = jdNM - 1.0 / 24;
        double x2 = jdNM;
        double x3 = jdNM + 1.0 / 24;

        double y1 =
                sn.sunGeocentricLongitude(x1, deltaT, "Appa") -
                moonGeocentricLongitude(x1, deltaT, "Appa");
        double y2 =
                sn.sunGeocentricLongitude(x2, deltaT, "Appa") -
                moonGeocentricLongitude(x2, deltaT, "Appa");
        double y3 =
                sn.sunGeocentricLongitude(x3, deltaT, "Appa") -
                moonGeocentricLongitude(x3, deltaT, "Appa");

        double a = y2 - y1;
        double b = y3 - y2;
        double c = b - a;

        double n0 = 0.0;

        for (int i = 1; i <= 2; i++) {
            n0 = -2 * y2 / (a + b + c * n0);
            jdNMGeo = jdNM + n0 / 24;
        }

        double lonG = sn.sunGeocentricLongitude(jdNMGeo, deltaT, "Appa");

        switch (optR) {
            case "Ijtima":
                return jdNMGeo;
            case "Bujur":
                return lonG;
            default:
                return jdNMGeo;
        }
    }

    public double topocentricConjunction(int hijriMonth, int hijriYear, double deltaT, double gLon, double gLat,
            double elev, String optR) {
        double jdNMTopo = 0.0;
        double jdNM = moonPhasesModified(hijriMonth, hijriYear, 1);

        double x1 = jdNM - 1.0 / 24;
        double x2 = jdNM;
        double x3 = jdNM + 1.0 / 24;

        double y1 =
                sn.sunTopocentricLongitude(x1, deltaT, gLon, gLat, elev) -
                moonTopocentricLongitude(x1, deltaT, gLon, gLat, elev);
        double y2 =
                sn.sunTopocentricLongitude(x2, deltaT, gLon, gLat, elev) -
                moonTopocentricLongitude(x2, deltaT, gLon, gLat, elev);
        double y3 =
                sn.sunTopocentricLongitude(x3, deltaT, gLon, gLat, elev) -
                moonTopocentricLongitude(x3, deltaT, gLon, gLat, elev);

        double a = y2 - y1;
        double b = y3 - y2;
        double c = b - a;

        double n0 = 0.0;
        n0 = -2 * y2 / (a + b + c * n0);

        for (int i = 1; i <= 3; i++) {
            n0 = -2 * y2 / (a + b + c * n0);
            jdNMTopo = jdNM + n0 / 24;
        }

        double lonT = sn.sunTopocentricLongitude(
            jdNMTopo,
            deltaT,
            gLon,
            gLat,
            elev
        );

        switch (optR) {
            case "Ijtima":
                return jdNMTopo;
            case "Bujur":
                return lonT;
            default:
                return jdNMTopo;
        }
    }

    public double moonTransitRiseSet(int tglM, int blnM, int thnM, double gLon, double gLat, double elev, double tmZn,
            String trsType, int maxItr) {
        double jd00LT;
        double jd00UT;
        double jde00UT;
        double alphaMm1d = 0.0;
        double alphaM00d = 0.0;
        double alphaMp1d = 0.0;
        double deltaMm1d = 0.0;
        double deltaM00d = 0.0;
        double deltaMp1d = 0.0;
        double pi;
        double h0 = 0.0;
        double cosHA0;
        double ha0;
        double t;
        double theta0 = 0.0;
        double m = 0.0;
        double sTheta0 = 0.0;
        double nT = 0.0;
        double alphaM = 0.0;
        double deltaM = 0.0;
        double ha = 0.0;
        double h = 0.0;
        double dltm = 0.0;
        double jdTRS;
        double ttrs = 0.0;

        // CATATAN: `tmZn` dipakai sebagai jam lokal sekaligus zona waktu (→ 0h UT), lalu mundur 1 hari.
        jd00UT = this.jd.kmjd(tglM, blnM, thnM, tmZn, tmZn) + -1;

        for (int dItr = 1; dItr <= 3; dItr++) {
            jde00UT = jd00UT + dt.deltaT(jd00UT) / 86400.0;
            alphaMm1d = moonGeocentricRightAscension(jde00UT - 1, 0);
            alphaM00d = moonGeocentricRightAscension(jde00UT - 0, 0);
            alphaMp1d = moonGeocentricRightAscension(jde00UT + 1, 0);

            if ("TRANSIT".equals(trsType)) {
                deltaM00d = 0;
                deltaMm1d = 0;
                deltaMp1d = 0;
            } else {
                deltaMm1d = moonGeocentricDeclination(jde00UT - 1, 0);
                deltaM00d = moonGeocentricDeclination(jde00UT - 0, 0);
                deltaMp1d = moonGeocentricDeclination(jde00UT + 1, 0);
            }

            pi = moonEquatorialHorizontalParallax(jde00UT, 0);

            h0 = -(34.0 / 60) + 0.7275 * pi; //- 0.0353 * Math.sqrt(elev);
            cosHA0 =
                    (Math.sin(mf.rad(h0)) - Math.sin(mf.rad(gLat)) * Math.sin(mf.rad(deltaM00d))) /
                    (Math.cos(mf.rad(gLat)) * Math.cos(mf.rad(deltaM00d)));

            if (Math.abs(cosHA0) <= 1) {
                ha0 = mf.deg(Math.acos(cosHA0));
            } else {
                // CATATAN: |cosHA0| > 1 (Bulan tak terbit/terbenam) → ha0 = 0, RISE/SET jadi setara TRANSIT.
                ha0 = 0;
            }

            t = (jde00UT - 2451545) / 36525;

            theta0 =
                    (100.46061837) +
                    (36000.770053608 * t) +
                    (0.000387933 * t * t) -
                    (Math.pow(t, 3.0) / 38710000) +
                    (nt.nutationInLongitude(jde00UT) *
                            Math.cos(mf.rad(nt.obliquityOfEcliptic(jde00UT))));

            theta0 = mf.mod(theta0, 360);

            m = (alphaM00d - gLon - theta0) / 360;

            switch (trsType) {
                case "TRANSIT":
                    m = m;
                    break;
                case "RISE":
                    m = m - ha0 / 360;
                    break;
                case "SET":
                    m = m + ha0 / 360;
                    break;
                default:
                    break;
            }

            m = mf.mod(m, 1);

            for (int itr = 1; itr <= maxItr; itr++) {
                sTheta0 = theta0 + 360.985647 * m;
                sTheta0 = mf.mod(sTheta0, 360);
                nT = m;
                alphaM = mf.mod(
                    alphaM00d +
                            nT /
                                    2.0 *
                                    (mf.mod((alphaM00d - alphaMm1d), 360) +
                                            mf.mod((alphaMp1d - alphaM00d), 360) +
                                            nT *
                                                    (mf.mod((alphaMp1d - alphaM00d), 360) -
                                                            mf.mod((alphaM00d - alphaMm1d), 360))),
                    360
                );

                if ("TRANSIT".equals(trsType)) {
                    deltaM = 0;
                } else {
                    deltaM =
                            deltaM00d +
                            nT /
                                    2.0 *
                                    ((deltaM00d - deltaMm1d) +
                                            (deltaMp1d - deltaM00d) +
                                            nT * ((deltaMp1d - deltaM00d) - (deltaM00d - deltaMm1d)));
                }

                ha = sTheta0 + gLon - alphaM;

                if (mf.mod(ha, 360) > 180) {
                    ha = mf.mod(ha, 360) - 360;
                } else {
                    ha = mf.mod(ha, 360);
                }

                h = mf.deg(
                    Math.asin(
                        Math.sin(mf.rad(gLat)) * Math.sin(mf.rad(deltaM)) +
                                Math.cos(mf.rad(gLat)) * Math.cos(mf.rad(deltaM)) * Math.cos(mf.rad(ha))
                    )
                );

                switch (trsType) {
                    case "TRANSIT":
                        dltm = -ha / 360;
                        break;
                    case "RISE":
                    case "SET":
                        dltm =
                                (h - h0) /
                                (360 *
                                        Math.cos(mf.rad(deltaM)) *
                                        Math.cos(mf.rad(gLat)) *
                                        Math.sin(mf.rad(ha)));
                        break;
                    default:
                        break;
                }

                m = mf.mod(m + dltm, 1);
            }

            jdTRS = jd00UT + m;
            jd00LT = this.jd.kmjd(tglM, blnM, thnM, 0, tmZn);
            ttrs = Dart.parseFloat(this.jd.jdkm(jdTRS, tmZn, "JAMDES"));

            if ((jdTRS >= (jd00LT + 0)) && (jdTRS <= (jd00LT + 1))) {
                ttrs = Dart.parseFloat(this.jd.jdkm(jdTRS, tmZn, "JAMDES"));
            } else {
                jd00UT = jd00UT + 1;
                // CATATAN: 0 juga berarti "tidak ditemukan", ambigu dengan pukul 00:00.
                ttrs = 0;
            }
        }
        return ttrs;
    }
}
