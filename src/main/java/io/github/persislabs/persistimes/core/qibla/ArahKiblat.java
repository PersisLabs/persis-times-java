package io.github.persislabs.persistimes.core.qibla;

import io.github.persislabs.persistimes.core.Dart;
import io.github.persislabs.persistimes.core.astronomy.DynamicalTime;
import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.core.astronomy.MoonFunction;
import io.github.persislabs.persistimes.core.astronomy.SunFunction;
import io.github.persislabs.persistimes.core.math.MathFunction;
import io.github.persislabs.persistimes.model.qibla.QiblaEventResult;
import java.util.ArrayList;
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
 * Time: 04.01
 */
/**
 * Port {@code ArahKiblat} (persis_times/lib/src/core/qibla/arah_kiblat.dart). Arah &amp; jarak kiblat (bola, koreksi
 * elipsoid, Vincenty), bayangan kiblat harian, rashdul kiblat (Matahari &amp; Bulan) dan antipoda Ka'bah.
 */
public class ArahKiblat {
    /** Jari-jari rata-rata Bumi (km), IUGG R₁. */
    public static final double R_RATA_RATA_KM = 6371.0088;

    public final JulianDay julianDay = new JulianDay();
    public final DynamicalTime dynamicalTime = new DynamicalTime();
    public final MathFunction mf = new MathFunction();
    public final SunFunction sn = new SunFunction();
    public final MoonFunction mn = new MoonFunction();

    /** Azimut kiblat (derajat dari utara) dengan trigonometri bola. */
    public double arahQiblatSpherical(double gLon, double gLat) {
        double gLatKabah = 21.0 + 25.0 / 60.0 + 21.02 / 3600.0;
        double gLonKabah = 39.0 + 49.0 / 60.0 + 34.27 / 3600.0;

        double a = 90.0 - gLat;
        double b = 90.0 - gLatKabah;
        double c = gLon - gLonKabah;

        double sB = Math.sin(mf.rad(b)) * Math.sin(mf.rad(c));
        double cB = Math.cos(mf.rad(b)) * Math.sin(mf.rad(a))
                - Math.cos(mf.rad(a)) * Math.sin(mf.rad(b)) * Math.cos(mf.rad(c));
        double bB = mf.deg(Math.atan2(sB, cB));
        double azQ = mf.mod(360.0 - bB, 360.0);
        return azQ;
    }

    /** Azimut kiblat dengan koreksi lintang geosentrik (elipsoid WGS84). */
    public double arahQiblaWithEllipsoidCorrection(double gLon, double gLat) {
        double gLatKabah = 21.0 + 25.0 / 60.0 + 21.02 / 3600.0;
        double gLonKabah = 39.0 + 49.0 / 60.0 + 34.27 / 3600.0;

        double e = 0.0066943800229;
        double gLatKprime = mf.deg(Math.atan((1 - e) * Math.tan(mf.rad(gLatKabah))));
        double gLatPprime = mf.deg(Math.atan((1 - e) * Math.tan(mf.rad(gLat))));

        double a = 90.0 - gLatPprime;
        double b = 90.0 - gLatKprime;
        double c = gLon - gLonKabah;

        double sB = Math.sin(mf.rad(b)) * Math.sin(mf.rad(c));
        double cB = Math.cos(mf.rad(b)) * Math.sin(mf.rad(a))
                - Math.cos(mf.rad(a)) * Math.sin(mf.rad(b)) * Math.cos(mf.rad(c));
        double bB = mf.deg(Math.atan2(sB, cB));
        double azQ = mf.mod(360.0 - bB, 360.0);
        return azQ;
    }

