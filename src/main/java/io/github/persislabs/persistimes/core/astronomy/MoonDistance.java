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
 * Port {@code MoonDistance} (persis_times/lib/src/core/astronomy/moon_distance.dart).
 * Jarak geosentrik Bulan ELPMPP02.
 */
public class MoonDistance {
    private static final double[][] R001 = DataStore.table("MoonDataR001", "elpMpp02MtR0");
    private static final double[][] R002 = DataStore.table("MoonDataR002", "elpMpp02MtR0");
    private static final double[][] R003 = DataStore.table("MoonDataR003", "elpMpp02MtR0");
    private static final double[][] R004 = DataStore.table("MoonDataR004", "elpMpp02MtR0");
    private static final double[][] R005 = DataStore.table("MoonDataR005", "elpMpp02MtR0");
    private static final double[][] R006 = DataStore.table("MoonDataR006", "elpMpp02MtR0");
    private static final double[][] R007 = DataStore.table("MoonDataR007", "elpMpp02MtR0");
    private static final double[][] R008 = DataStore.table("MoonDataR008", "elpMpp02MtR0");
    private static final double[][] R009 = DataStore.table("MoonDataR009", "elpMpp02MtR0");
    private static final double[][] R010 = DataStore.table("MoonDataR010", "elpMpp02MtR0");
    private static final double[][] R011 = DataStore.table("MoonDataR011", "elpMpp02MtR0");
    private static final double[][] R012 = DataStore.table("MoonDataR012", "elpMpp02MtR0");
    private static final double[][] R013 = DataStore.table("MoonDataR013", "elpMpp02MtR0");

    private static final double[][] R101 = DataStore.table("MoonDataR101", "elpMpp02MtR1");
    private static final double[][] R201 = DataStore.table("MoonDataR201", "elpMpp02MtR2");
    private static final double[][] R301 = DataStore.table("MoonDataR301", "elpMpp02MtR3");

    public final MathFunction mf = new MathFunction();
    public final JulianDay julianDay = new JulianDay();

    // ═══════════════════════════════════════════════════════════════
    // ── CACHE ─────────────────────────────────────────────────────
    // Key cache: (jde, opt) — opt menentukan satuan output (KM/AU/ER/
    // R0/R1/dst), tapi seluruh series (r0,r1,r2,r3,abr) dihitung dari
    // jde yang sama. Karena opt mengubah HASIL AKHIR (konversi satuan
    // berbeda untuk KM vs AU vs R0 dst), key tetap menyertakan opt
    // agar aman.
    // ═══════════════════════════════════════════════════════════════
    private double cacheJde = Double.NaN;
    private String cacheOpt = null;
    private Double cacheResult = null;

