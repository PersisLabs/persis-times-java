package io.github.persislabs.persistimes.extras;

import io.github.persislabs.persistimes.core.Dart;
import io.github.persislabs.persistimes.core.astronomy.DynamicalTime;
import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.core.astronomy.MoonCalculator;
import io.github.persislabs.persistimes.core.astronomy.MoonFunction;
import io.github.persislabs.persistimes.core.astronomy.SunCalculator;
import io.github.persislabs.persistimes.core.astronomy.SunFunction;
import io.github.persislabs.persistimes.core.math.MathFunction;
import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;
import java.util.function.Function;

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
 * Port {@code extras/visibility-engine.ts} ({@code visibility_engine.dart} v18, aplikasi PERSIS TIMES,
 * lib/pages/almanak_page/services/) — peta visibilitas hilal global.
 *
 * <p>Kriteria: Odeh, Yallop, Maunder, SAAO, Bruin, IR MABIMS, IR Turki/KHGT + garis ketinggian 0–5° + kurva merah
 * (moonAltMari &lt; 0 ATAU ijtimak toposentris setelah ghurub) + garis ghurub = 00:00 UT dan fajar Selandia Baru
 * (khusus IR Turki/KHGT).
 *
 * <p>Versi ini SINKRON (aslinya {@code computeVisibilityIsolate} membagi baris lintang ke 4 isolate; pembagian itu
 * tidak memengaruhi hasil karena tiap baris dihitung independen). Titik peta {@code LatLon} TS = {@code double[2]}
 * ({@code [lat, lon]}).
 */
public final class VisibilityEngine {
    /** Ambang q Odeh: zona A (≥ 5,65), B (≥ 2,00), C (≥ −0,96). */
    public static final List<Double> K_ODEH_THRESHOLDS = List.of(5.65, 2.0, -0.96);
    /** Ambang q Yallop 4 zona: A &gt; 0,216, B &gt; −0,014, C &gt; −0,160, D &gt; −0,232 (zona E/F tidak dirender). */
    public static final List<Double> K_YALLOP_THRESHOLDS = List.of(0.216, -0.014, -0.16, -0.232);
    /** Garis ketinggian hilal (mar'i) yang digambar: 0–5°. */
    public static final List<Double> K_ALTITUDE_LINES = List.of(0.0, 1.0, 2.0, 3.0, 4.0, 5.0);

    private static final DynamicalTime DT = new DynamicalTime();
    private static final MathFunction MF = new MathFunction();
    private static final JulianDay JD = new JulianDay();

    private static final String IR_TURKI = "IR Turki/KHGT";
    private static final String SEDANG = "Akurasi Sedang";

    private VisibilityEngine() {
    }

    /** Pilih pasangan objek Matahari/Bulan sesuai akurasi (sama dengan aplikasi). */
    public static VisibilityAstro astroUntukAkurasi(String akurasi) {
        if (SEDANG.equals(akurasi)) {
            return new VisibilityAstro(SunLike.of(new SunCalculator()), MoonLike.of(new MoonCalculator()));
        }
        return new VisibilityAstro(SunLike.of(new SunFunction()), MoonLike.of(new MoonFunction()));
    }

    // ───────────────────────────────────────────────────────────────────
    // SUNSET — 2 iterasi Meeus
    // ───────────────────────────────────────────────────────────────────

    /** Ghurub (UT) di (lat, lon) pada tanggal Masehi; {@code null} bila Matahari tidak terbenam. */
    public static SunsetTime calcSunset(int tglM, int blnM, int thnM, double lat, double lon, SunLike sn) {
        double jSS = 0.0;
        double dltT = 0.0;
        double cosHaS = 0.0;
        for (int itr = 0; itr < 2; itr++) {
            double jd = JD.kmjd(tglM, blnM, thnM, jSS, 0.0);
            dltT = DT.deltaT(jd);
            double decS = sn.sunGeocentricDeclination(jd, dltT);
            double sdS = sn.sunGeocentricSemidiameter(jd, dltT);
            double eot = sn.equationOfTime(jd, dltT);
            double altS = -(sdS + 34.16 / 60.0 - 0.0024);
            cosHaS = (Math.sin(MF.rad(altS)) - Math.sin(MF.rad(lat)) * Math.sin(MF.rad(decS)))
                    / (Math.cos(MF.rad(lat)) * Math.cos(MF.rad(decS)));
            if (Math.abs(cosHaS) < 1) {
                jSS = MF.deg(Math.acos(cosHaS)) / 15.0 + 12.0 - eot - lon / 15.0;
            }
        }
        if (Math.abs(cosHaS) >= 1) {
            return null;
        }
        return new SunsetTime(JD.kmjd(tglM, blnM, thnM, jSS, 0.0), dltT);
    }

