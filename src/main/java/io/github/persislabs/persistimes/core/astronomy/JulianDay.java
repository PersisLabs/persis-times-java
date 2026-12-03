package io.github.persislabs.persistimes.core.astronomy;

import io.github.persislabs.persistimes.core.Dart;
import io.github.persislabs.persistimes.core.math.MathFunction;
import java.util.List;
import java.util.Locale;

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
/** Port {@code JulianDay} (persis_times/lib/src/core/astronomy/julian_day.dart). */
public class JulianDay {
    private static final String[] NM_HR_M = {"Senin", "Selasa", "Rabu", "Kamis", "Jum'at", "Sabtu", "Ahad"};
    private static final String[] NM_BLN_M = {
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember",
    };
    private static final String[] NM_HR_H = {"Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Ahad"};
    private static final String[] NM_PS_H = {"Legi", "Pahing", "Pon", "Wage", "Kliwon"};

    /** Nama bulan Hijriah (ejaan kanonik library). */
    public static final List<String> NAMA_BULAN_HIJRIAH = List.of(
            "Al-Muharram", "Shafar", "Rabiul Awwal", "Rabiul Akhir", "Jumadal Ula", "Jumadal Akhirah",
            "Rajab", "Syaban", "Ramadhan", "Syawal", "Zulqadah", "Zulhijjah");

    public final MathFunction mf = new MathFunction();

    public double kmjd(double tglM, double blnM, double thnM) {
        return kmjd(tglM, blnM, thnM, 0.0, 0.0);
    }

    public double kmjd(double tglM, double blnM, double thnM, double jamDes) {
        return kmjd(tglM, blnM, thnM, jamDes, 0.0);
    }

    /** Kalender Masehi → Julian Day. {@code jamDes} = jam desimal lokal, {@code timeZone} = zona waktu (jam). */
    public double kmjd(double tglM, double blnM, double thnM, double jamDes, double timeZone) {
        double dd = tglM + (jamDes - timeZone) / 24.0;
        double mm;
        double yy;
        if (blnM > 2) {
            mm = blnM;
            yy = thnM;
        } else {
            mm = blnM + 12;
            yy = thnM - 1;
        }

        double bb;
        if (thnM + blnM / 100 + tglM / 10000 >= 1582.1015) {
            double aa = Math.floor(yy / 100);
            bb = 2 - aa + Math.floor(aa / 4);
        } else {
            bb = 0.0;
        }

        return Math.floor(365.25 * (yy + 4716)) + Math.floor(30.6001 * (mm + 1)) + dd + bb - 1524.5;
    }

    public String jdkm(double jd) {
        return jdkm(jd, 0.0, "");
    }

    public String jdkm(double jd, double tmZn) {
        return jdkm(jd, tmZn, "");
    }

    /**
     * Julian Day → Kalender Masehi.
     *
     * <p>{@code optResult}: {@code TGLM}, {@code BLNM}, {@code THNM}, {@code NMBLNM}, {@code NMHRM},
     * {@code THNMHYNS}, {@code THNMAYNS}, {@code JAMDES}, {@code FRACDAY}; default {@code "Hari, tgl Bulan tahun"}.
     */
    public String jdkm(double jd, double tmZn, String optResult) {
        double cjd = jd + 0.5 + tmZn / 24.0;
        double cjdn = Math.floor(cjd);
        double fracD = cjd - cjdn;

        double alpha = Math.floor((cjdn - 1867216.25) / 36524.25);
        double beta = 1 + alpha - Math.floor(alpha / 4);
        double gc = cjdn >= 2299161 ? beta : 0.0;

        double a = cjdn + gc;
        double b = a + 1524;
        double c = Math.floor((b - 122.1) / 365.25);
        double d = Math.floor(365.25 * c);
        double e = Math.floor((b - d) / 30.6001);

        double tglM = b - d - Math.floor(30.6001 * e);
        double blnM = e < 14 ? e - 1 : e - 13;
        double thnM = blnM > 2 ? c - 4716 : c - 4715;

        double jamDes = fracD * 24;

        double noHrM = cjdn - 7 * Math.floor(cjdn / 7);
        String nmHrM = NM_HR_M[Dart.toInt(noHrM)];
        String nmBlnM = NM_BLN_M[Dart.toInt(blnM) - 1];

        String tgl = Dart.jsStr(Dart.trunc(tglM));
        String thn = Dart.jsStr(Dart.trunc(thnM));
        String thnMHYNS;
        String thnMAYNS;
        if (thnM > 0) {
            thnMHYNS = nmHrM + ", " + tgl + " " + nmBlnM + " " + thn + " M";
            thnMAYNS = nmHrM + ", " + tgl + " " + nmBlnM + " +" + thn;
        } else {
            thnMHYNS = nmHrM + ", " + tgl + " " + nmBlnM + " " + Dart.jsStr(Dart.trunc(Math.abs(thnM)) + 1) + " SM";
            thnMAYNS = nmHrM + ", " + tgl + " " + nmBlnM + " " + thn;
        }

        switch (clean(optResult)) {
            case "TGLM":
            case "TGL":
                return tgl;
            case "BLNM":
            case "BLN":
                return Dart.jsStr(Dart.trunc(blnM));
            case "THNM":
            case "THN":
                return thn;
            case "NMBLNM":
            case "BULAN":
                return nmBlnM;
            case "NMHRM":
            case "HARI":
            case "HR":
                return nmHrM;
            case "THNMHYNS":
                return thnMHYNS;
            case "THNMAYNS":
                return thnMAYNS;
            case "JAMDES":
            case "JAMDESIMAL":
            case "JAMD":
                return Dart.str(jamDes);
            case "FRACDAY":
            case "PECAHANHARI":
                return Dart.str(fracD);
            default:
                return nmHrM + ", " + tgl + " " + nmBlnM + " " + thn;
        }
    }

