package io.github.persislabs.persistimes.extras;

import io.github.persislabs.persistimes.core.Dart;
import io.github.persislabs.persistimes.core.astronomy.DynamicalTime;
import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.core.astronomy.MoonFunction;
import io.github.persislabs.persistimes.core.astronomy.SunFunction;
import io.github.persislabs.persistimes.core.math.MathFunction;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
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
 * Port {@code extras/kastner.ts} ({@code kastner_calculator.dart}, aplikasi PERSIS TIMES,
 * lib/pages/almanak_page/services/) — Visibilitas Hilal Model Kastner (port Form32 VB.NET), dengan koreksi optik
 * Schaefer untuk binokular/teleskop. Dm &gt; 0 berarti hilal lebih terang dari ambang kontras.
 */
public final class Kastner {
    /** Nama bulan Hijriah (ejaan kanonik library). */
    public static final List<String> K_BULAN_HIJRI = List.of(
            "Al-Muharram",
            "Shafar",
            "Rabiul Awwal",
            "Rabiul Akhir",
            "Jumadal Ula",
            "Jumadal Akhirah",
            "Rajab",
            "Syaban",
            "Ramadhan",
            "Syawal",
            "Zulqadah",
            "Zulhijjah");

    /** Ambang "hilal pertama terlihat" (VB memakai Dm ≥ 1). */
    public static final double KASTNER_AMBANG_DM = 1.0;

    /** {@code Math.LN10} JavaScript / {@code math.ln10} Dart. */
    private static final double LN10 = 2.302585092994046;

    private static final String TIDAK_DIDUKUNG = "Format kalimat tidak didukung.";
    private static final String WS = Internal.JS_WS;
    private static final Pattern P_WILAYAH = Pattern.compile(
            "\\b(KECAMATAN|KELURAHAN|DESA|KABUPATEN|KOTA)\\b" + WS + "*", Pattern.CASE_INSENSITIVE);
    private static final Pattern P_KOMA = Pattern.compile(WS + "*,(" + WS + "*,)+");
    private static final Pattern P_SPASI = Pattern.compile(WS + "{2,}");
    private static final Pattern P_TEPI = Pattern.compile("^[," + WS.substring(1, WS.length() - 1) + "]+|[,"
            + WS.substring(1, WS.length() - 1) + "]+$");

    private Kastner() {
    }

    /** Label tampilan mode ({@code KastnerModeX.label}). */
    public static String kastnerModeLabel(KastnerMode mode) {
        switch (mode) {
            case KASAT_MATA:
                return "Kasat Mata";
            case BINOKULAR:
                return "Binokular";
            case TELESKOP:
                return "Teleskop";
            default:
                throw new IllegalArgumentException(String.valueOf(mode));
        }
    }

    private static double log10(double x) {
        return Math.log(x) / LN10;
    }

    private static double rad(double deg) {
        return (deg * Math.PI) / 180.0;
    }

    // ============================================================================
    // GabungkanKata (port dari VB)
    // ============================================================================

    /** Port persis VB GabungkanKata: "INDONESIA Bandung" → "BANDUNG, INDONESIA". */
    public static String gabungkanKata(String kalimat) {
        String[] kata = kalimat.split(" ", -1);
        switch (kata.length) {
            case 2:
                return kata[1].toUpperCase(Locale.ROOT) + ", " + kata[0];
            case 3:
                return kata[1].toUpperCase(Locale.ROOT) + " " + kata[2] + ", " + kata[0];
            case 4:
                return kata[1].toUpperCase(Locale.ROOT) + " " + kata[2] + " " + kata[3] + ", " + kata[0];
            default:
                return TIDAK_DIDUKUNG;
        }
    }

    /** Judul grafik: pakai {@code gabungkanKata}, tetapi bila format tidak didukung tampilkan nama aslinya. */
    public static String lokasiUntukJudul(String raw) {
        String out = Internal.jsTrim(raw);
        if (!out.contains(",")) {
            String r = gabungkanKata(out);
            if (!r.equals(TIDAK_DIDUKUNG)) {
                out = r;
            }
        }
        out = P_WILAYAH.matcher(out).replaceAll("");
        out = P_KOMA.matcher(out).replaceAll(",");
        out = P_SPASI.matcher(out).replaceAll(" ");
        out = P_TEPI.matcher(out).replaceAll("");
        return Internal.jsTrim(out);
    }

