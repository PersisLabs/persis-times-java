package io.github.persislabs.persistimes.service;

import io.github.persislabs.persistimes.core.Dart;
import io.github.persislabs.persistimes.core.astronomy.DynamicalTime;
import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.core.astronomy.MoonDistance;
import io.github.persislabs.persistimes.core.astronomy.MoonFunction;
import io.github.persislabs.persistimes.core.astronomy.SunFunction;
import io.github.persislabs.persistimes.core.astronomy.TimeScale;
import io.github.persislabs.persistimes.core.math.MathFunction;
import io.github.persislabs.persistimes.core.math.SafeMath;
import io.github.persislabs.persistimes.model.helpereclipse.EclipseEphemerisBody;
import io.github.persislabs.persistimes.model.helpereclipse.EclipseEphemerisBodyGlobal;
import io.github.persislabs.persistimes.model.solareclipse.SolarBesselianResult;
import io.github.persislabs.persistimes.model.solareclipse.SolarEclipseGlobalResult;
import io.github.persislabs.persistimes.model.solareclipse.SolarEclipseGlobalSummary;
import io.github.persislabs.persistimes.model.solareclipse.SolarEclipseLocalResult;
import io.github.persislabs.persistimes.model.solareclipse.SolarEclipseLocalSummary;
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
 * Time: 04.02
 */
/**
 * Port {@code SolarEclipseService} (persis_times/lib/src/service/solar_eclipse_service.dart).
 * Hisab gerhana Matahari dengan elemen Besselian: global (kontak P/U/C, jalur sentral)
 * dan lokal (kontak U1–U4 untuk satu lokasi). Waktu hasil berupa JD (TD dan UT).
 *
 * <p>Kode sengaja dipertahankan 1:1 dengan Dart (urutan operasi floating-point) agar hasil identik.
 */
public class SolarEclipseService {
    public final JulianDay julianDay = new JulianDay();
    public final DynamicalTime dynamicalTime = new DynamicalTime();

    public final SunFunction sn = new SunFunction();
    public final MathFunction mf = new MathFunction();
    public final MoonFunction mo = new MoonFunction();
    public final MoonDistance md = new MoonDistance();

    /** Elemen Besselian gerhana Matahari untuk bulan Hijriah tertentu; null bila tidak ada konjungsi gerhana. */
    public SolarBesselianResult sBesselian(int hijriMonth, int hijriYear) {
        double jdeSolarEclipse1 = mo.jdeEclipseModified(hijriMonth, hijriYear, 1);

        if (jdeSolarEclipse1 <= 0) {
            return null;
        }

        double jdeSolarEclipse2 =
                mf.floor(jdeSolarEclipse1) +
                (Dart.round((jdeSolarEclipse1 - mf.floor(jdeSolarEclipse1)) * 24)) / 24.0;

        double t0 =
                Dart.round(((jdeSolarEclipse2 + 0.5) - Math.floor(jdeSolarEclipse2 + 0.5)) * 24);

        double deltaT = dynamicalTime.deltaT(jdeSolarEclipse2);

        // === SUN ===
        double arSm2 = sn.sunGeocentricRightAscension(jdeSolarEclipse2 - 2.0 / 24, 0);
        double arSm1 = sn.sunGeocentricRightAscension(jdeSolarEclipse2 - 1.0 / 24, 0);
        double arS00 = sn.sunGeocentricRightAscension(jdeSolarEclipse2, 0);
        double arSp1 = sn.sunGeocentricRightAscension(jdeSolarEclipse2 + 1.0 / 24, 0);
        double arSp2 = sn.sunGeocentricRightAscension(jdeSolarEclipse2 + 2.0 / 24, 0);

        double dSm2 = sn.sunGeocentricDeclination(jdeSolarEclipse2 - 2.0 / 24, 0);
        double dSm1 = sn.sunGeocentricDeclination(jdeSolarEclipse2 - 1.0 / 24, 0);
        double dS00 = sn.sunGeocentricDeclination(jdeSolarEclipse2, 0);
        double dSp1 = sn.sunGeocentricDeclination(jdeSolarEclipse2 + 1.0 / 24, 0);
        double dSp2 = sn.sunGeocentricDeclination(jdeSolarEclipse2 + 2.0 / 24, 0);

        double rSm2 = sn.sunGeocentricDistance(jdeSolarEclipse2 - 2.0 / 24, 0, "AU");
        double rSm1 = sn.sunGeocentricDistance(jdeSolarEclipse2 - 1.0 / 24, 0, "AU");
        double rS00 = sn.sunGeocentricDistance(jdeSolarEclipse2, 0, "AU");
        double rSp1 = sn.sunGeocentricDistance(jdeSolarEclipse2 + 1.0 / 24, 0, "AU");
        double rSp2 = sn.sunGeocentricDistance(jdeSolarEclipse2 + 2.0 / 24, 0, "AU");

        // === MOON ===
        double arMm2 = mo.moonGeocentricRightAscension(jdeSolarEclipse2 - 2.0 / 24, 0);
        double arMm1 = mo.moonGeocentricRightAscension(jdeSolarEclipse2 - 1.0 / 24, 0);
        double arM00 = mo.moonGeocentricRightAscension(jdeSolarEclipse2, 0);
        double arMp1 = mo.moonGeocentricRightAscension(jdeSolarEclipse2 + 1.0 / 24, 0);
        double arMp2 = mo.moonGeocentricRightAscension(jdeSolarEclipse2 + 2.0 / 24, 0);

        double dMm2 = mo.moonGeocentricDeclination(jdeSolarEclipse2 - 2.0 / 24, 0);
        double dMm1 = mo.moonGeocentricDeclination(jdeSolarEclipse2 - 1.0 / 24, 0);
        double dM00 = mo.moonGeocentricDeclination(jdeSolarEclipse2, 0);
        double dMp1 = mo.moonGeocentricDeclination(jdeSolarEclipse2 + 1.0 / 24, 0);
        double dMp2 = mo.moonGeocentricDeclination(jdeSolarEclipse2 + 2.0 / 24, 0);

        double hpMm2 = mo.moonEquatorialHorizontalParallax(
            jdeSolarEclipse2 - 2.0 / 24,
            0
        );
        double hpMm1 = mo.moonEquatorialHorizontalParallax(
            jdeSolarEclipse2 - 1.0 / 24,
            0
        );
        double hpM00 = mo.moonEquatorialHorizontalParallax(jdeSolarEclipse2, 0);
        double hpMp1 = mo.moonEquatorialHorizontalParallax(
            jdeSolarEclipse2 + 1.0 / 24,
            0
        );
        double hpMp2 = mo.moonEquatorialHorizontalParallax(
            jdeSolarEclipse2 + 2.0 / 24,
            0
        );

        // === bm ===
        double bm2 =
                Math.sin(mf.rad(8.794 / 3600.0)) / rSm2 / Math.sin(mf.rad(hpMm2));
        double bm1 =
                Math.sin(mf.rad(8.794 / 3600.0)) / rSm1 / Math.sin(mf.rad(hpMm1));
        double b00 =
                Math.sin(mf.rad(8.794 / 3600.0)) / rS00 / Math.sin(mf.rad(hpM00));
        double bp1 =
                Math.sin(mf.rad(8.794 / 3600.0)) / rSp1 / Math.sin(mf.rad(hpMp1));
        double bp2 =
                Math.sin(mf.rad(8.794 / 3600.0)) / rSp2 / Math.sin(mf.rad(hpMp2));

        // === g1 ===
        double g1m2 =
                Math.cos(mf.rad(dSm2)) * Math.cos(mf.rad(arSm2)) -
                bm2 * Math.cos(mf.rad(dMm2)) * Math.cos(mf.rad(arMm2));
        double g1m1 =
                Math.cos(mf.rad(dSm1)) * Math.cos(mf.rad(arSm1)) -
                bm1 * Math.cos(mf.rad(dMm1)) * Math.cos(mf.rad(arMm1));
        double g100 =
                Math.cos(mf.rad(dS00)) * Math.cos(mf.rad(arS00)) -
                b00 * Math.cos(mf.rad(dM00)) * Math.cos(mf.rad(arM00));
        double g1p1 =
                Math.cos(mf.rad(dSp1)) * Math.cos(mf.rad(arSp1)) -
                bp1 * Math.cos(mf.rad(dMp1)) * Math.cos(mf.rad(arMp1));
        double g1p2 =
                Math.cos(mf.rad(dSp2)) * Math.cos(mf.rad(arSp2)) -
                bp2 * Math.cos(mf.rad(dMp2)) * Math.cos(mf.rad(arMp2));

        // === g2 ===
        double g2m2 =
                Math.cos(mf.rad(dSm2)) * Math.sin(mf.rad(arSm2)) -
                bm2 * Math.cos(mf.rad(dMm2)) * Math.sin(mf.rad(arMm2));
        double g2m1 =
                Math.cos(mf.rad(dSm1)) * Math.sin(mf.rad(arSm1)) -
                bm1 * Math.cos(mf.rad(dMm1)) * Math.sin(mf.rad(arMm1));
        double g200 =
                Math.cos(mf.rad(dS00)) * Math.sin(mf.rad(arS00)) -
                b00 * Math.cos(mf.rad(dM00)) * Math.sin(mf.rad(arM00));
        double g2p1 =
                Math.cos(mf.rad(dSp1)) * Math.sin(mf.rad(arSp1)) -
                bp1 * Math.cos(mf.rad(dMp1)) * Math.sin(mf.rad(arMp1));
        double g2p2 =
                Math.cos(mf.rad(dSp2)) * Math.sin(mf.rad(arSp2)) -
                bp2 * Math.cos(mf.rad(dMp2)) * Math.sin(mf.rad(arMp2));

        // === g3 ===
        double g3m2 = Math.sin(mf.rad(dSm2)) - bm2 * Math.sin(mf.rad(dMm2));
        double g3m1 = Math.sin(mf.rad(dSm1)) - bm1 * Math.sin(mf.rad(dMm1));
        double g300 = Math.sin(mf.rad(dS00)) - b00 * Math.sin(mf.rad(dM00));
        double g3p1 = Math.sin(mf.rad(dSp1)) - bp1 * Math.sin(mf.rad(dMp1));
        double g3p2 = Math.sin(mf.rad(dSp2)) - bp2 * Math.sin(mf.rad(dMp2));

        // === a ===
        double am2 = mf.mod(mf.deg(Math.atan2(g2m2, g1m2)), 360.0);
        double am1 = mf.mod(mf.deg(Math.atan2(g2m1, g1m1)), 360.0);
        double a00 = mf.mod(mf.deg(Math.atan2(g200, g100)), 360.0);
        double ap1 = mf.mod(mf.deg(Math.atan2(g2p1, g1p1)), 360.0);
        double ap2 = mf.mod(mf.deg(Math.atan2(g2p2, g1p2)), 360.0);

        // === d === (lambda TS `dm` → method privat dm)

        double dm2 = dm(g3m2, g1m2, g2m2);
        double dm1 = dm(g3m1, g1m1, g2m1);
        double d00 = dm(g300, g100, g200);
        double dp1 = dm(g3p1, g1p1, g2p1);
        double dp2 = dm(g3p2, g1p2, g2p2);

        // === gm === (lambda TS `gm` → method privat gm)

        double gm2 = gm(g1m2, g2m2, g3m2);
        double gm1 = gm(g1m1, g2m1, g3m1);
        double g00 = gm(g100, g200, g300);
        double gp1 = gm(g1p1, g2p1, g3p1);
        double gp2 = gm(g1p2, g2p2, g3p2);

        // === xm === (lambda TS `xm` → method privat xm)

        double xm2 = xm(dMm2, arMm2, am2, hpMm2);
        double xm1 = xm(dMm1, arMm1, am1, hpMm1);
        double x00 = xm(dM00, arM00, a00, hpM00);
        double xp1 = xm(dMp1, arMp1, ap1, hpMp1);
        double xp2 = xm(dMp2, arMp2, ap2, hpMp2);

        // === ym === (lambda TS `ym` → method privat ym)

        double ym2 = ym(dMm2, dm2, arMm2, am2, hpMm2);
        double ym1 = ym(dMm1, dm1, arMm1, am1, hpMm1);
        double y00 = ym(dM00, d00, arM00, a00, hpM00);
        double yp1 = ym(dMp1, dp1, arMp1, ap1, hpMp1);
        double yp2 = ym(dMp2, dp2, arMp2, ap2, hpMp2);

        // === zm === (lambda TS `zm` → method privat zm)

        double zm2 = zm(dMm2, dm2, arMm2, am2, hpMm2);
        double zm1 = zm(dMm1, dm1, arMm1, am1, hpMm1);
        double z00 = zm(dM00, d00, arM00, a00, hpM00);
        double zp1 = zm(dMp1, dp1, arMp1, ap1, hpMp1);
        double zp2 = zm(dMp2, dp2, arMp2, ap2, hpMp2);

        // === sin(f1,f2) ===
        double sinf1m2 = 0.004664026 / (gm2 * rSm2);
        double sinf1m1 = 0.004664026 / (gm1 * rSm1);
        double sinf100 = 0.004664026 / (g00 * rS00);
        double sinf1p1 = 0.004664026 / (gp1 * rSp1);
        double sinf1p2 = 0.004664026 / (gp2 * rSp2);

        double sinf2m2 = 0.004640784 / (gm2 * rSm2);
        double sinf2m1 = 0.004640784 / (gm1 * rSm1);
        double sinf200 = 0.004640784 / (g00 * rS00);
        double sinf2p1 = 0.004640784 / (gp1 * rSp1);
        double sinf2p2 = 0.004640784 / (gp2 * rSp2);

        // === tan(f1,f2) ===
        double tanf1m2 = Math.tan(Math.asin(sinf1m2));
        double tanf1m1 = Math.tan(Math.asin(sinf1m1));
        double tanf100 = Math.tan(Math.asin(sinf100));
        double tanf1p1 = Math.tan(Math.asin(sinf1p1));
        double tanf1p2 = Math.tan(Math.asin(sinf1p2));

        double tanf2m2 = Math.tan(Math.asin(sinf2m2));
        double tanf2m1 = Math.tan(Math.asin(sinf2m1));
        double tanf200 = Math.tan(Math.asin(sinf200));
        double tanf2p1 = Math.tan(Math.asin(sinf2p1));
        double tanf2p2 = Math.tan(Math.asin(sinf2p2));

        // === C1 & C2 ===
        double c1m2 = zm2 + 0.2724880 / sinf1m2;
        double c1m1 = zm1 + 0.2724880 / sinf1m1;
        double c100 = z00 + 0.2724880 / sinf100;
        double c1p1 = zp1 + 0.2724880 / sinf1p1;
        double c1p2 = zp2 + 0.2724880 / sinf1p2;

        double c2m2 = zm2 - 0.2722810 / sinf2m2;
        double c2m1 = zm1 - 0.2722810 / sinf2m1;
        double c200 = z00 - 0.2722810 / sinf200;
        double c2p1 = zp1 - 0.2722810 / sinf2p1;
        double c2p2 = zp2 - 0.2722810 / sinf2p2;

        // === l1 l2 ===
        double l1m2 = c1m2 * tanf1m2;
        double l1m1 = c1m1 * tanf1m1;
        double l100 = c100 * tanf100;
        double l1p1 = c1p1 * tanf1p1;
        double l1p2 = c1p2 * tanf1p2;

        double l2m2 = c2m2 * tanf2m2;
        double l2m1 = c2m1 * tanf2m1;
        double l200 = c200 * tanf200;
        double l2p1 = c2p1 * tanf2p1;
        double l2p2 = c2p2 * tanf2p2;

        // === GAST → mu ===
        double gastm2 = sn.greenwichApparentSiderialTime(
            jdeSolarEclipse2 - 2.0 / 24,
            0
        );
        double gastm1 = sn.greenwichApparentSiderialTime(
            jdeSolarEclipse2 - 1.0 / 24,
            0
        );
        double gast00 = sn.greenwichApparentSiderialTime(jdeSolarEclipse2, 0);
        double gastp1 = sn.greenwichApparentSiderialTime(
            jdeSolarEclipse2 + 1.0 / 24,
            0
        );
        double gastp2 = sn.greenwichApparentSiderialTime(
            jdeSolarEclipse2 + 2.0 / 24,
            0
        );

        double mum2 = mf.mod(gastm2 - am2, 360.0);
        double mum1 = mf.mod(gastm1 - am1, 360.0);
        double mu00 = mf.mod(gast00 - a00, 360.0);
        double mup1 = mf.mod(gastp1 - ap1, 360.0);
        double mup2 = mf.mod(gastp2 - ap2, 360.0);

        // ---------------- Hasil Interpolasi ----------------

        return new SolarBesselianResult(
                jdeSolarEclipse2,
                deltaT,
                t0,

                new double[] {
                        mf.interp5(xm2, xm1, x00, xp1, xp2, 0),
                        mf.interp5(xm2, xm1, x00, xp1, xp2, 1),
                        mf.interp5(xm2, xm1, x00, xp1, xp2, 2),
                        mf.interp5(xm2, xm1, x00, xp1, xp2, 3),
                        mf.interp5(xm2, xm1, x00, xp1, xp2, 4)
                },

                new double[] {
                        mf.interp5(ym2, ym1, y00, yp1, yp2, 0),
                        mf.interp5(ym2, ym1, y00, yp1, yp2, 1),
                        mf.interp5(ym2, ym1, y00, yp1, yp2, 2),
                        mf.interp5(ym2, ym1, y00, yp1, yp2, 3),
                        mf.interp5(ym2, ym1, y00, yp1, yp2, 4)
                },

                new double[] {
                        mf.interp5(dm2, dm1, d00, dp1, dp2, 0),
                        mf.interp5(dm2, dm1, d00, dp1, dp2, 1),
                        mf.interp5(dm2, dm1, d00, dp1, dp2, 2),
                        mf.interp5(dm2, dm1, d00, dp1, dp2, 3),
                        mf.interp5(dm2, dm1, d00, dp1, dp2, 4)
                },

                new double[] {
                        mf.interp5Angle(mum2, mum1, mu00, mup1, mup2, 0),
                        mf.interp5Angle(mum2, mum1, mu00, mup1, mup2, 1),
                        mf.interp5Angle(mum2, mum1, mu00, mup1, mup2, 2),
                        mf.interp5Angle(mum2, mum1, mu00, mup1, mup2, 3),
                        mf.interp5Angle(mum2, mum1, mu00, mup1, mup2, 4)
                },

                new double[] {
                        mf.interp5(l1m2, l1m1, l100, l1p1, l1p2, 0),
                        mf.interp5(l1m2, l1m1, l100, l1p1, l1p2, 1),
                        mf.interp5(l1m2, l1m1, l100, l1p1, l1p2, 2),
                        mf.interp5(l1m2, l1m1, l100, l1p1, l1p2, 3),
                        mf.interp5(l1m2, l1m1, l100, l1p1, l1p2, 4)
                },

                new double[] {
                        mf.interp5(l2m2, l2m1, l200, l2p1, l2p2, 0),
                        mf.interp5(l2m2, l2m1, l200, l2p1, l2p2, 1),
                        mf.interp5(l2m2, l2m1, l200, l2p1, l2p2, 2),
                        mf.interp5(l2m2, l2m1, l200, l2p1, l2p2, 3),
                        mf.interp5(l2m2, l2m1, l200, l2p1, l2p2, 4)
                },

                tanf100,
                tanf200);
    }

