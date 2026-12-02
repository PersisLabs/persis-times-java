package io.github.persislabs.persistimes.core.astronomy;

import io.github.persislabs.persistimes.core.DataStore;
import io.github.persislabs.persistimes.core.math.MathFunction;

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
 * Port {@code SunFunction} (persis_times/lib/src/core/astronomy/sun_function.dart).
 * Posisi Matahari VSOP87D (Meeus, Astronomical Algorithms bab 25/32) dengan cache 1-slot per seri L/B/R.
 */
public class SunFunction {
    // ── Data series VSOP87 (TS: field instance; Java: tabel statis, dimuat sekali) ────
    private static final double[][] L00 = DataStore.table("SunDataL00", "vsop87MtL0");
    private static final double[][] L01 = DataStore.table("SunDataL01", "vsop87MtL1");
    private static final double[][] L02 = DataStore.table("SunDataL02", "vsop87MtL2");
    private static final double[][] L03 = DataStore.table("SunDataL03", "vsop87MtL3");
    private static final double[][] L04 = DataStore.table("SunDataL04", "vsop87MtL4");
    private static final double[][] L05 = DataStore.table("SunDataL05", "vsop87MtL5");

    private static final double[][] B00 = DataStore.table("SunDataB00", "vsop87MtB0");
    private static final double[][] B01 = DataStore.table("SunDataB01", "vsop87MtB1");
    private static final double[][] B02 = DataStore.table("SunDataB02", "vsop87MtB2");
    private static final double[][] B03 = DataStore.table("SunDataB03", "vsop87MtB3");
    private static final double[][] B04 = DataStore.table("SunDataB04", "vsop87MtB4");

    private static final double[][] R00 = DataStore.table("SunDataR00", "vsop87MtR0");
    private static final double[][] R01 = DataStore.table("SunDataR01", "vsop87MtR1");
    private static final double[][] R02 = DataStore.table("SunDataR02", "vsop87MtR2");
    private static final double[][] R03 = DataStore.table("SunDataR03", "vsop87MtR3");
    private static final double[][] R04 = DataStore.table("SunDataR04", "vsop87MtR4");
    private static final double[][] R05 = DataStore.table("SunDataR05", "vsop87MtR5");

    public final MathFunction mf = new MathFunction();
    public final JulianDay julianDay = new JulianDay();
    public final NutationAndObliquity nt = new NutationAndObliquity();
    public final DynamicalTime dt = new DynamicalTime();

    // ═══════════════════════════════════════════════════════════════
    // ── CACHE STORAGE (BARU) ─────────────────────────────────────────
    // Cache hanya menyimpan hasil TERAKHIR per method (L, B, R),
    // di-key berdasarkan jde = jd + deltaT/86400.
    // ═══════════════════════════════════════════════════════════════
    private double cacheJdeL = Double.NaN;
    private Double cacheL = null;

    private double cacheJdeB = Double.NaN;
    private Double cacheB = null;

    private double cacheJdeR = Double.NaN;
    private Double cacheR = null;

    // ═══════════════════════════════════════════════════════════════
    // earthHeliocentricLongitude — DENGAN CACHE
    // ═══════════════════════════════════════════════════════════════
    public double earthHeliocentricLongitude(double jd, double deltaT) {
        double jde = jd + deltaT / 86400.0; // waktu dalam Dynamical Time (TD)

        // ✅ Cek cache dulu
        if (this.cacheJdeL == jde && this.cacheL != null) {
            return this.cacheL;
        }

        double t = this.julianDay.jc(jde);
        double tau = this.julianDay.jm(t);

        // L0 = 559 terms
        double l000sum = 0.0;
        for (int i = 0; i < 559; i++) {
            l000sum += L00[i][0] * Math.cos(L00[i][1] + L00[i][2] * tau);
        }

        // L1 = 341 terms
        double l001sum = 0.0;
        for (int i = 0; i < 341; i++) {
            l001sum += L01[i][0] * Math.cos(L01[i][1] + L01[i][2] * tau);
        }

        // L2 = 142 terms
        double l002sum = 0.0;
        for (int i = 0; i < 142; i++) {
            l002sum += L02[i][0] * Math.cos(L02[i][1] + L02[i][2] * tau);
        }

        // L3 = 22 terms
        double l003sum = 0.0;
        for (int i = 0; i < 22; i++) {
            l003sum += L03[i][0] * Math.cos(L03[i][1] + L03[i][2] * tau);
        }

        // L4 = 11 terms
        double l004sum = 0.0;
        for (int i = 0; i < 11; i++) {
            l004sum += L04[i][0] * Math.cos(L04[i][1] + L04[i][2] * tau);
        }

        // L5 = 5 terms
        double l005sum = 0.0;
        for (int i = 0; i < 5; i++) {
            l005sum += L05[i][0] * Math.cos(L05[i][1] + L05[i][2] * tau);
        }

        double l = this.mf.mod(
            this.mf.deg(
                l000sum +
                        l001sum * tau +
                        l002sum * Math.pow(tau, 2.0) +
                        l003sum * Math.pow(tau, 3.0) +
                        l004sum * Math.pow(tau, 4.0) +
                        l005sum * Math.pow(tau, 5.0)
            ),
            360.0
        );

        // ✅ Simpan ke cache sebelum return
        this.cacheJdeL = jde;
        this.cacheL = l;
        return l;
    }