    /** Nilai saat ghurub; {@code null} bila tidak ada ghurub atau ghurub sebelum ijtimak geosentris. */
    public static SunsetValues sunsetValues(int tglM, int blnM, int thnM, double lat, double lon, double jdIjtGeo,
            SunLike sn, MoonLike mo) {
        SunsetTime s = calcSunset(tglM, blnM, thnM, lat, lon, sn);
        if (s == null || s.jdSunset() < jdIjtGeo) {
            return null;
        }

        double jd = s.jdSunset();
        double dT = s.dltT();

        double moonAltTopo = mo.moonTopocentricAltitude(jd, dT, lon, lat, 0.0, 1010.0, 10.0, "htc");
        double moonAltMari = mo.moonTopocentricAltitude(jd, dT, lon, lat, 0.0, 1010.0, 10.0, "htoc");
        double sunAltTopo = sn.sunTopocentricAltitude(jd, dT, lon, lat, 0.0, 1010.0, 10.0, "htc");

        double moonAltGeo = mo.moonGeocentricAltitude(jd, dT, lon, lat);
        double sunAltGeo = sn.sunGeocentricAltitude(jd, dT, lon, lat);

        double arcv = moonAltTopo + Math.abs(sunAltTopo);
        double arcvGeo = moonAltGeo - sunAltGeo;

        double moonAz = mo.moonTopocentricAzimuth(jd, dT, lon, lat, 0.0);
        double sunAz = sn.sunTopocentricAzimuth(jd, dT, lon, lat, 0.0);
        double daz = Math.abs(moonAz - sunAz);

        double eloGeo = mo.moonSunGeocentricElongation(jd, dT);

        double eT = mo.moonSunTopocentricElongation(jd, dT, lon, lat, 0.0);
        double sd = mo.moonTopocentricSemidiameter(jd, dT, lon, lat, 0.0);
        double w = sd * (1.0 - Math.cos(MF.rad(eT))) * 60.0;
        double wYallop = sd * (1.0 - Math.cos(MF.rad(eloGeo))) * 60.0;

        return new SunsetValues(moonAltTopo, moonAltMari, moonAltGeo, sunAltTopo, arcv, arcvGeo, daz, eloGeo, w,
                wYallop);
    }

    // ───────────────────────────────────────────────────────────────────
    // RUMUS KRITERIA (fungsi murni)
    // ───────────────────────────────────────────────────────────────────

    /** Odeh (2004): q = ARCV − (−0,1018 W³ + 0,7319 W² − 6,3226 W + 7,1651). */
    public static double qOdeh(double arcv, double w) {
        return arcv - (-0.1018 * Math.pow(w, 3) + 0.7319 * Math.pow(w, 2) - 6.3226 * w + 7.1651);
    }

    /** Yallop (1997): q = (ARCV − (11,8371 − 6,3226 W' + 0,7319 W'² − 0,1018 W'³)) / 10. */
    public static double qYallop(double arcvGeo, double wYallop) {
        return (arcvGeo - (11.8371 - 6.3226 * wYallop + 0.7319 * Math.pow(wYallop, 2)
                - 0.1018 * Math.pow(wYallop, 3))) / 10.0;
    }

    /** Maunder: ARCV − (11 − DAZ/9 − DAZ²/100). Positif = memenuhi. */
    public static double maunder(double arcv, double daz) {
        return arcv - (11.0 - daz / 9.0 - (daz * daz) / 100.0);
    }

    /** Bruin: ARCV − (12,4023 − 9,4878 W + 3,9512 W² − 0,5632 W³). Positif = memenuhi. */
    public static double bruin(double arcv, double w) {
        return arcv - (12.4023 - 9.4878 * w + 3.9512 * Math.pow(w, 2) - 0.5632 * Math.pow(w, 3));
    }