    // Lambda lokal TS di sBesselian (dm, gm, xm, ym, zm) → method privat (rumus & urutan operasi sama).

    private double dm(double g3, double g1, double g2) {
        return mf.deg(Math.atan(g3 / Math.sqrt(g1 * g1 + g2 * g2)));
    }

    private double gm(double g1, double g2, double g3) {
        return Math.sqrt(g1 * g1 + g2 * g2 + g3 * g3);
    }

    private double xm(double dM, double aM, double a, double hp) {
        return (Math.cos(mf.rad(dM)) * Math.sin(mf.rad(aM - a)))
                / Math.sin(mf.rad(hp));
    }

    private double ym(double dM, double d, double aM, double a, double hp) {
        return (Math.sin(mf.rad(dM)) * Math.cos(mf.rad(d))
                - Math.cos(mf.rad(dM))
                        * Math.sin(mf.rad(d))
                        * Math.cos(mf.rad(aM - a)))
                / Math.sin(mf.rad(hp));
    }

    private double zm(double dM, double d, double aM, double a, double hp) {
        return (Math.sin(mf.rad(dM)) * Math.sin(mf.rad(d))
                + Math.cos(mf.rad(dM))
                        * Math.cos(mf.rad(d))
                        * Math.cos(mf.rad(aM - a)))
                / Math.sin(mf.rad(hp));
    }

    /**
     * Gerhana Matahari lokal (kontak U1–U4) untuk satu lokasi; null bila tidak ada gerhana bulan itu.
     *
     * @param tmZn tidak dipakai di Dart
     */
    public SolarEclipseLocalResult solarEclipseLocal(int blnH, int thnH, double gLon, double gLat, double elev,
            double pres, double temp, double tmZn) {
        // CATATAN: parameter tmZn tidak dipakai di Dart.
        // 🔴 CEK DULU APAKAH ADA GERHANA
        SolarBesselianResult bessel = sBesselian(blnH, thnH);

        if (bessel == null || !bessel.isValid()) {
            return null;
        }

        // ===================== Variabel =====================
        double tMx = 0.0;
        double pi = 0.0;
        double S = 0.0;
        double C = 0.0;
        double xMx = 0.0;
        double yMx = 0.0;
        double dMx = 0.0;
        double muMx = 0.0;
        double l1Mx = 0.0;
        double l2Mx = 0.0;
        double xpMx = 0.0;
        double ypMx = 0.0;
        double hMx = 0.0;
        double pMx = 0.0;
        double qMx = 0.0;
        double rMx = 0.0;
        double prMx = 0.0;
        double qpMx = 0.0;
        double uMx = 0.0;
        double vMx = 0.0;
        double aMx = 0.0;
        double bMx = 0.0;
        double nMx = 0.0;
        double ppMx = 0.0;
        double aaMx = 0.0;

        // ===================== Data Besselian =====================
        double[] x = bessel.x;
        double[] y = bessel.y;
        double[] d = bessel.d;
        double[] mu = bessel.mu;
        double[] l1 = bessel.l1;
        double[] l2 = bessel.l2;
        double tanf1 = bessel.tanf1;
        double tanf2 = bessel.tanf2;
        double deltaT = bessel.deltaT;
        double t0 = bessel.t0;
        double jde2 = bessel.jde;

        tMx += ppMx;
        // ===================== Iterasi 5 kali =====================
        for (int i = 1; i <= 5; i++) {
            pi = Math.atan(0.99664719 * Math.tan(mf.rad(gLat)));

            S = 0.99664719 * Math.sin(pi) + (elev / 6378140) * Math.sin(mf.rad(gLat));
            C = Math.cos(pi) + (elev / 6378140) * Math.cos(mf.rad(gLat));

            xMx =
                    x[0] +
                    x[1] * tMx +
                    x[2] * tMx * tMx +
                    x[3] * tMx * tMx * tMx +
                    x[4] * tMx * tMx * tMx * tMx;
            yMx =
                    y[0] +
                    y[1] * tMx +
                    y[2] * tMx * tMx +
                    y[3] * tMx * tMx * tMx +
                    y[4] * tMx * tMx * tMx * tMx;
            dMx =
                    d[0] +
                    d[1] * tMx +
                    d[2] * tMx * tMx +
                    d[3] * tMx * tMx * tMx +
                    d[4] * tMx * tMx * tMx * tMx;

            muMx =
                    mu[0] +
                    mu[1] * tMx +
                    mu[2] * tMx * tMx +
                    mu[3] * tMx * tMx * tMx +
                    mu[4] * tMx * tMx * tMx * tMx;

            l1Mx =
                    l1[0] +
                    l1[1] * tMx +
                    l1[2] * tMx * tMx +
                    l1[3] * tMx * tMx * tMx +
                    l1[4] * tMx * tMx * tMx * tMx;
            l2Mx =
                    l2[0] +
                    l2[1] * tMx +
                    l2[2] * tMx * tMx +
                    l2[3] * tMx * tMx * tMx +
                    l2[4] * tMx * tMx * tMx * tMx;

            xpMx =
                    x[1] +
                    2 * x[2] * tMx +
                    3 * x[3] * tMx * tMx +
                    4 * x[4] * tMx * tMx * tMx;
            ypMx =
                    y[1] +
                    2 * y[2] * tMx +
                    3 * y[3] * tMx * tMx +
                    4 * y[4] * tMx * tMx * tMx;

            hMx = mf.rad(muMx + gLon - 0.00417807 * deltaT);

            pMx = C * Math.sin(hMx);
            qMx =
                    S * Math.cos(mf.rad(dMx)) - C * Math.cos(hMx) * Math.sin(mf.rad(dMx));
            rMx =
                    S * Math.sin(mf.rad(dMx)) + C * Math.cos(hMx) * Math.cos(mf.rad(dMx));

            prMx = 0.01745329 * mu[1] * C * Math.cos(hMx);
            qpMx = 0.01745329 * (mu[1] * pMx * Math.sin(mf.rad(dMx)) - rMx * d[1]);

            uMx = xMx - pMx;
            vMx = yMx - qMx;

            aMx = xpMx - prMx;
            bMx = ypMx - qpMx;

            nMx = aMx * aMx + bMx * bMx;

            ppMx = -(uMx * aMx + vMx * bMx) / nMx;
            tMx += ppMx;
        }

        // ===================== Waktu maksimum gerhana =====================
        aaMx = t0 + tMx - deltaT / 3600.0;
        double jdSolarMx = mf.floor(jde2 + 0.5) - 0.5 + (aaMx / 24.0);

        // ===================== Magnitude & Obskurasi =====================
        double mm = Math.sqrt(uMx * uMx + vMx * vMx);
        double l1p = l1Mx - rMx * tanf1;
        double l2p = l2Mx - rMx * tanf2;

        double mag = (l1p - mm) / (l1p + l2p);

        if (mag <= 0) {
            return new SolarEclipseLocalResult(
                    false, "Tidak terjadi gerhana", bessel,
                    null, null, null, null, null, null, null, null, null, null,
                    null, null, null, null, null, null, null, null, null, null,
                    null, null, null, null, "TIDAK TERJADI GERHANA", null, null);
        }

        double nn = Math.sqrt(nMx);
        double zz = (aMx * vMx - uMx * bMx) / (nn * l1p);
        double tau = (l1p / nn) * Math.sqrt(1 - zz * zz);

        double rpMx = 2 * mm / (l1p + l2p);
        double spMx = (l1p - l2p) / (l1p + l2p);

        double yy = (spMx * spMx + rpMx * rpMx - 1) / (2 * rpMx * spMx);
        double zp = (rpMx * rpMx - spMx * spMx + 1) / (2 * rpMx);

        double bb = (yy < -1)
                ? Math.PI
                : (yy > 1)
                ? 0.0
                : Math.acos(yy);

        double cc = (zp < -1)
                ? Math.PI
                : (zp > 1)
                ? 0.0
                : Math.acos(zp);

        double obs =
                ((spMx * spMx * (bb - Math.sin(2 * bb) / 2) +
                                (cc - Math.sin(2 * cc) / 2)) /
                        Math.PI) *
                100.0;

        // ===================== Jenis Gerhana =====================
        String jSE;

        if (mag > 0.0 && mm > Math.abs(l2p)) {
            jSE = "GERHANA MATAHARI SEBAGIAN";
        } else if (mag > 0.0 && mm < Math.abs(l2p) && l2p < 0.0) {
            jSE = "GERHANA MATAHARI TOTAL";
        } else if (mag > 0.0 && mm < Math.abs(l2p) && l2p > 0.0) {
            jSE = "GERHANA MATAHARI CINCIN";
        } else {
            jSE = "TIDAK TERJADI GERHANA";
        }

        double mag3 = (jSE.equals("GERHANA MATAHARI SEBAGIAN")) ? mag : spMx;

        // // Hisab Kontak U2 dan U3
        // final double qq = (aMx * vMx - uMx * bMx) / (nn * l2p);
        // final double t2 = ((l2p / nn) * Math.sqrt(1 - qq * qq)).abs();
        // final double aU2 = aaMx - t2;
        // final double aU3 = aaMx + t2;
        // final double jdSolarU2 = Math.floor(jde2 + 0.5) - 0.5 + (aU2 / 24.0);
        // final double jdSolarU3 = Math.floor(jde2 + 0.5) - 0.5 + (aU3 / 24.0);

        // =====================
        // Hisab Kontak U2 dan U3
        // =====================

        Double jdSolarU2 = null;
        Double jdSolarU3 = null;

        if (mm < Math.abs(l2p)) {
            double qq = (aMx * vMx - uMx * bMx) / (nn * l2p);

            double inside = 1 - qq * qq;

            if (inside >= 0) {
                double t2 = Math.abs((l2p / nn) * Math.sqrt(inside));

                double aU2 = aaMx - t2;
                double aU3 = aaMx + t2;

                jdSolarU2 = Math.floor(jde2 + 0.5) - 0.5 + (aU2 / 24.0);

                jdSolarU3 = Math.floor(jde2 + 0.5) - 0.5 + (aU3 / 24.0);
            }
        }

        // =======================
        // Hisab Kontak U1
        // =======================

        double jdSolarU1;

        double t = 0.0;
        double aaU1;
        double tU1;

        double xU1 = 0.0;
        double yU1 = 0.0;
        double dU1 = 0.0;
        double muU1 = 0.0;
        double l1U1 = 0.0;
        double xpU1 = 0.0;
        double ypU1 = 0.0;
        double hU1 = 0.0;
        double pU1 = 0.0;
        double qU1 = 0.0;
        double rU1 = 0.0;
        double prU1 = 0.0;
        double qpU1 = 0.0;
        double uU1 = 0.0;
        double vU1 = 0.0;
        double aU1 = 0.0;
        double bU1 = 0.0;
        double nU1 = 0.0;
        double nnU1 = 0.0;
        double l1pU1 = 0.0;
        double mmU1 = 0.0;
        double ppU1 = 0.0;

        // CATATAN: iterasi U1/U4 dimulai dari t = 0 ± tau (bukan tMx ± tau) — dipertahankan sesuai Dart.
        tU1 = t - tau;

        for (int i = 0; i < 5; i++) {
            // CATATAN (port Java): `pi` lokal loop TS diganti nama `piL` (Java melarang shadowing variabel lokal `pi`).
            double piL = Math.atan(0.99664719 * Math.tan(mf.rad(gLat)));
            double s =
                    0.99664719 * Math.sin(piL) + (elev / 6378140) * Math.sin(mf.rad(gLat));
            double c = Math.cos(piL) + (elev / 6378140) * Math.cos(mf.rad(gLat));

            xU1 =
                    x[0] +
                    x[1] * tU1 +
                    x[2] * tU1 * tU1 +
                    x[3] * tU1 * tU1 * tU1 +
                    x[4] * tU1 * tU1 * tU1 * tU1;

            yU1 =
                    y[0] +
                    y[1] * tU1 +
                    y[2] * tU1 * tU1 +
                    y[3] * tU1 * tU1 * tU1 +
                    y[4] * tU1 * tU1 * tU1 * tU1;

            dU1 =
                    d[0] +
                    d[1] * tU1 +
                    d[2] * tU1 * tU1 +
                    d[3] * tU1 * tU1 * tU1 +
                    d[4] * tU1 * tU1 * tU1 * tU1;

            muU1 =
                    mu[0] +
                    mu[1] * tU1 +
                    mu[2] * tU1 * tU1 +
                    mu[3] * tU1 * tU1 * tU1 +
                    mu[4] * tU1 * tU1 * tU1 * tU1;

            l1U1 =
                    l1[0] +
                    l1[1] * tU1 +
                    l1[2] * tU1 * tU1 +
                    l1[3] * tU1 * tU1 * tU1 +
                    l1[4] * tU1 * tU1 * tU1 * tU1;

            // l2U1 =
            //     l2[0] +
            //     l2[1] * tU1 +
            //     l2[2] * tU1 * tU1 +
            //     l2[3] * tU1 * tU1 * tU1 +
            //     l2[4] * tU1 * tU1 * tU1 * tU1;

            xpU1 =
                    x[1] +
                    2 * x[2] * tU1 +
                    3 * x[3] * tU1 * tU1 +
                    4 * x[4] * tU1 * tU1 * tU1;

            ypU1 =
                    y[1] +
                    2 * y[2] * tU1 +
                    3 * y[3] * tU1 * tU1 +
                    4 * y[4] * tU1 * tU1 * tU1;

            hU1 = mf.rad(muU1 + gLon - 0.00417807 * deltaT);
            pU1 = c * Math.sin(hU1);
            qU1 =
                    s * Math.cos(mf.rad(dU1)) - c * Math.cos(hU1) * Math.sin(mf.rad(dU1));
            rU1 =
                    s * Math.sin(mf.rad(dU1)) + c * Math.cos(hU1) * Math.cos(mf.rad(dU1));

            prU1 = 0.01745329 * mu[1] * c * Math.cos(hU1);
            qpU1 = 0.01745329 * (mu[1] * pU1 * Math.sin(mf.rad(dU1)) - rU1 * d[1]);

            uU1 = xU1 - pU1;
            vU1 = yU1 - qU1;
            aU1 = xpU1 - prU1;
            bU1 = ypU1 - qpU1;

            nU1 = aU1 * aU1 + bU1 * bU1;
            nnU1 = Math.sqrt(nU1);

            l1pU1 = l1U1 - rU1 * tanf1;
            mmU1 = (aU1 * vU1 - uU1 * bU1) / (nnU1 * l1pU1);
            ppU1 =
                    -(uU1 * aU1 + vU1 * bU1) / nU1 -
                    (l1pU1 / nnU1) * Math.sqrt(1 - mmU1 * mmU1);

            tU1 += ppU1;
        }

        // CATATAN: koreksi ppU1 terakhir sudah ditambahkan ke tU1 di dalam loop, lalu ditambahkan lagi di sini
        // CATATAN: (dihitung dua kali) — dipertahankan sesuai Dart. Sama untuk U4.
        aaU1 = tU1 + ppU1 - deltaT / 3600.0;
        //jdSolarU1 = jde2.floorToDouble() + 0.5 + ((t0 + aaU1) / 24.0);
        jdSolarU1 = Math.floor(jde2 + 0.5) - 0.5 + ((t0 + aaU1) / 24.0);

        // =======================
        // Hisab Kontak U4
        // =======================

        double jdSolarU4;
        double aaU4;
        double tU4;

        double xU4 = 0.0;
        double yU4 = 0.0;
        double dU4 = 0.0;
        double muU4 = 0.0;
        double l1U4 = 0.0;
        double xpU4 = 0.0;
        double ypU4 = 0.0;
        double hU4 = 0.0;
        double pU4 = 0.0;
        double qU4 = 0.0;
        double rU4 = 0.0;
        double prU4 = 0.0;
        double qpU4 = 0.0;
        double uU4 = 0.0;
        double vU4 = 0.0;
        double aU4 = 0.0;
        double bU4 = 0.0;
        double nU4 = 0.0;
        double nnU4 = 0.0;
        double l1pU4 = 0.0;
        double mmU4 = 0.0;
        double ppU4 = 0.0;

        tU4 = t + tau;

        for (int i = 0; i < 5; i++) {
            // CATATAN (port Java): `pi` lokal loop TS diganti nama `piL` (Java melarang shadowing variabel lokal `pi`).
            double piL = Math.atan(0.99664719 * Math.tan(mf.rad(gLat)));
            double s =
                    0.99664719 * Math.sin(piL) + (elev / 6378140) * Math.sin(mf.rad(gLat));
            double c = Math.cos(piL) + (elev / 6378140) * Math.cos(mf.rad(gLat));

            xU4 =
                    x[0] +
                    x[1] * tU4 +
                    x[2] * tU4 * tU4 +
                    x[3] * tU4 * tU4 * tU4 +
                    x[4] * tU4 * tU4 * tU4 * tU4;

            yU4 =
                    y[0] +
                    y[1] * tU4 +
                    y[2] * tU4 * tU4 +
                    y[3] * tU4 * tU4 * tU4 +
                    y[4] * tU4 * tU4 * tU4 * tU4;

            dU4 =
                    d[0] +
                    d[1] * tU4 +
                    d[2] * tU4 * tU4 +
                    d[3] * tU4 * tU4 * tU4 +
                    d[4] * tU4 * tU4 * tU4 * tU4;

            muU4 =
                    mu[0] +
                    mu[1] * tU4 +
                    mu[2] * tU4 * tU4 +
                    mu[3] * tU4 * tU4 * tU4 +
                    mu[4] * tU4 * tU4 * tU4 * tU4;

            l1U4 =
                    l1[0] +
                    l1[1] * tU4 +
                    l1[2] * tU4 * tU4 +
                    l1[3] * tU4 * tU4 * tU4 +
                    l1[4] * tU4 * tU4 * tU4 * tU4;

            // l2U4 =
            //     l2[0] +
            //     l2[1] * tU4 +
            //     l2[2] * tU4 * tU4 +
            //     l2[3] * tU4 * tU4 * tU4 +
            //     l2[4] * tU4 * tU4 * tU4 * tU4;

            xpU4 =
                    x[1] +
                    2 * x[2] * tU4 +
                    3 * x[3] * tU4 * tU4 +
                    4 * x[4] * tU4 * tU4 * tU4;

            ypU4 =
                    y[1] +
                    2 * y[2] * tU4 +
                    3 * y[3] * tU4 * tU4 +
                    4 * y[4] * tU4 * tU4 * tU4;

            hU4 = mf.rad(muU4 + gLon - 0.00417807 * deltaT);
            pU4 = c * Math.sin(hU4);
            qU4 =
                    s * Math.cos(mf.rad(dU4)) - c * Math.cos(hU4) * Math.sin(mf.rad(dU4));
            rU4 =
                    s * Math.sin(mf.rad(dU4)) + c * Math.cos(hU4) * Math.cos(mf.rad(dU4));

            prU4 = 0.01745329 * mu[1] * c * Math.cos(hU4);
            qpU4 = 0.01745329 * (mu[1] * pU4 * Math.sin(mf.rad(dU4)) - rU4 * d[1]);

            uU4 = xU4 - pU4;
            vU4 = yU4 - qU4;
            aU4 = xpU4 - prU4;
            bU4 = ypU4 - qpU4;

            nU4 = aU4 * aU4 + bU4 * bU4;
            nnU4 = Math.sqrt(nU4);
            l1pU4 = l1U4 - rU4 * tanf1;
            mmU4 = (aU4 * vU4 - uU4 * bU4) / (nnU4 * l1pU4);

            ppU4 =
                    -(uU4 * aU4 + vU4 * bU4) / nU4 +
                    (l1pU4 / nnU4) * Math.sqrt(1 - mmU4 * mmU4);

            tU4 += ppU4;
        }

        aaU4 = tU4 + ppU4 - deltaT / 3600.0;
        jdSolarU4 = Math.floor(jde2 + 0.5) - 0.5 + ((t0 + aaU4) / 24.0);

        double durG = (jdSolarU4 - jdSolarU1) * 24.0;

        Double durT = (jdSolarU2 != null && jdSolarU3 != null)
                ? (jdSolarU3 - jdSolarU2) * 24.0
                : null;

        //double durT = (jdSolarU3 - jdSolarU2) * 24.0;

        // Hisab Azimuth tiap kontak
        double azmU1 = sn.sunTopocentricAzimuth(
            jdSolarU1,
            0.0,
            gLon,
            gLat,
            elev
        );

        Double azmU2 = jdSolarU2 != null
                ? sn.sunTopocentricAzimuth(jdSolarU2, 0.0, gLon, gLat, elev)
                : null;

        double azmMx = sn.sunTopocentricAzimuth(
            jdSolarMx,
            0.0,
            gLon,
            gLat,
            elev
        );

        Double azmU3 = jdSolarU3 != null
                ? sn.sunTopocentricAzimuth(jdSolarU3, 0.0, gLon, gLat, elev)
                : null;

        double azmU4 = sn.sunTopocentricAzimuth(
            jdSolarU4,
            0.0,
            gLon,
            gLat,
            elev
        );

        // Hisab Altitude tiap kontak
        double altU1 = sn.sunTopocentricAltitude(
            jdSolarU1,
            0.0,
            gLon,
            gLat,
            elev,
            pres,
            temp,
            "htc"
        );

        Double altU2 = jdSolarU2 != null
                ? sn.sunTopocentricAltitude(
                        jdSolarU2,
                        0.0,
                        gLon,
                        gLat,
                        elev,
                        pres,
                        temp,
                        "htc"
                    )
                : null;

        double altMx = sn.sunTopocentricAltitude(
            jdSolarMx,
            0.0,
            gLon,
            gLat,
            elev,
            pres,
            temp,
            "htc"
        );

        Double altU3 = jdSolarU3 != null
                ? sn.sunTopocentricAltitude(
                        jdSolarU3,
                        0.0,
                        gLon,
                        gLat,
                        elev,
                        pres,
                        temp,
                        "htc"
                    )
                : null;

        double altU4 = sn.sunTopocentricAltitude(
            jdSolarU4,
            0.0,
            gLon,
            gLat,
            elev,
            pres,
            temp,
            "htc"
        );

        // ================== Data matahari saat maximum=====================
        double raS = sn.sunGeocentricRightAscension(jdSolarMx, 0);
        double dcS = sn.sunGeocentricDeclination(jdSolarMx, 0);
        double sdS = sn.sunGeocentricSemidiameter(jdSolarMx, 0);
        double hpS = sn.sunEquatorialHorizontalParallax(jdSolarMx, 0);

        // ================== Data bulan saat maximum=====================
        double raM = mo.moonGeocentricRightAscension(jdSolarMx, 0);
        double dcM = mo.moonGeocentricDeclination(jdSolarMx, 0);
        double sdM = mo.moonGeocentricSemidiameter(jdSolarMx, 0);
        double hpM = mo.moonEquatorialHorizontalParallax(jdSolarMx, 0);

        // Hitung deltaT dalam hari untuk konversi TD -> UT
        double deltaTDays = (bessel.deltaT != null ? bessel.deltaT : 0) / 86400.0;

        return new SolarEclipseLocalResult(
                true,
                "Ada gerhana",
                bessel,

                // === WAKTU TD (UT + deltaT) ===
                jdSolarU1 + deltaTDays, // ✅ UT + deltaT = TD
                jdSolarU2 != null ? jdSolarU2 + deltaTDays : null,
                jdSolarMx + deltaTDays,
                jdSolarU3 != null ? jdSolarU3 + deltaTDays : null,
                jdSolarU4 + deltaTDays,

                // === WAKTU UT (sudah terkoreksi deltaT) ===
                jdSolarU1,
                jdSolarU2,
                jdSolarMx,
                jdSolarU3,
                jdSolarU4,

                // === ALTITUDE & AZIMUTH ===
                altU1,
                altU2,
                altMx,
                altU3,
                altU4,
                azmU1,
                azmU2,
                azmMx,
                azmU3,
                azmU4,

                // === EPHEMERIS (DIPISAH) ===
                new EclipseEphemerisBody(raS / 15, dcS, sdS, hpS),
                new EclipseEphemerisBody(raM / 15, dcM, sdM, hpM),

                // === PARAMETER ===
                mag3,
                obs,
                jSE,
                durG,
                durT);
    }