    /**
     * Formula invers Vincenty (WGS84). {@code optResult}: {@code PtoQ} (azimut tempat → Ka'bah, default), {@code QtoP}
     * (Ka'bah → tempat), {@code Dist} (jarak meter).
     */
    public double arahQiblaVincenty(double gLon, double gLat, String optResult) {
        double gLatKabah = 21 + 25 / 60.0 + 21.02 / 3600.0;
        double gLonKabah = 39 + 49 / 60.0 + 34.27 / 3600.0;

        double f = 1.0 / 298.257223563;
        double ae = 6378137.0;
        double be = 6356752.31424518;

        double u1 = Math.atan((1 - f) * Math.tan(mf.rad(gLatKabah)));
        double u2 = Math.atan((1 - f) * Math.tan(mf.rad(gLat)));
        double l0 = mf.rad(gLon - gLonKabah);

        double lambda = l0;
        double lambda0;
        double sigma;
        double sAlpha;
        double c2Alpha;
        double c2SigmaM;
        double cSigma;
        double sSigma;
        int iterlimit = 0;

        do {
            iterlimit++;
            lambda0 = lambda;
            cSigma = Math.sin(u1) * Math.sin(u2) + Math.cos(u1) * Math.cos(u2) * Math.cos(lambda);
            sSigma = Math.sqrt(
                    Math.pow(Math.cos(u2) * Math.sin(lambda), 2.0)
                            + Math.pow(Math.cos(u1) * Math.sin(u2) - Math.sin(u1) * Math.cos(u2) * Math.cos(lambda),
                                    2.0));
            sigma = Math.atan2(sSigma, cSigma);
            sAlpha = (Math.cos(u1) * Math.cos(u2) * Math.sin(lambda)) / sSigma;
            c2Alpha = 1.0 - Math.pow(sAlpha, 2.0);
            c2SigmaM = cSigma - (2.0 * Math.sin(u1) * Math.sin(u2)) / c2Alpha;
            double c = (f / 16.0) * c2Alpha * (4.0 + f * (4.0 - 3.0 * c2Alpha));
            lambda = l0
                    + (1.0 - c)
                    * f
                    * sAlpha
                    * (sigma + c * sSigma * (c2SigmaM + c * cSigma * (-1.0 + 2.0 * Math.pow(c2SigmaM, 2.0))));
        } while (Math.abs(lambda - lambda0) > 1e-12 && iterlimit < 100);

        double alpha1 = Math.atan2(
                Math.cos(u2) * Math.sin(lambda),
                Math.cos(u1) * Math.sin(u2) - Math.sin(u1) * Math.cos(u2) * Math.cos(lambda));
        double alpha2 = Math.atan2(
                Math.cos(u1) * Math.sin(lambda),
                -Math.sin(u1) * Math.cos(u2) + Math.cos(u1) * Math.sin(u2) * Math.cos(lambda));

        double up2 = (c2Alpha * (Math.pow(ae, 2.0) - Math.pow(be, 2.0))) / Math.pow(be, 2.0);
        double a = 1 + (up2 / 16384) * (4096 + up2 * (-768 + up2 * (320 - 175 * up2)));
        double b = (up2 / 1024) * (256 + up2 * (-128 + up2 * (74 - 47 * up2)));

        double dSigma = b
                * sSigma
                * (c2SigmaM
                + 0.25
                * b
                * (cSigma * (-1 + 2 * Math.pow(c2SigmaM, 2.0))
                - (1.0 / 6) * b * c2SigmaM * (-3 + 4 * Math.pow(sSigma, 2.0)) * (-3 + 4 * Math.pow(c2SigmaM, 2.0))));
        double s = be * a * (sigma - dSigma);

        switch (optResult) {
            case "PtoQ":
                return mf.mod(180 + mf.deg(alpha2), 360.0);
            case "QtoP":
                return mf.mod(mf.deg(alpha1), 360.0);
            case "Dist":
                return s;
            default:
                return mf.mod(180 + mf.deg(alpha2), 360.0);
        }
    }

    /** Jarak ke Ka'bah (km) dengan trigonometri bola. */
    public double jarakQiblatSpherical(double gLon, double gLat) {
        double gLonK = 39.0 + 49.0 / 60.0 + 34.27 / 3600.0;
        double gLatK = 21.0 + 25.0 / 60.0 + 21.02 / 3600.0;

        double d = mf.deg(
                Math.acos(
                        Math.sin(mf.rad(gLat)) * Math.sin(mf.rad(gLatK))
                                + Math.cos(mf.rad(gLat)) * Math.cos(mf.rad(gLatK)) * Math.cos(mf.rad(gLonK - gLon))));

        double s = (6378.137 * d) / 57.2957795;
        return s;
    }

    /**
     * Jarak ke Ka'bah (km) di bola dengan jari-jari rata-rata Bumi {@link #R_RATA_RATA_KM} (IUGG 6.371,0088 km).
     * {@link #jarakQiblatSpherical} memakai jari-jari ekuator 6.378,137 km sehingga ±0,1% lebih panjang.
     */
    public double jarakQiblatSphericalRataRata(double gLon, double gLat) {
        return jarakQiblatSphericalRataRata(gLon, gLat, R_RATA_RATA_KM);
    }