    // ═══════════════════════════════════════════════════════════════
    // earthHeliocentricLatitude — DENGAN CACHE
    // ═══════════════════════════════════════════════════════════════
    public double earthHeliocentricLatitude(double jd, double deltaT) {
        double jde = jd + deltaT / 86400.0;

        // ✅ Cek cache dulu
        if (this.cacheJdeB == jde && this.cacheB != null) {
            return this.cacheB;
        }

        double t = this.julianDay.jc(jde);
        double tau = this.julianDay.jm(t);

        // b0 = 184 terms
        double b00sum = 0.0;
        for (int i = 0; i < 184; i++) {
            b00sum += B00[i][0] * Math.cos(B00[i][1] + B00[i][2] * tau);
        }

        // b1 = 99 terms
        double b01sum = 0.0;
        for (int i = 0; i < 99; i++) {
            b01sum += B01[i][0] * Math.cos(B01[i][1] + B01[i][2] * tau);
        }

        // b2 = 49 terms
        double b02sum = 0.0;
        for (int i = 0; i < 49; i++) {
            b02sum += B02[i][0] * Math.cos(B02[i][1] + B02[i][2] * tau);
        }

        // b3 = 11 terms
        double b03sum = 0.0;
        for (int i = 0; i < 11; i++) {
            b03sum += B03[i][0] * Math.cos(B03[i][1] + B03[i][2] * tau);
        }

        // b4 = 5 terms
        double b04sum = 0.0;
        for (int i = 0; i < 5; i++) {
            b04sum += B04[i][0] * Math.cos(B04[i][1] + B04[i][2] * tau);
        }

        double b = this.mf.deg(
            b00sum +
                    b01sum * tau +
                    b02sum * Math.pow(tau, 2) +
                    b03sum * Math.pow(tau, 3) +
                    b04sum * Math.pow(tau, 4)
        );

        // ✅ Simpan ke cache sebelum return
        this.cacheJdeB = jde;
        this.cacheB = b;
        return b;
    }

    // ═══════════════════════════════════════════════════════════════
    // earthRadiusVector — DENGAN CACHE
    // ═══════════════════════════════════════════════════════════════
    public double earthRadiusVector(double jd, double deltaT) {
        double jde = jd + deltaT / 86400;

        // ✅ Cek cache dulu
        if (this.cacheJdeR == jde && this.cacheR != null) {
            return this.cacheR;
        }

        double t = this.julianDay.jc(jde);
        double tau = this.julianDay.jm(t);

        // R0 = 526 terms
        double r000sum = 0.0;
        for (int i = 0; i < 526; i++) {
            r000sum += R00[i][0] * Math.cos(R00[i][1] + R00[i][2] * tau);
        }

        // R1 = 292 terms
        double r001sum = 0.0;
        for (int i = 0; i < 292; i++) {
            r001sum += R01[i][0] * Math.cos(R01[i][1] + R01[i][2] * tau);
        }

        // R2 = 139 terms
        double r002sum = 0.0;
        for (int i = 0; i < 139; i++) {
            r002sum += R02[i][0] * Math.cos(R02[i][1] + R02[i][2] * tau);
        }

        // R3 = 27 terms
        double r003sum = 0.0;
        for (int i = 0; i < 27; i++) {
            r003sum += R03[i][0] * Math.cos(R03[i][1] + R03[i][2] * tau);
        }

        // R4 = 10 terms
        double r004sum = 0.0;
        for (int i = 0; i < 10; i++) {
            r004sum += R04[i][0] * Math.cos(R04[i][1] + R04[i][2] * tau);
        }

        // R5 = 3 terms
        double r005sum = 0.0;
        for (int i = 0; i < 3; i++) {
            r005sum += R05[i][0] * Math.cos(R05[i][1] + R05[i][2] * tau);
        }

        double r =
                r000sum +
                r001sum * tau +
                r002sum * Math.pow(tau, 2) +
                r003sum * Math.pow(tau, 3) +
                r004sum * Math.pow(tau, 4) +
                r005sum * Math.pow(tau, 5);

        // ✅ Simpan ke cache sebelum return
        this.cacheJdeR = jde;
        this.cacheR = r;
        return r;
    }

