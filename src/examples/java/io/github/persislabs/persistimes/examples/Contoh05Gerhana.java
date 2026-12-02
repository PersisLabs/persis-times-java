package io.github.persislabs.persistimes.examples;

import io.github.persislabs.persistimes.core.Dart;
import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.core.astronomy.TimeScale;
import io.github.persislabs.persistimes.core.math.MathFunction;
import io.github.persislabs.persistimes.model.lunareclipse.LunarEclipseGlobalSummary;
import io.github.persislabs.persistimes.model.solareclipse.SolarEclipseGlobalResult;
import io.github.persislabs.persistimes.model.solareclipse.SolarEclipseGlobalSummary;
import io.github.persislabs.persistimes.model.solareclipse.SolarEclipseLocalResult;
import io.github.persislabs.persistimes.service.LunarEclipseService;
import io.github.persislabs.persistimes.service.SolarEclipseService;
import java.util.Locale;
import java.util.function.BiFunction;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 04.09
 */
/** Gerhana Matahari &amp; Bulan: global, lokal, dan daftar per rentang tahun Hijriah. */
public final class Contoh05Gerhana {
    private Contoh05Gerhana() {
    }

    public static void main(String[] args) {
        MathFunction mf = new MathFunction();
        JulianDay jd = new JulianDay();
        BiFunction<Double, Double, String> jam = (x, tz) -> x == null ? "-"
                : mf.dhhms(Dart.parseFloat(jd.jdkm(x, tz, "JAMDES")), "HH:MM:SS", 0);

        // 1) Gerhana Matahari global. blnH/thnH = bulan Hijriah tempat gerhana terjadi (akhir bulan).
        SolarEclipseService solar = new SolarEclipseService();
        SolarEclipseGlobalResult g = solar.solarEclipseGlobal(9, 1445);
        System.out.println("Gerhana Matahari Ramadhan 1445 H (global):");
        System.out.println("  jenis       " + g.jenis());
        System.out.println("  puncak      " + jd.jdkm(g.mxUT()) + " " + jam.apply(g.mxUT(), 0.0) + " UT");
        System.out.println("  di          " + mf.dddms(g.latMx(), "", 0, "LAT") + ", "
                + mf.dddms(g.lonMx(), "", 0, "LON"));
        System.out.println("  magnitudo   " + Dart.toFixed(g.magnitude(), 4));
        System.out.println("  totalitas   " + mf.dhhms(g.durasiTotalitas(), "MMSS", 0) + " (di titik puncak)");
        System.out.println("  lebar jalur " + Dart.toFixed(g.lebar(), 0) + " km");

        // 2) Gerhana Matahari lokal: 20 April 2023 dilihat dari Jakarta.
        //    Argumen: blnH, thnH, gLon, gLat, elev, pres, temp, tmZn.
        SolarEclipseLocalResult lokal = solar.solarEclipseLocal(9, 1444, 106.8456, -6.2088, 8, 1010, 27, 7);
        System.out.println("\nGerhana Matahari 20 April 2023 dari Jakarta:");
        System.out.println("  jenis       " + lokal.jenis());
        System.out.println("  mulai       " + jam.apply(lokal.u1UT(), 7.0) + " WIB");
        System.out.println("  puncak      " + jam.apply(lokal.mxUT(), 7.0) + " WIB (tinggi Matahari "
                + Dart.toFixed(lokal.altMx(), 1) + "°)");
        System.out.println("  selesai     " + jam.apply(lokal.u4UT(), 7.0) + " WIB");
        System.out.println("  magnitudo   " + Dart.toFixed(lokal.magnitude(), 3) + ", tertutup "
                + Dart.toFixed(lokal.obscuration(), 1) + "%");

        // 3) Daftar gerhana Bulan 1447–1448 H (waktu dalam UT; tampilkan dalam WIB).
        System.out.println("\nGerhana Bulan 1447–1448 H (WIB):");
        for (LunarEclipseGlobalSummary e : new LunarEclipseService().lunarEclipseGlobalRangeHijri(1447, 1448)) {
            String total = e.durasiTotal() != null && e.durasiTotal() != 0
                    ? ", total " + mf.dhhm(e.durasiTotal(), "HHMM") : "";
            System.out.printf(Locale.ROOT, "  %-26s puncak %s  %s%s%n", jd.jdkm(e.mx(), 7), jam.apply(e.mx(), 7.0),
                    e.jenis(), total);
        }

        // 4) Daftar gerhana Matahari global 1447–1450 H.
        System.out.println("\nGerhana Matahari 1447–1450 H:");
        for (SolarEclipseGlobalSummary e : solar.solarEclipseGlobalRangeHijri(1447, 1450, TimeScale.JD_UT)) {
            System.out.printf(Locale.ROOT, "  %-26s %s%n", jd.jdkm(e.mxUT()), e.jenis());
        }
    }
}