    /** Jarak ke Ka'bah (km) di bola dengan jari-jari {@code radiusKm}. */
    public double jarakQiblatSphericalRataRata(double gLon, double gLat, double radiusKm) {
        return (jarakQiblatSpherical(gLon, gLat) * radiusKm) / 6378.137;
    }

    /** Jarak ke Ka'bah (km) dengan koreksi elipsoid (metode Andoyer–Lambert). */
    public double jarakQiblatEllipsoid(double gLon, double gLat) {
        double pi2 = 3.14159265358979;

        double gLatK = 21.0 + 25.0 / 60.0 + 21.02 / 3600.0;
        double gLonK = 39.0 + 49.0 / 60.0 + 34.27 / 3600.0;

        double u = (gLatK + gLat) / 2.0;
        double g = (gLatK - gLat) / 2.0;
        double j = (gLonK - gLon) / 2.0;

        double m = Math.pow(Math.sin(mf.rad(g)), 2.0) * Math.pow(Math.cos(mf.rad(j)), 2.0)
                + Math.pow(Math.cos(mf.rad(u)), 2.0) * Math.pow(Math.sin(mf.rad(j)), 2.0);

        double n = Math.pow(Math.cos(mf.rad(g)), 2.0) * Math.pow(Math.cos(mf.rad(j)), 2.0)
                + Math.pow(Math.sin(mf.rad(u)), 2.0) * Math.pow(Math.sin(mf.rad(j)), 2.0);

        double w = Math.atan(Math.sqrt(m / n));
        double p = Math.sqrt(m * n) / w;

        double d = mf.deg((2 * w * 6378.137) / (180.0 / pi2));

        double e1 = (3 * p - 1) / (2 * n);
        double e2 = (3 * p + 1) / (2 * m);

        double f = 1 / 298.25722;

        double s = d
                * (1
                + f * e1 * Math.pow(Math.sin(mf.rad(u)), 2.0) * Math.pow(Math.cos(mf.rad(g)), 2.0)
                - f * e2 * Math.pow(Math.cos(mf.rad(u)), 2.0) * Math.pow(Math.sin(mf.rad(g)), 2.0));

        return s;
    }

    /**
     * Jam (desimal, waktu lokal) saat bayangan benda tegak searah kiblat. {@code azQiblat}: {@code spherical}
     * (default) | {@code ellipsoid} | {@code vincenty}. {@code opt}: 1 atau 2 (dua solusi). {@code null} bila tidak
     * terjadi pada hari itu atau {@code opt} tidak valid.
     */
    public Double bayanganQiblatHarian(double gLon, double gLat, int tglM, int blnM, int thnM, double tmZn,
            String azQiblat, int opt) {
        double jd;
        double jde;
        double dm;
        double e;
        double azQ;
        double b;
        double p;
        double ca;
        double bq;

        bq = 12.0;

        for (int i = 1; i <= 3; i++) {
            jd = julianDay.kmjd(tglM, blnM, thnM, bq, tmZn);
            jde = jd + dynamicalTime.deltaT(jd) / 86400.0;
            dm = sn.sunGeocentricDeclination(jde, 0.0);
            e = sn.equationOfTime(jde, 0.0);

            // Pilih metode azimut kiblat
            switch (azQiblat.toLowerCase(Locale.ROOT)) {
                case "ellipsoid":
                    azQ = arahQiblaWithEllipsoidCorrection(gLon, gLat);
                    break;
                case "vincenty":
                    azQ = arahQiblaVincenty(gLon, gLat, "PtoQ");
                    break;
                default: // spherical
                    azQ = arahQiblatSpherical(gLon, gLat);
                    break;
            }

            b = 90 - gLat;

            p = mf.deg(Math.atan(1 / (Math.cos(mf.rad(b)) * Math.tan(mf.rad(azQ)))));

            // Guard: argumen acos harus dalam range [-1, 1]
            double cosArg = Math.tan(mf.rad(dm)) * Math.tan(mf.rad(b)) * Math.cos(mf.rad(p));

            // CATATAN: cosArg NaN lolos guard ini (perbandingan NaN selalu false) sehingga hasil bisa NaN — sama
            // dengan Dart.
            if (cosArg < -1.0 || cosArg > 1.0) {
                return null;
            }

            ca = mf.deg(Math.acos(cosArg));

            switch (opt) {
                case 1:
                    bq = mf.mod(-(p - ca) / 15 + (12 - e) + (tmZn * 15 - gLon) / 15, 24.0);
                    break;
                case 2:
                    bq = mf.mod(-(p + ca) / 15 + (12 - e) + (tmZn * 15 - gLon) / 15, 24.0);
                    break;
                default:
                    return null;
            }
        }

        return mf.mod(bq, 24.0);
    }