    public double sunGeocentricLongitude(double jd, double deltaT, String optional) {
        double l = this.earthHeliocentricLongitude(jd, deltaT);
        double b = this.earthHeliocentricLatitude(jd, deltaT);
        double theta = this.mf.mod(l + 180, 360);
        double beta = -b;

        double jde = jd + deltaT / 86400;
        double t = this.julianDay.jc(jde);

        double lmbdP = this.mf.mod(theta - 1.397 * t - 0.00031 * t * t, 360.0);
        double dltTh =
                (-0.09033 +
                        0.03916 *
                                (Math.cos(this.mf.rad(lmbdP)) + Math.sin(this.mf.rad(lmbdP))) *
                                Math.tan(this.mf.rad(beta))) /
                3600;
        double thtaFK5 = theta + dltTh;

        double dltPsi = this.nt.nutationInLongitude(jd, deltaT);
        double aberr = this.sunAberration(jd, deltaT) / 3600.0;
        double lambd = this.mf.mod(thtaFK5 + dltPsi + aberr, 360.0);

        switch (optional) {
            case "True":
                return thtaFK5;
            case "Appa":
                return lambd;
            default:
                return lambd;
        }
    }

    public double sunGeocentricLatitude(double jd, double deltaT) {
        double l = this.earthHeliocentricLongitude(jd, deltaT);
        double b = this.earthHeliocentricLatitude(jd, deltaT);
        double theta = this.mf.mod(l + 180, 360);
        double beta = -b;

        double jde = jd + deltaT / 86400;
        double t = this.julianDay.jce(jde);

        double lambdP = theta - 1.397 * t - 0.00031 * t * t;
        double dltBta =
                (0.03916 * (Math.cos(this.mf.rad(lambdP)) - Math.sin(this.mf.rad(lambdP)))) /
                3600;

        double btaFk5 = beta + dltBta;
        return btaFk5;
    }

    public double sunGeocentricDistance(double jd, double deltaT, String opt) {
        double r = this.earthRadiusVector(jd, deltaT);
        double rAU = r;
        double rKM = r * 149597870.7;
        double rER = r * 149597870.7 / 6371;

        switch (opt) {
            case "AU":
                return rAU;
            case "KM":
                return rKM;
            case "ER":
                return rER;
            default:
                return rAU;
        }
    }

    public double sunAberration(double jd, double deltaT) {
        double jde = jd + deltaT / 86400.0;
        double t = this.julianDay.jc(jde);
        double tau = this.julianDay.jm(t);

        // dL (Δλ) dari VSOP87D, satuan arcseconds
        double dL =
                3548.330 +
                118.568 * Math.sin(this.mf.rad(87.5287 + 359993.7286 * tau)) +
                2.476 * Math.sin(this.mf.rad(85.0561 + 719987.4571 * tau)) +
                1.376 * Math.sin(this.mf.rad(27.8502 + 4452671.1152 * tau)) +
                0.119 * Math.sin(this.mf.rad(73.1375 + 450368.8564 * tau)) +
                0.114 * Math.sin(this.mf.rad(337.2264 + 329644.6718 * tau)) +
                0.086 * Math.sin(this.mf.rad(222.5400 + 659289.3436 * tau)) +
                0.078 * Math.sin(this.mf.rad(162.8136 + 9224659.7915 * tau)) +
                0.054 * Math.sin(this.mf.rad(82.5823 + 1079981.1857 * tau)) +
                0.052 * Math.sin(this.mf.rad(171.5189 + 225184.4282 * tau)) +
                0.034 * Math.sin(this.mf.rad(30.3214 + 4092677.3866 * tau)) +
                0.033 * Math.sin(this.mf.rad(119.8105 + 337181.4711 * tau)) +
                0.023 * Math.sin(this.mf.rad(247.5418 + 299295.6151 * tau)) +
                0.023 * Math.sin(this.mf.rad(325.1526 + 315559.5560 * tau)) +
                0.021 * Math.sin(this.mf.rad(155.1241 + 675553.2846 * tau)) +
                7.311 * tau * Math.sin(this.mf.rad(333.4515 + 359993.7286 * tau)) +
                0.305 * tau * Math.sin(this.mf.rad(330.9814 + 719987.4571 * tau)) +
                0.010 * tau * Math.sin(this.mf.rad(328.5170 + 1079981.1857 * tau)) +
                0.309 * tau * tau * Math.sin(this.mf.rad(241.4518 + 359993.7286 * tau)) +
                0.021 * tau * tau * Math.sin(this.mf.rad(205.0482 + 719987.4571 * tau)) +
                0.004 * tau * tau * Math.sin(this.mf.rad(297.8610 + 4452671.1152 * tau)) +
                0.010 *
                        tau *
                        tau *
                        tau *
                        Math.sin(this.mf.rad(154.7066 + 359993.7286 * tau));

        // jarak Matahari (dalam AU)
        double r = this.sunGeocentricDistance(jd, deltaT, "AU");

        // hasil dalam arcseconds
        double abr = -0.005775518 * r * dL;

        // kalau mau dijadikan derajat, tinggal abr / 3600
        return abr;
    }