    //GERHANA MATAHARI GLOBAL

    /** Gerhana Matahari global (kontak P1–P4, U1–U4, C1–C2, jalur sentral); null bila tidak ada gerhana. */
    public SolarEclipseGlobalResult solarEclipseGlobal(int blnH, int thnH) {
        // 🔴 CEK DULU APAKAH ADA GERHANA
        SolarBesselianResult bessel = sBesselian(blnH, thnH);

        if (bessel == null || !bessel.isValid()) {
            return null;
        }

        // ===================== Data Besselian =====================
        double t0 = bessel.t0;
        double dt = bessel.deltaT;
        double jde2 = bessel.jde;
        double[] x = bessel.x;
        double[] y = bessel.y;
        double[] d = bessel.d;
        double[] mu = bessel.mu;
        double[] l1 = bessel.l1;
        double[] l2 = bessel.l2;
        double tanf1 = bessel.tanf1;
        double tanf2 = bessel.tanf2;

        double xMx = 0.0;
        double yMx = 0.0;
        double dMx = 0.0;
        double muMx = 0.0;
        double xpMx = 0.0;
        double ypMx = 0.0;

        double mbMx;
        double msMx = 0.0;
        double nbMx;
        double nsMx;

        double tuMx = 0.0;
        double tMx = 0.0;
        double mXTD;
        double mXUT;

        tMx += tuMx;

        for (int i = 1; i <= 7; i++) {
            xMx =
                    x[0] +
                    x[1] * tMx +
                    x[2] * tMx * tMx +
                    x[3] * tMx * tMx * tMx +
                    x[4] * tMx * tMx * tMx * tMx;

            yMx =
                    y[0] +
                    y[1] * tMx +
                    y[2] * tMx * tMx +
                    y[3] * tMx * tMx * tMx +
                    y[4] * tMx * tMx * tMx * tMx;

            dMx =
                    d[0] +
                    d[1] * tMx +
                    d[2] * tMx * tMx +
                    d[3] * tMx * tMx * tMx +
                    d[4] * tMx * tMx * tMx * tMx;

            muMx =
                    mu[0] +
                    mu[1] * tMx +
                    mu[2] * tMx * tMx +
                    mu[3] * tMx * tMx * tMx +
                    mu[4] * tMx * tMx * tMx * tMx;

            xpMx =
                    x[1] +
                    2 * x[2] * tMx +
                    3 * x[3] * tMx * tMx +
                    4 * x[4] * tMx * tMx * tMx;

            ypMx =
                    y[1] +
                    2 * y[2] * tMx +
                    3 * y[3] * tMx * tMx +
                    4 * y[4] * tMx * tMx * tMx;

            mbMx = mf.mod(mf.deg(Math.atan2(yMx, xMx)), 360.0);
            msMx = SafeMath.sqrt(xMx * xMx + yMx * yMx);

            nbMx = mf.mod(mf.deg(Math.atan2(ypMx, xpMx)), 360.0);
            nsMx = SafeMath.sqrt(xpMx * xpMx + ypMx * ypMx);

            tuMx = -SafeMath.safeDiv(msMx * Math.cos(mf.rad(mbMx - nbMx)), nsMx);
            tMx += tuMx;
        }

        mXTD = mf.mod(t0 + tMx, 24.0);
        mXUT = mf.mod(t0 + tMx - dt / 3600.0, 24.0);

        // ==========================
        // Tipe, Jenis, Durasi Gerhana
        // ==========================

        // CATATAN: l1/l2 saat puncak dievaluasi pada tuMx (koreksi iterasi terakhir, ≈ 0), bukan tMx — sesuai Dart.
        double l1Mx =
                l1[0] +
                l1[1] * tuMx +
                l1[2] * tuMx * tuMx +
                l1[3] * tuMx * tuMx * tuMx +
                l1[4] * tuMx * tuMx * tuMx * tuMx;

        double l2Mx =
                l2[0] +
                l2[1] * tuMx +
                l2[2] * tuMx * tuMx +
                l2[3] * tuMx * tuMx * tuMx +
                l2[4] * tuMx * tuMx * tuMx * tuMx;

        String jse = null;

        if (msMx < 0.9972) {
            if (l2Mx < 0) {
                jse = "Sentral Total";
            } else if (l2Mx > 0.0047) {
                jse = "Sentral Cincin";
            } else {
                jse = "Sentral Hybrid";
            }
        // CATATAN: msMx tepat 0.9972 jatuh ke cabang "Tidak ada gerhana"; cabang terakhir di bawah bisa memberi
        // CATATAN: jenis "" namun tetap `ada: true` bila magnitudo > 0 — sesuai Dart.
        } else if (msMx > 0.9972) {
            if (l2Mx < 0 && msMx < (Math.abs(l2Mx) + 0.9972)) {
                jse = "Non Sentral Total";
            } else if (l2Mx > 0 && msMx < (Math.abs(l2Mx) + 0.9972)) {
                jse = "Non Sentral Cincin";
            } else if (msMx < (Math.abs(l2Mx) + 1.5433)) {
                jse = "Non Sentral Sebagian";
            } else {
                jse = "";
            }
        } else {
            jse = "Tidak ada gerhana";
        }

        // ==========================
        // Koordinat puncak gerhana
        // ==========================

        double a = 6378137.0;
        double b = 6356752.0;
        double f = (a - b) / a;
        double e2 = (2 * f) - (f * f);

        double ba = b / a;
        double ab = a / b;

        // CATATAN: rumus baku memakai cos²(d); Dart memakai cos(d) — dipertahankan.
        double rho0 = SafeMath.sqrt(1 - e2 * Math.cos(mf.rad(dMx)));
        double d1Mx = mf.deg(
            Math.atan(
                SafeMath.safeDiv(Math.sin(mf.rad(dMx)), (Math.cos(mf.rad(dMx)) * ba))
            )
        );

        double y1Mx = SafeMath.safeDiv(yMx, rho0);
        double m1Mx = SafeMath.sqrt(xMx * xMx + y1Mx * y1Mx);
        double y2Mx = SafeMath.safeDiv(y1Mx, m1Mx);

        double bBig = SafeMath.sqrt(
            Math.max(0.0, 1 - xMx * xMx - y1Mx * y1Mx)
        );

        double pi1Mx = (msMx < 0.9972)
                ? mf.deg(
                        SafeMath.asin(
                            y1Mx * Math.cos(mf.rad(d1Mx)) + bBig * Math.sin(mf.rad(d1Mx))
                        )
                    )
                : mf.deg(SafeMath.asin(y2Mx * Math.cos(mf.rad(d1Mx))));

        double piMx = mf.deg(
            Math.atan(ab * Math.tan(mf.rad(pi1Mx)))
        ); //Lintang

        double x2Mx = (msMx < 0.9972)
                ? -y1Mx * Math.sin(mf.rad(d1Mx)) + bBig * Math.cos(mf.rad(d1Mx))
                : -y1Mx * Math.sin(mf.rad(d1Mx));

        double haMx = mf.mod(mf.deg(Math.atan2(xMx, x2Mx)), 360.0);

        double calc = haMx - muMx + (0.004178 * dt);
        double ldMx = (calc > 180)
                ? calc - 360
                : (calc < -180 ? calc + 360 : calc); //bujur

        // ==========================
        double l1pMx = l1Mx - bBig * tanf1;
        double l2pMx = l2Mx - bBig * tanf2;

        double pp = mf.rad(mu[1]);

        double aa = ypMx - pp * xMx * Math.sin(mf.rad(dMx));

        double bb = xpMx + pp * yMx * Math.sin(mf.rad(dMx));

        double cc = bb - pp * bBig * Math.cos(mf.rad(dMx));

        double ns1 = SafeMath.sqrt(cc * cc + aa * aa);

        double dur = SafeMath.safeDiv(mf.abs(7200 * l2pMx), ns1) / 3600.0;

        // ==========================
        // Azimuth & Altitude puncak gerhana
        // ==========================

        double altMx = mf.deg(
            SafeMath.asin(
                Math.sin(mf.rad(piMx)) * Math.sin(mf.rad(dMx)) +
                        Math.cos(mf.rad(piMx)) *
                                Math.cos(mf.rad(dMx)) *
                                Math.cos(mf.rad(haMx))
            )
        );

        double azmMx = mf.mod(
            mf.deg(
                        Math.atan2(
                            Math.sin(mf.rad(haMx)),
                            Math.cos(mf.rad(haMx)) * Math.sin(mf.rad(piMx)) -
                                    Math.tan(mf.rad(dMx)) * Math.cos(mf.rad(piMx))
                        )
                    ) +
                    180,
            360.0
        );

        // ==========================
        // Magnitudo gerhana
        // ==========================

        double rho = SafeMath.safeDiv(msMx, m1Mx);

        double ddd = msMx - rho;

        double mag1 = SafeMath.safeDiv(l1pMx - l2pMx, l1pMx + l2pMx);

        double mag2 = SafeMath.safeDiv(l1Mx - ddd, l1Mx + l2Mx);

        double mag = (msMx < 0.9972) ? mag1 : mag2;

        if (mag <= 0) {
            return new SolarEclipseGlobalResult(
                    false, null, bessel,
                    null, null, null, null, null, null, null, null, null, null, null,
                    null, null, null, null, null, null, null, null, null, null, null,
                    null, null, null, null, null, null, null, null, null, null, null,
                    null, null, null, null, null, null, null, null, null, null, null,
                    null, null, null, null, null, null, null, null, null, null, null,
                    null, null, null, null, null, null, null, null, null, null, null,
                    null, jse, null, null, null, null);
        }
        // ==========================
        // Lebar gerhana
        // ==========================

        double kk = SafeMath.sqrt(
            bBig * bBig + Math.pow(SafeMath.safeDiv((xMx * cc + yMx * aa), ns1), 2.0)
        );

        double wd = mf.abs(SafeMath.safeDiv(12756 * l2pMx, kk));

        // ==========================
        // Obskurasi (belum)
        // ==========================

        double jdSolarEclipseMxTD = mf.floor(jde2 - 0.5) + 0.5 + mXTD / 24.0;

        double jdSolarEclipseMxUT = mf.floor(jde2 - 0.5) + 0.5 + mXUT / 24.0;

        //Data MATAHARI DAN BULAN SAAT PUNCAK GERHANA
        //(ra: raS / 15, dec: dcS, sd: sdS, hp: hpS),

        double raS = sn.sunGeocentricRightAscension(jdSolarEclipseMxTD, 0);
        double dcS = sn.sunGeocentricDeclination(jdSolarEclipseMxTD, 0);
        double sdS = sn.sunGeocentricSemidiameter(jdSolarEclipseMxTD, 0);
        double hpS = sn.sunEquatorialHorizontalParallax(jdSolarEclipseMxTD, 0);

        double raM = mo.moonGeocentricRightAscension(jdSolarEclipseMxTD, 0);
        double dcM = mo.moonGeocentricDeclination(jdSolarEclipseMxTD, 0);
        double sdM = mo.moonGeocentricSemidiameter(jdSolarEclipseMxTD, 0);
        double hpM = mo.moonEquatorialHorizontalParallax(jdSolarEclipseMxTD, 0);

        boolean central = msMx < 0.9972;


        // CATATAN (port Java): variabel kontak P/U/C (nullable) dan blok hisab tiap kontak dipindah ke kelas
        // GlobalContacts agar method tidak melampaui batas 64 KB bytecode JVM. Urutan operasi tidak berubah.
        GlobalContacts g = new GlobalContacts(t0, dt, jde2, x, y, d, mu, l1, l2, e2, ba, ab);

        if (central) {
            //KONTAK P1 & P4
            g.contactP1P4();

            //KONTAK P2 & P3
            g.contactP2P3();

            //KONTAK U1, U2, U3, U4
            g.contactU1();
            g.contactU2();
            g.contactU3();
            g.contactU4();

            g.contactC1();
            g.contactC2();
        } else {
            // hanya P1 dan P4
            // CATATAN (port Java): blok Dart/TS di cabang ini identik baris per baris dengan blok P1 & P4 di cabang
            // sentral, sehingga memakai method yang sama.
            g.contactP1P4();
        }

        //Durasi keseluruhan Gerhana
        //final double dur2 = 0;

        //KESIMPULAN

        boolean isPartial = jse.toLowerCase(Locale.ROOT).contains("sebagian");

        return new SolarEclipseGlobalResult(
                true,
                "Ada gerhana",
                bessel,

                // === WAKTU TD ===
                g.jdSolarEclipseP1TD,
                g.jdSolarEclipseU1TD,
                g.jdSolarEclipseC1TD,
                g.jdSolarEclipseU2TD,
                g.jdSolarEclipseP2TD,
                jdSolarEclipseMxTD,
                g.jdSolarEclipseP3TD,
                g.jdSolarEclipseU3TD,
                g.jdSolarEclipseC2TD,
                g.jdSolarEclipseU4TD,
                g.jdSolarEclipseP4TD,

                // === WAKTU UT ===
                g.jdSolarEclipseP1UT,
                g.jdSolarEclipseU1UT,
                g.jdSolarEclipseC1UT,
                g.jdSolarEclipseU2UT,
                g.jdSolarEclipseP2UT,
                jdSolarEclipseMxUT,
                g.jdSolarEclipseP3UT,
                g.jdSolarEclipseU3UT,
                g.jdSolarEclipseC2UT,
                g.jdSolarEclipseU4UT,
                g.jdSolarEclipseP4UT,

                // === LONGITUDE ===
                g.ldP1,
                g.ldU1,
                g.ldC1,
                g.ldU2,
                g.ldP2,
                ldMx,
                g.ldP3,
                g.ldU3,
                g.ldC2,
                g.ldU4,
                g.ldP4,

                // === LATITUDE ===
                g.piP1,
                g.piU1,
                g.piC1,
                g.piU2,
                g.piP2,
                piMx,
                g.piP3,
                g.piU3,
                g.piC2,
                g.piU4,
                g.piP4,

                // === AZIMUTH ===
                g.azmP1,
                g.azmU1,
                g.azmC1,
                g.azmU2,
                g.azmP2,
                azmMx,
                g.azmP3,
                g.azmU3,
                g.azmC2,
                g.azmU4,
                g.azmP4,

                // === ALTITUDE ===
                g.altP1,
                g.altU1,
                g.altC1,
                g.altU2,
                g.altP2,
                altMx,
                g.altP3,
                g.altU3,
                g.altC2,
                g.altU4,
                g.altP4,

                // === PARAMETER GERHANA ===
                mag,
                jse,
                isPartial ? null : dur,
                isPartial ? null : wd,

                // === EPHEMERIS (DIPISAH) ===
                new EclipseEphemerisBodyGlobal(raS / 15, dcS, sdS, hpS),
                new EclipseEphemerisBodyGlobal(raM / 15, dcM, sdM, hpM));
    }