    // ============================================================================
    // KALKULATOR
    // ============================================================================

    /** Kecerahan langit latar Log L pada jarak zenit {@code z}. */
    private static double logLAt(double z, double relAzm, double sunDep) {
        return -1 * (7.5e-5 * z + 5.05e-3) * relAzm + (3.67e-4 * z - 0.458) * sunDep + 9.17e-3 * z + 3.525;
    }

    /**
     * Hitung kurva Dm Kastner per menit sejak ghurub. Melempar {@link StateError} bila Matahari tidak terbenam pada
     * tanggal/lokasi itu.
     */
    public static KastnerResult hitungKastner(KastnerInput inp) {
        KastnerObserver obs = inp.obs();
        double lat = obs.lat();
        double lon = obs.lon();
        double elev = obs.elev();
        double pres = obs.pres();
        double temp = obs.temp();

        MoonFunction mo = new MoonFunction();
        SunFunction sn = new SunFunction();
        DynamicalTime dt = new DynamicalTime();
        JulianDay jdc = new JulianDay();
        MathFunction mf = new MathFunction();

        // Ijtimak geosentris & ghurub (urutan sama dengan VB)
        double jdNM = mo.geocentricConjunction(inp.blnH(), inp.thnH(), 0.0, "Ijtima");
        double dltT = dt.deltaT(Math.floor(jdNM) + 0.5);
        double jdNM2 = mo.geocentricConjunction(inp.blnH(), inp.thnH(), dltT, "Ijtima");
        double jdGS = sn.jdGhurubSyams(jdNM2 + inp.tambahHari(), lat, lon, elev, obs.tz());
        if (jdGS == 0.0) {
            throw new StateError("Matahari tidak terbenam pada tanggal/lokasi ini.");
        }
        double jamGrb = Dart.parseFloat(jdc.jdkm(jdGS, obs.tz(), "JAMDES"));
        String masehi = jdc.jdkm(jdGS, obs.tz(), "THNMHYNS");

        // Fb: teleskop = √2, binokular = 2 (saling meniadakan di Dm).
        double fb = inp.mode() == KastnerMode.BINOKULAR ? 2.0 : Math.sqrt(2);

        double stepHari = 1.0 / 1440; // 1 menit
        double jd = jdGS;

        int twSipil = -1;
        int twNaut = -1;
        int twAstro = -1;
        int[] firstMin = {-1, -1, -1};
        int[] maxMin = {-1, -1, -1};
        double[] maxDm = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
        boolean[] turun = {false, false, false};
        boolean found90 = false;

        List<Integer> menit = new ArrayList<>();
        List<List<Double>> dmList = List.of(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());

        for (int i = 0; i <= inp.jumlahMenit(); i++) {
            // CATATAN: opsi altitude 'htac' tidak dikenal library → diam-diam jatuh ke 'htc' (tanpa refraksi).
            double altM = mo.moonTopocentricAltitude(jd, dltT, lon, lat, elev, pres, temp, "htac");
            double mz = 90 - altM;
            double sunAltV = sn.sunTopocentricAltitude(jd, dltT, lon, lat, elev, pres, temp, "htac");
            double sunDep = -1 * sunAltV;
            double relAzm = Math.abs(
                    mo.moonTopocentricAzimuth(jd, dltT, lon, lat, elev)
                            - sn.sunTopocentricAzimuth(jd, dltT, lon, lat, elev));

            // Kecerahan langit latar: interpolasi Log L pada z = 90 dan z = 30
            double logL1 = logLAt(90, relAzm, sunDep);
            double logL2 = logLAt(30, relAzm, sunDep);
            double logLP = ((mz - 60) / 30) * logL1 + ((90 - mz) / 30) * logL2;
            double ls = 290 * Math.pow(10, logLP + 2.5);

            // Kecerahan Bulan di luar atmosfer
            double mpa = mo.moonTopocentricPhaseAngle(jd, dltT, lon, lat, elev);
            double elTp = mo.moonSunTopocentricElongation(jd, dltT, lon, lat, elev);
            double mvisM = -12.73 + 1.49 * Math.abs(rad(mpa)) + 0.043 * Math.pow(rad(mpa), 4);
            double sdm = mo.moonTopocentricSemidiameter(jd, dltT, lon, lat, elev);
            // VB & workbook memakai 22/7 (bukan π); dipertahankan.
            double acDeg = 0.5 * (22.0 / 7) * (sdm * sdm) * (1 + Math.cos(rad(180 - elTp)));
            double lMoon = (1 / acDeg) * Math.pow(2.51, 10 - mvisM);

            // Massa udara
            double first = Math.cos(rad(mz));
            double second = 0.025 * Math.exp(-11 * Math.cos(rad(mz)));
            double xRaw = 1 / (first + second);
            double xFinal = xRaw < 0 ? Double.NaN : xRaw;

            // Akhir senja
            double sunDepth = -sunDep;
            if (twSipil == -1 && sunDepth <= -6) {
                twSipil = i;
            }
            if (twNaut == -1 && sunDepth <= -12) {
                twNaut = i;
            }
            if (twAstro == -1 && sunDepth <= -18) {
                twAstro = i;
            }

            // Redaman atmosfer: k = 0,2 / 0,4 / 0,6
            double[] lMoon2 = {
                lMoon * Math.exp(-0.2 * xFinal), lMoon * Math.exp(-0.4 * xFinal), lMoon * Math.exp(-0.6 * xFinal),
            };

            double la1 = 290 + 105 * Math.exp(-Math.pow(90 - mz, 2) / 1600.0);

            double[] dm = {Double.NaN, Double.NaN, Double.NaN};
            if (inp.mode() == KastnerMode.KASAT_MATA) {
                for (int k = 0; k < 3; k++) {
                    dm[k] = 2.5 * log10(lMoon2[k] / (ls + la1));
                }
            } else {
                // Binokular / Teleskop (Schaefer): langit latar memakai Fp — sesuai workbook.
                KastnerOptics sky = inp.sky();
                KastnerOptics hil = inp.hilal();
                double logT2 = (ls + la1) / (fb * sky.ft() * sky.fp() * sky.fa() * sky.fm());
                double divH = fb * hil.ft() * hil.fp() * hil.fa() * hil.fr();
                for (int k = 0; k < 3; k++) {
                    dm[k] = 2.5 * log10(lMoon2[k] / divH / logT2);
                }
            }

            // Deteksi penurunan setelah puncak → hentikan jika naik lagi
            for (int k = 0; k < 3; k++) {
                if (dm[k] < maxDm[k] - 0.1) {
                    turun[k] = true;
                }
            }
            boolean stop = false;
            for (int k = 0; k < 3; k++) {
                if (turun[k] && dm[k] > maxDm[k]) {
                    stop = true;
                }
            }
            if (stop) {
                break;
            }

            // Simpan titik sampai ada Dm ≤ −90
            if (!found90 && Double.isFinite(dm[0]) && Double.isFinite(dm[1]) && Double.isFinite(dm[2])) {
                if (dm[0] <= -90 || dm[1] <= -90 || dm[2] <= -90) {
                    found90 = true;
                } else {
                    menit.add(i);
                    for (int k = 0; k < 3; k++) {
                        dmList.get(k).add(dm[k]);
                    }
                }
            }

            // Jam pertama terlihat & puncak
            for (int k = 0; k < 3; k++) {
                if (firstMin[k] < 0 && dm[k] >= KASTNER_AMBANG_DM) {
                    firstMin[k] = i;
                }
            }
            for (int k = 0; k < 3; k++) {
                if (dm[k] > maxDm[k]) {
                    maxDm[k] = dm[k];
                    maxMin[k] = i;
                }
            }

            jd += stepHari;
        }

        List<String> firstStr = new ArrayList<>();
        List<String> maxStr = new ArrayList<>();
        for (int k = 0; k < 3; k++) {
            firstStr.add(firstMin[k] >= 0 ? hhmmss(mf, jamGrb + firstMin[k] / 60.0) : "-");
        }
        for (int k = 0; k < 3; k++) {
            maxStr.add(maxDm[k] >= 0 && maxMin[k] >= 0 ? hhmmss(mf, jamGrb + maxMin[k] / 60.0) : "-");
        }

        return new KastnerResult(
                inp.mode(),
                K_BULAN_HIJRI.get(inp.blnH() - 1),
                inp.thnH(),
                lokasiUntukJudul(obs.name()),
                masehi,
                hhmmss(mf, jamGrb),
                menit,
                dmList,
                twSipil,
                twNaut,
                twAstro,
                firstStr,
                maxStr);
    }

    private static String hhmmss(MathFunction mf, double jam) {
        return mf.dhhms(jam, "HH:MM:SS", 0);
    }
}