    /** SAAO: v1 = alat optik, v2 = mata telanjang. Positif = memenuhi. */
    public static SaaoResult saao(double moonAltTopo, double daz) {
        return new SaaoResult(
                moonAltTopo - (6.36 - 0.0928 * daz - 0.0048 * daz * daz),
                moonAltTopo - (8.257 - 0.0928 * daz - 0.0048 * daz * daz));
    }

    /** IR MABIMS (AND): min(tinggi mar'i − 3°, elongasi geosentris − 6,4°). ≥ 0 = memenuhi. */
    public static double kriteriaMabims(double moonAltMari, double eloGeo) {
        return Math.min(moonAltMari - 3.0, eloGeo - 6.4);
    }

    /** IR Turki/KHGT (AND): min(tinggi geosentris − 5°, elongasi geosentris − 8°). ≥ 0 = memenuhi. */
    public static double kriteriaTurki(double moonAltGeo, double eloGeo) {
        return Math.min(moonAltGeo - 5.0, eloGeo - 8.0);
    }

    // ───────────────────────────────────────────────────────────────────
    // BISECTION
    // ───────────────────────────────────────────────────────────────────

    /** {@link #bisect(DoubleUnaryOperator, double, int)} dengan 12 iterasi. */
    public static Double bisect(DoubleUnaryOperator fVal, double threshold) {
        return bisect(fVal, threshold, 12);
    }

    /**
     * Bisection generik sepanjang bujur [−180, 180]. {@code fVal} = −∞ berarti tidak valid (belum ijtimak / tidak
     * ada ghurub) → dianggap TIDAK visibel. Hasil: {@code 180} = seluruh baris visibel; {@code null} = tidak ada;
     * selain itu = bujur batas (visibel di sisi barat).
     */
    public static Double bisect(DoubleUnaryOperator fVal, double threshold, int iters) {
        DoublePred vis = lon -> {
            double v = fVal.applyAsDouble(lon);
            return v != Double.NEGATIVE_INFINITY && v >= threshold;
        };

        boolean west = vis.test(-180.0);
        boolean east = vis.test(180.0);

        if (west && east) {
            return 180.0;
        }
        if (!west && !east) {
            return null;
        }

        double lonVis = west ? -180.0 : 180.0;
        double lonInv = west ? 180.0 : -180.0;
        for (int i = 0; i < iters; i++) {
            double m = (lonVis + lonInv) / 2.0;
            if (vis.test(m)) {
                lonVis = m;
            } else {
                lonInv = m;
            }
        }
        double r = (lonVis + lonInv) / 2.0;
        return r < -180.0 || r > 180.0 ? null : r;
    }

    @FunctionalInterface
    private interface DoublePred {
        boolean test(double x);
    }

    @FunctionalInterface
    private interface NullableFn {
        Double apply(double lon);
    }

    private static NullableFn moonAltMariAt(int tglM, int blnM, int thnM, double lat, SunLike sn, MoonLike mo) {
        return lon -> {
            SunsetTime s = calcSunset(tglM, blnM, thnM, lat, lon, sn);
            if (s == null) {
                return null;
            }
            return mo.moonTopocentricAltitude(s.jdSunset(), s.dltT(), lon, lat, 0.0, 1010.0, 10.0, "htoc");
        };
    }

    /** Bisection kurva merah 1: bujur tempat tinggi mar'i Bulan (htoc) = 0. */
    public static Double bisectMoonAlt0(int tglM, int blnM, int thnM, double lat, SunLike sn, MoonLike mo) {
        NullableFn altAt = moonAltMariAt(tglM, blnM, thnM, lat, sn, mo);

        Double aW = altAt.apply(-180.0);
        Double aE = altAt.apply(180.0);
        if (aW == null) {
            return null;
        }
        if (aW < 0.0) {
            return -180.0;
        }
        if (aE != null && aE >= 0.0) {
            return null;
        }
        double lonA = -180.0;
        double lonB = 180.0;
        double lonM = 0.0;
        Double alt = altAt.apply(0.0);
        for (int i = 0; i <= 10; i++) {
            if (alt == null) {
                return null;
            }
            if (alt >= 0.0) {
                lonA = lonM;
            } else {
                lonB = lonM;
            }
            lonM = (lonA + lonB) / 2.0;
            alt = altAt.apply(lonM);
        }
        return lonM < -180.0 || lonM > 180.0 ? null : lonM;
    }