    /**
     * Port Java: wadah variabel kontak P/U/C dan blok hisab tiap kontak dari {@code solarEclipseGlobal} (dipecah
     * karena batas 64 KB bytecode per method). Isi tiap method = blok Dart/TS yang sama, baris per baris.
     */
    private final class GlobalContacts {
        private final double t0;
        private final double dt;
        private final double jde2;
        private final double[] x;
        private final double[] y;
        private final double[] d;
        private final double[] mu;
        private final double[] l1;
        private final double[] l2;
        private final double e2;
        private final double ba;
        private final double ab;

        // hitung semua P
        Double jdSolarEclipseP1TD = null;
        Double jdSolarEclipseP2TD = null;
        Double jdSolarEclipseP3TD = null;
        Double jdSolarEclipseP4TD = null;

        Double jdSolarEclipseP1UT = null;
        Double jdSolarEclipseP2UT = null;
        Double jdSolarEclipseP3UT = null;
        Double jdSolarEclipseP4UT = null;

        Double ldP1 = null;
        Double ldP2 = null;
        Double ldP3 = null;
        Double ldP4 = null;
        Double piP1 = null;
        Double piP2 = null;
        Double piP3 = null;
        Double piP4 = null;
        Double altP1 = null;
        Double altP2 = null;
        Double altP3 = null;
        Double altP4 = null;
        Double azmP1 = null;
        Double azmP2 = null;
        Double azmP3 = null;
        Double azmP4 = null;

        // hitung semua U
        Double jdSolarEclipseU1TD = null;
        Double jdSolarEclipseU2TD = null;
        Double jdSolarEclipseU3TD = null;
        Double jdSolarEclipseU4TD = null;

        Double jdSolarEclipseU1UT = null;
        Double jdSolarEclipseU2UT = null;
        Double jdSolarEclipseU3UT = null;
        Double jdSolarEclipseU4UT = null;

        Double altU1 = null;
        Double altU2 = null;
        Double altU3 = null;
        Double altU4 = null;
        Double azmU1 = null;
        Double azmU2 = null;
        Double azmU3 = null;
        Double azmU4 = null;

        Double piU1 = null;
        Double piU2 = null;
        Double piU3 = null;
        Double piU4 = null;
        Double ldU1 = null;
        Double ldU2 = null;
        Double ldU3 = null;
        Double ldU4 = null;

        // hitung semua C
        Double jdSolarEclipseC1TD = null;
        Double jdSolarEclipseC2TD = null;
        Double jdSolarEclipseC1UT = null;
        Double jdSolarEclipseC2UT = null;

        Double altC1 = null;
        Double altC2 = null;
        Double azmC1 = null;
        Double azmC2 = null;

        Double piC1 = null;
        Double piC2 = null;
        Double ldC1 = null;
        Double ldC2 = null;

        GlobalContacts(double t0, double dt, double jde2, double[] x, double[] y, double[] d, double[] mu,
                double[] l1, double[] l2, double e2, double ba, double ab) {
            this.t0 = t0;
            this.dt = dt;
            this.jde2 = jde2;
            this.x = x;
            this.y = y;
            this.d = d;
            this.mu = mu;
            this.l1 = l1;
            this.l2 = l2;
            this.e2 = e2;
            this.ba = ba;
            this.ab = ab;
        }