    public double sunGeocentricRightAscension(double jd, double deltaT) {
        double lambda = this.sunGeocentricLongitude(jd, deltaT, "Appa");
        double beta = this.sunGeocentricLatitude(jd, deltaT);
        double epsilon = this.nt.trueObliquityOfEcliptic(jd, deltaT);

        double alphaFK5 = this.mf.mod(
            this.mf.deg(
                Math.atan2(
                    Math.sin(this.mf.rad(lambda)) * Math.cos(this.mf.rad(epsilon)) -
                            Math.tan(this.mf.rad(beta)) * Math.sin(this.mf.rad(epsilon)),
                    Math.cos(this.mf.rad(lambda))
                )
            ),
            360
        );

        return alphaFK5;
    }

    public double sunGeocentricDeclination(double jd, double deltaT) {
        double lambda = this.sunGeocentricLongitude(jd, deltaT, "Appa");
        double beta = this.sunGeocentricLatitude(jd, deltaT);
        double epsilon = this.nt.trueObliquityOfEcliptic(jd, deltaT);

        double deltaFK5 = this.mf.deg(
            Math.asin(
                Math.sin(this.mf.rad(beta)) * Math.cos(this.mf.rad(epsilon)) +
                        Math.cos(this.mf.rad(beta)) *
                                Math.sin(this.mf.rad(epsilon)) *
                                Math.sin(this.mf.rad(lambda))
            )
        );

        return deltaFK5;
    }

    public double greenwichMeanSiderialTime(double jd) {
        double t = this.julianDay.jc(jd);
        double gmst = this.mf.mod(
            280.46061837 +
                    360.98564736629 * (jd - 2451545.0) +
                    0.000387933 * Math.pow(t, 2.0) -
                    (Math.pow(t, 3) / 38710000),
            360
        );
        return gmst;
    }

    public double greenwichApparentSiderialTime(double jd, double deltaT) {
        double gmst = this.greenwichMeanSiderialTime(jd);
        double dPsi = this.nt.nutationInLongitude(jd, deltaT);
        double eps = this.nt.trueObliquityOfEcliptic(jd, deltaT);
        double gast = this.mf.mod(gmst + dPsi * Math.cos(this.mf.rad(eps)), 360.0);
        return gast;
    }

    public double localApparentSiderialTime(double jd, double deltaT, double gLon) {
        double gast = this.greenwichApparentSiderialTime(jd, deltaT);
        double last = this.mf.mod(gast + gLon, 360.0);
        return last;
    }

    public double sunGeocentricGreenwichHourAngle(double jd, double deltaT) {
        double gast = this.greenwichApparentSiderialTime(jd, deltaT);
        double alpha = this.sunGeocentricRightAscension(jd, deltaT);
        double gha = this.mf.mod(gast - alpha, 360.0);
        return gha;
    }

    public double sunGeocentricLocalHourAngle(double jd, double deltaT, double gLon) {
        double gast = this.greenwichApparentSiderialTime(jd, deltaT);
        double alpha = this.sunGeocentricRightAscension(jd, deltaT);
        double lhaFK5 = this.mf.mod(gast + gLon - alpha, 360.0);
        return lhaFK5;
    }