    /** Bisection kurva merah 2: bujur tempat ijtimak toposentris = ghurub. */
    public static Double bisectIjtimakTopo(int tglM, int blnM, int thnM, double lat, int blnH, int thnH, SunLike sn,
            MoonLike mo) {
        DoubleUnaryOperator fAt = lon -> {
            SunsetTime s = calcSunset(tglM, blnM, thnM, lat, lon, sn);
            if (s == null) {
                return Double.NEGATIVE_INFINITY;
            }
            return s.jdSunset() - mo.topocentricConjunction(blnH, thnH, s.dltT(), lon, lat, 0.0, "Ijtima");
        };

        double fW = fAt.applyAsDouble(-180.0);
        double fE = fAt.applyAsDouble(180.0);
        if (fW == Double.NEGATIVE_INFINITY) {
            return null;
        }
        if (fW < 0.0) {
            return -180.0;
        }
        if (fE != Double.NEGATIVE_INFINITY && fE >= 0.0) {
            return null;
        }
        double lonA = -180.0;
        double lonB = 180.0;
        double lonM = 0.0;
        double fM = fAt.applyAsDouble(0.0);
        for (int i = 0; i <= 10; i++) {
            if (fM == Double.NEGATIVE_INFINITY) {
                return null;
            }
            if (fM >= 0.0) {
                lonA = lonM;
            } else {
                lonB = lonM;
            }
            lonM = (lonA + lonB) / 2.0;
            fM = fAt.applyAsDouble(lonM);
        }
        return lonM < -180.0 || lonM > 180.0 ? null : lonM;
    }

    /** Bisection garis ketinggian: bujur tempat tinggi mar'i Bulan (htoc) = {@code altDeg}. */
    public static Double bisectAltLine(int tglM, int blnM, int thnM, double lat, double altDeg, SunLike sn,
            MoonLike mo) {
        NullableFn altAt = moonAltMariAt(tglM, blnM, thnM, lat, sn, mo);

        Double aW = altAt.apply(-180.0);
        Double aE = altAt.apply(180.0);
        if (aW == null) {
            return null;
        }
        if (aW >= altDeg && (aE == null || aE >= altDeg)) {
            return -180.0;
        }
        if (aW < altDeg && (aE == null || aE < altDeg)) {
            return null;
        }
        double lonA = aW >= altDeg ? -180.0 : 180.0;
        double lonB = aW >= altDeg ? 180.0 : -180.0;
        double lonM = (lonA + lonB) / 2.0;
        Double altM = altAt.apply(lonM);
        for (int i = 0; i <= 12; i++) {
            if (altM == null) {
                return null;
            }
            if (altM >= altDeg) {
                lonA = lonM;
            } else {
                lonB = lonM;
            }
            lonM = (lonA + lonB) / 2.0;
            altM = altAt.apply(lonM);
        }
        return lonM < -180.0 || lonM > 180.0 ? null : lonM;
    }

    /** Kode ghurub terhadap 00:00 UT: 0 = tidak ada ghurub, 1 = jam ghurub UT &lt; 24, 2 = ≥ 24. */
    public static int ghurub00UTCode(int tglM, int blnM, int thnM, double lat, double lon, SunLike sn) {
        double jSS = 0.0;
        double cosHaS = 0.0;
        for (int itr = 0; itr < 2; itr++) {
            double jd = JD.kmjd(tglM, blnM, thnM, jSS, 0.0);
            double dltT = DT.deltaT(jd);
            double decS = sn.sunGeocentricDeclination(jd, dltT);
            double sdS = sn.sunGeocentricSemidiameter(jd, dltT);
            double eot = sn.equationOfTime(jd, dltT);
            double altS = -(sdS + 34.16 / 60.0 - 0.0024);
            cosHaS = (Math.sin(MF.rad(altS)) - Math.sin(MF.rad(lat)) * Math.sin(MF.rad(decS)))
                    / (Math.cos(MF.rad(lat)) * Math.cos(MF.rad(decS)));
            if (Math.abs(cosHaS) < 1) {
                jSS = MF.deg(Math.acos(cosHaS)) / 15.0 + 12.0 - eot - lon / 15.0;
            }
        }
        if (Math.abs(cosHaS) >= 1) {
            return 0;
        }
        return jSS < 24.0 ? 1 : 2;
    }

