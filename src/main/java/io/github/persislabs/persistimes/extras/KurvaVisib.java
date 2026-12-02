package io.github.persislabs.persistimes.extras;

import io.github.persislabs.persistimes.core.Dart;
import io.github.persislabs.persistimes.core.astronomy.DynamicalTime;
import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.core.astronomy.MoonFunction;
import io.github.persislabs.persistimes.core.astronomy.SunFunction;
import io.github.persislabs.persistimes.core.math.MathFunction;
import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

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
 * Port {@code extras/kurva-visib.ts} (rumus dari {@code kurva_visib_tab.dart}, aplikasi PERSIS TIMES,
 * lib/pages/almanak_page/tabs/) — diagram "Kurva Visibilitas" gaya RHI: posisi hilal saat ghurub di beberapa lokasi
 * (beda azimut vs tinggi mar'i) beserta kurva kriteria (Odeh, MABIMS, Turki, Danjon, QRNU).
 *
 * <p>Hanya bagian komputasi; widget/painter tidak diport. Fungsi bantu painter yang murni ({@code fromMari},
 * {@code batasZonaOdeh}, {@code dazPadaTinggi}) diekspor agar pemakai bisa menggambar kurva sendiri.
 */
public final class KurvaVisib {
    // ═══════════════════════════════════════════════════════════════════
    // PARAMETER KRITERIA
    // ═══════════════════════════════════════════════════════════════════
    /** MABIMS-238T: tinggi mar'i 2°. */
    public static final double K_MABIMS238_ALT_MARI = 2.0;
    /** MABIMS-238T: elongasi toposentris 3°. */
    public static final double K_MABIMS238_ELONG = 3.0;
    /** MABIMS-364: tinggi mar'i 3°. */
    public static final double K_MABIMS364_ALT_MARI = 3.0;
    /** MABIMS-364: elongasi 6,4° (T / G). */
    public static final double K_MABIMS364_ELONG = 6.4;
    /** TURKI-58G: tinggi 5° (sumbu tinggi mar'i). */
    public static final double K_ISTANBUL_ALT = 5.0;
    /** TURKI-58G: elongasi geosentris 8°. */
    public static final double K_ISTANBUL_ELONG = 8.0;
    /** DANJON-7T: elongasi toposentris 7°. */
    public static final double K_DANJON_ELONG = 7.0;
    /** QRNU-99G: elongasi geosentris 9,9°. */
    public static final double K_QRNU_ELONG = 9.9;
    /** Refraksi ufuk baku (34′): ufuk hakiki +0,5667° di atas ufuk mar'i. */
    public static final double K_REFRAKSI_UFUK = 0.5667;

    /**
     * Nilai bawaan diagram bila belum dihitung: sunAlt −0,8333, sunMari (tinggi mar'i pusat Matahari saat ghurub)
     * −0,27, delta (paralaks tinggi Bulan) 0,9, moonSd 0,259, sunSd 0,267.
     */
    public static final KurvaRefs KURVA_DEFAULT = new KurvaRefs(-0.8333, -0.27, 0.9, 0.259, 0.267);

    /** Nama bulan Hijriah versi tab Kurva Visib. */
    public static final List<String> K_KURVA_MONTHS = List.of(
            "al-Muharram",
            "Shafar",
            "Rabiul Awwal",
            "Rabiul Akhir",
            "Jumadal Ula",
            "Jumadal Akhirah",
            "Rajab",
            "Syaban",
            "Ramadhan",
            "Syawwal",
            "Zulqadah",
            "Zulhijjah");

    /** Daftar kriteria yang digambar diagram ({@code _kCrits}). */
    public static final List<KurvaKriteria> K_KURVA_KRITERIA = List.of(
            new KurvaKriteria("qrnu", "QRNU-99G (2022)", "QRNU-99G", null, K_QRNU_ELONG, true),
            new KurvaKriteria("danjon", "DANJON-7T (1932)", "DANJON-7T", null, K_DANJON_ELONG, false),
            new KurvaKriteria("istanbul", "TURKI-58G (2016)", "TURKI-58G", K_ISTANBUL_ALT, K_ISTANBUL_ELONG, true),
            new KurvaKriteria("m364t", "MABIMS-364T (2021)", "MABIMS-364T", K_MABIMS364_ALT_MARI,
                    K_MABIMS364_ELONG, false),
            new KurvaKriteria("m364g", "MABIMS/PERSIS/IRNU-364G (2023)", "MABIMS/PERSIS/IRNU-364G",
                    K_MABIMS364_ALT_MARI, K_MABIMS364_ELONG, true),
            new KurvaKriteria("m238", "MABIMS-238T (1992)", "MABIMS-238T", K_MABIMS238_ALT_MARI, K_MABIMS238_ELONG,
                    false));

    private static final SunFunction SUN_REF = new SunFunction();

    private KurvaVisib() {
    }

    // ═══════════════════════════════════════════════════════════════════
    // RUMUS
    // ═══════════════════════════════════════════════════════════════════
    private static double rad(double d) {
        return (d * Math.PI) / 180.0;
    }

    private static double deg(double r) {
        return (r * 180.0) / Math.PI;
    }

    /**
     * Tinggi hakiki → tinggi mar'i memakai refraksi library (P = 1010, T = 10 °C). Di bawah −1° nilai refraksi pada
     * −1° dipakai konstan.
     */
    public static double toMari(double h) {
        return h + SUN_REF.atmosphericRefractionFromAirlessAltitude(Math.max(h, -1.0), 1010, 10);
    }

    /**
     * q Odeh dari tinggi hakiki Bulan {@code h}, beda azimut {@code daz}, tinggi Matahari {@code sunAlt} (semua
     * derajat) dan semidiameter Bulan {@code moonSd} (derajat). Elongasi dihitung dari segitiga bola.
     */
    public static double odehQ(double h, double daz, double sunAlt, double moonSd) {
        double cosE = Math.sin(rad(h)) * Math.sin(rad(sunAlt))
                + Math.cos(rad(h)) * Math.cos(rad(sunAlt)) * Math.cos(rad(daz));
        double w = moonSd * (1.0 - cosE) * 60.0;
        double f = -0.1018 * w * w * w + 0.7319 * w * w - 6.3226 * w + 7.1651;
        return h - sunAlt - f;
    }

    /** Kebalikan {@code toMari} (bisection 40 langkah di [−3, 60]): tinggi mar'i → tinggi hakiki. */
    public static double fromMari(double m) {
        double lo = -3.0;
        double hi = 60.0;
        for (int i = 0; i < 40; i++) {
            double mid = (lo + hi) / 2.0;
            if (toMari(mid) < m) {
                lo = mid;
            } else {
                hi = mid;
            }
        }
        return (lo + hi) / 2.0;
    }

    /**
     * Beda azimut pada tinggi hakiki {@code h} untuk lingkaran elongasi {@code elong} yang berpusat di Matahari
     * (tinggi hakiki {@code sunAlt}). Semua dalam bingkai tinggi hakiki.
     */
    public static double dazPadaTinggi(double h, double elong, double sunAlt) {
        double v = (Math.cos(rad(elong)) - Math.sin(rad(h)) * Math.sin(rad(sunAlt)))
                / (Math.cos(rad(h)) * Math.cos(rad(sunAlt)));
        return deg(Math.acos(Internal.dclamp(v, -1.0, 1.0)));
    }

    /**
     * Batas zona Odeh (tinggi hakiki) pada beda azimut {@code daz} untuk ambang q = {@code thr}. {@code null} =
     * tidak ada (di atas 40°).
     */
    public static Double batasZonaOdeh(double daz, double thr, double sunAlt, double moonSd) {
        DoubleUnaryOperator q = h -> odehQ(h, daz, sunAlt, moonSd);
        double lo = -6.0;
        double hi = 40.0;
        if (q.applyAsDouble(lo) >= thr) {
            return lo;
        }
        if (q.applyAsDouble(hi) < thr) {
            return null;
        }
        for (int i = 0; i < 40; i++) {
            double m = (lo + hi) / 2.0;
            if (q.applyAsDouble(m) >= thr) {
                hi = m;
            } else {
                lo = m;
            }
        }
        return (lo + hi) / 2.0;
    }

    // ═══════════════════════════════════════════════════════════════════
    // HASIL PER LOKASI
    // ═══════════════════════════════════════════════════════════════════

    /** Memenuhi MABIMS-364G (tinggi mar'i ≥ 3° dan elongasi geosentris ≥ 6,4°, sudah ijtimak). */
    public static boolean memenuhiMabims364G(KurvaPoint p) {
        return !p.belum() && p.altMari() >= K_MABIMS364_ALT_MARI && p.eloGeo() >= K_MABIMS364_ELONG;
    }

    /** Zona Odeh dari nilai q: A (≥ 5,65), B (≥ 2), C (≥ −0,96), D. */
    public static ZonaOdeh zonaOdehDariQ(double q) {
        if (q >= 5.65) {
            return ZonaOdeh.A;
        }
        if (q >= 2.0) {
            return ZonaOdeh.B;
        }
        if (q >= -0.96) {
            return ZonaOdeh.C;
        }
        return ZonaOdeh.D;
    }

    /** Zona Odeh lokasi (A–D) atau {@code null} bila belum ijtimak. */
    public static ZonaOdeh zonaOdeh(KurvaPoint p) {
        if (p.belum()) {
            return null;
        }
        return zonaOdehDariQ(odehQ(p.altTopo(), p.daz(), p.sunAlt(), p.moonSd()));
    }

    /**
     * Nilai acuan diagram ({@code _refsFor}): rata-rata tinggi Matahari hakiki &amp; mar'i, semidiameter, dan
     * paralaks Bulan (hanya lokasi yang sudah ijtimak).
     */
    public static KurvaRefs refsFor(List<KurvaPoint> pts) {
        if (pts.isEmpty()) {
            return KURVA_DEFAULT;
        }
        double s = 0;
        double sm = 0;
        double sd = 0;
        double ssd = 0;
        for (KurvaPoint p : pts) {
            s += p.sunAlt();
            sm += p.sunMari();
            sd += p.moonSd();
            ssd += p.sunSd();
        }
        int okN = 0;
        double dl = 0;
        for (KurvaPoint p : pts) {
            if (!p.belum()) {
                dl += p.par();
                okN++;
            }
        }
        return new KurvaRefs(
                s / pts.size(),
                sm / pts.size(),
                okN == 0 ? KURVA_DEFAULT.delta() : dl / okN,
                sd / pts.size(),
                ssd / pts.size());
    }

    // ═══════════════════════════════════════════════════════════════════
    // KOMPUTASI (versi sinkron computeKurvaVisibIsolate)
    // ═══════════════════════════════════════════════════════════════════

    /**
     * Hitung posisi hilal saat ghurub untuk tiap lokasi. Tanggal acuan = tanggal sipil WIB (ijtimak + tbhHari);
     * tbhHari tiap lokasi disesuaikan agar tanggal sipil lokalnya sama.
     *
     * <p>CATATAN: aslinya memanggil {@code HisabAwalBulanService.hitung()} hanya untuk {@code sunsetJD}
     * (= {@code jdGhurubSyams(ijtimak[ΔT=0] + tbhKota, …)}) dan {@code geojdIjtimak} (ijtimak dengan ΔT); di sini
     * kedua nilai itu dihitung langsung dengan rumus yang sama (jauh lebih ringan). Lokasi yang melempar galat
     * dilewati, sama seperti aslinya.
     */
    public static KurvaVisibResult computeKurvaVisib(KurvaVisibParams p) {
        int blnH = p.blnH();
        int thnH = p.thnH();
        int tbhHari = p.tbhHari();

        double tz = 7.0; // tanggal sipil WIB
        JulianDay jdCalc = new JulianDay();
        MathFunction mf = new MathFunction();
        DynamicalTime dt = new DynamicalTime();
        MoonFunction moonFn = new MoonFunction();
        SunFunction sunFn = new SunFunction();

        double approxIjt = moonFn.geocentricConjunction(blnH, thnH, 0.0, "Ijtima");
        double dT0 = dt.deltaT(Math.floor(approxIjt) + 0.5);
        double jdIjtRef = moonFn.geocentricConjunction(blnH, thnH, dT0, "Ijtima");
        double refDay = civilDay(jdIjtRef, tz, tbhHari);

        List<KurvaPoint> points = new ArrayList<>();
        KurvaMeta meta = null;

        for (KurvaCity c : p.cities()) {
            try {
                double lat = c.lat();
                double lon = c.lon();
                double elev = c.elev() != null ? c.elev() : 0.0;
                double ctz = c.tz() != null ? c.tz() : tz;
                double tbhKota = tbhHari + (refDay - civilDay(jdIjtRef, ctz, tbhHari));

                // = HisabAwalBulanService.hitung(...).sunsetJD / .geojdIjtimak
                double jdSunset = sunFn.jdGhurubSyams(approxIjt + tbhKota, lat, lon, elev, ctz);
                double jdIjt = jdIjtRef;

                double dT = dt.deltaT(jdSunset);
                double pres = 1010;
                double temp = 10;

                double mTopo = moonFn.moonTopocentricAltitude(jdSunset, dT, lon, lat, elev, pres, temp, "htc");
                double mMari = moonFn.moonTopocentricAltitude(jdSunset, dT, lon, lat, elev, pres, temp, "htoc");
                double sTopo = sunFn.sunTopocentricAltitude(jdSunset, dT, lon, lat, elev, pres, temp, "htc");
                double sMari = sunFn.sunTopocentricAltitude(jdSunset, dT, lon, lat, elev, pres, temp, "htoc");
                if (!Double.isFinite(mMari) || mTopo < -1.0) {
                    mMari = mTopo;
                }
                if (!Double.isFinite(sMari)) {
                    sMari = sTopo;
                }

                double eloGeo = moonFn.moonSunGeocentricElongation(jdSunset, dT);
                double eloTopo = moonFn.moonSunTopocentricElongation(jdSunset, dT, lon, lat, elev);
                double par = moonFn.parallaxInTheMoonAltitude(jdSunset, dT, lon, lat, elev);

                double daz = moonFn.moonTopocentricAzimuth(jdSunset, dT, lon, lat, elev)
                        - sunFn.sunTopocentricAzimuth(jdSunset, dT, lon, lat, elev);
                while (daz > 180) {
                    daz -= 360;
                }
                while (daz < -180) {
                    daz += 360;
                }

                double sd = moonFn.moonTopocentricSemidiameter(jdSunset, dT, lon, lat, elev);
                double sunSd = sunFn.sunTopocentricSemidiameter(jdSunset, dT, lon, lat, elev);

                points.add(new KurvaPoint(c.key(), c.name(), c.prov(), daz, mTopo, mMari, eloGeo, eloTopo, sTopo,
                        sMari, sd, sunSd, par, jdSunset < jdIjt));

                if (meta == null) {
                    double jdHitung = jdIjt + tbhHari;
                    meta = new KurvaMeta(
                            K_KURVA_MONTHS.get(blnH - 1) + " " + thnH + " H",
                            jdCalc.jdkm(jdIjt, tz, "THNMHYNS"),
                            mf.dhhms(Dart.parseFloat(jdCalc.jdkm(jdIjt, tz, "JAMDES")), "HH:MM:SS", 0, ""),
                            jdCalc.jdkm(jdHitung, tz, "THNMHYNS"));
                }
            } catch (RuntimeException e) {
                // lokasi yang gagal dihitung dilewati
            }
        }

        return new KurvaVisibResult(points, meta);
    }

    private static double civilDay(double jd, double zone, int tbhHari) {
        return Math.floor(jd + tbhHari + zone / 24.0 + 0.5);
    }
}