    public double sunGeocentricAzimuth(double jd, double deltaT, double gLon, double gLat) {
        double lha = this.sunGeocentricLocalHourAngle(jd, deltaT, gLon);
        double dec = this.sunGeocentricDeclination(jd, deltaT);
        double azm = this.mf.mod(
            this.mf.deg(
                        Math.atan2(
                            Math.sin(this.mf.rad(lha)),
                            Math.cos(this.mf.rad(lha)) * Math.sin(this.mf.rad(gLat)) -
                                    Math.tan(this.mf.rad(dec)) * Math.cos(this.mf.rad(gLat))
                        )
                    ) +
                    180,
            360
        );
        return azm;
    }

    public double sunGeocentricAltitude(double jd, double deltaT, double gLon, double gLat) {
        double lha = this.sunGeocentricLocalHourAngle(jd, deltaT, gLon);
        double dec = this.sunGeocentricDeclination(jd, deltaT);
        double alt = this.mf.deg(
            Math.asin(
                Math.sin(this.mf.rad(gLat)) * Math.sin(this.mf.rad(dec)) +
                        Math.cos(this.mf.rad(gLat)) *
                                Math.cos(this.mf.rad(dec)) *
                                Math.cos(this.mf.rad(lha))
            )
        );
        return alt;
    }

    public double sunGeocentricSemidiameter(double jd, double deltaT) {
        double r = this.earthRadiusVector(jd, deltaT);
        double s0 = 15 + 59.63 / 60; // 15'59.63" dalam menit
        double s = (s0 / r) / 60; // hasil dalam derajat
        return s;
    }

    public double sunEquatorialHorizontalParallax(double jd, double deltaT) {
        double er = this.earthRadiusVector(jd, deltaT);
        double phi = 8.794 / (er * 3600); // hasil dalam derajat
        return phi;
    }

    public double termU(double gLat) {
        double u = Math.atan(0.99664719 * Math.tan(this.mf.rad(gLat)));
        return u;
    }

    public double termX(double gLat, double elev) {
        double u = this.termU(gLat);
        double x = Math.cos(u) + (elev / 6378140) * Math.cos(this.mf.rad(gLat));
        return x;
    }

    public double termY(double gLat, double elev) {
        double u = this.termU(gLat);
        double y =
                0.99664719 * Math.sin(u) + (elev / 6378140) * Math.sin(this.mf.rad(gLat));
        return y;
    }

    public double termN(double jd, double deltaT, double gLon, double gLat, double elev) {
        double lambda = this.sunGeocentricLongitude(jd, deltaT, "Appa");
        double beta = this.sunGeocentricLatitude(jd, deltaT);
        double theta = this.localApparentSiderialTime(jd, deltaT, gLon);
        double x = this.termX(gLat, elev);
        double phi = this.sunEquatorialHorizontalParallax(jd, deltaT);
        double n =
                Math.cos(this.mf.rad(lambda)) * Math.cos(this.mf.rad(beta)) -
                x * Math.sin(this.mf.rad(phi)) * Math.cos(this.mf.rad(theta));
        return n;
    }

    public double parallaxInTheSunRightAscension(double jd, double deltaT, double gLon, double gLat, double elev) {
        double x = this.termX(gLat, elev);
        double phi = this.sunEquatorialHorizontalParallax(jd, deltaT);
        double ha = this.sunGeocentricLocalHourAngle(jd, deltaT, gLon);
        double dec = this.sunGeocentricDeclination(jd, deltaT);
        double dAlpha = this.mf.deg(
            Math.atan2(
                -x * Math.sin(this.mf.rad(phi)) * Math.sin(this.mf.rad(ha)),
                Math.cos(this.mf.rad(dec)) -
                        x * Math.sin(this.mf.rad(phi)) * Math.cos(this.mf.rad(ha))
            )
        );
        return dAlpha;
    }

    public double parallaxInTheSunAltitude(double jd, double deltaT, double gLon, double gLat, double elev) {
        double h = this.sunGeocentricAltitude(jd, deltaT, gLon, gLat);
        double y = this.termY(gLat, elev);
        double x = this.termX(gLat, elev);
        double phi = this.sunEquatorialHorizontalParallax(jd, deltaT);
        // CATATAN: Dart memakai `math.sin` (bukan `asin` seperti versi Bulan); dipertahankan demi paritas.
        double P = this.mf.deg(
            Math.sin(
                Math.sqrt(y * y + x * x) * Math.sin(this.mf.rad(phi)) * Math.cos(this.mf.rad(h))
            )
        );
        return P;
    }

