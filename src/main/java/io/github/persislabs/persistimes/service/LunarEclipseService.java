package io.github.persislabs.persistimes.service;

import io.github.persislabs.persistimes.core.Dart;
import io.github.persislabs.persistimes.core.astronomy.DynamicalTime;
import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.core.astronomy.MoonFunction;
import io.github.persislabs.persistimes.core.astronomy.SunFunction;
import io.github.persislabs.persistimes.core.astronomy.TimeScale;
import io.github.persislabs.persistimes.core.math.MathFunction;
import io.github.persislabs.persistimes.model.helpereclipse.EclipseEphemerisBody;
import io.github.persislabs.persistimes.model.lunareclipse.LunarBesselianResult;
import io.github.persislabs.persistimes.model.lunareclipse.LunarEclipseGlobalResult;
import io.github.persislabs.persistimes.model.lunareclipse.LunarEclipseGlobalSummary;
import io.github.persislabs.persistimes.model.lunareclipse.LunarEclipseLocalResult;
import io.github.persislabs.persistimes.model.lunareclipse.LunarEclipseLocalSummary;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 04.00
 */
/**
 * Port {@code LunarEclipseService} (persis_times/lib/src/service/lunar_eclipse_service.dart).
 * Hisab gerhana Bulan dengan elemen Besselian.
 */
public class LunarEclipseService {
    public final JulianDay julDay = new JulianDay();
    public final DynamicalTime dyTme = new DynamicalTime();

    public final SunFunction sn = new SunFunction();
    public final MathFunction mf = new MathFunction();
    public final MoonFunction mo = new MoonFunction();