        void contactP1P4() {
            //KONTAK P1 & P4
            //Penumbral First External Contact (P1)

            double xP1 = 0.0;
            double yP1 = 0.0;
            double dP1 = 0.0;
            double muP1 = 0.0;
            double xpP1 = 0.0;
            double ypP1 = 0.0;
            double l1P1 = 0.0;
            double omP1 = 0.0;
            double msP1 = 0.0;
            double y1P1 = 0.0;
            double m1P1 = 0.0;
            double roP1 = 0.0;
            double n2P1 = 0.0;
            double nsP1 = 0.0;
            double psP1 = 0.0;

            double tuP1 = 0.0;
            double tP1 = 0.0;

            tP1 += tuP1;

            for (int i = 1; i <= 5; i++) {
                xP1 =
                        x[0] +
                        x[1] * tP1 +
                        x[2] * tP1 * tP1 +
                        x[3] * tP1 * tP1 * tP1 +
                        x[4] * tP1 * tP1 * tP1 * tP1;

                yP1 =
                        y[0] +
                        y[1] * tP1 +
                        y[2] * tP1 * tP1 +
                        y[3] * tP1 * tP1 * tP1 +
                        y[4] * tP1 * tP1 * tP1 * tP1;

                dP1 =
                        d[0] +
                        d[1] * tP1 +
                        d[2] * tP1 * tP1 +
                        d[3] * tP1 * tP1 * tP1 +
                        d[4] * tP1 * tP1 * tP1 * tP1;

                muP1 =
                        mu[0] +
                        mu[1] * tP1 +
                        mu[2] * tP1 * tP1 +
                        mu[3] * tP1 * tP1 * tP1 +
                        mu[4] * tP1 * tP1 * tP1 * tP1;

                xpP1 =
                        x[1] +
                        2 * x[2] * tP1 +
                        3 * x[3] * tP1 * tP1 +
                        4 * x[4] * tP1 * tP1 * tP1;

                ypP1 =
                        y[1] +
                        2 * y[2] * tP1 +
                        3 * y[3] * tP1 * tP1 +
                        4 * y[4] * tP1 * tP1 * tP1;

                l1P1 =
                        l1[0] +
                        l1[1] * tP1 +
                        l1[2] * tP1 * tP1 +
                        l1[3] * tP1 * tP1 * tP1 +
                        l1[4] * tP1 * tP1 * tP1 * tP1;

                omP1 = SafeMath.safeDiv(
                    1.0,
                    SafeMath.sqrt(1 - e2 * Math.cos(mf.rad(dP1)) * Math.cos(mf.rad(dP1)))
                );

                msP1 = SafeMath.sqrt(xP1 * xP1 + yP1 * yP1);

                y1P1 = yP1 * omP1;
                m1P1 = SafeMath.sqrt(xP1 * xP1 + y1P1 * y1P1);
                roP1 = SafeMath.safeDiv(msP1, m1P1);

                n2P1 = xpP1 * xpP1 + ypP1 * ypP1;
                nsP1 = SafeMath.sqrt(n2P1);

                psP1 = SafeMath.asin(
                    SafeMath.safeDiv((xP1 * ypP1 - xpP1 * yP1), (nsP1 * (l1P1 + roP1)))
                );

                tuP1 =
                        SafeMath.safeDiv((l1P1 + roP1), nsP1) * -Math.cos(psP1) -
                        SafeMath.safeDiv((xP1 * xpP1 + yP1 * ypP1), (nsP1 * nsP1));

                tP1 = tP1 + tuP1;
            }

            double p1TD = mf.mod(t0 + tP1, 24.0);
            double p1UT = mf.mod(p1TD - dt / 3600.0, 24.0);

            // Koordinat saat kontak P1
            double d1P1 = mf.deg(
                Math.atan(
                    SafeMath.safeDiv(Math.sin(mf.rad(dP1)), (Math.cos(mf.rad(dP1)) * ba))
                )
            );

            double rhP1 = SafeMath.sqrt(
                Math.sin(mf.rad(dP1)) * Math.sin(mf.rad(dP1)) +
                        (Math.cos(mf.rad(dP1)) * ba) * (Math.cos(mf.rad(dP1)) * ba)
            );

            double yIP1 = SafeMath.safeDiv(yP1, rhP1);
            double mIP1 = SafeMath.sqrt(xP1 * xP1 + yIP1 * yIP1);

            double x1P1 = SafeMath.safeDiv(xP1, mIP1);
            double y2P1 = SafeMath.safeDiv(yIP1, mIP1);

            double pi1P1 = mf.deg(SafeMath.asin(y2P1 * Math.cos(mf.rad(d1P1))));

            piP1 = mf.deg(Math.atan(ab * Math.tan(mf.rad(pi1P1))));

            double x2P1 = -y2P1 * Math.sin(mf.rad(dP1));

            double haP1 = mf.mod(mf.deg(Math.atan2(x1P1, x2P1)), 360.0);

            double caP1 = haP1 - muP1 + (0.004178 * dt);

            // ldP1; // CATATAN: pernyataan tanpa efek di Dart/TS (bukan statement valid di Java).

            if (caP1 > 180) {
                ldP1 = caP1 - 360;
            } else if (caP1 < -180) {
                ldP1 = caP1 + 360;
            } else {
                ldP1 = caP1;
            }

            // Azimuth dan Altitude
            altP1 = mf.deg(
                SafeMath.asin(
                    Math.sin(mf.rad(piP1)) * Math.sin(mf.rad(dP1)) +
                            Math.cos(mf.rad(piP1)) *
                                    Math.cos(mf.rad(dP1)) *
                                    Math.cos(mf.rad(haP1))
                )
            );

            azmP1 = mf.mod(
                mf.deg(
                            Math.atan2(
                                Math.sin(mf.rad(haP1)),
                                Math.cos(mf.rad(haP1)) * Math.sin(mf.rad(piP1)) -
                                        Math.tan(mf.rad(dP1)) * Math.cos(mf.rad(piP1))
                            )
                        ) +
                        180,
                360.0
            );

            //Waktu Kontak P1

            jdSolarEclipseP1TD = mf.floor(jde2 - 0.5) + 0.5 + p1TD / 24.0;
            jdSolarEclipseP1UT = mf.floor(jde2 - 0.5) + 0.5 + p1UT / 24.0;

            // Penumbral Last External Contact (P4)

            double xP4 = 0.0;
            double yP4 = 0.0;
            double dP4 = 0.0;
            double muP4 = 0.0;
            double xpP4 = 0.0;
            double ypP4 = 0.0;
            double l1P4 = 0.0;
            double omP4 = 0.0;
            double msP4 = 0.0;
            double y1P4 = 0.0;
            double m1P4 = 0.0;
            double roP4 = 0.0;
            double n2P4 = 0.0;
            double nsP4 = 0.0;
            double psP4 = 0.0;

            double tuP4 = 0.0;
            double tP4 = 0.0;

            tP4 += tuP4;

            for (int i = 1; i <= 5; i++) {
                xP4 =
                        x[0] +
                        x[1] * tP4 +
                        x[2] * tP4 * tP4 +
                        x[3] * tP4 * tP4 * tP4 +
                        x[4] * tP4 * tP4 * tP4 * tP4;

                yP4 =
                        y[0] +
                        y[1] * tP4 +
                        y[2] * tP4 * tP4 +
                        y[3] * tP4 * tP4 * tP4 +
                        y[4] * tP4 * tP4 * tP4 * tP4;

                dP4 =
                        d[0] +
                        d[1] * tP4 +
                        d[2] * tP4 * tP4 +
                        d[3] * tP4 * tP4 * tP4 +
                        d[4] * tP4 * tP4 * tP4 * tP4;

                muP4 =
                        mu[0] +
                        mu[1] * tP4 +
                        mu[2] * tP4 * tP4 +
                        mu[3] * tP4 * tP4 * tP4 +
                        mu[4] * tP4 * tP4 * tP4 * tP4;

                xpP4 =
                        x[1] +
                        2 * x[2] * tP4 +
                        3 * x[3] * tP4 * tP4 +
                        4 * x[4] * tP4 * tP4 * tP4;

                ypP4 =
                        y[1] +
                        2 * y[2] * tP4 +
                        3 * y[3] * tP4 * tP4 +
                        4 * y[4] * tP4 * tP4 * tP4;

                l1P4 =
                        l1[0] +
                        l1[1] * tP4 +
                        l1[2] * tP4 * tP4 +
                        l1[3] * tP4 * tP4 * tP4 +
                        l1[4] * tP4 * tP4 * tP4 * tP4;

                omP4 = SafeMath.safeDiv(
                    1.0,
                    SafeMath.sqrt(
                        1.0 - e2 * Math.cos(mf.rad(dP4)) * Math.cos(mf.rad(dP4))
                    )
                );

                msP4 = SafeMath.sqrt(xP4 * xP4 + yP4 * yP4);

                y1P4 = yP4 * omP4;

                m1P4 = SafeMath.sqrt(xP4 * xP4 + y1P4 * y1P4);

                roP4 = SafeMath.safeDiv(msP4, m1P4);

                n2P4 = xpP4 * xpP4 + ypP4 * ypP4;

                nsP4 = SafeMath.sqrt(n2P4);

                psP4 = SafeMath.asin(
                    SafeMath.safeDiv((xP4 * ypP4 - xpP4 * yP4), (nsP4 * (l1P4 + roP4)))
                );

                tuP4 =
                        SafeMath.safeDiv((l1P4 + roP4), nsP4) * Math.cos(psP4) -
                        SafeMath.safeDiv((xP4 * xpP4 + yP4 * ypP4), (nsP4 * nsP4));

                tP4 = tP4 + tuP4;
            }

            double p4TD = mf.mod(t0 + tP4, 24.0);
            double p4UT = mf.mod(p4TD - dt / 3600.0, 24.0);

            // Koordinat saat kontak P4

            double d1P4 = mf.deg(
                Math.atan(
                    SafeMath.safeDiv(Math.sin(mf.rad(dP4)), (Math.cos(mf.rad(dP4)) * ba))
                )
            );

            double rhP4 = SafeMath.sqrt(
                Math.sin(mf.rad(dP4)) * Math.sin(mf.rad(dP4)) +
                        (Math.cos(mf.rad(dP4)) * ba) * (Math.cos(mf.rad(dP4)) * ba)
            );

            double yIP4 = SafeMath.safeDiv(yP4, rhP4);

            double mIP4 = SafeMath.sqrt(xP4 * xP4 + yIP4 * yIP4);

            double x1P4 = SafeMath.safeDiv(xP4, mIP4);
            double y2P4 = SafeMath.safeDiv(yIP4, mIP4);

            double pi1P4 = mf.deg(SafeMath.asin(y2P4 * Math.cos(mf.rad(d1P4))));

            piP4 = mf.deg(Math.atan(ab * Math.tan(mf.rad(pi1P4))));

            double x2P4 = -y2P4 * Math.sin(mf.rad(dP4));

            double haP4 = mf.mod(mf.deg(Math.atan2(x1P4, x2P4)), 360.0);

            double caP4 = haP4 - muP4 + (0.004178 * dt);

            // ldP4; // CATATAN: pernyataan tanpa efek di Dart/TS (bukan statement valid di Java).

            if (caP4 > 180.0) {
                ldP4 = caP4 - 360.0;
            } else if (caP4 < -180.0) {
                ldP4 = caP4 + 360.0;
            } else {
                ldP4 = caP4;
            }

            // Azimuth dan Altitude saat kontak P4

            altP4 = mf.deg(
                SafeMath.asin(
                    Math.sin(mf.rad(piP4)) * Math.sin(mf.rad(dP4)) +
                            Math.cos(mf.rad(piP4)) *
                                    Math.cos(mf.rad(dP4)) *
                                    Math.cos(mf.rad(haP4))
                )
            );

            azmP4 = mf.mod(
                mf.deg(
                            Math.atan2(
                                Math.sin(mf.rad(haP4)),
                                Math.cos(mf.rad(haP4)) * Math.sin(mf.rad(piP4)) -
                                        Math.tan(mf.rad(dP4)) * Math.cos(mf.rad(piP4))
                            )
                        ) +
                        180.0,
                360.0
            );

            //Waktu Kontak P4

            jdSolarEclipseP4TD = mf.floor(jde2 - 0.5) + 0.5 + p4TD / 24.0;
            jdSolarEclipseP4UT = mf.floor(jde2 - 0.5) + 0.5 + p4UT / 24.0;
        }

        void contactP2P3() {
            //KONTAK P2 & P3
            // ===============================
            // Penumbral First Internal Contact (P2)
            // ===============================

            double xP2 = 0.0;
            double yP2 = 0.0;
            double dP2 = 0.0;
            double muP2 = 0.0;
            double xpP2 = 0.0;
            double ypP2 = 0.0;
            double l1P2 = 0.0;
            double omP2 = 0.0;
            double msP2 = 0.0;
            double y1P2 = 0.0;
            double m1P2 = 0.0;
            double roP2 = 0.0;
            double n2P2 = 0.0;
            double nsP2 = 0.0;
            double psP2 = 0.0;

            double tuP2 = 0.0;
            double tP2 = 0.0;

            tP2 += tuP2;

            for (int i = 1; i <= 5; i++) {
                xP2 =
                        x[0] +
                        x[1] * tP2 +
                        x[2] * tP2 * tP2 +
                        x[3] * tP2 * tP2 * tP2 +
                        x[4] * tP2 * tP2 * tP2 * tP2;

                yP2 =
                        y[0] +
                        y[1] * tP2 +
                        y[2] * tP2 * tP2 +
                        y[3] * tP2 * tP2 * tP2 +
                        y[4] * tP2 * tP2 * tP2 * tP2;

                dP2 =
                        d[0] +
                        d[1] * tP2 +
                        d[2] * tP2 * tP2 +
                        d[3] * tP2 * tP2 * tP2 +
                        d[4] * tP2 * tP2 * tP2 * tP2;

                muP2 =
                        mu[0] +
                        mu[1] * tP2 +
                        mu[2] * tP2 * tP2 +
                        mu[3] * tP2 * tP2 * tP2 +
                        mu[4] * tP2 * tP2 * tP2 * tP2;

                xpP2 =
                        x[1] +
                        2 * x[2] * tP2 +
                        3 * x[3] * tP2 * tP2 +
                        4 * x[4] * tP2 * tP2 * tP2;

                ypP2 =
                        y[1] +
                        2 * y[2] * tP2 +
                        3 * y[3] * tP2 * tP2 +
                        4 * y[4] * tP2 * tP2 * tP2;

                l1P2 =
                        l1[0] +
                        l1[1] * tP2 +
                        l1[2] * tP2 * tP2 +
                        l1[3] * tP2 * tP2 * tP2 +
                        l1[4] * tP2 * tP2 * tP2 * tP2;

                omP2 = SafeMath.safeDiv(
                    1.0,
                    SafeMath.sqrt(
                        1.0 - e2 * Math.cos(mf.rad(dP2)) * Math.cos(mf.rad(dP2))
                    )
                );

                msP2 = SafeMath.sqrt(xP2 * xP2 + yP2 * yP2);

                y1P2 = yP2 * omP2;

                m1P2 = SafeMath.sqrt(xP2 * xP2 + y1P2 * y1P2);

                roP2 = SafeMath.safeDiv(msP2, m1P2);

                n2P2 = xpP2 * xpP2 + ypP2 * ypP2;

                nsP2 = SafeMath.sqrt(n2P2);

                psP2 = SafeMath.asin(
                    SafeMath.safeDiv((xP2 * ypP2 - xpP2 * yP2), (nsP2 * (l1P2 - roP2)))
                );

                tuP2 =
                        (SafeMath.safeDiv((roP2 - l1P2), nsP2)) * -Math.cos(psP2) -
                        SafeMath.safeDiv((xP2 * xpP2 + yP2 * ypP2), (nsP2 * nsP2));

                tP2 = tP2 + tuP2;
            }

            double p2TD = mf.mod(t0 + tP2, 24.0);

            double p2UT = mf.mod(p2TD - dt / 3600.0, 24.0);

            // Koordinat saat kontak P2

            double d1P2 = mf.deg(
                Math.atan(
                    SafeMath.safeDiv(Math.sin(mf.rad(dP2)), (Math.cos(mf.rad(dP2)) * ba))
                )
            );

            double rhP2 = SafeMath.sqrt(
                Math.sin(mf.rad(dP2)) * Math.sin(mf.rad(dP2)) +
                        (Math.cos(mf.rad(dP2)) * ba) * (Math.cos(mf.rad(dP2)) * ba)
            );

            double yIP2 = SafeMath.safeDiv(yP2, rhP2);

            double mIP2 = SafeMath.sqrt(xP2 * xP2 + yIP2 * yIP2);

            double x1P2 = SafeMath.safeDiv(xP2, mIP2);

            double y2P2 = SafeMath.safeDiv(yIP2, mIP2);

            double pi1P2 = mf.deg(SafeMath.asin(y2P2 * Math.cos(mf.rad(d1P2))));

            piP2 = mf.deg(Math.atan(ab * Math.tan(mf.rad(pi1P2))));

            double x2P2 = -y2P2 * Math.sin(mf.rad(dP2));

            double haP2 = mf.mod(mf.deg(Math.atan2(x1P2, x2P2)), 360.0);

            double caP2 = haP2 - muP2 + (0.004178 * dt);

            if (caP2 > 180.0) {
                ldP2 = caP2 - 360.0;
            } else if (caP2 < -180.0) {
                ldP2 = caP2 + 360.0;
            } else {
                ldP2 = caP2;
            }

            // Azimuth dan Altitude saat kontak P2

            altP2 = mf.deg(
                SafeMath.asin(
                    Math.sin(mf.rad(piP2)) * Math.sin(mf.rad(dP2)) +
                            Math.cos(mf.rad(piP2)) *
                                    Math.cos(mf.rad(dP2)) *
                                    Math.cos(mf.rad(haP2))
                )
            );

            azmP2 = mf.mod(
                mf.deg(
                            Math.atan2(
                                Math.sin(mf.rad(haP2)),
                                Math.cos(mf.rad(haP2)) * Math.sin(mf.rad(piP2)) -
                                        Math.tan(mf.rad(dP2)) * Math.cos(mf.rad(piP2))
                            )
                        ) +
                        180.0,
                360.0
            );

            //Waktu Kontak P2

            jdSolarEclipseP2TD = mf.floor(jde2 - 0.5) + 0.5 + p2TD / 24.0;

            jdSolarEclipseP2UT = mf.floor(jde2 - 0.5) + 0.5 + p2UT / 24.0;

            // ===============================
            // Penumbral Last Internal Contact (P3)
            // ===============================

            double xP3 = 0.0;
            double yP3 = 0.0;
            double dP3 = 0.0;
            double muP3 = 0.0;
            double xpP3 = 0.0;
            double ypP3 = 0.0;
            double l1P3 = 0.0;
            double omP3 = 0.0;
            double msP3 = 0.0;
            double y1P3 = 0.0;
            double m1P3 = 0.0;
            double roP3 = 0.0;
            double n2P3 = 0.0;
            double nsP3 = 0.0;
            double psP3 = 0.0;

            double tuP3 = 0.0;
            double tP3 = 0.0;

            tP3 += tuP3;

            for (int i = 1; i <= 5; i++) {
                xP3 =
                        x[0] +
                        x[1] * tP3 +
                        x[2] * tP3 * tP3 +
                        x[3] * tP3 * tP3 * tP3 +
                        x[4] * tP3 * tP3 * tP3 * tP3;

                yP3 =
                        y[0] +
                        y[1] * tP3 +
                        y[2] * tP3 * tP3 +
                        y[3] * tP3 * tP3 * tP3 +
                        y[4] * tP3 * tP3 * tP3 * tP3;

                dP3 =
                        d[0] +
                        d[1] * tP3 +
                        d[2] * tP3 * tP3 +
                        d[3] * tP3 * tP3 * tP3 +
                        d[4] * tP3 * tP3 * tP3 * tP3;

                muP3 =
                        mu[0] +
                        mu[1] * tP3 +
                        mu[2] * tP3 * tP3 +
                        mu[3] * tP3 * tP3 * tP3 +
                        mu[4] * tP3 * tP3 * tP3 * tP3;

                xpP3 =
                        x[1] +
                        2 * x[2] * tP3 +
                        3 * x[3] * tP3 * tP3 +
                        4 * x[4] * tP3 * tP3 * tP3;

                ypP3 =
                        y[1] +
                        2 * y[2] * tP3 +
                        3 * y[3] * tP3 * tP3 +
                        4 * y[4] * tP3 * tP3 * tP3;

                l1P3 =
                        l1[0] +
                        l1[1] * tP3 +
                        l1[2] * tP3 * tP3 +
                        l1[3] * tP3 * tP3 * tP3 +
                        l1[4] * tP3 * tP3 * tP3 * tP3;

                omP3 = SafeMath.safeDiv(
                    1.0,
                    SafeMath.sqrt(1 - e2 * Math.cos(mf.rad(dP3)) * Math.cos(mf.rad(dP3)))
                );

                msP3 = SafeMath.sqrt(xP3 * xP3 + yP3 * yP3);

                y1P3 = yP3 * omP3;
                m1P3 = SafeMath.sqrt(xP3 * xP3 + y1P3 * y1P3);

                roP3 = SafeMath.safeDiv(msP3, m1P3);

                n2P3 = xpP3 * xpP3 + ypP3 * ypP3;
                nsP3 = SafeMath.sqrt(n2P3);

                psP3 = SafeMath.asin(
                    SafeMath.safeDiv((xP3 * ypP3 - xpP3 * yP3), (nsP3 * (l1P3 - roP3)))
                );

                tuP3 =
                        SafeMath.safeDiv((roP3 - l1P3), nsP3) * Math.cos(psP3) -
                        SafeMath.safeDiv((xP3 * xpP3 + yP3 * ypP3), (nsP3 * nsP3));

                tP3 = tP3 + tuP3;
            }

            // ===============================
            // Waktu P3
            // ===============================

            double p3TD = mf.mod(t0 + tP3, 24.0);
            double p3UT = mf.mod(p3TD - dt / 3600.0, 24.0);

            // ===============================
            // Koordinat saat kontak P3
            // ===============================

            double d1P3 = mf.deg(
                Math.atan(
                    SafeMath.safeDiv(Math.sin(mf.rad(dP3)), (Math.cos(mf.rad(dP3)) * ba))
                )
            );

            double rhP3 = SafeMath.sqrt(
                Math.sin(mf.rad(dP3)) * Math.sin(mf.rad(dP3)) +
                        (Math.cos(mf.rad(dP3)) * ba) * (Math.cos(mf.rad(dP3)) * ba)
            );

            double yIP3 = SafeMath.safeDiv(yP3, rhP3);

            double mIP3 = SafeMath.sqrt(xP3 * xP3 + yIP3 * yIP3);

            double x1P3 = SafeMath.safeDiv(xP3, mIP3);
            double y2P3 = SafeMath.safeDiv(yIP3, mIP3);

            double pi1P3 = mf.deg(SafeMath.asin(y2P3 * Math.cos(mf.rad(d1P3))));

            piP3 = mf.deg(Math.atan(ab * Math.tan(mf.rad(pi1P3))));

            double x2P3 = -y2P3 * Math.sin(mf.rad(dP3));

            double haP3 = mf.mod(mf.deg(Math.atan2(x1P3, x2P3)), 360.0);

            double caP3 = haP3 - muP3 + (0.004178 * dt);

            if (caP3 > 180) {
                ldP3 = caP3 - 360;
            } else if (caP3 < -180) {
                ldP3 = caP3 + 360;
            } else {
                ldP3 = caP3;
            }

            // ===============================
            // Azimuth & Altitude P3
            // ===============================

            altP3 = mf.deg(
                SafeMath.asin(
                    Math.sin(mf.rad(piP3)) * Math.sin(mf.rad(dP3)) +
                            Math.cos(mf.rad(piP3)) *
                                    Math.cos(mf.rad(dP3)) *
                                    Math.cos(mf.rad(haP3))
                )
            );

            azmP3 = mf.mod(
                mf.deg(
                            Math.atan2(
                                Math.sin(mf.rad(haP3)),
                                Math.cos(mf.rad(haP3)) * Math.sin(mf.rad(piP3)) -
                                        Math.tan(mf.rad(dP3)) * Math.cos(mf.rad(piP3))
                            )
                        ) +
                        180,
                360.0
            );

            //Waktu Kontak P3

            jdSolarEclipseP3TD = mf.floor(jde2 - 0.5) + 0.5 + p3TD / 24.0;

            jdSolarEclipseP3UT = mf.floor(jde2 - 0.5) + 0.5 + p3UT / 24.0;
        }

