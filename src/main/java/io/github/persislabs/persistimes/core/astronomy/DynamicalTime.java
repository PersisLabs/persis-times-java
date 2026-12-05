package io.github.persislabs.persistimes.core.astronomy;

import java.util.Objects;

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
/** Port {@code DynamicalTime} (persis_times/lib/src/core/astronomy/dynamical_time.dart). */
public class DynamicalTime {

    private static volatile DeltaTModel activeModel = DeltaTModel.PERSIS;

    /**
     * Pilih model ΔT untuk seluruh library (dipakai juga di dalam kalender, hisab, dan gerhana). Bawaan
     * {@link DeltaTModel#PERSIS} = identik dengan aplikasi PERSIS TIMES. {@link DeltaTModel#KOREKSI} = koefisien NASA
     * yang benar + IERS. Pengaturan ini global (statis) untuk seluruh JVM.
     */
    public static void setModel(DeltaTModel model) {
        activeModel = Objects.requireNonNull(model, "model");
    }

    /** Model ΔT yang sedang aktif. */
    public static DeltaTModel model() {
        return activeModel;
    }

    /** ΔT (detik) dengan koreksi percepatan pasang-surut di luar 1955–2005. */
    public double deltaT(double jd) {
        if (activeModel == DeltaTModel.KOREKSI) {
            return deltaTKoreksi(jd, true);
        }
        double[] p = deltaTPolynomial(jd);
        double dY = p[0];
        double dltT = p[1];
        if (dY < 1955 || dY > 2005) {
            double diff = dY - 1955;
            return dltT + -0.000012932 * (diff * diff);
        }
        return dltT;
    }

    /** ΔT (detik) tanpa koreksi percepatan pasang-surut. */
    public double deltaT2(double jd) {
        if (activeModel == DeltaTModel.KOREKSI) {
            return deltaTKoreksi(jd, false);
        }
        return deltaTPolynomial(jd)[1];
    }