    /** Elemen Besselian gerhana Bulan untuk bulan Hijriah {@code blnH}/{@code thnH}; {@code null} bila tidak ada. */
    public LunarBesselianResult lBesselian(int blnH, int thnH) {
        MathFunction mf = this.mf;
        SunFunction sn = this.sn;
        MoonFunction mo = this.mo;

        double jdEclipse1 = mo.jdeEclipseModified(blnH, thnH, 2);
        if (jdEclipse1 <= 0) {
            return null;
        }

        double jdEclipse2 =
                mf.floor(jdEclipse1) + Dart.round((jdEclipse1 - mf.floor(jdEclipse1)) * 24) / 24.0;

        double t0 = mf.mod(Dart.round(((jdEclipse2 + 0.5) - mf.floor(jdEclipse2 + 0.5)) * 24), 24.0);

        double dT = this.dyTme.deltaT(jdEclipse2);

        // ---------------- Data Matahari ----------------
        double aRsM2 = sn.sunGeocentricRightAscension(jdEclipse2 - 2.0 / 24, 0);
        double aRsM1 = sn.sunGeocentricRightAscension(jdEclipse2 - 1.0 / 24, 0);
        double aRs00 = sn.sunGeocentricRightAscension(jdEclipse2, 0);
        double aRsP1 = sn.sunGeocentricRightAscension(jdEclipse2 + 1.0 / 24, 0);
        double aRsP2 = sn.sunGeocentricRightAscension(jdEclipse2 + 2.0 / 24, 0);

        double dsM2 = sn.sunGeocentricDeclination(jdEclipse2 - 2.0 / 24, 0);
        double dsM1 = sn.sunGeocentricDeclination(jdEclipse2 - 1.0 / 24, 0);
        double ds00 = sn.sunGeocentricDeclination(jdEclipse2, 0);
        double dsP1 = sn.sunGeocentricDeclination(jdEclipse2 + 1.0 / 24, 0);
        double dsP2 = sn.sunGeocentricDeclination(jdEclipse2 + 2.0 / 24, 0);

        double ssM2 = sn.sunGeocentricSemidiameter(jdEclipse2 - 2.0 / 24, 0);
        double ssM1 = sn.sunGeocentricSemidiameter(jdEclipse2 - 1.0 / 24, 0);
        double ss00 = sn.sunGeocentricSemidiameter(jdEclipse2, 0);
        double ssP1 = sn.sunGeocentricSemidiameter(jdEclipse2 + 1.0 / 24, 0);
        double ssP2 = sn.sunGeocentricSemidiameter(jdEclipse2 + 2.0 / 24, 0);

        double hpsM2 = sn.sunEquatorialHorizontalParallax(jdEclipse2 - 2.0 / 24, 0);
        double hpsM1 = sn.sunEquatorialHorizontalParallax(jdEclipse2 - 1.0 / 24, 0);
        double hps00 = sn.sunEquatorialHorizontalParallax(jdEclipse2, 0);
        double hpsP1 = sn.sunEquatorialHorizontalParallax(jdEclipse2 + 1.0 / 24, 0);
        double hpsP2 = sn.sunEquatorialHorizontalParallax(jdEclipse2 + 2.0 / 24, 0);

        // ---------------- Data Bulan ----------------
        double aRmM2 = mo.moonGeocentricRightAscension(jdEclipse2 - 2.0 / 24, 0);
        double aRmM1 = mo.moonGeocentricRightAscension(jdEclipse2 - 1.0 / 24, 0);
        double aRm00 = mo.moonGeocentricRightAscension(jdEclipse2, 0);
        double aRmP1 = mo.moonGeocentricRightAscension(jdEclipse2 + 1.0 / 24, 0);
        double aRmP2 = mo.moonGeocentricRightAscension(jdEclipse2 + 2.0 / 24, 0);

        double dmM2 = mo.moonGeocentricDeclination(jdEclipse2 - 2.0 / 24, 0);
        double dmM1 = mo.moonGeocentricDeclination(jdEclipse2 - 1.0 / 24, 0);
        double dm00 = mo.moonGeocentricDeclination(jdEclipse2, 0);
        double dmP1 = mo.moonGeocentricDeclination(jdEclipse2 + 1.0 / 24, 0);
        double dmP2 = mo.moonGeocentricDeclination(jdEclipse2 + 2.0 / 24, 0);

        double smM2 = mo.moonGeocentricSemidiameter(jdEclipse2 - 2.0 / 24, 0);
        double smM1 = mo.moonGeocentricSemidiameter(jdEclipse2 - 1.0 / 24, 0);
        double sm00 = mo.moonGeocentricSemidiameter(jdEclipse2, 0);
        double smP1 = mo.moonGeocentricSemidiameter(jdEclipse2 + 1.0 / 24, 0);
        double smP2 = mo.moonGeocentricSemidiameter(jdEclipse2 + 2.0 / 24, 0);

        double muM2 = mo.moonGeocentricGreenwichHourAngle(jdEclipse2 - 2.0 / 24, 0);
        double muM1 = mo.moonGeocentricGreenwichHourAngle(jdEclipse2 - 1.0 / 24, 0);
        double mu00 = mo.moonGeocentricGreenwichHourAngle(jdEclipse2, 0);
        double muP1 = mo.moonGeocentricGreenwichHourAngle(jdEclipse2 + 1.0 / 24, 0);
        double muP2 = mo.moonGeocentricGreenwichHourAngle(jdEclipse2 + 2.0 / 24, 0);

        double hpmM2 = mo.moonEquatorialHorizontalParallax(jdEclipse2 - 2.0 / 24, 0);
        double hpmM1 = mo.moonEquatorialHorizontalParallax(jdEclipse2 - 1.0 / 24, 0);
        double hpm00 = mo.moonEquatorialHorizontalParallax(jdEclipse2, 0);
        double hpmP1 = mo.moonEquatorialHorizontalParallax(jdEclipse2 + 1.0 / 24, 0);
        double hpmP2 = mo.moonEquatorialHorizontalParallax(jdEclipse2 + 2.0 / 24, 0);

        // -----Transformasi Equatorial ke Rektangular/Kartesius 3d: (x,y,z)-----
        double aM2 = mf.mod(aRsM2 + 180, 360);
        double aM1 = mf.mod(aRsM1 + 180, 360);
        double a00 = mf.mod(aRs00 + 180, 360);
        double aP1 = mf.mod(aRsP1 + 180, 360);
        double aP2 = mf.mod(aRsP2 + 180, 360);

        double dM2 = -dsM2;
        double dM1 = -dsM1;
        double d00 = -ds00;
        double dP1 = -dsP1;
        double dP2 = -dsP2;

        double eM2 = e(aRmM2, aM2, dM2);
        double eM1 = e(aRmM1, aM1, dM1);
        double e00 = e(aRm00, a00, d00);
        double eP1 = e(aRmP1, aP1, dP1);
        double eP2 = e(aRmP2, aP2, dP2);

        double f1M2 = f1(hpmM2, hpsM2, ssM2);
        double f1M1 = f1(hpmM1, hpsM1, ssM1);
        double f100 = f1(hpm00, hps00, ss00);
        double f1P1 = f1(hpmP1, hpsP1, ssP1);
        double f1P2 = f1(hpmP2, hpsP2, ssP2);

        double f2M2 = f2(hpmM2, hpsM2, ssM2);
        double f2M1 = f2(hpmM1, hpsM1, ssM1);
        double f200 = f2(hpm00, hps00, ss00);
        double f2P1 = f2(hpmP1, hpsP1, ssP1);
        double f2P2 = f2(hpmP2, hpsP2, ssP2);

        double xM2 = x(aRmM2, aM2, dmM2);
        double xM1 = x(aRmM1, aM1, dmM1);
        double x00 = x(aRm00, a00, dm00);
        double xP1 = x(aRmP1, aP1, dmP1);
        double xP2 = x(aRmP2, aP2, dmP2);

        double yM2 = y(dmM2, dM2, eM2);
        double yM1 = y(dmM1, dM1, eM1);
        double y00 = y(dm00, d00, e00);
        double yP1 = y(dmP1, dP1, eP1);
        double yP2 = y(dmP2, dP2, eP2);

        return new LunarBesselianResult(
                jdEclipse2,
                dT,
                t0,
                i5(xM2, xM1, x00, xP1, xP2),
                i5(yM2, yM1, y00, yP1, yP2),
                i5(dM2, dM1, d00, dP1, dP2),
                i5(f1M2, f1M1, f100, f1P1, f1P2),
                i5(f2M2, f2M1, f200, f2P1, f2P2),
                i5(smM2, smM1, sm00, smP1, smP2),
                i5(muM2, muM1, mu00, muP1, muP2),
                i5(hpmM2, hpmM1, hpm00, hpmP1, hpmP2),
                i5(dmM2, dmM1, dm00, dmP1, dmP2));
    }