    public double atmosphericRefractionFromAirlessAltitude(double airlessAltitude, double pressure,
            double temperature) {
        double h = airlessAltitude;
        double P = pressure;
        double t = temperature;
        return (1.02 /
                                Math.tan(this.mf.rad(h + 10.3 / (h + 5.11))) *
                                P /
                                1010 *
                                283 /
                                (273 + t) +
                        0.0019279204034639303) /
                60;
    }

    public double sunTopocentricLongitude(double jd, double deltaT, double gLon, double gLat, double elev) {
        double lambda = this.sunGeocentricLongitude(jd, deltaT, "Appa");
        double beta = this.sunGeocentricLatitude(jd, deltaT);
        double phi = this.sunEquatorialHorizontalParallax(jd, deltaT);
        double theta = this.localApparentSiderialTime(jd, deltaT, gLon);
        double eps = this.nt.trueObliquityOfEcliptic(jd, deltaT);
        double x = this.termX(gLat, elev);
        double y = this.termY(gLat, elev);
        double n = this.termN(jd, deltaT, gLon, gLat, elev);

        double lmbdP = this.mf.mod(
            this.mf.deg(
                Math.atan2(
                    (Math.sin(this.mf.rad(lambda)) * Math.cos(this.mf.rad(beta)) -
                            Math.sin(this.mf.rad(phi)) *
                                    (y * Math.sin(this.mf.rad(eps)) +
                                            x * Math.cos(this.mf.rad(eps)) * Math.sin(this.mf.rad(theta)))),
                    n
                )
            ),
            360
        );
        return lmbdP;
    }

    public double sunTopocentricLatitude(double jd, double deltaT, double gLon, double gLat, double elev) {
        double lmbdP = this.sunTopocentricLongitude(jd, deltaT, gLon, gLat, elev);
        double beta = this.sunGeocentricLatitude(jd, deltaT);
        double phi = this.sunEquatorialHorizontalParallax(jd, deltaT);
        double theta = this.localApparentSiderialTime(jd, deltaT, gLon);
        double eps = this.nt.trueObliquityOfEcliptic(jd, deltaT);
        double x = this.termX(gLat, elev);
        double y = this.termY(gLat, elev);
        double n = this.termN(jd, deltaT, gLon, gLat, elev);

        double btaP = this.mf.deg(
            Math.atan(
                Math.cos(this.mf.rad(lmbdP)) *
                        (Math.sin(this.mf.rad(beta)) -
                                Math.sin(this.mf.rad(phi)) *
                                        (y * Math.cos(this.mf.rad(eps)) -
                                                x * Math.sin(this.mf.rad(eps)) * Math.sin(this.mf.rad(theta)))) /
                        n
            )
        );
        return btaP;
    }

    public double sunTopocentricRightAscension(double jd, double deltaT, double gLon, double gLat, double elev) {
        double alpha = this.sunGeocentricRightAscension(jd, deltaT);
        double dAlpha = this.parallaxInTheSunRightAscension(
            jd,
            deltaT,
            gLon,
            gLat,
            elev
        );
        double alphP = alpha + dAlpha;
        return alphP;
    }

    public double sunTopocentricDeclination(double jd, double deltaT, double gLon, double gLat, double elev) {
        double dec = this.sunGeocentricDeclination(jd, deltaT);
        double y = this.termY(gLat, elev);
        double x = this.termX(gLat, elev);
        double phi = this.sunEquatorialHorizontalParallax(jd, deltaT);
        double dAlph = this.parallaxInTheSunRightAscension(jd, deltaT, gLon, gLat, elev);
        double ha = this.sunGeocentricLocalHourAngle(jd, deltaT, gLon);

        double dltP = this.mf.deg(
            Math.atan2(
                (Math.sin(this.mf.rad(dec)) - y * Math.sin(this.mf.rad(phi))) *
                        Math.cos(this.mf.rad(dAlph)),
                Math.cos(this.mf.rad(dec)) -
                        x * Math.sin(this.mf.rad(phi)) * Math.cos(this.mf.rad(ha))
            )
        );

        return dltP;
    }

    public double sunTopocentricGreenwichHourAngle(double jd, double deltaT, double gLon, double gLat, double elev) {
        double gast = this.greenwichApparentSiderialTime(jd, deltaT);
        double alpha = this.sunTopocentricRightAscension(jd, deltaT, gLon, gLat, elev);
        double gha = this.mf.mod(gast - alpha, 360.0);
        return gha;
    }