        void contactU1() {
            //KONTAK U1, U2, U3, U4

            // ===============================
            // U1
            // ===============================

            double xU1 = 0.0;
            double yU1 = 0.0;
            double dU1 = 0.0;
            double muU1 = 0.0;
            double xpU1 = 0.0;
            double ypU1 = 0.0;
            double l2U1 = 0.0;
            double omU1 = 0.0;
            double msU1 = 0.0;
            double y1U1 = 0.0;
            double m1U1 = 0.0;
            double roU1 = 0.0;
            double n2U1 = 0.0;
            double nsU1 = 0.0;
            double psU1 = 0.0;

            double tuU1 = 0.0;
            double tU1 = 0.0;

            tU1 += tuU1;

            for (int i = 1; i <= 5; i++) {
                xU1 =
                        x[0] +
                        x[1] * tU1 +
                        x[2] * tU1 * tU1 +
                        x[3] * tU1 * tU1 * tU1 +
                        x[4] * tU1 * tU1 * tU1 * tU1;
                yU1 =
                        y[0] +
                        y[1] * tU1 +
                        y[2] * tU1 * tU1 +
                        y[3] * tU1 * tU1 * tU1 +
                        y[4] * tU1 * tU1 * tU1 * tU1;
                dU1 =
                        d[0] +
                        d[1] * tU1 +
                        d[2] * tU1 * tU1 +
                        d[3] * tU1 * tU1 * tU1 +
                        d[4] * tU1 * tU1 * tU1 * tU1;
                muU1 =
                        mu[0] +
                        mu[1] * tU1 +
                        mu[2] * tU1 * tU1 +
                        mu[3] * tU1 * tU1 * tU1 +
                        mu[4] * tU1 * tU1 * tU1 * tU1;

                xpU1 =
                        x[1] +
                        2 * x[2] * tU1 +
                        3 * x[3] * tU1 * tU1 +
                        4 * x[4] * tU1 * tU1 * tU1;

                ypU1 =
                        y[1] +
                        2 * y[2] * tU1 +
                        3 * y[3] * tU1 * tU1 +
                        4 * y[4] * tU1 * tU1 * tU1;

                l2U1 =
                        l2[0] +
                        l2[1] * tU1 +
                        l2[2] * tU1 * tU1 +
                        l2[3] * tU1 * tU1 * tU1 +
                        l2[4] * tU1 * tU1 * tU1 * tU1;

                omU1 = SafeMath.safeDiv(
                    1.0,
                    SafeMath.sqrt(1 - e2 * Math.cos(mf.rad(dU1)) * Math.cos(mf.rad(dU1)))
                );
                msU1 = SafeMath.sqrt(xU1 * xU1 + yU1 * yU1);

                y1U1 = yU1 * omU1;
                m1U1 = SafeMath.sqrt(xU1 * xU1 + y1U1 * y1U1);
                roU1 = SafeMath.safeDiv(msU1, m1U1);

                n2U1 = xpU1 * xpU1 + ypU1 * ypU1;
                nsU1 = SafeMath.sqrt(n2U1);

                if (l2U1 < 0.0) {
                    psU1 = SafeMath.asin(
                        SafeMath.safeDiv((xU1 * ypU1 - xpU1 * yU1), (nsU1 * (l2U1 - roU1)))
                    );
                    tuU1 =
                            SafeMath.safeDiv((roU1 - l2U1), nsU1) * -Math.cos(psU1) -
                            SafeMath.safeDiv((xU1 * xpU1 + yU1 * ypU1), (nsU1 * nsU1));
                } else {
                    psU1 = SafeMath.asin(
                        SafeMath.safeDiv((xU1 * ypU1 - xpU1 * yU1), (nsU1 * (l2U1 + roU1)))
                    );
                    tuU1 =
                            SafeMath.safeDiv((roU1 + l2U1), nsU1) * -Math.cos(psU1) -
                            SafeMath.safeDiv((xU1 * xpU1 + yU1 * ypU1), (nsU1 * nsU1));
                }

                tU1 = tU1 + tuU1;
            }

            // ===============================
            // Waktu U1
            // ===============================

            double u1TD = mf.mod(t0 + tU1, 24.0);
            double u1UT = mf.mod(u1TD - dt / 3600.0, 24.0);

            // ===============================
            // Koordinat saat kontak U1
            // ===============================

            double d1U1 = mf.deg(
                Math.atan(
                    SafeMath.safeDiv(Math.sin(mf.rad(dU1)), (Math.cos(mf.rad(dU1)) * ba))
                )
            );

            double rhU1 = SafeMath.sqrt(
                Math.sin(mf.rad(dU1)) * Math.sin(mf.rad(dU1)) +
                        (Math.cos(mf.rad(dU1)) * ba) * (Math.cos(mf.rad(dU1)) * ba)
            );

            double yIU1 = SafeMath.safeDiv(yU1, rhU1);
            double mIU1 = SafeMath.sqrt(xU1 * xU1 + yIU1 * yIU1);

            double x1U1 = SafeMath.safeDiv(xU1, mIU1);
            double y2U1 = SafeMath.safeDiv(yIU1, mIU1);

            double pi1U1 = mf.deg(SafeMath.asin(y2U1 * Math.cos(mf.rad(d1U1))));

            piU1 = mf.deg(Math.atan(ab * Math.tan(mf.rad(pi1U1))));

            double x2U1 = -y2U1 * Math.sin(mf.rad(dU1));

            double haU1 = mf.mod(mf.deg(Math.atan2(x1U1, x2U1)), 360.0);

            double caU1 = haU1 - muU1 + (0.004178 * dt);

            if (caU1 > 180) {
                ldU1 = caU1 - 360;
            } else if (caU1 < -180) {
                ldU1 = caU1 + 360;
            } else {
                ldU1 = caU1;
            }

            // ===============================
            // Azimuth & Altitude U1
            // ===============================

            altU1 = mf.deg(
                SafeMath.asin(
                    Math.sin(mf.rad(piU1)) * Math.sin(mf.rad(dU1)) +
                            Math.cos(mf.rad(piU1)) *
                                    Math.cos(mf.rad(dU1)) *
                                    Math.cos(mf.rad(haU1))
                )
            );

            azmU1 = mf.mod(
                mf.deg(
                            Math.atan2(
                                Math.sin(mf.rad(haU1)),
                                Math.cos(mf.rad(haU1)) * Math.sin(mf.rad(piU1)) -
                                        Math.tan(mf.rad(dU1)) * Math.cos(mf.rad(piU1))
                            )
                        ) +
                        180,
                360.0
            );

            //Waktu Kontak U1

            jdSolarEclipseU1TD = mf.floor(jde2 - 0.5) + 0.5 + u1TD / 24.0;

            jdSolarEclipseU1UT = mf.floor(jde2 - 0.5) + 0.5 + u1UT / 24.0;
        }

        void contactU2() {
            // ===============================
            // U2
            // ===============================

            double xU2 = 0.0;
            double yU2 = 0.0;
            double dU2 = 0.0;
            double muU2 = 0.0;
            double xpU2 = 0.0;
            double ypU2 = 0.0;
            double l2U2 = 0.0;
            double omU2 = 0.0;
            double msU2 = 0.0;
            double y1U2 = 0.0;
            double m1U2 = 0.0;
            double roU2 = 0.0;
            double n2U2 = 0.0;
            double nsU2 = 0.0;
            double psU2 = 0.0;

            double tuU2 = 0.0;
            double tU2 = 0.0;

            tU2 += tuU2;

            for (int i = 1; i <= 5; i++) {
                xU2 =
                        x[0] +
                        x[1] * tU2 +
                        x[2] * tU2 * tU2 +
                        x[3] * tU2 * tU2 * tU2 +
                        x[4] * tU2 * tU2 * tU2 * tU2;

                yU2 =
                        y[0] +
                        y[1] * tU2 +
                        y[2] * tU2 * tU2 +
                        y[3] * tU2 * tU2 * tU2 +
                        y[4] * tU2 * tU2 * tU2 * tU2;

                dU2 =
                        d[0] +
                        d[1] * tU2 +
                        d[2] * tU2 * tU2 +
                        d[3] * tU2 * tU2 * tU2 +
                        d[4] * tU2 * tU2 * tU2 * tU2;

                muU2 =
                        mu[0] +
                        mu[1] * tU2 +
                        mu[2] * tU2 * tU2 +
                        mu[3] * tU2 * tU2 * tU2 +
                        mu[4] * tU2 * tU2 * tU2 * tU2;

                xpU2 =
                        x[1] +
                        2 * x[2] * tU2 +
                        3 * x[3] * tU2 * tU2 +
                        4 * x[4] * tU2 * tU2 * tU2;

                ypU2 =
                        y[1] +
                        2 * y[2] * tU2 +
                        3 * y[3] * tU2 * tU2 +
                        4 * y[4] * tU2 * tU2 * tU2;

                l2U2 =
                        l2[0] +
                        l2[1] * tU2 +
                        l2[2] * tU2 * tU2 +
                        l2[3] * tU2 * tU2 * tU2 +
                        l2[4] * tU2 * tU2 * tU2 * tU2;

                omU2 = SafeMath.safeDiv(
                    1.0,
                    SafeMath.sqrt(1 - e2 * Math.cos(mf.rad(dU2)) * Math.cos(mf.rad(dU2)))
                );

                msU2 = SafeMath.sqrt(xU2 * xU2 + yU2 * yU2);

                y1U2 = yU2 * omU2;
                m1U2 = SafeMath.sqrt(xU2 * xU2 + y1U2 * y1U2);
                roU2 = SafeMath.safeDiv(msU2, m1U2);

                n2U2 = xpU2 * xpU2 + ypU2 * ypU2;
                nsU2 = SafeMath.sqrt(n2U2);

                if (l2U2 < 0.0) {
                    psU2 = SafeMath.asin(
                        SafeMath.safeDiv((xU2 * ypU2 - xpU2 * yU2), (nsU2 * (l2U2 + roU2)))
                    );
                } else {
                    psU2 = SafeMath.asin(
                        SafeMath.safeDiv((xU2 * ypU2 - xpU2 * yU2), (nsU2 * (l2U2 - roU2)))
                    );
                }

                if (l2U2 < 0.0) {
                    tuU2 =
                            SafeMath.safeDiv((roU2 + l2U2), nsU2) * -Math.cos(psU2) -
                            SafeMath.safeDiv((xU2 * xpU2 + yU2 * ypU2), (nsU2 * nsU2));
                } else {
                    tuU2 =
                            SafeMath.safeDiv((roU2 - l2U2), nsU2) * -Math.cos(psU2) -
                            SafeMath.safeDiv((xU2 * xpU2 + yU2 * ypU2), (nsU2 * nsU2));
                }

                tU2 = tU2 + tuU2;
            }

            double u2TD = mf.mod(t0 + tU2, 24.0);
            double u2UT = mf.mod(u2TD - dt / 3600.0, 24.0);

            // Koordinat saat kontak U2

            double d1U2 = mf.deg(
                Math.atan(
                    SafeMath.safeDiv(Math.sin(mf.rad(dU2)), (Math.cos(mf.rad(dU2)) * ba))
                )
            );

            double rhU2 = SafeMath.sqrt(
                Math.sin(mf.rad(dU2)) * Math.sin(mf.rad(dU2)) +
                        (Math.cos(mf.rad(dU2)) * ba) * (Math.cos(mf.rad(dU2)) * ba)
            );

            double yIU2 = SafeMath.safeDiv(yU2, rhU2);
            double mIU2 = SafeMath.sqrt(xU2 * xU2 + yIU2 * yIU2);

            double x1U2 = SafeMath.safeDiv(xU2, mIU2);
            double y2U2 = SafeMath.safeDiv(yIU2, mIU2);

            double pi1U2 = mf.deg(SafeMath.asin(y2U2 * Math.cos(mf.rad(d1U2))));

            piU2 = mf.deg(Math.atan(ab * Math.tan(mf.rad(pi1U2))));

            double x2U2 = -y2U2 * Math.sin(mf.rad(dU2));

            double haU2 = mf.mod(mf.deg(Math.atan2(x1U2, x2U2)), 360.0);

            double caU2 = haU2 - muU2 + (0.004178 * dt);

            if (caU2 > 180) {
                ldU2 = caU2 - 360;
            } else if (caU2 < -180) {
                ldU2 = caU2 + 360;
            } else {
                ldU2 = caU2;
            }

            // Azimuth dan Altitude saat kontak U2

            altU2 = mf.deg(
                SafeMath.asin(
                    Math.sin(mf.rad(piU2)) * Math.sin(mf.rad(dU2)) +
                            Math.cos(mf.rad(piU2)) *
                                    Math.cos(mf.rad(dU2)) *
                                    Math.cos(mf.rad(haU2))
                )
            );

            azmU2 = mf.mod(
                mf.deg(
                            Math.atan2(
                                Math.sin(mf.rad(haU2)),
                                Math.cos(mf.rad(haU2)) * Math.sin(mf.rad(piU2)) -
                                        Math.tan(mf.rad(dU2)) * Math.cos(mf.rad(piU2))
                            )
                        ) +
                        180,
                360.0
            );

            //Waktu Kontak U2

            jdSolarEclipseU2TD = mf.floor(jde2 - 0.5) + 0.5 + u2TD / 24.0;

            jdSolarEclipseU2UT = mf.floor(jde2 - 0.5) + 0.5 + u2UT / 24.0;
        }