    // Fungsi bantu lBesselian (closure lokal di TS).

    private double e(double aRm, double a, double d) {
        return 0.25 * (aRm - a) * Math.sin(mf.rad(2 * d)) * Math.sin(mf.rad(aRm - a));
    }

    private static double f1(double hpm, double hps, double ss) {
        return 1.01 * hpm + hps + ss;
    }

    private static double f2(double hpm, double hps, double ss) {
        return 1.01 * hpm + hps - ss;
    }

    private double x(double aRm, double a, double dm) {
        return (aRm - a) * Math.cos(mf.rad(dm));
    }

    private static double y(double dm, double d, double e) {
        return dm - d + e;
    }

    private double[] i5(double m2, double m1, double z0, double p1, double p2) {
        return new double[] {
            mf.interp5(m2, m1, z0, p1, p2, 0),
            mf.interp5(m2, m1, z0, p1, p2, 1),
            mf.interp5(m2, m1, z0, p1, p2, 2),
            mf.interp5(m2, m1, z0, p1, p2, 3),
            mf.interp5(m2, m1, z0, p1, p2, 4),
        };
    }

    /** Hasil iterasi tengah gerhana yang identik di Dart {@code lunarEclipseLocal} &amp; {@code lunarEclipseGlobal}. */
    private record Contacts(
            Double p1, Double u1, Double u2, double mx, Double u3, Double u4, Double p4,
            Double durP, Double durU, Double durT,
            double magPen, Double magUmb, double radPen, Double radUmb,
            boolean hasUmbral, boolean hasTotal) {
    }