    /**
     * Rashdul kiblat Matahari (Matahari di atas Ka'bah) pada tahun {@code thnM}. {@code opt} 1 = peristiwa pertama
     * dalam setahun; 2 = peristiwa terakhir (lanjut ke bulan berikutnya setelah ditemukan).
     */
    public QiblaEventResult rashdulQiblat(int thnM, double tmZn, int opt) {
        double gLatK = 21.0 + 25.0 / 60.0 + 21.02 / 3600.0;
        double gLonK = 39.0 + 49.0 / 60.0 + 34.27 / 3600.0;
        double tmZnK = 3.0;

        double trs1 = 12.0;
        double trs2 = 12.0;
        double trs3 = 12.0;
        double jdResult = 0.0;

        bulanLoop:
        for (int n = 1; n <= 12; n++) {
            for (int i = 1; i <= 31; i++) {
                for (int z = 1; z <= 3; z++) {
                    double jd01 = julianDay.kmjd(i, n, thnM, trs1, tmZnK);
                    double jde1 = jd01 + dynamicalTime.deltaT(jd01) / 86400.0;
                    double eoT1 = sn.equationOfTime(jde1, 0.0);
                    trs1 = 12 - eoT1 - (gLonK - tmZnK * 15) / 15;

                    double jd02 = julianDay.kmjd(i + 1, n, thnM, trs2, tmZnK);
                    double jde2 = jd02 + dynamicalTime.deltaT(jd02) / 86400.0;
                    double eoT2 = sn.equationOfTime(jde2, 0.0);
                    trs2 = 12 - eoT2 - (gLonK - tmZnK * 15) / 15;

                    double jd03 = julianDay.kmjd(i + 2, n, thnM, trs3, tmZnK);
                    double jde3 = jd03 + dynamicalTime.deltaT(jd03) / 86400.0;
                    double eoT3 = sn.equationOfTime(jde3, 0.0);
                    trs3 = 12 - eoT3 - (gLonK - tmZnK * 15) / 15;
                }

                double jd1 = julianDay.kmjd(i, n, thnM, trs1, tmZnK);
                double jd2 = julianDay.kmjd(i + 1, n, thnM, trs2, tmZnK);
                double jd3 = julianDay.kmjd(i + 2, n, thnM, trs3, tmZnK);

                double dS01 = sn.sunGeocentricDeclination(jd1 + dynamicalTime.deltaT(jd1) / 86400.0, 0.0);
                double dS02 = sn.sunGeocentricDeclination(jd2 + dynamicalTime.deltaT(jd2) / 86400.0, 0.0);
                double dS03 = sn.sunGeocentricDeclination(jd3 + dynamicalTime.deltaT(jd3) / 86400.0, 0.0);

                double dlt1 = Math.abs(gLatK - dS01);
                double dlt2 = Math.abs(gLatK - dS02);
                double dlt3 = Math.abs(gLatK - dS03);

                if (dlt1 > dlt2 && dlt2 < dlt3) {
                    jdResult = jd2;

                    if (opt == 1) {
                        break bulanLoop;
                    } else if (opt == 2) {
                        continue bulanLoop;
                    }
                }
            }
        }

        // CATATAN: deklinasi dihitung dengan JD (UT) tanpa ΔT, berbeda dengan pencarian di atas — sama dengan Dart.
        double dm = sn.sunGeocentricDeclination(jdResult, 0.0);
        double h = 90.0 - Math.abs(gLatK - dm);
        double jamDes = Dart.parseFloat(julianDay.jdkm(jdResult, tmZn, "JAM DES"));

        return new QiblaEventResult(jdResult, jamDes, h, dm);
    }