    /** Bisection garis ghurub = 00:00 UT (Ghurub00UT). */
    public static Double bisectSunset00UT(int tglM, int blnM, int thnM, double lat, SunLike sn) {
        double lonA = 185.0;
        double lonB = -185.0;
        double lonM = (lonA + lonB) / 2.0;
        int code = ghurub00UTCode(tglM, blnM, thnM, lat, lonM, sn);

        for (int i = 0; i <= 10; i++) {
            if (code == 1) {
                lonA = lonM;
                lonM = (lonA + lonB) / 2.0;
                code = ghurub00UTCode(tglM, blnM, thnM, lat, lonM, sn);
            } else if (code == 2) {
                lonB = lonM;
                lonM = (lonA + lonB) / 2.0;
                code = ghurub00UTCode(tglM, blnM, thnM, lat, lonM, sn);
            } else {
                return null;
            }
        }
        return lonM < -180.0 || lonM > 180.0 ? null : lonM;
    }

    // ───────────────────────────────────────────────────────────────────
    // PER BARIS LINTANG
    // ───────────────────────────────────────────────────────────────────

    /** Fungsi kriteria dari nilai ghurub. */
    @FunctionalInterface
    private interface Kriteria {
        double apply(SunsetValues v);
    }

    /** Hitung semua batas (zona, kurva merah, garis ketinggian, ghurub 00 UT) untuk daftar lintang. */
    public static List<LatRowResult> processLatBatch(LatBatchArgs args) {
        int tglM = args.tglM();
        int blnM = args.blnM();
        int thnM = args.thnM();
        int blnH = args.blnH();
        int thnH = args.thnH();
        String method = args.method();
        double jdIjtGeo = args.jdIjtimakGeo();
        String akurasi = args.akurasi() != null ? args.akurasi() : SEDANG;
        VisibilityAstro astro = astroUntukAkurasi(akurasi);
        SunLike sn = astro.sn();
        MoonLike mo = astro.mo();

        List<LatRowResult> out = new ArrayList<>();
        for (double lat : args.latList()) {
            // Kriteria: −∞ bila tidak ada ghurub / belum ijtimak
            Function<Kriteria, DoubleUnaryOperator> sv = k -> lon -> {
                SunsetValues v = sunsetValues(tglM, blnM, thnM, lat, lon, jdIjtGeo, sn, mo);
                return v == null ? Double.NEGATIVE_INFINITY : k.apply(v);
            };

            // Kurva merah (semua metode)
            Double lonMA0 = bisectMoonAlt0(tglM, blnM, thnM, lat, sn, mo);
            Double lonIjtT = bisectIjtimakTopo(tglM, blnM, thnM, lat, blnH, thnH, sn, mo);
            Double lonMerah;
            if (lonMA0 != null && lonIjtT != null) {
                lonMerah = lonMA0 < lonIjtT ? lonMA0 : lonIjtT;
            } else {
                lonMerah = lonMA0 != null ? lonMA0 : lonIjtT;
            }

            // Garis ketinggian (semua metode)
            List<Double> altLines = new ArrayList<>();
            for (double deg : K_ALTITUDE_LINES) {
                altLines.add(bisectAltLine(tglM, blnM, thnM, lat, deg, sn, mo));
            }

            // Garis ghurub = 00:00 UT — hanya IR Turki/KHGT
            Double lonSunset00UT = null;
            if (IR_TURKI.equals(method)) {
                lonSunset00UT = bisectSunset00UT(tglM, blnM, thnM, lat, sn);
            }

            List<Double> zones = new ArrayList<>();
            switch (method == null ? "" : method) {
                case "Odeh":
                    for (double thr : K_ODEH_THRESHOLDS) {
                        zones.add(bisect(sv.apply(v -> qOdeh(v.arcv(), v.w())), thr));
                    }
                    break;
                case "Yallop":
                    for (double thr : K_YALLOP_THRESHOLDS) {
                        zones.add(bisect(sv.apply(v -> qYallop(v.arcvGeo(), v.wYallop())), thr));
                    }
                    break;
                case "Maunder":
                    zones.add(bisect(sv.apply(v -> maunder(v.arcv(), v.daz())), 0.0));
                    break;
                case "SAAO":
                    // zona 0 = mata telanjang (DALT2), zona 1 = alat optik (DALT1)
                    zones.add(bisect(sv.apply(v -> saao(v.moonAltTopo(), v.daz()).v2()), 0.0));
                    zones.add(bisect(sv.apply(v -> saao(v.moonAltTopo(), v.daz()).v1()), 0.0));
                    break;
                case "Bruin":
                    zones.add(bisect(sv.apply(v -> bruin(v.arcv(), v.w())), 0.0));
                    break;
                case "IR MABIMS":
                    zones.add(bisect(sv.apply(v -> kriteriaMabims(v.moonAltMari(), v.eloGeo())), 0.0));
                    break;
                case IR_TURKI:
                    zones.add(bisect(sv.apply(v -> kriteriaTurki(v.moonAltGeo(), v.eloGeo())), 0.0));
                    break;
                default:
                    zones.add(null);
            }

            out.add(new LatRowResult(lat, zones, lonMerah, altLines, lonSunset00UT));
        }
        return out;
    }