    public double moonGeocentricDistance(double jd, double deltaT, String opt) {
        double jde = jd + deltaT / 86400.0;

        // ✅ Cek cache: jde DAN opt harus sama
        if (this.cacheJde == jde && Objects.equals(this.cacheOpt, opt) && this.cacheResult != null) {
            return this.cacheResult;
        }

        double t = this.julianDay.jc(jde);
        double t1 = Math.pow(t, 1.0);
        double t2 = Math.pow(t, 2.0);
        double t3 = Math.pow(t, 3.0);
        double t4 = Math.pow(t, 4.0);

        double r001sum = 0.0;
        for (int i = 0; i < 1000; i++) {
            r001sum +=
                    R001[i][0] *
                    Math.sin(
                        R001[i][1] +
                                R001[i][2] * t1 +
                                R001[i][3] * t2 +
                                R001[i][4] * t3 +
                                R001[i][5] * t4
                    );
        }

        double r002sum = 0.0;
        for (int i = 0; i < 1000; i++) {
            r002sum +=
                    R002[i][0] *
                    Math.sin(
                        R002[i][1] +
                                R002[i][2] * t1 +
                                R002[i][3] * t2 +
                                R002[i][4] * t3 +
                                R002[i][5] * t4
                    );
        }

        double r003sum = 0.0;
        for (int i = 0; i < 1000; i++) {
            r003sum +=
                    R003[i][0] *
                    Math.sin(
                        R003[i][1] +
                                R003[i][2] * t1 +
                                R003[i][3] * t2 +
                                R003[i][4] * t3 +
                                R003[i][5] * t4
                    );
        }

        double r004sum = 0.0;
        for (int i = 0; i < 1000; i++) {
            r004sum +=
                    R004[i][0] *
                    Math.sin(
                        R004[i][1] +
                                R004[i][2] * t1 +
                                R004[i][3] * t2 +
                                R004[i][4] * t3 +
                                R004[i][5] * t4
                    );
        }

        double r005sum = 0.0;
        for (int i = 0; i < 1000; i++) {
            r005sum +=
                    R005[i][0] *
                    Math.sin(
                        R005[i][1] +
                                R005[i][2] * t1 +
                                R005[i][3] * t2 +
                                R005[i][4] * t3 +
                                R005[i][5] * t4
                    );
        }

        double r006sum = 0.0;
        for (int i = 0; i < 1000; i++) {
            r006sum +=
                    R006[i][0] *
                    Math.sin(
                        R006[i][1] +
                                R006[i][2] * t1 +
                                R006[i][3] * t2 +
                                R006[i][4] * t3 +
                                R006[i][5] * t4
                    );
        }

        double r007sum = 0.0;
        for (int i = 0; i < 1000; i++) {
            r007sum +=
                    R007[i][0] *
                    Math.sin(
                        R007[i][1] +
                                R007[i][2] * t1 +
                                R007[i][3] * t2 +
                                R007[i][4] * t3 +
                                R007[i][5] * t4
                    );
        }

        double r008sum = 0.0;
        for (int i = 0; i < 1000; i++) {
            r008sum +=
                    R008[i][0] *
                    Math.sin(
                        R008[i][1] +
                                R008[i][2] * t1 +
                                R008[i][3] * t2 +
                                R008[i][4] * t3 +
                                R008[i][5] * t4
                    );
        }

        double r009sum = 0.0;
        for (int i = 0; i < 1000; i++) {
            r009sum +=
                    R009[i][0] *
                    Math.sin(
                        R009[i][1] +
                                R009[i][2] * t1 +
                                R009[i][3] * t2 +
                                R009[i][4] * t3 +
                                R009[i][5] * t4
                    );
        }

        double r010sum = 0.0;
        for (int i = 0; i < 1000; i++) {
            r010sum +=
                    R010[i][0] *
                    Math.sin(
                        R010[i][1] +
                                R010[i][2] * t1 +
                                R010[i][3] * t2 +
                                R010[i][4] * t3 +
                                R010[i][5] * t4
                    );
        }

        double r011sum = 0.0;
        for (int i = 0; i < 1000; i++) {
            r011sum +=
                    R011[i][0] *
                    Math.sin(
                        R011[i][1] +
                                R011[i][2] * t1 +
                                R011[i][3] * t2 +
                                R011[i][4] * t3 +
                                R011[i][5] * t4
                    );
        }

        double r012sum = 0.0;
        for (int i = 0; i < 1000; i++) {
            r012sum +=
                    R012[i][0] *
                    Math.sin(
                        R012[i][1] +
                                R012[i][2] * t1 +
                                R012[i][3] * t2 +
                                R012[i][4] * t3 +
                                R012[i][5] * t4
                    );
        }

        double r013sum = 0.0;
        for (int i = 0; i < 819; i++) {
            r013sum +=
                    R013[i][0] *
                    Math.sin(
                        R013[i][1] +
                                R013[i][2] * t1 +
                                R013[i][3] * t2 +
                                R013[i][4] * t3 +
                                R013[i][5] * t4
                    );
        }

        double r101sum = 0.0;
        for (int i = 0; i < 1165; i++) {
            r101sum +=
                    R101[i][0] *
                    Math.sin(
                        R101[i][1] +
                                R101[i][2] * t1 +
                                R101[i][3] * t2 +
                                R101[i][4] * t3 +
                                R101[i][5] * t4
                    );
        }

        double r201sum = 0.0;
        for (int i = 0; i < 210; i++) {
            r201sum +=
                    R201[i][0] *
                    Math.sin(
                        R201[i][1] +
                                R201[i][2] * t1 +
                                R201[i][3] * t2 +
                                R201[i][4] * t3 +
                                R201[i][5] * t4
                    );
        }

        double r301sum = 0.0;
        for (int i = 0; i < 2; i++) {
            r301sum +=
                    R301[i][0] *
                    Math.sin(
                        R301[i][1] +
                                R301[i][2] * t1 +
                                R301[i][3] * t2 +
                                R301[i][4] * t3 +
                                R301[i][5] * t4
                    );
        }

        double r0 =
                r001sum +
                r002sum +
                r003sum +
                r004sum +
                r005sum +
                r006sum +
                r007sum +
                r008sum +
                r009sum +
                r010sum +
                r011sum +
                r012sum +
                r013sum;

        double r1 = r101sum;
        double r2 = r201sum;
        double r3 = r301sum;

        double rp = r0 + r1 * t1 + r2 * t2 + r3 * t3;
        double abr = 0.0708 * Math.cos(this.mf.rad(225.0 + 477198.9 * t));

        double r = r0 + r1 * t1 + r2 * t2 + r3 * t3 + abr;

        double rKM = r;
        double rAU = r / 149597870.7;
        double rER = r / 6371.0;

        double result;
        switch (opt) {
            case "R0":
                result = r0;
                break;
            case "R1":
                result = r1;
                break;
            case "R2":
                result = r2;
                break;
            case "R3":
                result = r3;
                break;
            case "Rp":
                result = rp;
                break;
            case "R":
                result = r;
                break;
            case "KM":
                result = rKM;
                break;
            case "AU":
                result = rAU;
                break;
            case "ER":
                result = rER;
                break;
            default:
                result = rKM;
        }

        // ✅ Simpan ke cache sebelum return
        this.cacheJde = jde;
        this.cacheOpt = opt;
        this.cacheResult = result;
        return result;
    }
}