    public double sunTopocentricLocalHourAngel(double jd, double deltaT, double gLon, double gLat, double elev) {
        double lha = this.sunGeocentricLocalHourAngle(jd, deltaT, gLon);
        double dAlph = this.parallaxInTheSunRightAscension(jd, deltaT, gLon, gLat, elev);
        double lhaP = lha - dAlph;
        return lhaP;
    }

    public double sunTopocentricAzimuth(double jd, double deltaT, double gLon, double gLat, double elev) {
        double lhaP = this.sunTopocentricLocalHourAngel(jd, deltaT, gLon, gLat, elev);
        double dltP = this.sunTopocentricDeclination(jd, deltaT, gLon, gLat, elev);

        double azmP = this.mf.mod(
            this.mf.deg(
                        Math.atan2(
                            Math.sin(this.mf.rad(lhaP)),
                            Math.cos(this.mf.rad(lhaP)) * Math.sin(this.mf.rad(gLat)) -
                                    Math.tan(this.mf.rad(dltP)) * Math.cos(this.mf.rad(gLat))
                        )
                    ) +
                    180,
            360
        );

        return azmP;
    }

    public double sunTopocentricAltitude(double jd, double deltaT, double gLon, double gLat, double elev, double pres,
            double temp, String opt) {
        double dec = this.sunTopocentricDeclination(jd, deltaT, gLon, gLat, elev);
        double lha = this.sunTopocentricLocalHourAngel(jd, deltaT, gLon, gLat, elev);
        double dip = 1.75 / 60 * Math.sqrt(elev);
        double sdm = this.sunTopocentricSemidiameter(jd, deltaT, gLon, gLat, elev);

        //let h = this.sunGeocentricAltitude(jd, deltaT, gLon, gLat);

        //Airless Altitude
        double htc = this.mf.deg(
            Math.asin(
                Math.sin(this.mf.rad(gLat)) * Math.sin(this.mf.rad(dec)) +
                        Math.cos(this.mf.rad(gLat)) *
                                Math.cos(this.mf.rad(dec)) *
                                Math.cos(this.mf.rad(lha))
            )
        ); //center

        double htu = htc + sdm; //upper
        double htl = htc - sdm; //Lower

        //Refraksi Upper,Center dan Lower
        double rhtu = this.atmosphericRefractionFromAirlessAltitude(htu, pres, temp);
        double rhtc = this.atmosphericRefractionFromAirlessAltitude(htc, pres, temp);
        double rhtl = this.atmosphericRefractionFromAirlessAltitude(htl, pres, temp);

        //Apparent Altitude
        double htau = htu + rhtu;
        double htac = htc + rhtc;
        double htal = htl + rhtl;

        //observered Altitude

        double htou = htau + dip;
        double htoc = htac + dip;
        double htol = htal + dip;

        switch (opt) {
            case "htu":
                return htu;
            case "htc":
                return htc;
            case "htl":
                return htl;

            case "htau":
                return htau;
            case "htac":
                return htac;
            case "htal":
                return htal;

            case "htou":
                return htou;
            case "htoc":
                return htoc;
            case "htol":
                return htol;
            default:
                return htc;
        }
    }

    public double sunTopocentricSemidiameter(double jd, double deltaT, double gLon, double gLat, double elev) {
        double lmbdP = this.sunTopocentricLongitude(jd, deltaT, gLon, gLat, elev);
        double betaP = this.sunTopocentricLatitude(jd, deltaT, gLon, gLat, elev);
        double s = this.sunGeocentricSemidiameter(jd, deltaT);
        double n = this.termN(jd, deltaT, gLon, gLat, elev);

        double sP = this.mf.deg(
            Math.asin(
                Math.cos(this.mf.rad(lmbdP)) *
                        Math.cos(this.mf.rad(betaP)) *
                        Math.sin(this.mf.rad(s)) /
                        n
            )
        );

        return sP;
    }