    /**
     * Bagian "ITERASI TENGAH GERHANA" s.d. "MAGNITUDE" yang identik (baris per baris) di Dart
     * {@code lunarEclipseLocal} &amp; {@code lunarEclipseGlobal}; {@code null} bila tidak ada gerhana.
     */
    private Contacts contacts(LunarBesselianResult bessel) {
        MathFunction mf = this.mf;

        double dt = bessel.deltaT;
        double jdE2 = bessel.jde;
        double t0 = bessel.t0;

        double[] x = bessel.x;
        double[] y = bessel.y;
        double[] f1c = bessel.f1;
        double[] f2c = bessel.f2;
        double[] smc = bessel.sm;

        double t = 0.0;
        double tx = 0.0;

        // TS memakai `number | null` (selalu terisi karena loop berjalan 3 kali).
        double xVal = 0.0;
        double yVal = 0.0;
        double xDer = 0.0;
        double yDer = 0.0;
        double f1 = 0.0;
        double f2 = 0.0;
        double sm = 0.0;

        // =====================================
        // ITERASI TENGAH GERHANA
        // =====================================

        for (int i = 0; i < 3; i++) {
            t += tx;

            double t2 = t * t;
            double t3 = t2 * t;
            double t4 = t2 * t2;

            xVal = x[0] + x[1] * t + x[2] * t2 + x[3] * t3 + x[4] * t4;
            yVal = y[0] + y[1] * t + y[2] * t2 + y[3] * t3 + y[4] * t4;

            xDer = x[1] + 2 * x[2] * t + 3 * x[3] * t2 + 4 * x[4] * t3;
            yDer = y[1] + 2 * y[2] * t + 3 * y[3] * t2 + 4 * y[4] * t3;

            f1 = f1c[0] + f1c[1] * t + f1c[2] * t2 + f1c[3] * t3 + f1c[4] * t4;
            f2 = f2c[0] + f2c[1] * t + f2c[2] * t2 + f2c[3] * t3 + f2c[4] * t4;
            sm = smc[0] + smc[1] * t + smc[2] * t2 + smc[3] * t3 + smc[4] * t4;

            double n2 = xDer * xDer + yDer * yDer;
            if (n2 == 0.0) {
                return null;
            }

            tx = -(xVal * xDer + yVal * yDer) / n2;
        }

        double n = Math.sqrt(xDer * xDer + yDer * yDer);
        if (n == 0.0) {
            return null;
        }

        double d = Math.sqrt(xVal * xVal + yVal * yVal);

        double l1 = f1 + sm;
        double l2 = f2 + sm;
        double l3 = f2 - sm;

        double testP = l1 * l1 - d * d;
        if (testP <= 0) {
            return null;
        }

        double testU = l2 * l2 - d * d;
        double testT = l3 * l3 - d * d;

        boolean hasUmbral = testU > 0;
        boolean hasTotal = testT > 0;

        Double tm1 = testP > 0 ? Math.sqrt(testP) / n : null;
        Double tm2 = hasUmbral ? Math.sqrt(testU) / n : null;
        Double tm3 = hasTotal ? Math.sqrt(testT) / n : null;

        // =====================================
        // KONVERSI JD
        // =====================================

        double jdBase = mf.floor(jdE2 + 0.5) - 0.5;
        double mx = jdBase + (t0 + t) / 24 - dt / 86400;

        Double p1 = null;
        Double p4 = null;
        Double u1 = null;
        Double u2 = null;
        Double u3 = null;
        Double u4 = null;

        if (tm1 != null) {
            p1 = jdBase + (t0 + t - tm1) / 24 - dt / 86400;
            p4 = jdBase + (t0 + t + tm1) / 24 - dt / 86400;
        }

        if (tm2 != null) {
            u1 = jdBase + (t0 + t - tm2) / 24 - dt / 86400;
            u4 = jdBase + (t0 + t + tm2) / 24 - dt / 86400;
        }

        if (tm3 != null) {
            u2 = jdBase + (t0 + t - tm3) / 24 - dt / 86400;
            u3 = jdBase + (t0 + t + tm3) / 24 - dt / 86400;
        }

        // =====================================
        // DURASI
        // =====================================

        Double durP = tm1 != null ? 2 * tm1 : null;
        Double durU = tm2 != null ? 2 * tm2 : null;
        Double durT = tm3 != null ? 2 * tm3 : null;

        // =====================================
        // MAGNITUDE
        // =====================================

        double magPen = (l1 - d) / (2 * sm);
        Double magUmb = hasUmbral ? (l2 - d) / (2 * sm) : null;

        double radPen = l1 - sm;
        Double radUmb = hasUmbral ? l2 - sm : null;

        return new Contacts(p1, u1, u2, mx, u3, u4, p4, durP, durU, durT, magPen, magUmb, radPen, radUmb,
                hasUmbral, hasTotal);
    }