    public double jde(double jd) {
        return jde(jd, 0.0);
    }

    public double jde(double jd, double deltaT) {
        return jd + deltaT / 86400.0;
    }

    public double jc(double jd) {
        return (jd - 2451545) / 36525;
    }

    public double jce(double jde) {
        return (jde - 2451545) / 36525;
    }

    public double jm(double jc) {
        return jc / 10.0;
    }

    public double jme(double jce) {
        return jce / 10.0;
    }

    /** 1 → epoch Kamis 15 Juli 622 M; 2 (default) → Jumat 16 Juli 622 M. */
    private double epoch(double hCalE) {
        return hCalE == 1 ? 1948439.0 : 1948440.0;
    }

    /** Koreksi tahun kabisat Hijriah (pola 1..4). */
    private double leapYearCorrection(double hCalL) {
        if (hCalL == 1) {
            return 15.0;
        }
        if (hCalL == 3) {
            return 11.0;
        }
        if (hCalL == 4) {
            return 9.0;
        }
        return 14.0;
    }

    public Object jdkh(double jd, double timeZone, double hCalE, double hCalL) {
        return jdkh(jd, timeZone, hCalE, hCalL, "");
    }

    /**
     * Julian Day → Kalender Hijriah (aritmetik/urfi), API paritas Dart. Untuk kode baru, pakai
     * {@link #jdKeHijriah(double, double, int, int)} yang mengembalikan {@link TanggalHijriah}.
     *
     * <p>{@code optResult}: {@code ""} (string lengkap), {@code HRH}/{@code NHRH}, {@code TGLH}, {@code BLNH},
     * {@code NMBLNH}, {@code THNH}. Mengembalikan {@link Integer} untuk TGLH/BLNH/THNH, selain itu {@link String}.
     */
    public Object jdkh(double jd, double timeZone, double hCalE, double hCalL, String optResult) {
        TanggalHijriah h = hijriahDariJd(jd, timeZone, hCalE, hCalL);
        switch (clean(optResult)) {
            case "NHRH":
            case "HRH":
                return h.namaHari();
            case "TGLH":
            case "TGL":
                return h.tanggal();
            case "BLNH":
            case "BLN":
                return h.bulan();
            case "NMBLNH":
                return h.namaBulan();
            case "THNH":
            case "THN":
                return h.tahun();
            default:
                return h.format();
        }
    }

    /** {@link #jdKeHijriah(double, double, int, int)} dengan epoch Jumat 16 Juli 622 M dan pola kabisat 2. */
    public TanggalHijriah jdKeHijriah(double jd, double timeZone) {
        return jdKeHijriah(jd, timeZone, 2, 2);
    }

    /**
     * Julian Day → tanggal Hijriah aritmetik (urfi).
     *
     * @param jd Julian Day
     * @param timeZone zona waktu (jam) untuk menentukan hari lokal
     * @param hCalE epoch: 1 = Kamis 15 Juli 622 M, 2 = Jumat 16 Juli 622 M
     * @param hCalL pola tahun kabisat 1–4 (2 = pola paling umum)
     */
    public TanggalHijriah jdKeHijriah(double jd, double timeZone, int hCalE, int hCalL) {
        return hijriahDariJd(jd, timeZone, hCalE, hCalL);
    }

    private TanggalHijriah hijriahDariJd(double jd, double timeZone, double hCalE, double hCalL) {
        double cjdn = Math.floor(jd + 0.5 + timeZone / 24);
        return hijriah(cjdn, hCalE, hCalL, Dart.toInt(mf.mod(cjdn, 7)));
    }