        void contactU3() {
            // ===============================
            // U3
            // ===============================

            double xU3 = 0.0;
            double yU3 = 0.0;
            double dU3 = 0.0;
            double muU3 = 0.0;
            double xpU3 = 0.0;
            double ypU3 = 0.0;
            double l2U3 = 0.0;
            double omU3 = 0.0;
            double msU3 = 0.0;
            double y1U3 = 0.0;
            double m1U3 = 0.0;
            double roU3 = 0.0;
            double n2U3 = 0.0;
            double nsU3 = 0.0;
            double psU3 = 0.0;

            double tuU3 = 0.0;
            double tU3 = 0.0;

            tU3 += tuU3;

            for (int i = 1; i <= 5; i++) {
                xU3 =
                        x[0] +
                        x[1] * tU3 +
                        x[2] * tU3 * tU3 +
                        x[3] * tU3 * tU3 * tU3 +
                        x[4] * tU3 * tU3 * tU3 * tU3;

                yU3 =
                        y[0] +
                        y[1] * tU3 +
                        y[2] * tU3 * tU3 +
                        y[3] * tU3 * tU3 * tU3 +
                        y[4] * tU3 * tU3 * tU3 * tU3;

                dU3 =
                        d[0] +
                        d[1] * tU3 +
                        d[2] * tU3 * tU3 +
                        d[3] * tU3 * tU3 * tU3 +
                        d[4] * tU3 * tU3 * tU3 * tU3;

                muU3 =
                        mu[0] +
                        mu[1] * tU3 +
                        mu[2] * tU3 * tU3 +
                        mu[3] * tU3 * tU3 * tU3 +
                        mu[4] * tU3 * tU3 * tU3 * tU3;

                xpU3 =
                        x[1] +
                        2 * x[2] * tU3 +
                        3 * x[3] * tU3 * tU3 +
                        4 * x[4] * tU3 * tU3 * tU3;

                ypU3 =
                        y[1] +
                        2 * y[2] * tU3 +
                        3 * y[3] * tU3 * tU3 +
                        4 * y[4] * tU3 * tU3 * tU3;

                l2U3 =
                        l2[0] +
                        l2[1] * tU3 +
                        l2[2] * tU3 * tU3 +
                        l2[3] * tU3 * tU3 * tU3 +
                        l2[4] * tU3 * tU3 * tU3 * tU3;

                omU3 = SafeMath.safeDiv(
                    1.0,
                    SafeMath.sqrt(1 - e2 * Math.cos(mf.rad(dU3)) * Math.cos(mf.rad(dU3)))
                );

                msU3 = SafeMath.sqrt(xU3 * xU3 + yU3 * yU3);

                y1U3 = yU3 * omU3;
                m1U3 = SafeMath.sqrt(xU3 * xU3 + y1U3 * y1U3);
                roU3 = SafeMath.safeDiv(msU3, m1U3);

                n2U3 = xpU3 * xpU3 + ypU3 * ypU3;
                nsU3 = SafeMath.sqrt(n2U3);

                if (l2U3 < 0.0) {
                    psU3 = SafeMath.asin(
                        SafeMath.safeDiv((xU3 * ypU3 - xpU3 * yU3), (nsU3 * (l2U3 + roU3)))
                    );
                } else {
                    psU3 = SafeMath.asin(
                        SafeMath.safeDiv((xU3 * ypU3 - xpU3 * yU3), (nsU3 * (l2U3 - roU3)))
                    );
                }

                if (l2U3 < 0.0) {
                    tuU3 =
                            SafeMath.safeDiv((roU3 + l2U3), nsU3) * Math.cos(psU3) -
                            SafeMath.safeDiv((xU3 * xpU3 + yU3 * ypU3), (nsU3 * nsU3));
                } else {
                    tuU3 =
                            SafeMath.safeDiv((roU3 - l2U3), nsU3) * Math.cos(psU3) -
                            SafeMath.safeDiv((xU3 * xpU3 + yU3 * ypU3), (nsU3 * nsU3));
                }

                tU3 = tU3 + tuU3;
            }

            double u3TD = mf.mod(t0 + tU3, 24.0);
            double u3UT = mf.mod(u3TD - dt / 3600.0, 24.0);

            // Koordinat saat kontak U3

            double d1U3 = mf.deg(
                Math.atan(
                    SafeMath.safeDiv(Math.sin(mf.rad(dU3)), (Math.cos(mf.rad(dU3)) * ba))
                )
            );

            double rhU3 = SafeMath.sqrt(
                Math.sin(mf.rad(dU3)) * Math.sin(mf.rad(dU3)) +
                        (Math.cos(mf.rad(dU3)) * ba) * (Math.cos(mf.rad(dU3)) * ba)
            );

            double yIU3 = SafeMath.safeDiv(yU3, rhU3);
            double mIU3 = SafeMath.sqrt(xU3 * xU3 + yIU3 * yIU3);

            double x1U3 = SafeMath.safeDiv(xU3, mIU3);
            double y2U3 = SafeMath.safeDiv(yIU3, mIU3);

            double pi1U3 = mf.deg(SafeMath.asin(y2U3 * Math.cos(mf.rad(d1U3))));

            piU3 = mf.deg(Math.atan(ab * Math.tan(mf.rad(pi1U3))));

            double x2U3 = -y2U3 * Math.sin(mf.rad(dU3));

            double haU3 = mf.mod(mf.deg(Math.atan2(x1U3, x2U3)), 360.0);

            double caU3 = haU3 - muU3 + (0.004178 * dt);

            if (caU3 > 180) {
                ldU3 = caU3 - 360;
            } else if (caU3 < -180) {
                ldU3 = caU3 + 360;
            } else {
                ldU3 = caU3;
            }

            // Azimuth dan Altitude saat kontak U3

            altU3 = mf.deg(
                SafeMath.asin(
                    Math.sin(mf.rad(piU3)) * Math.sin(mf.rad(dU3)) +
                            Math.cos(mf.rad(piU3)) *
                                    Math.cos(mf.rad(dU3)) *
                                    Math.cos(mf.rad(haU3))
                )
            );

            azmU3 = mf.mod(
                mf.deg(
                            Math.atan2(
                                Math.sin(mf.rad(haU3)),
                                Math.cos(mf.rad(haU3)) * Math.sin(mf.rad(piU3)) -
                                        Math.tan(mf.rad(dU3)) * Math.cos(mf.rad(piU3))
                            )
                        ) +
                        180,
                360.0
            );

            //Waktu Kontak U3

            jdSolarEclipseU3TD = mf.floor(jde2 - 0.5) + 0.5 + u3TD / 24.0;

            jdSolarEclipseU3UT = mf.floor(jde2 - 0.5) + 0.5 + u3UT / 24.0;
        }

        void contactU4() {
            // ===============================
            // U4
            // ===============================

            double xU4 = 0.0;
            double yU4 = 0.0;
            double dU4 = 0.0;
            double muU4 = 0.0;
            double xpU4 = 0.0;
            double ypU4 = 0.0;
            double l2U4 = 0.0;
            double omU4 = 0.0;
            double msU4 = 0.0;
            double y1U4 = 0.0;
            double m1U4 = 0.0;
            double roU4 = 0.0;
            double n2U4 = 0.0;
            double nsU4 = 0.0;
            double psU4 = 0.0;

            double tuU4 = 0.0;
            double tU4 = 0.0;

            tU4 += tuU4;

            for (int i = 1; i <= 5; i++) {
                xU4 =
                        x[0] +
                        x[1] * tU4 +
                        x[2] * tU4 * tU4 +
                        x[3] * tU4 * tU4 * tU4 +
                        x[4] * tU4 * tU4 * tU4 * tU4;

                yU4 =
                        y[0] +
                        y[1] * tU4 +
                        y[2] * tU4 * tU4 +
                        y[3] * tU4 * tU4 * tU4 +
                        y[4] * tU4 * tU4 * tU4 * tU4;

                dU4 =
                        d[0] +
                        d[1] * tU4 +
                        d[2] * tU4 * tU4 +
                        d[3] * tU4 * tU4 * tU4 +
                        d[4] * tU4 * tU4 * tU4 * tU4;

                muU4 =
                        mu[0] +
                        mu[1] * tU4 +
                        mu[2] * tU4 * tU4 +
                        mu[3] * tU4 * tU4 * tU4 +
                        mu[4] * tU4 * tU4 * tU4 * tU4;

                xpU4 =
                        x[1] +
                        2 * x[2] * tU4 +
                        3 * x[3] * tU4 * tU4 +
                        4 * x[4] * tU4 * tU4 * tU4;

                ypU4 =
                        y[1] +
                        2 * y[2] * tU4 +
                        3 * y[3] * tU4 * tU4 +
                        4 * y[4] * tU4 * tU4 * tU4;

                l2U4 =
                        l2[0] +
                        l2[1] * tU4 +
                        l2[2] * tU4 * tU4 +
                        l2[3] * tU4 * tU4 * tU4 +
                        l2[4] * tU4 * tU4 * tU4 * tU4;

                omU4 = SafeMath.safeDiv(
                    1.0,
                    SafeMath.sqrt(1 - e2 * Math.cos(mf.rad(dU4)) * Math.cos(mf.rad(dU4)))
                );

                msU4 = SafeMath.sqrt(xU4 * xU4 + yU4 * yU4);

                y1U4 = yU4 * omU4;
                m1U4 = SafeMath.sqrt(xU4 * xU4 + y1U4 * y1U4);
                roU4 = SafeMath.safeDiv(msU4, m1U4);

                n2U4 = xpU4 * xpU4 + ypU4 * ypU4;
                nsU4 = SafeMath.sqrt(n2U4);

                if (l2U4 < 0.0) {
                    psU4 = SafeMath.asin(
                        SafeMath.safeDiv((xU4 * ypU4 - xpU4 * yU4), (nsU4 * (l2U4 - roU4)))
                    );
                } else {
                    psU4 = SafeMath.asin(
                        SafeMath.safeDiv((xU4 * ypU4 - xpU4 * yU4), (nsU4 * (l2U4 + roU4)))
                    );
                }

                if (l2U4 < 0.0) {
                    tuU4 =
                            SafeMath.safeDiv((roU4 - l2U4), nsU4) * Math.cos(psU4) -
                            SafeMath.safeDiv((xU4 * xpU4 + yU4 * ypU4), (nsU4 * nsU4));
                } else {
                    tuU4 =
                            SafeMath.safeDiv((roU4 + l2U4), nsU4) * Math.cos(psU4) -
                            SafeMath.safeDiv((xU4 * xpU4 + yU4 * ypU4), (nsU4 * nsU4));
                }

                tU4 = tU4 + tuU4;
            }

            double u4TD = mf.mod(t0 + tU4, 24.0);
            double u4UT = mf.mod(u4TD - dt / 3600.0, 24.0);

            // Koordinat saat kontak U4

            double d1U4 = mf.deg(
                Math.atan(
                    SafeMath.safeDiv(
                        (Math.sin(mf.rad(dU4))),
                        (Math.cos(mf.rad(dU4)) * ba)
                    )
                )
            );

            double rhU4 = SafeMath.sqrt(
                Math.sin(mf.rad(dU4)) * Math.sin(mf.rad(dU4)) +
                        (Math.cos(mf.rad(dU4)) * ba) * (Math.cos(mf.rad(dU4)) * ba)
            );

            double yIU4 = SafeMath.safeDiv(yU4, rhU4);
            double mIU4 = SafeMath.sqrt(xU4 * xU4 + yIU4 * yIU4);

            double x1U4 = SafeMath.safeDiv(xU4, mIU4);
            double y2U4 = SafeMath.safeDiv(yIU4, mIU4);

            double pi1U4 = mf.deg(SafeMath.asin(y2U4 * Math.cos(mf.rad(d1U4))));

            piU4 = mf.deg(Math.atan(ab * Math.tan(mf.rad(pi1U4))));

            double x2U4 = -y2U4 * Math.sin(mf.rad(dU4));

            double haU4 = mf.mod(mf.deg(Math.atan2(x1U4, x2U4)), 360.0);

            double caU4 = haU4 - muU4 + (0.004178 * dt);

            if (caU4 > 180) {
                ldU4 = caU4 - 360;
            } else if (caU4 < -180) {
                ldU4 = caU4 + 360;
            } else {
                ldU4 = caU4;
            }

            // Azimuth dan Altitude saat kontak U4

            altU4 = mf.deg(
                SafeMath.asin(
                    Math.sin(mf.rad(piU4)) * Math.sin(mf.rad(dU4)) +
                            Math.cos(mf.rad(piU4)) *
                                    Math.cos(mf.rad(dU4)) *
                                    Math.cos(mf.rad(haU4))
                )
            );

            azmU4 = mf.mod(
                mf.deg(
                            Math.atan2(
                                Math.sin(mf.rad(haU4)),
                                Math.cos(mf.rad(haU4)) * Math.sin(mf.rad(piU4)) -
                                        Math.tan(mf.rad(dU4)) * Math.cos(mf.rad(piU4))
                            )
                        ) +
                        180,
                360.0
            );

            //Waktu Kontak U4

            jdSolarEclipseU4TD = mf.floor(jde2 - 0.5) + 0.5 + u4TD / 24.0;

            jdSolarEclipseU4UT = mf.floor(jde2 - 0.5) + 0.5 + u4UT / 24.0;
        }