    /**
     * Gerhana Bulan untuk lokasi pengamat (kontak, azimut &amp; altitude Bulan toposentrik).
     * CATATAN: {@code tmZn} tidak dipakai di Dart, dan {@code ada} selalu {@code true} walaupun Bulan di bawah ufuk.
     */
    public LunarEclipseLocalResult lunarEclipseLocal(int blnH, int thnH, double gLon, double gLat, double elev,
            double pres, double temp, double tmZn) {
        LunarBesselianResult bessel = this.lBesselian(blnH, thnH);
        if (bessel == null || !bessel.isValid()) {
            return null;
        }

        double dt = bessel.deltaT;

        Contacts c = contacts(bessel);
        if (c == null) {
            return null;
        }

        String jenis = c.hasTotal()
                ? "GERHANA BULAN TOTAL"
                : c.hasUmbral()
                        ? "GERHANA BULAN SEBAGIAN"
                        : "GERHANA BULAN PENUMBRAL";

        // Dart membuat instance lokal baru (menutupi field kelas).
        MoonFunction mo = new MoonFunction();
        SunFunction sn = new SunFunction();

        // =====================================
        // AZIMUTH & ALTITUDE (pakai pres & temp)
        // =====================================

        Double azmP1 = az(mo, c.p1(), dt, gLon, gLat, elev);
        Double azmU1 = az(mo, c.u1(), dt, gLon, gLat, elev);
        Double azmU2 = az(mo, c.u2(), dt, gLon, gLat, elev);
        Double azmMax = az(mo, c.mx(), dt, gLon, gLat, elev);
        Double azmU3 = az(mo, c.u3(), dt, gLon, gLat, elev);
        Double azmU4 = az(mo, c.u4(), dt, gLon, gLat, elev);
        Double azmP4 = az(mo, c.p4(), dt, gLon, gLat, elev);

        Double altP1 = alt(mo, c.p1(), dt, gLon, gLat, elev, pres, temp);
        Double altU1 = alt(mo, c.u1(), dt, gLon, gLat, elev, pres, temp);
        Double altU2 = alt(mo, c.u2(), dt, gLon, gLat, elev, pres, temp);
        Double altMax = alt(mo, c.mx(), dt, gLon, gLat, elev, pres, temp);
        Double altU3 = alt(mo, c.u3(), dt, gLon, gLat, elev, pres, temp);
        Double altU4 = alt(mo, c.u4(), dt, gLon, gLat, elev, pres, temp);
        Double altP4 = alt(mo, c.p4(), dt, gLon, gLat, elev, pres, temp);

        // =====================================
        // DATA EPHEMERIS SAAT PUNCAK
        // =====================================

        Ephemeris eph = this.ephemerisAtMax(c.mx(), sn, mo);

        // =====================================
        // RETURN
        // =====================================

        return new LunarEclipseLocalResult(
                true,
                true,
                c.p1(), c.u1(), c.u2(), c.mx(), c.u3(), c.u4(), c.p4(),
                azmP1, azmU1, azmU2, azmMax, azmU3, azmU4, azmP4,
                altP1, altU1, altU2, altMax, altU3, altU4, altP4,
                c.durP(), c.durU(), c.durT(),
                c.magPen(), c.magUmb(),
                c.radPen(), c.radUmb(),
                dt,
                bessel,
                eph.sunData(),
                eph.moonData(),
                jenis);
    }

    private static Double alt(MoonFunction mo, Double jd, double dt, double gLon, double gLat, double elev,
            double pres, double temp) {
        return jd == null ? null : mo.moonTopocentricAltitude(jd, dt, gLon, gLat, elev, pres, temp, "htoc");
    }

    private static Double az(MoonFunction mo, Double jd, double dt, double gLon, double gLat, double elev) {
        return jd == null ? null : mo.moonTopocentricAzimuth(jd, dt, gLon, gLat, elev);
    }

