package io.github.persislabs.persistimes.examples;

import io.github.persislabs.persistimes.core.Dart;
import io.github.persislabs.persistimes.core.astronomy.DynamicalTime;
import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.core.astronomy.MoonFunction;
import io.github.persislabs.persistimes.core.astronomy.SunCalculator;
import io.github.persislabs.persistimes.core.astronomy.SunFunction;
import io.github.persislabs.persistimes.core.math.MathFunction;
import io.github.persislabs.persistimes.model.moon.MoonResult;
import io.github.persislabs.persistimes.model.sun.SunResult;
import io.github.persislabs.persistimes.service.MoonService;
import io.github.persislabs.persistimes.service.SunService;
import java.util.function.Function;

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
/** Posisi Matahari &amp; Bulan (VSOP87D + ELPMPP02), ringkasan efemeris, dan format sudut/jam. */
public final class Contoh06PosisiMatahariBulan {
    private Contoh06PosisiMatahariBulan() {
    }

    public static void main(String[] args) {
        MathFunction mf = new MathFunction();
        JulianDay jdc = new JulianDay();
        double gLon = 106.8456;
        double gLat = -6.2088;
        double elev = 8;

        // 1) Ringkasan efemeris siap pakai (geosentris & toposentris).
        //    Argumen: tglM, blnM, thnM, jam, menit, detik (06:00 WIB), gLon, gLat, elev, tmZn, temp, pres.
        SunResult sun = new SunService().calculate(2, 12, 2026, 6, 0, 0, gLon, gLat, elev, 7, 27, 1010);
        MoonResult moon = new MoonService().calculate(2, 12, 2026, 6, 0, 0, gLon, gLat, elev, 7, 27, 1010);
        System.out.println("2 Des 2026 06:00 WIB, Jakarta (JD " + Dart.jsStr(sun.jd()) + ", ΔT "
                + Dart.toFixed(sun.deltaT(), 2) + " s)");
        System.out.println("  Matahari: deklinasi " + mf.dddms(sun.geoDeclinationApparent(), "", 1) + ", jarak "
                + Dart.toFixed(sun.geoDistanceAu(), 6) + " AU");
        System.out.println("  Bulan   : RA " + mf.dhhms(moon.geoRightAscensionApparent() / 15, "HH:MM:SS", 1)
                + ", deklinasi " + mf.dddms(moon.geoDeclinationApparent(), "", 1));
        System.out.println("            jarak " + Dart.toFixed(moon.geoDistanceKm(), 0) + " km, iluminasi "
                + Dart.toFixed(moon.geoIlluminatedFraction(), 1) + "%");
        System.out.println("            tinggi " + Dart.toFixed(moon.topoAltitudeCenterObserved(), 2) + "°, azimut "
                + Dart.toFixed(moon.topoAzimuthApparent(), 2) + "°");
        Function<Double, String> jamLokal = x -> x == null || x == 0 ? "-"
                : mf.dhhm(Dart.parseFloat(jdc.jdkm(x, 7, "JAMDES")));
        System.out.println("            terbit " + jamLokal.apply(moon.jdMoonRise()) + ", transit "
                + jamLokal.apply(moon.jdMoonTransit()) + ", terbenam " + jamLokal.apply(moon.jdMoonSet()) + " WIB");

        // 2) Fungsi tingkat rendah: argumen (jd UT, deltaT, bujur, lintang, elevasi, ...).
        double jd = jdc.kmjd(2, 12, 2026, 6.0, 7);
        double dT = new DynamicalTime().deltaT(jd);
        SunFunction sf = new SunFunction();
        MoonFunction mo = new MoonFunction();
        System.out.println("\nFungsi tingkat rendah:");
        System.out.println("  bujur ekliptika Matahari (apparent) "
                + Dart.toFixed(sf.sunGeocentricLongitude(jd, dT, "Appa"), 6) + "°");
        System.out.println("  equation of time                   "
                + mf.dhhms(sf.equationOfTime(jd, dT), "MMSS", 1, "+-"));
        System.out.println("  tinggi Bulan toposentris (htc)     "
                + Dart.toFixed(mo.moonTopocentricAltitude(jd, dT, gLon, gLat, elev, 1010, 27, "htc"), 4) + "°");
        System.out.println("  elongasi Bulan–Matahari (geo)      "
                + Dart.toFixed(mo.moonSunGeocentricElongation(jd, dT), 4) + "°");

        // 3) Algoritma Meeus (lebih ringan, presisi sedikit di bawah VSOP87/ELP).
        System.out.println("  deklinasi Matahari Meeus vs VSOP   "
                + Dart.toFixed(new SunCalculator().sunGeocentricDeclination(jd, dT), 6) + "° vs "
                + Dart.toFixed(sf.sunGeocentricDeclination(jd, dT), 6) + "°");

        // 4) Format sudut & jam.
        System.out.println("\nFormat:");
        System.out.println("  dddms(-6.2088, LINTANG)  " + mf.dddms(-6.2088, "", 2, "L"));
        System.out.println("  dddms(106.8456, BUJUR)   " + mf.dddms(106.8456, "", 2, "B"));
        System.out.println("  dhhms(17.9333)           " + mf.dhhms(17.9333));
        System.out.println("  dhhm(17.9333)            " + mf.dhhm(17.9333));
    }
}