        void contactC1() {
            // ===============================
            // C1
            // ===============================

            double xC1 = 0.0;
            double yC1 = 0.0;
            double dC1 = 0.0;
            double muC1 = 0.0;
            double xpC1 = 0.0;
            double ypC1 = 0.0;
            double omC1 = 0.0;
            double uC1 = 0.0;
            double vC1 = 0.0;
            double aC1 = 0.0;
            double bC1 = 0.0;
            double n2C1 = 0.0;
            double nsC1 = 0.0;
            double psC1 = 0.0;
            double tuC1 = 0.0;
            double tC1 = 0.0;

            tC1 += tuC1;

            for (int i = 1; i <= 5; i++) {
                xC1 =
                        x[0] +
                        x[1] * tC1 +
                        x[2] * tC1 * tC1 +
                        x[3] * tC1 * tC1 * tC1 +
                        x[4] * tC1 * tC1 * tC1 * tC1;

                yC1 =
                        y[0] +
                        y[1] * tC1 +
                        y[2] * tC1 * tC1 +
                        y[3] * tC1 * tC1 * tC1 +
                        y[4] * tC1 * tC1 * tC1 * tC1;

                dC1 =
                        d[0] +
                        d[1] * tC1 +
                        d[2] * tC1 * tC1 +
                        d[3] * tC1 * tC1 * tC1 +
                        d[4] * tC1 * tC1 * tC1 * tC1;

                muC1 =
                        mu[0] +
                        mu[1] * tC1 +
                        mu[2] * tC1 * tC1 +
                        mu[3] * tC1 * tC1 * tC1 +
                        mu[4] * tC1 * tC1 * tC1 * tC1;

                xpC1 =
                        x[1] +
                        2 * x[2] * tC1 +
                        3 * x[3] * tC1 * tC1 +
                        4 * x[4] * tC1 * tC1 * tC1;

                ypC1 =
                        y[1] +
                        2 * y[2] * tC1 +
                        3 * y[3] * tC1 * tC1 +
                        4 * y[4] * tC1 * tC1 * tC1;

                omC1 = SafeMath.safeDiv(
                    1.0,
                    SafeMath.sqrt(1 - e2 * Math.cos(mf.rad(dC1)) * Math.cos(mf.rad(dC1)))
                );

                uC1 = xC1;
                vC1 = yC1 * omC1;
                aC1 = xpC1;
                bC1 = ypC1 * omC1;

                n2C1 = aC1 * aC1 + bC1 * bC1;
                nsC1 = SafeMath.sqrt(n2C1);

                psC1 = SafeMath.safeDiv((aC1 * vC1 - uC1 * bC1), nsC1);

                tuC1 =
                        -SafeMath.safeDiv(uC1 * aC1 + vC1 * bC1, n2C1) -
                        SafeMath.safeDiv(SafeMath.sqrt(1 - psC1 * psC1), nsC1);

                tC1 = tC1 + tuC1;
            }

            double c1TD = mf.mod(t0 + tC1, 24.0);
            double c1UT = mf.mod(c1TD - dt / 3600.0, 24.0);

            // Koordinat saat kontak C1

            double d1C1 = mf.deg(
                Math.atan(
                    SafeMath.safeDiv(Math.sin(mf.rad(dC1)), (Math.cos(mf.rad(dC1)) * ba))
                )
            );

            double rhC1 = SafeMath.sqrt(
                Math.sin(mf.rad(dC1)) * Math.sin(mf.rad(dC1)) +
                        (Math.cos(mf.rad(dC1)) * ba) * (Math.cos(mf.rad(dC1)) * ba)
            );

            double yIC1 = SafeMath.safeDiv(yC1, rhC1);
            double mIC1 = SafeMath.sqrt(xC1 * xC1 + yIC1 * yIC1);

            double x1C1 = SafeMath.safeDiv(xC1, mIC1);
            double y2C1 = SafeMath.safeDiv(yIC1, mIC1);

            double pi1C1 = mf.deg(SafeMath.asin(y2C1 * Math.cos(mf.rad(d1C1))));

            piC1 = mf.deg(Math.atan(ab * Math.tan(mf.rad(pi1C1))));

            double x2C1 = -y2C1 * Math.sin(mf.rad(dC1));

            double haC1 = mf.mod(mf.deg(Math.atan2(x1C1, x2C1)), 360.0);

            double caC1 = haC1 - muC1 + (0.004178 * dt);

            if (caC1 > 180) {
                ldC1 = caC1 - 360;
            } else if (caC1 < -180) {
                ldC1 = caC1 + 360;
            } else {
                ldC1 = caC1;
            }

            // Azimuth dan Altitude saat kontak C1

            altC1 = mf.deg(
                SafeMath.asin(
                    Math.sin(mf.rad(piC1)) * Math.sin(mf.rad(dC1)) +
                            Math.cos(mf.rad(piC1)) *
                                    Math.cos(mf.rad(dC1)) *
                                    Math.cos(mf.rad(haC1))
                )
            );

            azmC1 = mf.mod(
                mf.deg(
                            Math.atan2(
                                Math.sin(mf.rad(haC1)),
                                Math.cos(mf.rad(haC1)) * Math.sin(mf.rad(piC1)) -
                                        Math.tan(mf.rad(dC1)) * Math.cos(mf.rad(piC1))
                            )
                        ) +
                        180,
                360.0
            );

            //Waktu Kontak C1

            jdSolarEclipseC1TD = mf.floor(jde2 - 0.5) + 0.5 + c1TD / 24.0;

            jdSolarEclipseC1UT = mf.floor(jde2 - 0.5) + 0.5 + c1UT / 24.0;
        }

        void contactC2() {
            // ===============================
            // C2
            // ===============================

            double xC2 = 0.0;
            double yC2 = 0.0;
            double dC2 = 0.0;
            double muC2 = 0.0;
            double xpC2 = 0.0;
            double ypC2 = 0.0;
            double omC2 = 0.0;
            double uC2 = 0.0;
            double vC2 = 0.0;
            double aC2 = 0.0;
            double bC2 = 0.0;
            double n2C2 = 0.0;
            double nsC2 = 0.0;
            double psC2 = 0.0;
            double tuC2 = 0.0;
            double tC2 = 0.0;

            tC2 += tuC2;

            for (int i = 1; i <= 5; i++) {
                xC2 =
                        x[0] +
                        x[1] * tC2 +
                        x[2] * tC2 * tC2 +
                        x[3] * tC2 * tC2 * tC2 +
                        x[4] * tC2 * tC2 * tC2 * tC2;

                yC2 =
                        y[0] +
                        y[1] * tC2 +
                        y[2] * tC2 * tC2 +
                        y[3] * tC2 * tC2 * tC2 +
                        y[4] * tC2 * tC2 * tC2 * tC2;

                dC2 =
                        d[0] +
                        d[1] * tC2 +
                        d[2] * tC2 * tC2 +
                        d[3] * tC2 * tC2 * tC2 +
                        d[4] * tC2 * tC2 * tC2 * tC2;

                muC2 =
                        mu[0] +
                        mu[1] * tC2 +
                        mu[2] * tC2 * tC2 +
                        mu[3] * tC2 * tC2 * tC2 +
                        mu[4] * tC2 * tC2 * tC2 * tC2;

                xpC2 =
                        x[1] +
                        2 * x[2] * tC2 +
                        3 * x[3] * tC2 * tC2 +
                        4 * x[4] * tC2 * tC2 * tC2;

                ypC2 =
                        y[1] +
                        2 * y[2] * tC2 +
                        3 * y[3] * tC2 * tC2 +
                        4 * y[4] * tC2 * tC2 * tC2;

                omC2 = SafeMath.safeDiv(
                    1.0,
                    SafeMath.sqrt(1 - e2 * Math.cos(mf.rad(dC2)) * Math.cos(mf.rad(dC2)))
                );

                uC2 = xC2;
                vC2 = yC2 * omC2;
                aC2 = xpC2;
                bC2 = ypC2 * omC2;

                n2C2 = aC2 * aC2 + bC2 * bC2;
                nsC2 = SafeMath.sqrt(n2C2);

                psC2 = SafeMath.safeDiv((aC2 * vC2 - uC2 * bC2), nsC2);

                tuC2 =
                        SafeMath.safeDiv(-(uC2 * aC2 + vC2 * bC2), n2C2) +
                        SafeMath.sqrt(1 - psC2 * psC2) / nsC2;

                tC2 = tC2 + tuC2;
            }

            double c2TD = mf.mod(t0 + tC2, 24.0);
            double c2UT = mf.mod(c2TD - dt / 3600.0, 24.0);

            // Koordinat saat kontak C2

            double d1C2 = mf.deg(
                Math.atan(
                    SafeMath.safeDiv(Math.sin(mf.rad(dC2)), (Math.cos(mf.rad(dC2)) * ba))
                )
            );

            double rhC2 = SafeMath.sqrt(
                Math.sin(mf.rad(dC2)) * Math.sin(mf.rad(dC2)) +
                        (Math.cos(mf.rad(dC2)) * ba) * (Math.cos(mf.rad(dC2)) * ba)
            );

            double yIC2 = SafeMath.safeDiv(yC2, rhC2);

            double mIC2 = SafeMath.sqrt(xC2 * xC2 + yIC2 * yIC2);

            double x1C2 = SafeMath.safeDiv(xC2, mIC2);
            double y2C2 = SafeMath.safeDiv(yIC2, mIC2);

            double pi1C2 = mf.deg(SafeMath.asin(y2C2 * Math.cos(mf.rad(d1C2))));

            piC2 = mf.deg(Math.atan(ab * Math.tan(mf.rad(pi1C2))));

            double x2C2 = -y2C2 * Math.sin(mf.rad(dC2));

            double haC2 = mf.mod(mf.deg(Math.atan2(x1C2, x2C2)), 360.0);

            double caC2 = haC2 - muC2 + (0.004178 * dt);

            if (caC2 > 180) {
                ldC2 = caC2 - 360;
            } else if (caC2 < -180) {
                ldC2 = caC2 + 360;
            } else {
                ldC2 = caC2;
            }

            // Azimuth dan Altitude saat kontak C2

            altC2 = mf.deg(
                SafeMath.asin(
                    Math.sin(mf.rad(piC2)) * Math.sin(mf.rad(dC2)) +
                            Math.cos(mf.rad(piC2)) *
                                    Math.cos(mf.rad(dC2)) *
                                    Math.cos(mf.rad(haC2))
                )
            );

            azmC2 = mf.mod(
                mf.deg(
                            Math.atan2(
                                Math.sin(mf.rad(haC2)),
                                Math.cos(mf.rad(haC2)) * Math.sin(mf.rad(piC2)) -
                                        Math.tan(mf.rad(dC2)) * Math.cos(mf.rad(piC2))
                            )
                        ) +
                        180,
                360.0
            );

            //Waktu Kontak C2

            jdSolarEclipseC2TD = mf.floor(jde2 - 0.5) + 0.5 + c2TD / 24.0;

            jdSolarEclipseC2UT = mf.floor(jde2 - 0.5) + 0.5 + c2UT / 24.0;
        }
    }

    /**
     * Daftar gerhana Matahari global (hanya {@code ada == true}) untuk rentang tahun Hijriah.
     *
     * @param timeScale tidak dipakai (TD &amp; UT selalu diisi), dipertahankan sesuai Dart
     */
    public List<SolarEclipseGlobalSummary> solarEclipseGlobalRangeHijri(int tahunAwalH, int tahunAkhirH,
            TimeScale timeScale) {
        // CATATAN: parameter timeScale tidak dipakai di Dart (TD & UT selalu diisi).
        List<SolarEclipseGlobalSummary> hasil = new ArrayList<>();

        for (int thn = tahunAwalH; thn <= tahunAkhirH; thn++) {
            for (int bln = 1; bln <= 12; bln++) {
                SolarEclipseGlobalResult e = solarEclipseGlobal(bln, thn);

                if (e == null || !e.ada()) {
                    continue;
                }

                hasil.add(
                        new SolarEclipseGlobalSummary(
                                thn,
                                bln,

                                e.p1TD(),
                                e.u1TD(),
                                e.c1TD(),
                                e.u2TD(),
                                e.p2TD(),
                                e.mxTD(),
                                e.p3TD(),
                                e.u3TD(),
                                e.c2TD(),
                                e.u4TD(),
                                e.p4TD(),
                                e.p1UT(),
                                e.u1UT(),
                                e.c1UT(),
                                e.u2UT(),
                                e.p2UT(),
                                e.mxUT(),
                                e.p3UT(),
                                e.u3UT(),
                                e.c2UT(),
                                e.u4UT(),
                                e.p4UT(),
                                e.lonP1(),
                                e.lonU1(),
                                e.lonC1(),
                                e.lonU2(),
                                e.lonP2(),
                                e.lonMx(),
                                e.lonP3(),
                                e.lonU3(),
                                e.lonC2(),
                                e.lonU4(),
                                e.lonP4(),
                                e.latP1(),
                                e.latU1(),
                                e.latC1(),
                                e.latU2(),
                                e.latP2(),
                                e.latMx(),
                                e.latP3(),
                                e.latU3(),
                                e.latC2(),
                                e.latU4(),
                                e.latP4(),
                                e.azmP1(),
                                e.azmU1(),
                                e.azmC1(),
                                e.azmU2(),
                                e.azmP2(),
                                e.azmMx(),
                                e.azmP3(),
                                e.azmU3(),
                                e.azmC2(),
                                e.azmU4(),
                                e.azmP4(),
                                e.altP1(),
                                e.altU1(),
                                e.altC1(),
                                e.altU2(),
                                e.altP2(),
                                e.altMx(),
                                e.altP3(),
                                e.altU3(),
                                e.altC2(),
                                e.altU4(),
                                e.altP4(),

                                // === PARAMETER & LAINNYA ===
                                e.magnitude(),
                                e.durasiTotalitas(),
                                e.lebar(),
                                e.jenis() != null ? e.jenis() : "",
                                e.besselian(),
                                e.sunEphemeris(),
                                e.moonEphemeris()));
            }
        }

        return hasil;
    }

    /**
     * Daftar gerhana Matahari lokal (hanya {@code ada == true}) untuk rentang tahun Hijriah.
     *
     * @param tmZn tidak dipakai di Dart
     * @param timeScale tidak dipakai (TD &amp; UT selalu diisi), dipertahankan sesuai Dart
     */
    public List<SolarEclipseLocalSummary> solarEclipseLocalRangeHijri(int tahunAwalH, int tahunAkhirH, double gLon,
            double gLat, double elev, double pres, double temp, double tmZn, TimeScale timeScale) {
        // CATATAN: parameter timeScale tidak dipakai di Dart (TD & UT selalu diisi).
        List<SolarEclipseLocalSummary> hasil = new ArrayList<>();

        for (int thn = tahunAwalH; thn <= tahunAkhirH; thn++) {
            for (int bln = 1; bln <= 12; bln++) {
                SolarEclipseLocalResult e = solarEclipseLocal(bln, thn, gLon, gLat, elev, pres, temp, tmZn);

                if (e == null || !e.ada()) {
                    continue;
                }

                // === WAKTU TD (langsung dari field baru) ===
                Double u1TD = e.u1TD();
                Double u2TD = e.u2TD();
                Double mxTD = e.mxTD();
                Double u3TD = e.u3TD();
                Double u4TD = e.u4TD();

                // === WAKTU UT (langsung dari field baru) ===
                Double u1UT = e.u1UT();
                Double u2UT = e.u2UT();
                Double mxUT = e.mxUT();
                Double u3UT = e.u3UT();
                Double u4UT = e.u4UT();

                // === ALTITUDE & AZIMUTH ===
                Double altU1 = e.altU1();
                Double altU2 = e.altU2();
                Double altMx = e.altMx();
                Double altU3 = e.altU3();
                Double altU4 = e.altU4();

                Double azmU1 = e.azmU1();
                Double azmU2 = e.azmU2();
                Double azmMx = e.azmMx();
                Double azmU3 = e.azmU3();
                Double azmU4 = e.azmU4();

                // === EPHEMERIS (langsung dari field terpisah) ===
                EclipseEphemerisBody sunEphe = e.sunEphemeris();
                EclipseEphemerisBody moonEphe = e.moonEphemeris();

                // === PARAMETER ===
                String jenis = e.jenis();
                Double magnitude = e.magnitude();
                Double obscuration = e.obscuration();
                Double durasiTotal = e.durasiTotalitas();
                Double durasiGerhana = e.durasiGerhana();
                SolarBesselianResult besselian = e.besselian();

                // === TAMBAHKAN KE LIST HASIL ===
                hasil.add(
                        new SolarEclipseLocalSummary(
                                thn,
                                bln,

                                // Waktu TD
                                u1TD,
                                u2TD,
                                mxTD,
                                u3TD,
                                u4TD,

                                // Waktu UT
                                u1UT,
                                u2UT,
                                mxUT,
                                u3UT,
                                u4UT,

                                // Altitude & Azimuth
                                altU1,
                                altU2,
                                altMx,
                                altU3,
                                altU4,
                                azmU1,
                                azmU2,
                                azmMx,
                                azmU3,
                                azmU4,

                                // Parameter
                                magnitude,
                                obscuration,
                                durasiTotal,
                                durasiGerhana,

                                // Ephemeris & Besselian
                                sunEphe,
                                moonEphe,
                                besselian,

                                jenis));
            }
        }

        return hasil;
    }
}