    /**
     * Matahari di titik antipoda Ka'bah (bayangan membelakangi kiblat) pada tahun {@code thnM}. {@code opt} sama
     * dengan {@link #rashdulQiblat}.
     */
    public QiblaEventResult antipodaKabah(int thnM, double tmZn, int opt) {
        double gLatK = -(21.0 + 25.0 / 60.0 + 21.02 / 3600.0);
        double gLonK = 39.0 + 49.0 / 60.0 + 34.27 / 3600.0;
        double tmZnK = 3.0;

        double trs1 = 24.0;
        double trs2 = 24.0;
        double trs3 = 24.0;
        double jdResult = 0.0;

        bulanLoop:
        for (int n = 1; n <= 12; n++) {
            for (int i = 1; i <= 31; i++) {
                // Iterasi koreksi waktu transit
                for (int z = 1; z <= 3; z++) {
                    double jd01 = julianDay.kmjd(i, n, thnM, trs1, tmZnK);
                    double jde1 = jd01 + dynamicalTime.deltaT(jd01) / 86400.0;
                    double eoT1 = sn.equationOfTime(jde1, 0.0);
                    trs1 = 24 - eoT1 - (gLonK - tmZnK * 15) / 15;

                    double jd02 = julianDay.kmjd(i + 1, n, thnM, trs2, tmZnK);
                    double jde2 = jd02 + dynamicalTime.deltaT(jd02) / 86400.0;
                    double eoT2 = sn.equationOfTime(jde2, 0.0);
                    trs2 = 24 - eoT2 - (gLonK - tmZnK * 15) / 15;

                    double jd03 = julianDay.kmjd(i + 2, n, thnM, trs3, tmZnK);
                    double jde3 = jd03 + dynamicalTime.deltaT(jd03) / 86400.0;
                    double eoT3 = sn.equationOfTime(jde3, 0.0);
                    trs3 = 24 - eoT3 - (gLonK - tmZnK * 15) / 15;
                }

                double jd1 = julianDay.kmjd(i, n, thnM, trs1, tmZnK);
                double jd2 = julianDay.kmjd(i + 1, n, thnM, trs2, tmZnK);
                double jd3 = julianDay.kmjd(i + 2, n, thnM, trs3, tmZnK);

                double dS01 = sn.sunGeocentricDeclination(jd1 + dynamicalTime.deltaT(jd1) / 86400.0, 0.0);
                double dS02 = sn.sunGeocentricDeclination(jd2 + dynamicalTime.deltaT(jd2) / 86400.0, 0.0);
                double dS03 = sn.sunGeocentricDeclination(jd3 + dynamicalTime.deltaT(jd3) / 86400.0, 0.0);

                double dlt1 = Math.abs(gLatK - dS01);
                double dlt2 = Math.abs(gLatK - dS02);
                double dlt3 = Math.abs(gLatK - dS03);

                // Cari minimum lokal (event sebenarnya)
                if (dlt1 > dlt2 && dlt2 < dlt3) {
                    jdResult = jd2;

                    if (opt == 1) {
                        break bulanLoop;
                    } else if (opt == 2) {
                        continue bulanLoop;
                    }
                }
            }
        }

        double dm = sn.sunGeocentricDeclination(jdResult, 0.0);
        double h = -(90.0 - Math.abs(gLatK - dm));
        double jamDes = Dart.parseFloat(julianDay.jdkm(jdResult, tmZn, "JAM DES"));

        return new QiblaEventResult(jdResult, jamDes, h, dm);
    }

    /**
     * Rashdul kiblat Bulan sepanjang tahun {@code tahun}: hari-hari ketika deklinasi Bulan saat transit di Makkah
     * berselisih ≤ 0,5° dari lintang Ka'bah. Identik dengan Dart: {@code jdTransit} kurang 0,5 hari, sehingga waktu
     * dan deklinasi diambil 12 jam terlalu awal (sudut waktu Bulan di Makkah ±180°, kulminasi bawah). Lihat
     * {@link #rashdulQiblatBulan(int, double, boolean)} untuk versi koreksi.
     */
    public List<QiblaEventResult> rashdulQiblatBulan(int tahun, double tmZn) {
        return rashdulQiblatBulan(tahun, tmZn, false);
    }