    // ───────────────────────────────────────────────────────────────────
    // FAJAR SELANDIA BARU (UT)
    // ───────────────────────────────────────────────────────────────────

    /**
     * JD (UT) fajar di Wellington (174°48′ BT, 41°19′ LS, UTC+12) pada hari ijtimak, dengan sudut tinggi Matahari
     * {@code hmF} (mis. −18). Dipakai KHGT: ijtimak harus sebelum fajar NZ.
     */
    public static double calcFajarNZUTC(double jdIjtGeo, double hmF, SunLike sn) {
        double lonNZ = 174.0 + 48.0 / 60.0;
        double latNZ = -(41.0 + 19.0 / 60.0);
        double tzNZ = 12.0;
        double kwd = (lonNZ - tzNZ * 15.0) / 15.0;

        double jdMidnight = Math.floor(jdIjtGeo + 0.5) - 0.5;
        double jdfp = jdMidnight + 17 / 24.0;

        double dek = sn.sunGeocentricDeclination(jdfp, 0.0);
        double eqt = sn.equationOfTime(jdfp, 0.0);

        double cosHAm = (Math.sin(MF.rad(hmF)) - Math.sin(MF.rad(latNZ)) * Math.sin(MF.rad(dek)))
                / (Math.cos(MF.rad(latNZ)) * Math.cos(MF.rad(dek)));

        double ham = MF.deg(Math.acos(Internal.dclamp(cosHAm, -1.0, 1.0)));
        double awf = 12.0 - eqt - ham / 15.0 - kwd;

        double awfUTC = Dart.mod(awf - 12.0, 24.0);
        if (awfUTC < 0) {
            awfUTC += 24.0;
        }

        double jdFajar1 = jdMidnight + awfUTC / 24.0;

        // Iterasi 2
        double dek2 = sn.sunGeocentricDeclination(jdFajar1, 0.0);
        double eqt2 = sn.equationOfTime(jdFajar1, 0.0);

        double cosHAm2 = (Math.sin(MF.rad(hmF)) - Math.sin(MF.rad(latNZ)) * Math.sin(MF.rad(dek2)))
                / (Math.cos(MF.rad(latNZ)) * Math.cos(MF.rad(dek2)));
        double ham2 = MF.deg(Math.acos(Internal.dclamp(cosHAm2, -1.0, 1.0)));

        double awf2 = 12.0 - eqt2 - ham2 / 15.0 - kwd;
        double awfUTC2 = Dart.mod(awf2 - 12.0, 24.0);
        if (awfUTC2 < 0) {
            awfUTC2 += 24.0;
        }

        return jdMidnight + awfUTC2 / 24.0;
    }

    // ───────────────────────────────────────────────────────────────────
    // GEOMETRI: spline & poligon
    // ───────────────────────────────────────────────────────────────────

    /** {@link #smoothCatmullRom(List, int)} dengan 8 sub-langkah. */
    public static List<double[]> smoothCatmullRom(List<double[]> pts) {
        return smoothCatmullRom(pts, 8);
    }