    /** Gerhana Bulan global (geosentrik) untuk bulan Hijriah {@code blnH}/{@code thnH}; {@code null} bila tidak ada. */
    public LunarEclipseGlobalResult lunarEclipseGlobal(int blnH, int thnH) {
        LunarBesselianResult bessel = this.lBesselian(blnH, thnH);
        if (bessel == null || !bessel.isValid()) {
            return null;
        }

        Contacts c = contacts(bessel);
        if (c == null) {
            return null;
        }

        String jenis;

        if (c.hasTotal()) {
            jenis = "GERHANA BULAN TOTAL";
        } else if (c.hasUmbral()) {
            jenis = "GERHANA BULAN SEBAGIAN";
        } else {
            jenis = "GERHANA BULAN PENUMBRAL";
        }

        // =====================================
        // DATA EPHEMERIS SAAT PUNCAK
        // =====================================

        Ephemeris eph = this.ephemerisAtMax(c.mx(), this.sn, this.mo);

        // =====================================
        // RETURN
        // =====================================

        return new LunarEclipseGlobalResult(
                true,
                c.p1(), c.u1(), c.u2(), c.mx(), c.u3(), c.u4(), c.p4(),
                c.durP(), c.durU(), c.durT(),
                c.magPen(), c.magUmb(),
                c.radPen(), c.radUmb(),
                bessel,
                eph.sunData(),
                eph.moonData(),
                jenis);
    }

    // HISAB GERHANA BULAN GLOBAL PER RENTANG TAHUN

    /** Daftar gerhana Bulan global untuk tahun Hijriah {@code tahunAwalH}..{@code tahunAkhirH} (inklusif). */
    public List<LunarEclipseGlobalSummary> lunarEclipseGlobalRangeHijri(int tahunAwalH, int tahunAkhirH) {
        List<LunarEclipseGlobalSummary> hasil = new ArrayList<>();

        for (int thn = tahunAwalH; thn <= tahunAkhirH; thn++) {
            for (int bln = 1; bln <= 12; bln++) {
                LunarEclipseGlobalResult eclipse = this.lunarEclipseGlobal(bln, thn);

                if (eclipse == null || !eclipse.isValid()) {
                    continue;
                }

                hasil.add(new LunarEclipseGlobalSummary(
                        thn,
                        bln,
                        eclipse.p1(),
                        eclipse.u1(),
                        eclipse.u2(),
                        eclipse.mx(),
                        eclipse.u3(),
                        eclipse.u4(),
                        eclipse.p4(),
                        eclipse.durasiPenumbral(),
                        eclipse.durasiUmbral(),
                        eclipse.durasiTotal(),
                        eclipse.besselian(),
                        eclipse.sun(),
                        eclipse.moon(),
                        eclipse.jenis()));
            }
        }

        return hasil;
    }

    // GERHANA BULAN LOKAL PER RENTANG TAHUN

