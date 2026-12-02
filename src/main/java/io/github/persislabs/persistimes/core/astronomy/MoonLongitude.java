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
 * Port {@code MoonLongitude} (persis_times/lib/src/core/astronomy/moon_longitude.dart).
 * Bujur geosentrik Bulan ELPMPP02.
 */
public class MoonLongitude {
    private static final double[][] L001 = DataStore.table("MoonDataL001", "elpMpp02MtL0");
    private static final double[][] L002 = DataStore.table("MoonDataL002", "elpMpp02MtL0");
    private static final double[][] L003 = DataStore.table("MoonDataL003", "elpMpp02MtL0");
    private static final double[][] L004 = DataStore.table("MoonDataL004", "elpMpp02MtL0");
    private static final double[][] L005 = DataStore.table("MoonDataL005", "elpMpp02MtL0");
    private static final double[][] L006 = DataStore.table("MoonDataL006", "elpMpp02MtL0");
    private static final double[][] L007 = DataStore.table("MoonDataL007", "elpMpp02MtL0");
    private static final double[][] L008 = DataStore.table("MoonDataL008", "elpMpp02MtL0");
    private static final double[][] L009 = DataStore.table("MoonDataL009", "elpMpp02MtL0");
    private static final double[][] L010 = DataStore.table("MoonDataL010", "elpMpp02MtL0");
    private static final double[][] L011 = DataStore.table("MoonDataL011", "elpMpp02MtL0");
    private static final double[][] L012 = DataStore.table("MoonDataL012", "elpMpp02MtL0");
    private static final double[][] L013 = DataStore.table("MoonDataL013", "elpMpp02MtL0");

    private static final double[][] L101 = DataStore.table("MoonDataL101", "elpMpp02MtL1");
    private static final double[][] L201 = DataStore.table("MoonDataL201", "elpMpp02MtL2");
    private static final double[][] L301 = DataStore.table("MoonDataL301", "elpMpp02MtL3");

    public final MathFunction mf = new MathFunction();
    public final NutationAndObliquity nt = new NutationAndObliquity();
    public final JulianDay julianDay = new JulianDay();

    // ═══════════════════════════════════════════════════════════════
    // ── CACHE ─────────────────────────────────────────────────────
    // Key cache HARUS menyertakan (jd, deltaT, opt) karena:
    // - jde = jd + deltaT/86400 menentukan nilai L0..L3
    // - opt ("True"/"Appa"/dst) menentukan POST-PROCESSING (nutasi,
    //   aberasi) yang diterapkan ke L0..L3, sehingga hasil akhir
    //   berbeda walau jde sama.
    // Karena computeEphemeris memanggil dengan opt="Appa" berulang
    // untuk jd yang sama, cache 1-slot berbasis (jde, opt) sudah
    // cukup efektif.
    // ═══════════════════════════════════════════════════════════════
    private double cacheJde = Double.NaN;
    private String cacheOpt = null;
    private Double cacheResult = null;