    /**
     * Spline Catmull-Rom (hasil bujur di-clamp ke [−180, 180]). Kurang dari 4 titik → dikembalikan apa adanya.
     */
    public static List<double[]> smoothCatmullRom(List<double[]> pts, int sub) {
        if (pts.size() < 4) {
            return pts;
        }
        List<double[]> out = new ArrayList<>();
        int n = pts.size();
        for (int i = 0; i < n - 1; i++) {
            double[] p0 = pts.get(Dart.clamp(i - 1, 0, n - 1));
            double[] p1 = pts.get(i);
            double[] p2 = pts.get(i + 1);
            double[] p3 = pts.get(Dart.clamp(i + 2, 0, n - 1));
            for (int s = 0; s < sub; s++) {
                double t = (double) s / sub;
                double t2 = t * t;
                double t3 = t2 * t;
                double lat = 0.5
                        * (2 * p1[0]
                                + (-p0[0] + p2[0]) * t
                                + (2 * p0[0] - 5 * p1[0] + 4 * p2[0] - p3[0]) * t2
                                + (-p0[0] + 3 * p1[0] - 3 * p2[0] + p3[0]) * t3);
                double lon = 0.5
                        * (2 * p1[1]
                                + (-p0[1] + p2[1]) * t
                                + (2 * p0[1] - 5 * p1[1] + 4 * p2[1] - p3[1]) * t2
                                + (-p0[1] + 3 * p1[1] - 3 * p2[1] + p3[1]) * t3);
                out.add(new double[] {lat, Internal.dclamp(lon, -180.0, 180.0)});
            }
        }
        out.add(pts.get(n - 1));
        return out;
    }

    /**
     * Poligon tertutup dari tepi (semua baris lintang). {@code sideLon} = −180 (zona kriteria, diisi ke barat) atau
     * +180 (zona merah, ke timur). Semua baris menempel di sisi → kosong (zona kosong).
     */
    public static List<double[]> buildPoly(List<double[]> edge, double sideLon) {
        if (edge.isEmpty()) {
            return new ArrayList<>();
        }
        boolean semua = true;
        for (double[] e : edge) {
            if (!(Math.abs(e[1] - sideLon) < 1e-6)) {
                semua = false;
                break;
            }
        }
        if (semua) {
            return new ArrayList<>();
        }
        List<double[]> sr = smoothCatmullRom(edge);
        List<double[]> poly = new ArrayList<>(sr);
        for (int i = edge.size() - 1; i >= 0; i--) {
            poly.add(new double[] {edge.get(i)[0], sideLon});
        }
        poly.add(poly.get(0));
        return poly;
    }

    /** Jumlah zona per metode (Odeh 3, Yallop 4, SAAO 2, lainnya 1). */
    public static int jumlahZona(String method) {
        switch (method == null ? "" : method) {
            case "Odeh":
                return 3;
            case "Yallop":
                return 4;
            case "SAAO":
                return 2;
            default:
                return 1;
        }
    }

    // ───────────────────────────────────────────────────────────────────
    // ENTRY POINT
    // ───────────────────────────────────────────────────────────────────

    /** JD ijtimak geosentris (2 iterasi ΔT) — sama dengan {@code PetaVisibilitasService.preHitung}. */
    public static IjtimakGeo preHitungIjtimak(int blnH, int thnH) {
        MoonFunction mo = new MoonFunction();
        double jd1 = mo.geocentricConjunction(blnH, thnH, 0.0, "Ijtima");
        double dT = DT.deltaT(Math.floor(jd1) + 0.5);
        double jd2 = mo.geocentricConjunction(blnH, thnH, dT, "Ijtima");
        return new IjtimakGeo(jd2, dT);
    }