    /**
     * Daftar gerhana Bulan lokal untuk tahun Hijriah {@code tahunAwalH}..{@code tahunAkhirH} (inklusif).
     * Kontak dikonversi sesuai {@code timeScale}; azimut/altitude tidak ikut dikonversi.
     */
    public List<LunarEclipseLocalSummary> lunarEclipseLocalRangeHijri(int tahunAwalH, int tahunAkhirH, double gLon,
            double gLat, double elev, double pres, double temp, double tmZn, TimeScale timeScale) {
        List<LunarEclipseLocalSummary> hasil = new ArrayList<>();

        for (int thn = tahunAwalH; thn <= tahunAkhirH; thn++) {
            for (int bln = 1; bln <= 12; bln++) {
                LunarEclipseLocalResult eclipse = this.lunarEclipseLocal(bln, thn, gLon, gLat, elev, pres, temp,
                        tmZn);

                if (eclipse == null || !eclipse.ada()) {
                    continue;
                }

                // ============================
                // Tentukan JD sesuai TimeScale
                // ============================
                // CATATAN: nilai kontak dari lunarEclipseLocal sudah dikurangi ΔT (UT), tetapi Dart
                // menganggapnya TD sehingga jdUT mengurangi ΔT sekali lagi. Dipertahankan demi paritas.
                Double p1 = convert(eclipse.p1(), eclipse, timeScale);
                Double u1 = convert(eclipse.u1(), eclipse, timeScale);
                Double u2 = convert(eclipse.u2(), eclipse, timeScale);
                Double mx = convert(eclipse.mx(), eclipse, timeScale);
                Double u3 = convert(eclipse.u3(), eclipse, timeScale);
                Double u4 = convert(eclipse.u4(), eclipse, timeScale);
                Double p4 = convert(eclipse.p4(), eclipse, timeScale);

                hasil.add(new LunarEclipseLocalSummary(
                        thn,
                        bln,
                        // Kontak (JD) - sudah dikonversi TimeScale
                        p1, u1, u2, mx, u3, u4, p4,
                        // Altitude (nilai sebenarnya, TIDAK ikut TimeScale)
                        eclipse.altP1(), eclipse.altU1(), eclipse.altU2(), eclipse.altMx(),
                        eclipse.altU3(), eclipse.altU4(), eclipse.altP4(),
                        // Azimuth (nilai sebenarnya, TIDAK ikut TimeScale)
                        eclipse.azmP1(), eclipse.azmU1(), eclipse.azmU2(), eclipse.azmMx(),
                        eclipse.azmU3(), eclipse.azmU4(), eclipse.azmP4(),
                        // Durasi
                        eclipse.durasiPenumbral(), eclipse.durasiUmbral(), eclipse.durasiTotal(),
                        // Magnitudo
                        eclipse.magnitudePenumbral(), eclipse.magnitudeUmbral(),
                        // Radius
                        eclipse.radiusPenumbral(), eclipse.radiusUmbral(),
                        // Delta T
                        eclipse.deltaT(),
                        // Elemen Besselian
                        eclipse.besselian(),
                        // Ephemeris saat puncak
                        eclipse.sun(),
                        eclipse.moon(),
                        // Jenis gerhana
                        eclipse.jenis()));
            }
        }
        return hasil;
    }

    private static Double convert(Double jd, LunarEclipseLocalResult eclipse, TimeScale timeScale) {
        if (jd == null) {
            return null;
        }
        return switch (timeScale) {
            case JD_TD -> jd; // sudah TD
            case JD_UT -> jd - (eclipse.deltaT() != null ? eclipse.deltaT() : 0) / 86400.0;
        };
    }

    /** Data ephemeris Matahari &amp; Bulan saat puncak. */
    private record Ephemeris(EclipseEphemerisBody sunData, EclipseEphemerisBody moonData) {
    }

    private static Double safe(double v) {
        if (Double.isNaN(v) || !Double.isFinite(v)) {
            return null;
        }
        return v;
    }

    /**
     * Bagian "DATA EPHEMERIS SAAT PUNCAK" yang identik di Dart {@code lunarEclipseLocal} &amp;
     * {@code lunarEclipseGlobal}.
     */
    private Ephemeris ephemerisAtMax(double mx, SunFunction sn, MoonFunction mo) {
        EclipseEphemerisBody sunData = null;
        EclipseEphemerisBody moonData = null;

        if (Double.isFinite(mx)) {
            Double raS = safe(sn.sunGeocentricRightAscension(mx, 0));
            Double dcS = safe(sn.sunGeocentricDeclination(mx, 0));
            Double sdS = safe(sn.sunGeocentricSemidiameter(mx, 0));
            Double hpS = safe(sn.sunEquatorialHorizontalParallax(mx, 0));

            Double raM = safe(mo.moonGeocentricRightAscension(mx, 0));
            Double dcM = safe(mo.moonGeocentricDeclination(mx, 0));
            Double sdM = safe(mo.moonGeocentricSemidiameter(mx, 0));
            Double hpM = safe(mo.moonEquatorialHorizontalParallax(mx, 0));

            sunData = new EclipseEphemerisBody(
                    raS != null ? raS / 15.0 : null, // konversi ke jam
                    dcS,
                    sdS,
                    hpS);

            moonData = new EclipseEphemerisBody(
                    raM != null ? raM / 15.0 : null, // konversi ke jam
                    dcM,
                    sdM,
                    hpM);
        }

        return new Ephemeris(sunData, moonData);
    }
}