    public double moonGeocentricLongitude(double jd, double deltaT, String opt) {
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

        double l001sum = 0.0;
        for (int aa = 0; aa < 1000; aa++) {
            l001sum +=
                    L001[aa][0] *
                    Math.sin(
                        L001[aa][1] +
                                L001[aa][2] * t1 +
                                L001[aa][3] * t2 +
                                L001[aa][4] * t3 +
                                L001[aa][5] * t4
                    );
        }

        double l002sum = 0.0;
        for (int bb = 0; bb < 1000; bb++) {
            l002sum +=
                    L002[bb][0] *
                    Math.sin(
                        L002[bb][1] +
                                L002[bb][2] * t1 +
                                L002[bb][3] * t2 +
                                L002[bb][4] * t3 +
                                L002[bb][5] * t4
                    );
        }

        double l003sum = 0.0;
        for (int cc = 0; cc < 1000; cc++) {
            l003sum +=
                    L003[cc][0] *
                    Math.sin(
                        L003[cc][1] +
                                L003[cc][2] * t1 +
                                L003[cc][3] * t2 +
                                L003[cc][4] * t3 +
                                L003[cc][5] * t4
                    );
        }

        double l004sum = 0.0;
        for (int dd = 0; dd < 1000; dd++) {
            l004sum +=
                    L004[dd][0] *
                    Math.sin(
                        L004[dd][1] +
                                L004[dd][2] * t1 +
                                L004[dd][3] * t2 +
                                L004[dd][4] * t3 +
                                L004[dd][5] * t4
                    );
        }

        double l005sum = 0.0;
        for (int ee = 0; ee < 1000; ee++) {
            l005sum +=
                    L005[ee][0] *
                    Math.sin(
                        L005[ee][1] +
                                L005[ee][2] * t1 +
                                L005[ee][3] * t2 +
                                L005[ee][4] * t3 +
                                L005[ee][5] * t4
                    );
        }

        double l006sum = 0.0;
        for (int ff = 0; ff < 1000; ff++) {
            l006sum +=
                    L006[ff][0] *
                    Math.sin(
                        L006[ff][1] +
                                L006[ff][2] * t1 +
                                L006[ff][3] * t2 +
                                L006[ff][4] * t3 +
                                L006[ff][5] * t4
                    );
        }

        double l007sum = 0.0;
        for (int gg = 0; gg < 1000; gg++) {
            l007sum +=
                    L007[gg][0] *
                    Math.sin(
                        L007[gg][1] +
                                L007[gg][2] * t1 +
                                L007[gg][3] * t2 +
                                L007[gg][4] * t3 +
                                L007[gg][5] * t4
                    );
        }

        double l008sum = 0.0;
        for (int hh = 0; hh < 1000; hh++) {
            l008sum +=
                    L008[hh][0] *
                    Math.sin(
                        L008[hh][1] +
                                L008[hh][2] * t1 +
                                L008[hh][3] * t2 +
                                L008[hh][4] * t3 +
                                L008[hh][5] * t4
                    );
        }

        double l009sum = 0.0;
        for (int ii = 0; ii < 1000; ii++) {
            l009sum +=
                    L009[ii][0] *
                    Math.sin(
                        L009[ii][1] +
                                L009[ii][2] * t1 +
                                L009[ii][3] * t2 +
                                L009[ii][4] * t3 +
                                L009[ii][5] * t4
                    );
        }

        double l010sum = 0.0;
        for (int jj = 0; jj < 1000; jj++) {
            l010sum +=
                    L010[jj][0] *
                    Math.sin(
                        L010[jj][1] +
                                L010[jj][2] * t1 +
                                L010[jj][3] * t2 +
                                L010[jj][4] * t3 +
                                L010[jj][5] * t4
                    );
        }

        double l011sum = 0.0;
        for (int kk = 0; kk < 1000; kk++) {
            l011sum +=
                    L011[kk][0] *
                    Math.sin(
                        L011[kk][1] +
                                L011[kk][2] * t1 +
                                L011[kk][3] * t2 +
                                L011[kk][4] * t3 +
                                L011[kk][5] * t4
                    );
        }

        double l012sum = 0.0;
        for (int ll = 0; ll < 1000; ll++) {
            l012sum +=
                    L012[ll][0] *
                    Math.sin(
                        L012[ll][1] +
                                L012[ll][2] * t1 +
                                L012[ll][3] * t2 +
                                L012[ll][4] * t3 +
                                L012[ll][5] * t4
                    );
        }

        double l013sum = 0.0;
        for (int mm = 0; mm < 337; mm++) {
            l013sum +=
                    L013[mm][0] *
                    Math.sin(
                        L013[mm][1] +
                                L013[mm][2] * t1 +
                                L013[mm][3] * t2 +
                                L013[mm][4] * t3 +
                                L013[mm][5] * t4
                    );
        }

        double l101sum = 0.0;
        for (int nn = 0; nn < 1199; nn++) {
            l101sum +=
                    L101[nn][0] *
                    Math.sin(
                        L101[nn][1] +
                                L101[nn][2] * t1 +
                                L101[nn][3] * t2 +
                                L101[nn][4] * t3 +
                                L101[nn][5] * t4
                    );
        }

        double l201sum = 0.0;
        for (int qq = 0; qq < 219; qq++) {
            l201sum +=
                    L201[qq][0] *
                    Math.sin(
                        L201[qq][1] +
                                L201[qq][2] * t1 +
                                L201[qq][3] * t2 +
                                L201[qq][4] * t3 +
                                L201[qq][5] * t4
                    );
        }

        double l301sum = 0.0;
        for (int rr = 0; rr < 2; rr++) {
            l301sum +=
                    L301[rr][0] *
                    Math.sin(
                        L301[rr][1] +
                                L301[rr][2] * t1 +
                                L301[rr][3] * t2 +
                                L301[rr][4] * t3 +
                                L301[rr][5] * t4
                    );
        }

        double l0 =
                l001sum +
                l002sum +
                l003sum +
                l004sum +
                l005sum +
                l006sum +
                l007sum +
                l008sum +
                l009sum +
                l010sum +
                l011sum +
                l012sum +
                l013sum;
        double l1 = l101sum;
        double l2 = l201sum;
        double l3 = l301sum;
        double l = l0 + l1 * t1 + l2 * t2 + l3 * t3;

        // MoonMeanLongitude
        double w0 = 3.81034409083088;
        double w1 = 8399.68473007193;
        double w2 = -0.0000331895204255009;
        double w3 = 3.11024944910606E-08;
        double w4 = -2.03282376489228E-10;
        double w = w0 + w1 * t1 + w2 * t2 + w3 * t3 + w4 * t4;

        // Presesi
        double p1 = 5029.0966 - 0.29965;
        double p2 = 1.112;
        double p3 = 0.000077;
        double p4 = -0.00002353;
        double p = p1 * t1 + p2 * t2 + p3 * t3 + p4 * t4;

        // TrueGeocentricEclipticLongitude
        double moonTrueLon = this.mf.mod(this.mf.deg(w) + l / 3600.0 + p / 3600.0, 360.0);
        double nutation = this.nt.nutationInLongitude(jd, deltaT);

        // Aberasi
        double abr = -0.00019524 - 0.00001059 * Math.sin(this.mf.rad(225 + 477198.9 * t));

        // ApparentGeocentricEclipticLongitude
        double moonAppaLon = moonTrueLon + nutation + abr;

        double result;
        switch (opt) {
            case "L0":
                result = l0;
                break;
            case "L1":
                result = l1;
                break;
            case "L2":
                result = l2;
                break;
            case "L3":
                result = l3;
                break;
            case "L":
                result = l;
                break;
            case "True":
                result = moonTrueLon;
                break;
            case "Appa":
                result = moonAppaLon;
                break;
            default:
                result = moonAppaLon;
        }

        // ✅ Simpan ke cache sebelum return
        this.cacheJde = jde;
        this.cacheOpt = opt;
        this.cacheResult = result;
        return result;
    }
}