    /**
     * Hitung peta visibilitas hilal global (versi sinkron {@code computeVisibilityIsolate}). Berat: dengan
     * {@code akurasi} selain "Akurasi Sedang" (VSOP87/ELPMPP02) bisa butuh puluhan detik.
     */
    public static VisibilityResult computeVisibility(VisibilityComputeParams params) {
        int blnH = params.blnH();
        int thnH = params.thnH();
        int tbhHari = params.tbhHari();
        double latStep = params.latStep() != null ? params.latStep() : 3.0;
        String method = params.method() != null ? params.method() : "Odeh";
        double subuhAngle = params.subuhAngle() != null ? params.subuhAngle() : -18.0;
        String akurasi = params.akurasi() != null ? params.akurasi() : SEDANG;

        double jdIjtGeo = preHitungIjtimak(blnH, thnH).jdIjtimak();

        double jdHitung = jdIjtGeo + tbhHari;
        int tglM = Integer.parseInt(JD.jdkm(jdHitung, 0.0, "TGL"));
        int blnM = Integer.parseInt(JD.jdkm(jdHitung, 0.0, "BLN"));
        int thnM = Integer.parseInt(JD.jdkm(jdHitung, 0.0, "THN"));

        List<Double> allLats = new ArrayList<>();
        for (double lat = 65.0; lat >= -65.0; lat -= latStep) {
            allLats.add(lat);
        }

        List<LatRowResult> allResults = new ArrayList<>(processLatBatch(new LatBatchArgs(tglM, blnM, thnM, blnH,
                thnH, jdIjtGeo, method, akurasi, allLats)));
        allResults.sort((a, b) -> {
            double d = b.lat() - a.lat();
            return d < 0 ? -1 : (d > 0 ? 1 : 0);
        });

        int nZones = jumlahZona(method);

        // Zona kriteria: baris tanpa zona → batas = −180 (kosong)
        List<List<double[]>> polygons = new ArrayList<>();
        for (int zi = 0; zi < nZones; zi++) {
            List<double[]> edge = new ArrayList<>();
            for (LatRowResult row : allResults) {
                Double lon = zi < row.zones().size() ? row.zones().get(zi) : null;
                edge.add(new double[] {row.lat(), lon != null ? lon : -180.0});
            }
            polygons.add(buildPoly(edge, -180.0));
        }

        // Zona merah (indeks terakhir): baris tanpa merah → batas = +180 (kosong)
        {
            List<double[]> edge = new ArrayList<>();
            for (LatRowResult row : allResults) {
                edge.add(new double[] {row.lat(), row.merah() != null ? row.merah() : 180.0});
            }
            polygons.add(buildPoly(edge, 180.0));
        }

        // Garis ketinggian
        List<List<double[]>> altitudeLines = new ArrayList<>();
        for (int ai = 0; ai < K_ALTITUDE_LINES.size(); ai++) {
            List<double[]> pts = new ArrayList<>();
            for (LatRowResult row : allResults) {
                Double lon = ai < row.altLines().size() ? row.altLines().get(ai) : null;
                if (lon != null && lon > -180.0) {
                    pts.add(new double[] {row.lat(), lon});
                }
            }
            altitudeLines.add(pts.size() < 2 ? new ArrayList<>() : smoothCatmullRom(pts, 6));
        }

        List<double[]> sunset00UTLine = new ArrayList<>();
        TitikPeta firstVisibleCoord = null;

        if (IR_TURKI.equals(method)) {
            List<double[]> pts = new ArrayList<>();
            for (LatRowResult row : allResults) {
                Double lon = row.sunset00UT();
                if (lon != null && lon >= -180.0 && lon <= 180.0) {
                    pts.add(new double[] {row.lat(), lon});
                }
            }
            sunset00UTLine = pts.size() < 2 ? new ArrayList<>() : smoothCatmullRom(pts, 6);

            Double maxLon = null;
            Double maxLat = null;
            for (LatRowResult row : allResults) {
                Double lon = row.zones().isEmpty() ? null : row.zones().get(0);
                if (lon != null && lon > -180.0 && lon < 180.0) {
                    if (maxLon == null || lon > maxLon) {
                        maxLon = lon;
                        maxLat = row.lat();
                    }
                }
            }
            if (maxLon != null && maxLat != null) {
                firstVisibleCoord = new TitikPeta(maxLat, maxLon);
            }
        }

        Double jdFajarNZ = null;
        Boolean ijtimakSebelumFajarNZ = null;
        if (IR_TURKI.equals(method)) {
            SunLike snNZ = SEDANG.equals(akurasi) ? SunLike.of(new SunCalculator()) : SunLike.of(new SunFunction());
            jdFajarNZ = calcFajarNZUTC(jdIjtGeo, subuhAngle, snNZ);
            ijtimakSebelumFajarNZ = jdIjtGeo < jdFajarNZ;
        }

        return new VisibilityResult(polygons, altitudeLines, sunset00UTLine, firstVisibleCoord,
                new VisibilityInfo(jdIjtGeo, tglM, blnM, thnM, jdFajarNZ, ijtimakSebelumFajarNZ));
    }
}