    /** Kalender Hijriah (aritmetik) → Chronological Julian Day Number. */
    public double khcjdn(double hCalD, double hCalM, double hCalY, double hCalE, double hCalL) {
        double dltD = epoch(hCalE);
        double lyCor = leapYearCorrection(hCalL);
        double hCalDN = Math.floor((10631 * hCalY - 10631 + lyCor) / 30) + Math.floor((325 * hCalM - 320) / 11)
                + (hCalD - 1);
        return Dart.trunc(hCalDN + dltD);
    }

    public Object cjdnkh(double cjdn) {
        return cjdnkh(cjdn, 2, 2, " ");
    }

    public Object cjdnkh(double cjdn, String optResult) {
        return cjdnkh(cjdn, 2, 2, optResult);
    }

    /**
     * Chronological Julian Day Number → Kalender Hijriah (aritmetik), API paritas Dart. Untuk kode baru, pakai
     * {@link #cjdnKeHijriah(double, int, int)} yang mengembalikan {@link TanggalHijriah}.
     *
     * <p>{@code optResult}: {@code TGLH}, {@code BLNH}, {@code THNH} ({@link Integer}), {@code NMBLNH},
     * {@code NMHRH}, {@code PASARAN} ({@link String}).
     */
    public Object cjdnkh(double cjdn, double hCalE, double hCalL, String optResult) {
        TanggalHijriah h = hijriahDariCjdn(cjdn, hCalE, hCalL);
        switch (clean(optResult)) {
            case "TGLH":
            case "TGL":
                return h.tanggal();
            case "BLNH":
            case "BLN":
                return h.bulan();
            case "THNH":
            case "THN":
                return h.tahun();
            case "NMBLNH":
            case "BULAN":
                return h.namaBulan();
            case "NMHRH":
            case "HARI":
            case "HR":
                return h.namaHari();
            case "NMPSM":
            case "PASARAN":
            case "PS":
                return h.pasaran();
            default:
                return h.namaHari() + ", " + h.tanggal() + ", " + h.namaBulan() + ", " + h.tahun();
        }
    }

    /** {@link #cjdnKeHijriah(double, int, int)} dengan epoch Jumat 16 Juli 622 M dan pola kabisat 2. */
    public TanggalHijriah cjdnKeHijriah(double cjdn) {
        return cjdnKeHijriah(cjdn, 2, 2);
    }

    /**
     * Chronological Julian Day Number → tanggal Hijriah aritmetik (urfi).
     *
     * @param hCalE epoch: 1 = Kamis 15 Juli 622 M, 2 = Jumat 16 Juli 622 M
     * @param hCalL pola tahun kabisat 1–4 (2 = pola paling umum)
     */
    public TanggalHijriah cjdnKeHijriah(double cjdn, int hCalE, int hCalL) {
        return hijriahDariCjdn(cjdn, hCalE, hCalL);
    }

    private TanggalHijriah hijriahDariCjdn(double cjdn, double hCalE, double hCalL) {
        return hijriah(cjdn, hCalE, hCalL, Dart.toInt(cjdn - 7 * Math.floor(cjdn / 7)));
    }

    /**
     * Inti {@code jdkh}/{@code cjdnkh}. Indeks hari dihitung pemanggil karena kedua fungsi Dart memakai rumus
     * modulo yang berbeda.
     */
    private TanggalHijriah hijriah(double cjdn, double hCalE, double hCalL, int noHrH) {
        double dltD = epoch(hCalE);
        double lyCor = leapYearCorrection(hCalL);

        double hCalDN = cjdn - dltD;
        double x2 = Math.floor((30 * hCalDN + 29 - lyCor) / 10631);
        double r2 = mf.mod(30 * hCalDN + 29 - lyCor, 10631);
        double x1 = Math.floor((11 * Math.floor(r2 / 30) + 5) / 325);
        double r1 = mf.mod(11 * Math.floor(r2 / 30) + 5, 325);

        int hCalD = Dart.toInt(Math.floor(r1 / 11) + 1);
        int hCalM = Dart.toInt(x1) + 1;
        int hCalY = Dart.toInt(x2) + 1;
        int noPsH = Dart.toInt(cjdn - 5 * Math.floor(cjdn / 5));

        return new TanggalHijriah(hCalD, hCalM, hCalY, NAMA_BULAN_HIJRIAH.get(hCalM - 1), NM_HR_H[noHrH],
                NM_PS_H[noPsH]);
    }

    private static String clean(String opt) {
        return opt.replace(" ", "").toUpperCase(Locale.ROOT);
    }
}
