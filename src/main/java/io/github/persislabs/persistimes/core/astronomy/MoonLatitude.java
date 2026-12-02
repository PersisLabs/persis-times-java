package io.github.persislabs.persistimes.core.astronomy;

import io.github.persislabs.persistimes.core.DataStore;
import io.github.persislabs.persistimes.core.math.MathFunction;
import java.util.Objects;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 03.55
 */
/**
 * Port {@code MoonLatitude} (persis_times/lib/src/core/astronomy/moon_latitude.dart).
 * Lintang geosentrik Bulan ELPMPP02.
 */
public class MoonLatitude {
    public final JulianDay julianDay = new JulianDay();
    private static final double[][] B001 = DataStore.table("MoonDataB001", "elpMpp02MtB0");
    private static final double[][] B002 = DataStore.table("MoonDataB002", "elpMpp02MtB0");
    private static final double[][] B003 = DataStore.table("MoonDataB003", "elpMpp02MtB0");
    private static final double[][] B004 = DataStore.table("MoonDataB004", "elpMpp02MtB0");
    private static final double[][] B005 = DataStore.table("MoonDataB005", "elpMpp02MtB0");
    private static final double[][] B006 = DataStore.table("MoonDataB006", "elpMpp02MtB0");
    private static final double[][] B007 = DataStore.table("MoonDataB007", "elpMpp02MtB0");
    private static final double[][] B008 = DataStore.table("MoonDataB008", "elpMpp02MtB0");

    private static final double[][] B101 = DataStore.table("MoonDataB101", "elpMpp02MtB1");
    private static final double[][] B201 = DataStore.table("MoonDataB201", "elpMpp02MtB2");

    public final MathFunction mf = new MathFunction();
    public final JulianDay jd = new JulianDay();

    // ═══════════════════════════════════════════════════════════════
    // ── CACHE ─────────────────────────────────────────────────────
    // Key cache: (jde, opt) — sama seperti MoonLongitude, karena
    // "Appa" vs "True" mengubah hasil akhir (ada/tidaknya term abr).
    // ═══════════════════════════════════════════════════════════════
    private double cacheJde = Double.NaN;
    private String cacheOpt = null;
    private Double cacheResult = null;

    public double moonGeocentricLatitude(double jd, double deltaT, String opt) {
        double jde = jd + deltaT / 86400.0;

        // ✅ Cek cache: jde DAN opt harus sama
        if (this.cacheJde == jde && Objects.equals(this.cacheOpt, opt) && this.cacheResult != null) {
            return this.cacheResult;
        }

        // waktu Julian Century
        double t = this.julianDay.jc(jde);
        double t1 = Math.pow(t, 1.0);
        double t2 = Math.pow(t, 2.0);
        double t3 = Math.pow(t, 3.0);
        double t4 = Math.pow(t, 4.0);

        double b001sum = 0.0;
        for (int aa = 0; aa < 1000; aa++) {
            b001sum +=
                    B001[aa][0] *
                    Math.sin(
                        B001[aa][1] +
                                B001[aa][2] * t1 +
                                B001[aa][3] * t2 +
                                B001[aa][4] * t3 +
                                B001[aa][5] * t4
                    );
        }

        double b002sum = 0.0;
        for (int bb = 0; bb < 1000; bb++) {
            b002sum +=
                    B002[bb][0] *
                    Math.sin(
                        B002[bb][1] +
                                B002[bb][2] * t1 +
                                B002[bb][3] * t2 +
                                B002[bb][4] * t3 +
                                B002[bb][5] * t4
                    );
        }

        double b003sum = 0.0;
        for (int cc = 0; cc < 1000; cc++) {
            b003sum +=
                    B003[cc][0] *
                    Math.sin(
                        B003[cc][1] +
                                B003[cc][2] * t1 +
                                B003[cc][3] * t2 +
                                B003[cc][4] * t3 +
                                B003[cc][5] * t4
                    );
        }

        double b004sum = 0.0;
        for (int dd = 0; dd < 1000; dd++) {
            b004sum +=
                    B004[dd][0] *
                    Math.sin(
                        B004[dd][1] +
                                B004[dd][2] * t1 +
                                B004[dd][3] * t2 +
                                B004[dd][4] * t3 +
                                B004[dd][5] * t4
                    );
        }

        double b005sum = 0.0;
        for (int ee = 0; ee < 1000; ee++) {
            b005sum +=
                    B005[ee][0] *
                    Math.sin(
                        B005[ee][1] +
                                B005[ee][2] * t1 +
                                B005[ee][3] * t2 +
                                B005[ee][4] * t3 +
                                B005[ee][5] * t4
                    );
        }

        double b006sum = 0.0;
        for (int ff = 0; ff < 1000; ff++) {
            b006sum +=
                    B006[ff][0] *
                    Math.sin(
                        B006[ff][1] +
                                B006[ff][2] * t1 +
                                B006[ff][3] * t2 +
                                B006[ff][4] * t3 +
                                B006[ff][5] * t4
                    );
        }

        double b007sum = 0.0;
        for (int gg = 0; gg < 1000; gg++) {
            b007sum +=
                    B007[gg][0] *
                    Math.sin(
                        B007[gg][1] +
                                B007[gg][2] * t1 +
                                B007[gg][3] * t2 +
                                B007[gg][4] * t3 +
                                B007[gg][5] * t4
                    );
        }

        double b008sum = 0.0;
        for (int hh = 0; hh < 380; hh++) {
            b008sum +=
                    B008[hh][0] *
                    Math.sin(
                        B008[hh][1] +
                                B008[hh][2] * t1 +
                                B008[hh][3] * t2 +
                                B008[hh][4] * t3 +
                                B008[hh][5] * t4
                    );
        }

        double b101sum = 0.0;
        for (int ii = 0; ii < 516; ii++) {
            b101sum +=
                    B101[ii][0] *
                    Math.sin(
                        B101[ii][1] +
                                B101[ii][2] * t1 +
                                B101[ii][3] * t2 +
                                B101[ii][4] * t3 +
                                B101[ii][5] * t4
                    );
        }

        double b201sum = 0.0;
        for (int jj = 0; jj < 52; jj++) {
            b201sum +=
                    B201[jj][0] *
                    Math.sin(
                        B201[jj][1] +
                                B201[jj][2] * t1 +
                                B201[jj][3] * t2 +
                                B201[jj][4] * t3 +
                                B201[jj][5] * t4
                    );
        }

        double b0 =
                b001sum +
                b002sum +
                b003sum +
                b004sum +
                b005sum +
                b006sum +
                b007sum +
                b008sum;
        double b1 = b101sum;
        double b2 = b201sum;

        double b = b0 + b1 * t1 + b2 * t2;

        double abr = -0.00001754 * Math.sin(this.mf.rad(183.3 + 483202.0 * t));

        double moonLat = b / 3600.0 + abr;

        double result;
        switch (opt) {
            case "Appa":
                result = moonLat;
                break;
            case "True":
                result = b / 3600.0;
                break;
            default:
                result = moonLat;
        }

        // ✅ Simpan ke cache sebelum return
        this.cacheJde = jde;
        this.cacheOpt = opt;
        this.cacheResult = result;
        return result;
    }
}