    public double equationOfTime(double jd, double deltaT) {
        double jde = jd + deltaT / 86400;
        double t = this.julianDay.jc(jde);
        double tau = this.julianDay.jm(t);

        double alpha = this.sunGeocentricRightAscension(jd, deltaT);
        double dPsi = this.nt.nutationInLongitude(jd, deltaT);
        double epsln = this.nt.trueObliquityOfEcliptic(jd, deltaT);

        double lo = this.mf.mod(
            280.4664567 +
                    360007.6982779 * tau +
                    0.03032028 * Math.pow(tau, 2.0) +
                    Math.pow(tau, 3.0) / 49931 -
                    Math.pow(tau, 4.0) / 15300 -
                    Math.pow(tau, 5.0) / 2000000,
            360
        );

        double e = lo - 0.0057183 - alpha + dPsi * Math.cos(this.mf.rad(epsln));

        if ((Math.abs(e) * 4) < 20) {
            e = e / 15;
        } else if ((Math.abs(e) * 4 >= 20) && (e > 0)) {
            e = e / 15 - 24;
        } else if ((Math.abs(e) * 4 >= 20) && (e < 0)) {
            e = e / 15 + 24;
        } else {
            e = e / 15;
        }

        return e;
    }

    public double jdGhurubSyams(double jdNM, double gLat, double gLon, double gAlt, double tmZn) {
        double cjdn;
        double jdGS = 0.0;
        double jdEGS;
        double dltS;
        double sdS;
        double eot;
        double rfS;
        double dip;
        double altTS;
        double coshaS;
        double haS;
        double kwd;
        double jSunSet = 17.0;

        // ✅ FIX: Konversi jdNM ke local calendar day
        cjdn = Math.floor(jdNM + 0.5 + tmZn / 24.0);

        for (int itr = 1; itr <= 2; itr++) {
            // jdGS tetap dalam UT: LCT - tmZn
            jdGS = cjdn - 0.5 + (jSunSet - tmZn) / 24.0;
            jdEGS = jdGS + this.dt.deltaT(jdGS) / 86400.0;

            dltS = this.sunGeocentricDeclination(jdEGS, 0);
            sdS = this.sunGeocentricSemidiameter(jdEGS, 0);
            eot = this.equationOfTime(jdEGS, 0);

            rfS = 34.16 / 60.0;
            dip = 2.1 * Math.sqrt(gAlt) / 60.0;
            altTS = -(sdS + rfS + dip - 0.0024);

            coshaS =
                    (Math.sin(this.mf.rad(altTS)) -
                            Math.sin(this.mf.rad(gLat)) * Math.sin(this.mf.rad(dltS))) /
                    (Math.cos(this.mf.rad(gLat)) * Math.cos(this.mf.rad(dltS)));

            if (Math.abs(coshaS) < 1) {
                haS = this.mf.deg(Math.acos(coshaS));
                kwd = gLon / 15.0 - tmZn;
                jSunSet = haS / 15.0 + 12.0 - eot - kwd;
                jdGS = cjdn - 0.5 + (jSunSet - tmZn) / 24.0;
            } else {
                jdGS = 0.0;
            }
        }

        return jdGS;
    }

    public double jdGhurubSyams2(double jdNM, double gLat, double gLon, double gAlt, double tmZn) {
        double cjdn;
        double jdGS = 0.0;
        double jdEGS;
        double dltS;
        double sdS;
        double eot;
        double rfS;
        double dip;
        double altTS;
        double coshaS;
        double haS;
        double kwd;
        double jSunSet = 17.0;

        // ✅ FIX: Konversi jdNM ke local calendar day
        cjdn = Math.floor(jdNM + 0.5 + 0.0 / 24.0);

        for (int itr = 1; itr <= 2; itr++) {
            // jdGS tetap dalam UT: LCT - tmZn
            jdGS = cjdn - 0.5 + (jSunSet - tmZn) / 24.0;
            jdEGS = jdGS + this.dt.deltaT(jdGS) / 86400.0;

            dltS = this.sunGeocentricDeclination(jdEGS, 0);
            sdS = this.sunGeocentricSemidiameter(jdEGS, 0);
            eot = this.equationOfTime(jdEGS, 0);

            rfS = 34.16 / 60.0;
            dip = 2.1 * Math.sqrt(gAlt) / 60.0;
            altTS = -(sdS + rfS + dip - 0.0024);

            coshaS =
                    (Math.sin(this.mf.rad(altTS)) -
                            Math.sin(this.mf.rad(gLat)) * Math.sin(this.mf.rad(dltS))) /
                    (Math.cos(this.mf.rad(gLat)) * Math.cos(this.mf.rad(dltS)));

            if (Math.abs(coshaS) < 1) {
                haS = this.mf.deg(Math.acos(coshaS));
                kwd = gLon / 15.0 - tmZn;
                jSunSet = haS / 15.0 + 12.0 - eot - kwd;
                jdGS = cjdn - 0.5 + (jSunSet - tmZn) / 24.0;
            } else {
                jdGS = 0.0;
            }
        }

        return jdGS;
    }
}