    /** ΔT (detik) model {@link DeltaTModel#KOREKSI}, tanpa mengubah model aktif. */
    public double deltaTKoreksi(double jd) {
        return deltaTKoreksi(jd, true);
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

    /** Polinom ΔT Espenak–Meeus (NASA) tanpa koreksi percepatan pasang-surut: {@code [dY, dltT]}. */
    private static double[] deltaTPolynomial(double jd) {
        JulianDay julianDay = new JulianDay();
        double thnM = Integer.parseInt(julianDay.jdkm(jd, 0.0, "ThnM"));
        double blnM = Integer.parseInt(julianDay.jdkm(jd, 0.0, "BlnM"));
        double dY = thnM + (blnM - 0.5) / 12;

        double ku;
        double dltT = 0.0;

        if (dY <= -500) {
            ku = (dY - 1820) / 100;
            dltT = -20 + 32 * (ku * ku);
        } else if (dY > -500 && dY <= 500) {
            ku = dY / 100;
            double ku2 = ku * ku;
            double ku3 = ku2 * ku;
            double ku4 = ku3 * ku;
            double ku5 = ku4 * ku;
            double ku6 = ku5 * ku;
            dltT =
                10583.6 -
                1014.41 * ku +
                33.78311 * ku2 -
                5.952053 * ku3 -
                0.1798452 * ku4 +
                0.022174192 * ku5 +
                0.0090316521 * ku6;
        } else if (dY > 500 && dY <= 1600) {
            ku = (dY - 1000) / 100;
            double ku2 = ku * ku;
            double ku3 = ku2 * ku;
            double ku4 = ku3 * ku;
            double ku5 = ku4 * ku;
            double ku6 = ku5 * ku;
            dltT =
                1574.2 -
                556.01 * ku +
                71.23472 * ku2 +
                0.319781 * ku3 -
                0.8503463 * ku4 -
                0.005050998 * ku5 +
                0.0083572073 * ku6;
        } else if (dY > 1600 && dY <= 1700) {
            ku = (dY - 1600) / 100;
            double ku2 = ku * ku;
            double ku3 = ku2 * ku;
            dltT = 120 - 98.08 * ku - 153.2 * ku2 + ku3 / 0.007129;
        } else if (dY > 1700 && dY <= 1800) {
            ku = (dY - 1700) / 100;
            double ku2 = ku * ku;
            double ku3 = ku2 * ku;
            double ku4 = ku3 * ku;
            dltT = 8.83 + 16.03 * ku - 59.285 * ku2 + 133.36 * ku3 - ku4 / 0.01174;
        } else if (dY > 1800 && dY <= 1860) {
            ku = (dY - 1800) / 100;
            double ku2 = ku * ku;
            double ku3 = ku2 * ku;
            double ku4 = ku3 * ku;
            double ku5 = ku4 * ku;
            double ku6 = ku5 * ku;
            double ku7 = ku6 * ku;
            dltT =
                13.72 -
                33.2447 * ku +
                68.612 * ku2 +
                4111.6 * ku3 -
                37436 * ku4 +
                121272 * ku5 -
                1699000 * ku6 +
                87500 * ku7;
        } else if (dY > 1860 && dY <= 1900) {
            ku = (dY - 1860) / 100;
            double ku2 = ku * ku;
            double ku3 = ku2 * ku;
            double ku4 = ku3 * ku;
            double ku5 = ku4 * ku;
            dltT = 7.62 + 57.37 * ku - 2517.54 * ku2 + 16806.68 * ku3 - 44736.24 * ku4 + ku5 / 0.00000233174;
        } else if (dY > 1900 && dY <= 1920) {
            ku = (dY - 1900) / 100;
            double ku2 = ku * ku;
            double ku3 = ku2 * ku;
            dltT = -2.79 + 149.4119 * ku - 598.939 * ku2 + 6196.6 * ku3;
        } else if (dY > 1920 && dY <= 1941) {
            ku = (dY - 1920) / 100;
            double ku2 = ku * ku;
            double ku3 = ku2 * ku;
            dltT = 21.2 + 84.493 * ku - 761.0 * ku2 + 2093.6 * ku3;
        } else if (dY > 1941 && dY <= 1961) {
            ku = (dY - 1950) / 100;
            double ku2 = ku * ku;
            double ku3 = ku2 * ku;
            dltT = 29.07 + 40.7 * ku - ku2 / 0.0233 + ku3 / 0.002547;
        } else if (dY > 1961 && dY <= 1986) {
            ku = (dY - 1975) / 100;
            double ku2 = ku * ku;
            double ku3 = ku2 * ku;
            dltT = 45.45 + 106.7 * ku - ku2 / 0.026 - ku3 / 0.000718;
        } else if (dY > 1986 && dY <= 2005) {
            ku = (dY - 2000) / 100;
            double ku2 = ku * ku;
            double ku3 = ku2 * ku;
            double ku4 = ku3 * ku;
            double ku5 = ku4 * ku;
            dltT = 63.86 + 33.45 * ku - 603.74 * ku2 + 1727.5 * ku3 + 65181.4 * ku4 + 237359.9 * ku5;
        } else if (dY > 2005 && dY <= 2015) {
            ku = dY - 2005;
            dltT = 64.69 + 0.293 * ku;
        } else if (dY > 2015 && dY <= 3000) {
            ku = dY - 2015;
            double ku2 = ku * ku;
            dltT = 67.62 + 0.3645 * ku + 0.0039755 * ku2;
        } else {
            dltT = 0.0;
        }

        return new double[] {dY, dltT};
    }

    /**
     * Polinom Espenak–Meeus (NASA, https://eclipse.gsfc.nasa.gov/SEhelp/deltatpoly2004.html) dengan koefisien benar:
     * {@code [dY, dltT]}. Versi Dart salah ketik di 1800–1860 (suku t⁶ ×10), 1860–1900 (suku t⁵ ×10), 1900–1920
     * (suku t⁴ hilang), dan 1986–2005 (suku t⁴ ×10). Akibatnya ΔT 1800–1860 bernilai hingga −70.000 detik, sehingga
     * awal bulan Hijriah 1246–1276 H bergeser. Di luar 1600–2005 nilainya sama dengan versi Dart.
     */
    private static double[] deltaTPolynomialKoreksi(double jd) {
        double[] base = deltaTPolynomial(jd);
        double dY = base[0];
        double dltT = base[1];
        if (dY > 1800 && dY <= 1860) {
            double t = dY - 1800;
            dltT =
                13.72
                - 0.332447 * t
                + 0.0068612 * Math.pow(t, 2)
                + 0.0041116 * Math.pow(t, 3)
                - 0.00037436 * Math.pow(t, 4)
                + 0.0000121272 * Math.pow(t, 5)
                - 0.0000001699 * Math.pow(t, 6)
                + 0.000000000875 * Math.pow(t, 7);
        } else if (dY > 1860 && dY <= 1900) {
            double t = dY - 1860;
            dltT = 7.62 + 0.5737 * t - 0.251754 * Math.pow(t, 2) + 0.01680668 * Math.pow(t, 3)
                - 0.0004473624 * Math.pow(t, 4) + Math.pow(t, 5) / 233174;
        } else if (dY > 1900 && dY <= 1920) {
            double t = dY - 1900;
            dltT = -2.79 + 1.494119 * t - 0.0598939 * Math.pow(t, 2) + 0.0061966 * Math.pow(t, 3)
                - 0.000197 * Math.pow(t, 4);
        } else if (dY > 1986 && dY <= 2005) {
            double t = dY - 2000;
            dltT = 63.86 + 0.3345 * t - 0.060374 * Math.pow(t, 2) + 0.0017275 * Math.pow(t, 3)
                + 0.000651814 * Math.pow(t, 4) + 0.00002373599 * Math.pow(t, 5);
        }
        return new double[] {dY, dltT};
    }

    /** ΔT (detik) awal tahun 1973–2027 dari IERS/USNO (2027: prediksi IERS Bulletin A). */
    private static final int IERS_FIRST = 1973;
    private static final double[] IERS_TABLE = {
        43.37, 44.49, 45.48, 46.46, 47.52, 48.53, 49.59, 50.54, 51.38, 52.17, 52.96, 53.79, 54.34, 54.87, 55.32,
        55.82, 56.3, 56.86, 57.57, 58.31, 59.12, 59.98, 60.78, 61.63, 62.29, 62.97, 63.47, 63.83, 64.09, 64.3, 64.47,
        64.57, 64.69, 64.85, 65.15, 65.46, 65.78, 66.07, 66.32, 66.6, 66.91, 67.28, 67.64, 68.1, 68.59, 68.97, 69.22,
        69.36, 69.36, 69.29, 69.2, 69.18, 69.2, 69.2, 69.2,
    };
    private static final int IERS_LAST = IERS_FIRST + IERS_TABLE.length - 1;
    /** Setelah tabel, selisih terhadap polinomial diperkecil bertahap sampai tahun ini agar tidak melompat. */
    private static final int IERS_BLEND_END = 2050;

    private static double iers(double dY) {
        int i = (int) Math.min(Math.floor(dY - IERS_FIRST), IERS_TABLE.length - 2);
        double f = dY - IERS_FIRST - i;
        return IERS_TABLE[i] + (IERS_TABLE[i + 1] - IERS_TABLE[i]) * f;
    }

    /** Koreksi percepatan pasang-surut yang dipakai {@code deltaT} di luar 1955–2005. */
    private static double tidal(double dY) {
        if (dY < 1955 || dY > 2005) {
            double diff = dY - 1955;
            return -0.000012932 * (diff * diff);
        }
        return 0;
    }

    /** ΔT model koreksi; {@code withTidal} = sertakan koreksi pasang-surut (seperti {@code deltaT}). */
    private static double deltaTKoreksi(double jd, boolean withTidal) {
        double[] p = deltaTPolynomialKoreksi(jd);
        double dY = p[0];
        double dltT = p[1];
        if (dY >= IERS_FIRST && dY <= IERS_LAST) {
            return iers(dY);
        }
        double model = dltT + (withTidal ? tidal(dY) : 0);
        if (dY > IERS_LAST && dY < IERS_BLEND_END) {
            double modelAtLast = 67.62 + 0.3645 * (IERS_LAST - 2015) + 0.0039755 * Math.pow(IERS_LAST - 2015, 2)
                + (withTidal ? tidal(IERS_LAST) : 0);
            double gap = IERS_TABLE[IERS_TABLE.length - 1] - modelAtLast;
            return model + gap * (1 - (dY - IERS_LAST) / (IERS_BLEND_END - IERS_LAST));
        }
        return model;
    }
}