    /**
     * Rashdul kiblat Bulan: Bulan berkulminasi di Makkah dengan deklinasi ≤ 0,5° dari lintang Ka'bah.
     * {@code koreksi} = {@code false}: identik dengan Dart (kulminasi bawah). {@code true}: mencari kulminasi atas
     * langsung dari sudut waktu Bulan (iterasi Newton), satu kejadian per kulminasi dalam tahun itu.
     */
    public List<QiblaEventResult> rashdulQiblatBulan(int tahun, double tmZn, boolean koreksi) {
        if (koreksi) {
            return rashdulQiblatBulanKoreksi(tahun, tmZn);
        }
        double latK = 21.0 + 25.0 / 60.0 + 21.02 / 3600.0;
        double lonK = 39.0 + 49.0 / 60.0 + 34.27 / 3600.0;
        double tzK = 3.0;

        List<QiblaEventResult> results = new ArrayList<>();

        // CATATAN: selalu 366 hari (tahun non-kabisat ikut 1 Jan tahun berikutnya) — sama dengan Dart.
        for (int i = 1; i <= 366; i++) {
            double jd = julianDay.kmjd(i, 1, tahun, 0, tzK);

            double jde = jd + dynamicalTime.deltaT(jd) / 86400.0;

            // HARUS dari JDE (sesuai VB)
            int tgl = Integer.parseInt(julianDay.jdkm(jde, 0, "TGLM"));
            int bln = Integer.parseInt(julianDay.jdkm(jde, 0, "BLNM"));
            int thn = Integer.parseInt(julianDay.jdkm(jde, 0, "THNM"));

            // TRANSIT
            double trs = mn.moonTransitRiseSet(tgl, bln, thn, lonK, latK, 10, tzK, "TRANSIT", 3);

            double jdTransit = Math.floor(jd) + 0.5 - 0.5 + (trs - tzK) / 24.0;

            // PENTING: DeltaT pakai jd (bukan jdTransit)
            double dm = mn.moonGeocentricDeclination(jdTransit + dynamicalTime.deltaT(jd) / 86400.0, 0.0);

            double selisih = Math.abs(dm - latK);

            // FILTER seperti VB
            if (selisih <= 0.5) {
                double tinggi = 90.0 - selisih;

                double jamDes = Dart.parseFloat(julianDay.jdkm(jdTransit, tmZn, "JAM DES"));

                results.add(new QiblaEventResult(jdTransit, jamDes, tinggi, dm));
            }
        }

        return results;
    }

    private static double wrap180(double v) {
        return ((((v + 180) % 360) + 360) % 360) - 180;
    }

    /** Kulminasi atas Bulan di Makkah sepanjang {@code tahun} (UT) yang deklinasinya ≤ 0,5° dari lintang Ka'bah. */
    private List<QiblaEventResult> rashdulQiblatBulanKoreksi(int tahun, double tmZn) {
        double latK = 21.0 + 25.0 / 60.0 + 21.02 / 3600.0;
        double lonK = 39.0 + 49.0 / 60.0 + 34.27 / 3600.0;
        double lhaRate = 347.81; // laju rata-rata sudut waktu Bulan (°/hari)

        double start = julianDay.kmjd(1, 1, tahun, 0, 0);
        double end = julianDay.kmjd(1, 1, tahun + 1, 0, 0);
        List<QiblaEventResult> results = new ArrayList<>();
        // Langkah 1 hari < 1 hari Bulan (24j 50m), jadi tidak ada kulminasi yang terlewat; duplikat dibuang.
        for (double jd0 = start; jd0 < end; jd0 += 1) {
            double jd = jd0 - lhaBulanKabah(jd0, lonK) / lhaRate;
            for (int i = 0; i < 4; i++) {
                jd -= lhaBulanKabah(jd, lonK) / lhaRate;
            }
            if (jd < start || jd >= end || adaDuplikat(results, jd)) {
                continue;
            }
            double dm = mn.moonGeocentricDeclination(jd, dynamicalTime.deltaT(jd));
            double selisih = Math.abs(dm - latK);
            if (selisih <= 0.5) {
                double jamDes = Dart.parseFloat(julianDay.jdkm(jd, tmZn, "JAM DES"));
                results.add(new QiblaEventResult(jd, jamDes, 90.0 - selisih, dm));
            }
        }
        results.sort((a, b) -> Double.compare(a.jd(), b.jd()));
        return results;
    }

    private double lhaBulanKabah(double jd, double lonK) {
        return wrap180(mn.moonGeocentricGreenwichHourAngle(jd, dynamicalTime.deltaT(jd)) + lonK);
    }

    private static boolean adaDuplikat(List<QiblaEventResult> results, double jd) {
        for (QiblaEventResult e : results) {
            if (Math.abs(e.jd() - jd) < 0.5) {
                return true;
            }
        }
        return false;
    }
}
