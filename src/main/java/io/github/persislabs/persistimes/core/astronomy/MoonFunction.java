package io.github.persislabs.persistimes.core.astronomy;

import io.github.persislabs.persistimes.core.Dart;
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
 * Port {@code MoonFunction} (persis_times/lib/src/core/astronomy/moon_function.dart).
 * Posisi Bulan ELPMPP02, fase, ijtimak, terbit/transit/terbenam.
 */
public class MoonFunction {
    public final MoonLongitude ml = new MoonLongitude();
    public final MoonLatitude mb = new MoonLatitude();
    public final MoonDistance md = new MoonDistance();
    public final MathFunction mf = new MathFunction();
    public final NutationAndObliquity nt = new NutationAndObliquity();
    public final JulianDay jd = new JulianDay();
    public final DynamicalTime dt = new DynamicalTime();
    public final SunFunction sn = new SunFunction();

    // Moon Geocentric Right Ascension
    public double moonGeocentricRightAscension(double jd, double deltaT) {
        double lmbd = this.ml.moonGeocentricLongitude(jd, deltaT, "Appa");
        double beta = this.mb.moonGeocentricLatitude(jd, deltaT, "Appa");
        double epsln = this.nt.trueObliquityOfEcliptic(jd, deltaT);

        double alpha = this.mf.mod(
            this.mf.deg(
                Math.atan2(
                    Math.sin(this.mf.rad(lmbd)) * Math.cos(this.mf.rad(epsln)) -
                            Math.tan(this.mf.rad(beta)) * Math.sin(this.mf.rad(epsln)),
                    Math.cos(this.mf.rad(lmbd))
                )
            ),
            360.0
        );
        return alpha;
    }

    // Moon Geocentric Declination
    public double moonGeocentricDeclination(double jd, double deltaT) {
        double lmbd = this.ml.moonGeocentricLongitude(jd, deltaT, "Appa");
        double beta = this.mb.moonGeocentricLatitude(jd, deltaT, "Appa");
        double epsln = this.nt.trueObliquityOfEcliptic(jd, deltaT);

        double delta = this.mf.deg(
            Math.asin(
                Math.sin(this.mf.rad(beta)) * Math.cos(this.mf.rad(epsln)) +
                        Math.cos(this.mf.rad(beta)) *
                                Math.sin(this.mf.rad(epsln)) *
                                Math.sin(this.mf.rad(lmbd))
            )
        );
        return delta;
    }

    public double moonGeocentricGreenwichHourAngle(double jd, double deltaT) {
        double gast = this.sn.greenwichApparentSiderialTime(jd, deltaT);
        double alpha = this.moonGeocentricRightAscension(jd, deltaT);
        double gha = this.mf.mod(gast - alpha, 360);
        return gha;
    }

    public double moonGeocentricLocalHourAngel(double jd, double deltaT, double gLon) {
        double gast = this.sn.greenwichApparentSiderialTime(jd, deltaT);
        double alpha = this.moonGeocentricRightAscension(jd, deltaT);
        double lhaFK5 = this.mf.mod(gast + gLon - alpha, 360);
        return lhaFK5;
    }

    public double moonGeocentricAzimuth(double jd, double deltaT, double gLon, double gLat) {
        double lha = this.moonGeocentricLocalHourAngel(jd, deltaT, gLon);
        double dec = this.moonGeocentricDeclination(jd, deltaT);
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

    public double moonGeocentricAltitude(double jd, double deltaT, double gLon, double gLat) {
        double lha = this.moonGeocentricLocalHourAngel(jd, deltaT, gLon);
        double dec = this.moonGeocentricDeclination(jd, deltaT);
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

    // Moon Equatorial Horizontal Parallax
    public double moonEquatorialHorizontalParallax(double jd, double deltaT) {
        double distance = this.md.moonGeocentricDistance(jd, deltaT, "KM");
        double pi = this.mf.deg(Math.asin(6378.14 / distance));
        return pi;
    }

    public double moonGeocentricSemidiameter(double jd, double deltaT) {
        double k = 0.272481;
        double pi = this.moonEquatorialHorizontalParallax(jd, deltaT);
        double s = this.mf.deg(Math.asin(k * Math.sin(this.mf.rad(pi))));
        return s;
    }

    public double moonSunGeocentricElongation(double jd, double deltaT) {
        double deltaSun = this.sn.sunGeocentricDeclination(jd, deltaT);
        double alphaSun = this.sn.sunGeocentricRightAscension(jd, deltaT);
        double deltaMoon = this.moonGeocentricDeclination(jd, deltaT);
        double alphaMoon = this.moonGeocentricRightAscension(jd, deltaT);

        double d = this.mf.deg(
            Math.acos(
                Math.sin(this.mf.rad(deltaSun)) * Math.sin(this.mf.rad(deltaMoon)) +
                        Math.cos(this.mf.rad(deltaSun)) *
                                Math.cos(this.mf.rad(deltaMoon)) *
                                Math.cos(this.mf.rad(alphaSun - alphaMoon))
            )
        );
        return d;
    }

    public double moonGeocentricPhaseAngle(double jd, double deltaT) {
        double rSun = this.sn.sunGeocentricDistance(jd, deltaT, "KM");
        double rMoon = this.md.moonGeocentricDistance(jd, deltaT, "KM");
        double d = this.moonSunGeocentricElongation(jd, deltaT);
        double i = this.mf.deg(
            Math.atan2(
                rSun * Math.sin(this.mf.rad(d)),
                rMoon - rSun * Math.cos(this.mf.rad(d))
            )
        );
        return i;
    }

    public double moonGeocentricDiskIlluminatedFraction(double jd, double deltaT) {
        double rSun = this.sn.sunGeocentricDistance(jd, deltaT, "KM");
        double rMoon = this.md.moonGeocentricDistance(jd, deltaT, "KM");
        double d = this.moonSunGeocentricElongation(jd, deltaT);
        double i = this.mf.deg(
            Math.atan2(
                rSun * Math.sin(this.mf.rad(d)),
                rMoon - rSun * Math.cos(this.mf.rad(d))
            )
        );
        double k = ((1 + Math.cos(this.mf.rad(i))) / 2) * 100;
        return k;
    }

    public double moonGeocentricBrightLimbAngle(double jd, double deltaT) {
        double deltaSun = this.sn.sunGeocentricDeclination(jd, deltaT);
        double alphaSun = this.sn.sunGeocentricRightAscension(jd, deltaT);
        double deltaMoon = this.moonGeocentricDeclination(jd, deltaT);
        double alphaMoon = this.moonGeocentricRightAscension(jd, deltaT);

        double x = this.mf.mod(
            this.mf.deg(
                Math.atan2(
                    Math.cos(this.mf.rad(deltaSun)) * Math.sin(this.mf.rad(alphaSun - alphaMoon)),
                    Math.sin(this.mf.rad(deltaSun)) * Math.cos(this.mf.rad(deltaMoon)) -
                            Math.cos(this.mf.rad(deltaSun)) *
                                    Math.sin(this.mf.rad(deltaMoon)) *
                                    Math.cos(this.mf.rad(alphaSun - alphaMoon))
                )
            ),
            360
        );
        return x;
    }

    public double termN(double jd, double deltaT, double gLon, double gLat, double elev) {
        double lambda = this.ml.moonGeocentricLongitude(jd, deltaT, "Appa");
        double beta = this.mb.moonGeocentricLatitude(jd, deltaT, "Appa");
        double thta = this.sn.localApparentSiderialTime(jd, deltaT, gLon);
        double x = this.sn.termX(gLat, elev);
        double phi = this.moonEquatorialHorizontalParallax(jd, deltaT);

        double n =
                Math.cos(this.mf.rad(lambda)) * Math.cos(this.mf.rad(beta)) -
                x * Math.sin(this.mf.rad(phi)) * Math.cos(this.mf.rad(thta));
        return n;
    }

    public double parallaxInTheMoonRightAscension(double jd, double deltaT, double gLon, double gLat, double elev) {
        double x = this.sn.termX(gLat, elev);
        double phi = this.moonEquatorialHorizontalParallax(jd, deltaT);
        double ha = this.moonGeocentricLocalHourAngel(jd, deltaT, gLon);
        double dec = this.moonGeocentricDeclination(jd, deltaT);

        double dAlpha = this.mf.deg(
            Math.atan2(
                -x * Math.sin(this.mf.rad(phi)) * Math.sin(this.mf.rad(ha)),
                Math.cos(this.mf.rad(dec)) -
                        x * Math.sin(this.mf.rad(phi)) * Math.cos(this.mf.rad(ha))
            )
        );
        return dAlpha;
    }

    public double atmosphericRefractionFromApparentAltitude(double apparentAltitude, double pres, double temp) {
        double h = apparentAltitude;
        double P = pres;
        double T = temp;

        return (1 /
                                Math.tan(this.mf.rad(h + 7.31 / (h + 4.4))) *
                                P /
                                1010 *
                                283 /
                                (273 + T) +
                        0.0013515216737560731) /
                60;
    }

    public double parallaxInTheMoonAltitude(double jd, double deltaT, double gLon, double gLat, double elev) {
        double h = this.moonGeocentricAltitude(jd, deltaT, gLon, gLat);
        double y = this.sn.termY(gLat, elev);
        double x = this.sn.termX(gLat, elev);
        double phi = this.moonEquatorialHorizontalParallax(jd, deltaT);

        double par = this.mf.deg(
            Math.asin(
                Math.sqrt(y * y + x * x) * Math.sin(this.mf.rad(phi)) * Math.cos(this.mf.rad(h))
            )
        );
        return par;
    }

    public double moonTopocentricLongitude(double jd, double deltaT, double gLon, double gLat, double elev) {
        double lmbd = this.ml.moonGeocentricLongitude(jd, deltaT, "Appa");
        double beta = this.mb.moonGeocentricLatitude(jd, deltaT, "Appa");
        double phi = this.moonEquatorialHorizontalParallax(jd, deltaT);
        double thta = this.sn.localApparentSiderialTime(jd, deltaT, gLon);
        double eps = this.nt.trueObliquityOfEcliptic(jd, deltaT);
        double x = this.sn.termX(gLat, elev);
        double y = this.sn.termY(gLat, elev);
        double n = this.termN(jd, deltaT, gLon, gLat, elev);

        double lmbdP = this.mf.mod(
            this.mf.deg(
                Math.atan2(
                    (Math.sin(this.mf.rad(lmbd)) * Math.cos(this.mf.rad(beta)) -
                            Math.sin(this.mf.rad(phi)) *
                                    (y * Math.sin(this.mf.rad(eps)) +
                                            x * Math.cos(this.mf.rad(eps)) * Math.sin(this.mf.rad(thta)))),
                    n
                )
            ),
            360
        );

        return lmbdP;
    }

    public double moonTopocentricLatitude(double jd, double deltaT, double gLon, double gLat, double elev) {
        double lmbdP = this.moonTopocentricLongitude(jd, deltaT, gLon, gLat, elev);
        double beta = this.mb.moonGeocentricLatitude(jd, deltaT, "Appa");
        double phi = this.moonEquatorialHorizontalParallax(jd, deltaT);
        double thta = this.sn.localApparentSiderialTime(jd, deltaT, gLon);
        double eps = this.nt.trueObliquityOfEcliptic(jd, deltaT);
        double x = this.sn.termX(gLat, elev);
        double y = this.sn.termY(gLat, elev);
        double n = this.termN(jd, deltaT, gLon, gLat, elev);

        double betaP = this.mf.deg(
            Math.atan(
                Math.cos(this.mf.rad(lmbdP)) *
                        (Math.sin(this.mf.rad(beta)) -
                                Math.sin(this.mf.rad(phi)) *
                                        (y * Math.cos(this.mf.rad(eps)) -
                                                x * Math.sin(this.mf.rad(eps)) * Math.sin(this.mf.rad(thta)))) /
                        n
            )
        );

        return betaP;
    }

    public double moonTopocentricRightAscension(double jd, double deltaT, double gLon, double gLat, double elev) {
        double alpha = this.moonGeocentricRightAscension(jd, deltaT);
        double dAlph = this.parallaxInTheMoonRightAscension(jd, deltaT, gLon, gLat, elev);
        double alphP = alpha + dAlph;
        return alphP;
    }

    public double moonTopocentricDeclination(double jd, double deltaT, double gLon, double gLat, double elev) {
        double dec = this.moonGeocentricDeclination(jd, deltaT);
        double y = this.sn.termY(gLat, elev);
        double x = this.sn.termX(gLat, elev);
        double phi = this.moonEquatorialHorizontalParallax(jd, deltaT);
        double dAlph = this.parallaxInTheMoonRightAscension(jd, deltaT, gLon, gLat, elev);
        double ha = this.moonGeocentricLocalHourAngel(jd, deltaT, gLon);

        double dltaP = this.mf.deg(
            Math.atan2(
                (Math.sin(this.mf.rad(dec)) - y * Math.sin(this.mf.rad(phi))) *
                        Math.cos(this.mf.rad(dAlph)),
                Math.cos(this.mf.rad(dec)) -
                        x * Math.sin(this.mf.rad(phi)) * Math.cos(this.mf.rad(ha))
            )
        );
        return dltaP;
    }

    public double moonTopocentricGreenwichHourAngle(double jd, double deltaT, double gLon, double gLat, double elev) {
        double gast = this.sn.greenwichApparentSiderialTime(jd, deltaT);
        double alph = this.moonTopocentricRightAscension(jd, deltaT, gLon, gLat, elev);
        double gha = this.mf.mod(gast - alph, 360.0);
        return gha;
    }

    public double moonTopocentricLocalHourAngel(double jd, double deltaT, double gLon, double gLat, double elev) {
        double lha = this.moonGeocentricLocalHourAngel(jd, deltaT, gLon);
        double dAlph = this.parallaxInTheMoonRightAscension(jd, deltaT, gLon, gLat, elev);
        double lhaP = lha - dAlph;
        return lhaP;
    }

    public double moonTopocentricSemidiameter(double jd, double deltaT, double gLon, double gLat, double elev) {
        double lmbdP = this.moonTopocentricLongitude(jd, deltaT, gLon, gLat, elev);
        double betaP = this.moonTopocentricLatitude(jd, deltaT, gLon, gLat, elev);
        double s = this.moonGeocentricSemidiameter(jd, deltaT);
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

    public double moonTopocentricAzimuth(double jd, double deltaT, double gLon, double gLat, double elev) {
        double lhaP = this.moonTopocentricLocalHourAngel(jd, deltaT, gLon, gLat, elev);
        double dltP = this.moonTopocentricDeclination(jd, deltaT, gLon, gLat, elev);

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

    public double moonTopocentricAltitude(double jd, double deltaT, double gLon, double gLat, double elev, double pres,
            double temp, String opt) {
        double dec = this.moonTopocentricDeclination(jd, deltaT, gLon, gLat, elev);
        double lHA = this.moonTopocentricLocalHourAngel(jd, deltaT, gLon, gLat, elev);

        double htc = this.mf.deg(
            Math.asin(
                Math.sin(this.mf.rad(gLat)) * Math.sin(this.mf.rad(dec)) +
                        Math.cos(this.mf.rad(gLat)) *
                                Math.cos(this.mf.rad(dec)) *
                                Math.cos(this.mf.rad(lHA))
            )
        );

        double dip = 1.75 / 60 * Math.sqrt(elev);
        double sdc = this.moonTopocentricSemidiameter(jd, deltaT, gLon, gLat, elev);

        double htu = htc + sdc;
        double htl = htc - sdc;

        double rhtu = this.sn.atmosphericRefractionFromAirlessAltitude(htu, pres, temp);
        double rhtc = this.sn.atmosphericRefractionFromAirlessAltitude(htc, pres, temp);
        double rhtl = this.sn.atmosphericRefractionFromAirlessAltitude(htl, pres, temp);

        double htau = htu + rhtu;
        double htac = htc + rhtc;
        double htal = htl + rhtl;

        double htoc = htac + dip;
        double htou = htau + dip;
        double htol = htal + dip;

        double ht;
        switch (opt) {
            //Airless Altitude
            case "htu":
                ht = htu;
                break;
            case "htc":
                ht = htc;
                break;
            case "htl":
                ht = htl;
                break;
            //Apparent Altitude
            case "htau":
                ht = htau;
                break;
            case "htac":
                ht = htac;
                break;
            case "htal":
                ht = htal;
                break;
            //Observered Altitude
            case "htou":
                ht = htou;
                break;
            case "htoc":
                ht = htoc;
                break;
            case "htol":
                ht = htol;
                break;
            //Refraksi
            case "Rhtc":
                ht = rhtc;
                break;
            case "Rhtu":
                ht = rhtu;
                break;
            case "Rhtl":
                ht = rhtl;
                break;
            //Dip
            case "Dip":
                ht = dip;
                break;
            default:
                ht = htc;
        }

        return ht;
    }

    //Keterangan:

    //htu  = Airles topocentric altitude of The Moon’s Upper Limb
    //htc  = Airless topocentric altitude of The Moon’s Center Limb
    //htl  = Airles topocentric altitude of The Moon’s Lower Limb

    //htal = Apparent topocentric altitude of The Moon’s Lower Limb
    //htac = Apparent topocentric altitude of The Moon’s Center Limb
    //htau = Apparent topocentric altitude of The Moon’s Upper Limb

    //htou = Observed altitude of The Moon’s Upper Limb
    //htoc = Observed altitude of The Moon’s Center Limb
    //htol = Observed altitude of The Moon’s Lower Limb

    public double moonSunTopocentricElongation(double jd, double deltaT, double gLon, double gLat, double elev) {
        double dltaS = this.sn.sunTopocentricDeclination(
            jd,
            deltaT,
            gLon,
            gLat,
            elev
        );
        double alphS = this.sn.sunTopocentricRightAscension(
            jd,
            deltaT,
            gLon,
            gLat,
            elev
        );
        double dltaM = this.moonTopocentricDeclination(
            jd,
            deltaT,
            gLon,
            gLat,
            elev
        );
        double alphM = this.moonTopocentricRightAscension(
            jd,
            deltaT,
            gLon,
            gLat,
            elev
        );

        double d = this.mf.deg(
            Math.acos(
                Math.sin(this.mf.rad(dltaS)) * Math.sin(this.mf.rad(dltaM)) +
                        Math.cos(this.mf.rad(dltaS)) *
                                Math.cos(this.mf.rad(dltaM)) *
                                Math.cos(this.mf.rad(alphS - alphM))
            )
        );

        return d;
    }

    public double moonTopocentricPhaseAngle(double jd, double deltaT, double gLon, double gLat, double elev) {
        double rSn = this.sn.sunGeocentricDistance(jd, deltaT, "KM");
        double rMn = this.md.moonGeocentricDistance(jd, deltaT, "KM");
        double d = this.moonSunTopocentricElongation(jd, deltaT, gLon, gLat, elev);

        double i = this.mf.deg(
            Math.atan2(rSn * Math.sin(this.mf.rad(d)), rMn - rSn * Math.cos(this.mf.rad(d)))
        );
        return i;
    }

    public double moonTopocentricDiskIlluminatedFraction(double jd, double deltaT, double gLon, double gLat,
            double elev) {
        double rSn = this.sn.sunGeocentricDistance(jd, deltaT, "KM");
        double rMn = this.md.moonGeocentricDistance(jd, deltaT, "KM");
        double d = this.moonSunTopocentricElongation(jd, deltaT, gLon, gLat, elev);

        double i = this.mf.deg(
            Math.atan2(rSn * Math.sin(this.mf.rad(d)), rMn - rSn * Math.cos(this.mf.rad(d)))
        );
        double k = ((1 + Math.cos(this.mf.rad(i))) / 2) * 100;
        return k;
    }

    public double moonTopocentricBrightLimbAngle(double jd, double deltaT, double gLon, double gLat, double elev) {
        double dltaSn = this.sn.sunTopocentricDeclination(jd, deltaT, gLon, gLat, elev);
        double alphSn = this.sn.sunTopocentricRightAscension(
            jd,
            deltaT,
            gLon,
            gLat,
            elev
        );
        double dltaMn = this.moonTopocentricDeclination(jd, deltaT, gLon, gLat, elev);
        double alphMn = this.moonTopocentricRightAscension(jd, deltaT, gLon, gLat, elev);

        double x = this.mf.mod(
            this.mf.deg(
                Math.atan2(
                    Math.cos(this.mf.rad(dltaSn)) * Math.sin(this.mf.rad(alphSn - alphMn)),
                    Math.sin(this.mf.rad(dltaSn)) * Math.cos(this.mf.rad(dltaMn)) -
                            Math.cos(this.mf.rad(dltaSn)) *
                                    Math.sin(this.mf.rad(dltaMn)) *
                                    Math.cos(this.mf.rad(alphSn - alphMn))
                )
            ),
            360
        );
        return x;
    }

    public double moonPhasesModified(int hijriMonth, int hijriYear, int moonPhaseKind) {
        double k = hijriMonth + 12 * hijriYear - 17050;

        double kII;
        switch (moonPhaseKind) {
            case 1:
                kII = 0.0;
                break;
            case 2:
                kII = 0.25;
                break;
            case 3:
                kII = 0.5;
                break;
            case 4:
                kII = 0.75;
                break;
            default:
                kII = 0.0;
        }

        k = this.mf.floor(k) + kII;

        double t = k / 1236.85;
        double t2 = t * t;
        double t3 = t2 * t;
        double t4 = t3 * t;

        double jdeMMP =
                2451550.09766 +
                29.530588861 * k +
                0.00015437 * t2 -
                0.00000015 * t3 +
                0.00000000073 * t4;

        double e = 1 - 0.002516 * t - 0.0000074 * t2;

        double m = 2.5534 + 29.1053567 * k - 0.0000014 * t2 - 0.00000011 * t3;
        m = this.mf.rad(this.mf.mod(m, 360));

        double mp =
                201.5643 +
                385.81693528 * k +
                0.0107582 * t2 +
                0.00001238 * t3 -
                0.000000058 * t4;
        mp = this.mf.rad(this.mf.mod(mp, 360));

        double f =
                160.7108 +
                390.67050284 * k -
                0.0016118 * t2 -
                0.00000227 * t3 +
                0.000000011 * t4;
        f = this.mf.rad(this.mf.mod(f, 360));

        double om = 124.7746 - 1.56375588 * k + 0.0020672 * t2 + 0.00000215 * t3;
        om = this.mf.rad(this.mf.mod(om, 360));

        double a1 = this.mf.rad(this.mf.mod(299.77 + 0.107408 * k - 0.009173 * t * t, 360));
        double a2 = this.mf.rad(this.mf.mod(251.88 + 0.016321 * k, 360));
        double a3 = this.mf.rad(this.mf.mod(251.83 + 26.651886 * k, 360));
        double a4 = this.mf.rad(this.mf.mod(349.42 + 36.412478 * k, 360));
        double a5 = this.mf.rad(this.mf.mod(84.66 + 18.206239 * k, 360));
        double a6 = this.mf.rad(this.mf.mod(141.74 + 53.303771 * k, 360));
        double a7 = this.mf.rad(this.mf.mod(207.14 + 2.453732 * k, 360));
        double a8 = this.mf.rad(this.mf.mod(154.84 + 7.30686 * k, 360));
        double a9 = this.mf.rad(this.mf.mod(34.52 + 27.261239 * k, 360));
        double a10 = this.mf.rad(this.mf.mod(207.19 + 0.121824 * k, 360));
        double a11 = this.mf.rad(this.mf.mod(291.34 + 1.844379 * k, 360));
        double a12 = this.mf.rad(this.mf.mod(161.72 + 24.198154 * k, 360));
        double a13 = this.mf.rad(this.mf.mod(239.56 + 25.513099 * k, 360));
        double a14 = this.mf.rad(this.mf.mod(331.55 + 3.592518 * k, 360));

        double jdeCorr1;
        switch (moonPhaseKind) {
            case 1:
                jdeCorr1 =
                        -0.4072 * Math.sin(mp) +
                        0.17241 * e * Math.sin(m) +
                        0.01608 * Math.sin(2 * mp) +
                        0.01039 * Math.sin(2 * f) +
                        0.00739 * e * Math.sin(mp - m) -
                        0.00514 * e * Math.sin(mp + m) +
                        0.00208 * e * e * Math.sin(2 * m) -
                        0.00111 * Math.sin(mp - 2 * f) -
                        0.00057 * Math.sin(mp + 2 * f) +
                        0.00056 * e * Math.sin(2 * mp + m) -
                        0.00042 * Math.sin(3 * mp) +
                        0.00042 * e * Math.sin(m + 2 * f) +
                        0.00038 * e * Math.sin(m - 2 * f) -
                        0.00024 * e * Math.sin(2 * mp - m) -
                        0.00017 * Math.sin(om) -
                        0.00007 * Math.sin(mp + 2 * m) +
                        0.00004 * Math.sin(2 * mp - 2 * f) +
                        0.00004 * Math.sin(3 * m) +
                        0.00003 * Math.sin(mp + m - 2 * f) +
                        0.00003 * Math.sin(2 * mp + 2 * f) -
                        0.00003 * Math.sin(mp + m + 2 * f) +
                        0.00003 * Math.sin(mp - m + 2 * f) -
                        0.00002 * Math.sin(mp - m - 2 * f) -
                        0.00002 * Math.sin(3 * mp + m) +
                        0.00002 * Math.sin(4 * mp);
                break;

            case 3:
                jdeCorr1 =
                        -0.40614 * Math.sin(mp) +
                        0.17302 * e * Math.sin(m) +
                        0.01614 * Math.sin(2 * mp) +
                        0.01043 * Math.sin(2 * f) +
                        0.00734 * e * Math.sin(mp - m) -
                        0.00514 * e * Math.sin(mp + m) +
                        0.00209 * e * e * Math.sin(2 * m) -
                        0.00111 * Math.sin(mp - 2 * f) -
                        0.00057 * Math.sin(mp + 2 * f) +
                        0.00056 * e * Math.sin(2 * mp + m) -
                        0.00042 * Math.sin(3 * mp) +
                        0.00042 * e * Math.sin(m + 2 * f) +
                        0.00038 * e * Math.sin(m - 2 * f) -
                        0.00024 * e * Math.sin(2 * mp - m) -
                        0.00017 * Math.sin(om) -
                        0.00007 * Math.sin(mp + 2 * m) +
                        0.00004 * Math.sin(2 * mp - 2 * f) +
                        0.00004 * Math.sin(3 * m) +
                        0.00003 * Math.sin(mp + m - 2 * f) +
                        0.00003 * Math.sin(2 * mp + 2 * f) -
                        0.00003 * Math.sin(mp + m + 2 * f) +
                        0.00003 * Math.sin(mp - m + 2 * f) -
                        0.00002 * Math.sin(mp - m - 2 * f) -
                        0.00002 * Math.sin(3 * mp + m) +
                        0.00002 * Math.sin(4 * mp);
                break;

            case 2:
            case 4:
                jdeCorr1 =
                        -0.62801 * Math.sin(mp) +
                        0.17172 * e * Math.sin(m) -
                        0.01183 * e * Math.sin(mp + m) +
                        0.00862 * Math.sin(2 * mp) +
                        0.00804 * Math.sin(2 * f) +
                        0.00454 * e * Math.sin(mp - m) +
                        0.00204 * e * e * Math.sin(2 * m) -
                        0.0018 * Math.sin(mp - 2 * f) -
                        0.0007 * Math.sin(mp + 2 * f) -
                        0.0004 * Math.sin(3 * mp) -
                        0.00034 * e * Math.sin(2 * mp - m) +
                        0.00032 * e * Math.sin(m + 2 * f) +
                        0.00032 * e * Math.sin(m - 2 * f) -
                        0.00028 * e * e * Math.sin(mp + 2 * m) +
                        0.00027 * e * Math.sin(2 * mp + m) -
                        0.00017 * Math.sin(om) -
                        0.00005 * Math.sin(mp - m - 2 * f) +
                        0.00004 * Math.sin(2.0 * mp + 2 * f) -
                        0.00004 * Math.sin(mp + m + 2 * f) +
                        0.00004 * Math.sin(mp - 2 * m) +
                        0.00003 * Math.sin(mp + m - 2 * f) +
                        0.00003 * Math.sin(3 * m) +
                        0.00002 * Math.sin(2 * mp - 2 * f) +
                        0.00002 * Math.sin(mp - m + 2 * f) -
                        0.00002 * Math.sin(3 * mp + m);
                break;

            default:
                jdeCorr1 = 0.0;
        }

        // Extra correction for Quarter phases
        if (moonPhaseKind == 2 || moonPhaseKind == 4) {
            double w =
                    0.00306 -
                    0.00038 * e * Math.cos(m) +
                    0.00026 * Math.cos(mp) -
                    0.00002 * Math.cos(mp - m) +
                    0.00002 * Math.cos(mp + m) +
                    0.00002 * Math.cos(2 * f);
            if (moonPhaseKind == 2) {
                jdeCorr1 += w;
            } else if (moonPhaseKind == 4) {
                jdeCorr1 -= w;
            }
        }

        double jdeCorr2 =
                0.000325 * Math.sin(a1) +
                0.000165 * Math.sin(a2) +
                0.000164 * Math.sin(a3) +
                0.000126 * Math.sin(a4) +
                0.00011 * Math.sin(a5) +
                0.000062 * Math.sin(a6) +
                0.00006 * Math.sin(a7) +
                0.000056 * Math.sin(a8) +
                0.000047 * Math.sin(a9) +
                0.000042 * Math.sin(a10) +
                0.00004 * Math.sin(a11) +
                0.000037 * Math.sin(a12) +
                0.000035 * Math.sin(a13) +
                0.000023 * Math.sin(a14);

        double result = jdeMMP + jdeCorr1 + jdeCorr2;
        return result;
    }

    public double jdeEclipseModified(int hijriMonth, int hijriYear, int eclipseKind) {
        double k;

        switch (eclipseKind) {
            case 1:
                k =
                        this.mf.floor(
                            hijriMonth + 12 * hijriYear - 17048.5
                        ) +
                        0.0;
                break;
            case 2:
                k = Math.floor(hijriMonth + 12 * hijriYear - 17049.5) + 0.5;
                break;
            default:
                k = Math.floor(hijriMonth + 12 * hijriYear - 17048.5) + 0.0;
                break;
        }

        double t = k / 1236.85;
        double t2 = t * t;
        double t3 = t2 * t;
        double t4 = t3 * t;

        double jdeMMP =
                2451550.09766 +
                29.530588861 * k +
                0.00015437 * t2 -
                0.000000150 * t3 +
                0.00000000073 * t4;

        double e = 1 - 0.002516 * t - 0.0000074 * t2;

        double m = 2.5534 + 29.1053567 * k - 0.0000014 * t2 - 0.00000011 * t3;
        m = this.mf.rad(this.mf.mod(m, 360));

        double mp =
                201.5643 +
                385.81693528 * k +
                0.0107582 * t2 +
                0.00001238 * t3 -
                0.000000058 * t4;
        mp = this.mf.rad(this.mf.mod(mp, 360));

        double f =
                160.7108 +
                390.67050284 * k -
                0.0016118 * t2 -
                0.00000227 * t3 +
                0.000000011 * t4;
        f = this.mf.rad(this.mf.mod(f, 360));

        double omg = 124.7746 - 1.56375588 * k + 0.0020672 * t2 + 0.00000215 * t3;
        omg = this.mf.rad(this.mf.mod(omg, 360));

        if (this.mf.abs(Math.sin(f)) > 0.36) {
            return 0.0;
        } else {
            double f1 = this.mf.deg(f) - 0.02665 * Math.sin(omg);
            f1 = this.mf.rad(this.mf.mod(f1, 360));

            double a1 = 299.77 + 0.107408 * k - 0.009173 * t2;
            a1 = this.mf.rad(this.mf.mod(a1, 360));

            double jdeCorr;
            switch (eclipseKind) {
                case 1:
                    jdeCorr = -0.4075 * Math.sin(mp) + 0.1721 * e * Math.sin(m);
                    break;
                case 2:
                    jdeCorr = -0.4065 * Math.sin(mp) + 0.1727 * e * Math.sin(m);
                    break;
                default:
                    jdeCorr = -0.4075 * Math.sin(mp) + 0.1721 * e * Math.sin(m);
                    break;
            }

            jdeCorr =
                    jdeCorr +
                    0.0161 * Math.sin(2 * mp) -
                    0.0097 * Math.sin(2 * f1) +
                    0.0073 * e * Math.sin(mp - m) -
                    0.0050 * e * Math.sin(mp + m) -
                    0.0023 * Math.sin(mp - 2 * f1) +
                    0.0021 * e * Math.sin(2 * m) +
                    0.0012 * Math.sin(mp + 2 * f1) +
                    0.0006 * e * Math.sin(2 * mp + m) -
                    0.0004 * Math.sin(3 * mp) -
                    0.0003 * e * Math.sin(m + 2 * f1) +
                    0.0003 * Math.sin(a1) -
                    0.0002 * e * Math.sin(m - 2 * f1) -
                    0.0002 * e * Math.sin(2 * mp - m) -
                    0.0002 * Math.sin(omg);

            return jdeMMP + jdeCorr;
        }
    }

    public double geocentricConjunction(int hijriMonth, int hijriYear, double deltaT, String optR) {
        double jdNMGeo = 0.0;
        double jdNM = this.moonPhasesModified(hijriMonth, hijriYear, 1);

        double x1 = jdNM - 1.0 / 24;
        double x2 = jdNM;
        double x3 = jdNM + 1.0 / 24;

        double y1 =
                this.sn.sunGeocentricLongitude(x1, deltaT, "Appa") -
                this.ml.moonGeocentricLongitude(x1, deltaT, "Appa");
        double y2 =
                this.sn.sunGeocentricLongitude(x2, deltaT, "Appa") -
                this.ml.moonGeocentricLongitude(x2, deltaT, "Appa");
        double y3 =
                this.sn.sunGeocentricLongitude(x3, deltaT, "Appa") -
                this.ml.moonGeocentricLongitude(x3, deltaT, "Appa");

        double a = y2 - y1;
        double b = y3 - y2;
        double c = b - a;

        double n0 = 0.0;

        for (int i = 1; i <= 2; i++) {
            n0 = -2 * y2 / (a + b + c * n0);
            jdNMGeo = jdNM + n0 / 24;
        }

        double lonG = this.sn.sunGeocentricLongitude(jdNMGeo, deltaT, "Appa");

        switch (optR) {
            case "Ijtima":
                return jdNMGeo;
            case "Bujur":
                return lonG;
            default:
                return jdNMGeo;
        }
    }

    public double topocentricConjunction(int hijriMonth, int hijriYear, double deltaT, double gLon, double gLat,
            double elev, String optR) {
        double jdNMTopo = 0.0;
        double jdNM = this.moonPhasesModified(hijriMonth, hijriYear, 1);

        double x1 = jdNM - 1.0 / 24;
        double x2 = jdNM;
        double x3 = jdNM + 1.0 / 24;

        double y1 =
                this.sn.sunTopocentricLongitude(x1, deltaT, gLon, gLat, elev) -
                this.moonTopocentricLongitude(x1, deltaT, gLon, gLat, elev);
        double y2 =
                this.sn.sunTopocentricLongitude(x2, deltaT, gLon, gLat, elev) -
                this.moonTopocentricLongitude(x2, deltaT, gLon, gLat, elev);
        double y3 =
                this.sn.sunTopocentricLongitude(x3, deltaT, gLon, gLat, elev) -
                this.moonTopocentricLongitude(x3, deltaT, gLon, gLat, elev);

        double a = y2 - y1;
        double b = y3 - y2;
        double c = b - a;

        double n0 = 0.0;
        // CATATAN: iterasi tambahan di luar loop (total 4×) — sesuai Dart, berbeda dari geocentricConjunction (2×).
        n0 = -2 * y2 / (a + b + c * n0);

        for (int i = 1; i <= 3; i++) {
            n0 = -2 * y2 / (a + b + c * n0);
            jdNMTopo = jdNM + n0 / 24;
        }

        double lonT = this.sn.sunTopocentricLongitude(
            jdNMTopo,
            deltaT,
            gLon,
            gLat,
            elev
        );

        switch (optR) {
            case "Ijtima":
                return jdNMTopo;
            case "Bujur":
                return lonT;
            default:
                return jdNMTopo;
        }
    }

    public double moonTransitRiseSet(int tglM, int blnM, int thnM, double gLon, double gLat, double elev, double tmZn,
            String trsType, int maxItr) {
        double jd00LT;
        double jd00UT;
        double jde00UT;
        double alphaMm1d = 0.0;
        double alphaM00d = 0.0;
        double alphaMp1d = 0.0;
        double deltaMm1d = 0.0;
        double deltaM00d = 0.0;
        double deltaMp1d = 0.0;
        double pi;
        double h0 = 0.0;
        double cosHA0;
        double ha0;
        double t;
        double theta0 = 0.0;
        double m = 0.0;
        double sTheta0 = 0.0;
        double nT = 0.0;
        double alphaM = 0.0;
        double deltaM = 0.0;
        double ha = 0.0;
        double h = 0.0;
        double dltm = 0.0;
        double jdTRS;
        double ttrs = 0.0;

        jd00UT = this.jd.kmjd(tglM, blnM, thnM, tmZn, tmZn) + -1;

        for (int dItr = 1; dItr <= 3; dItr++) {
            jde00UT = jd00UT + this.dt.deltaT(jd00UT) / 86400.0;
            alphaMm1d = this.moonGeocentricRightAscension(jde00UT - 1, 0);
            alphaM00d = this.moonGeocentricRightAscension(jde00UT - 0, 0);
            alphaMp1d = this.moonGeocentricRightAscension(jde00UT + 1, 0);

            if ("TRANSIT".equals(trsType)) {
                deltaM00d = 0;
                deltaMm1d = 0;
                deltaMp1d = 0;
            } else {
                deltaMm1d = this.moonGeocentricDeclination(jde00UT - 1, 0);
                deltaM00d = this.moonGeocentricDeclination(jde00UT - 0, 0);
                deltaMp1d = this.moonGeocentricDeclination(jde00UT + 1, 0);
            }

            pi = this.moonEquatorialHorizontalParallax(jde00UT, 0);

            h0 = -(34.0 / 60) + 0.7275 * pi - 0.0353 * Math.sqrt(elev);
            cosHA0 =
                    (Math.sin(this.mf.rad(h0)) -
                            Math.sin(this.mf.rad(gLat)) * Math.sin(this.mf.rad(deltaM00d))) /
                    (Math.cos(this.mf.rad(gLat)) * Math.cos(this.mf.rad(deltaM00d)));

            if (Math.abs(cosHA0) <= 1) {
                ha0 = this.mf.deg(Math.acos(cosHA0));
            } else {
                ha0 = 0;
            }

            t = (jde00UT - 2451545) / 36525;

            theta0 =
                    (100.46061837) +
                    (36000.770053608 * t) +
                    (0.000387933 * t * t) -
                    (Math.pow(t, 3.0) / 38710000) +
                    (this.nt.nutationInLongitude(jde00UT, 0) *
                            Math.cos(this.mf.rad(this.nt.trueObliquityOfEcliptic(jde00UT, 0))));

            theta0 = this.mf.mod(theta0, 360);

            m = (alphaM00d - gLon - theta0) / 360;

            switch (trsType) {
                case "TRANSIT":
                    m = m;
                    break;
                case "RISE":
                    m = m - ha0 / 360;
                    break;
                case "SET":
                    m = m + ha0 / 360;
                    break;
                default:
                    break;
            }

            m = this.mf.mod(m, 1);

            for (int itr = 1; itr <= maxItr; itr++) {
                sTheta0 = theta0 + 360.985647 * m;
                sTheta0 = this.mf.mod(sTheta0, 360);
                nT = m;
                alphaM = this.mf.mod(
                    alphaM00d +
                            nT /
                                    2.0 *
                                    (this.mf.mod((alphaM00d - alphaMm1d), 360) +
                                            this.mf.mod((alphaMp1d - alphaM00d), 360) +
                                            nT *
                                                    (this.mf.mod((alphaMp1d - alphaM00d), 360) -
                                                            this.mf.mod((alphaM00d - alphaMm1d), 360))),
                    360
                );

                if ("TRANSIT".equals(trsType)) {
                    deltaM = 0;
                } else {
                    deltaM =
                            deltaM00d +
                            nT /
                                    2.0 *
                                    ((deltaM00d - deltaMm1d) +
                                            (deltaMp1d - deltaM00d) +
                                            nT * ((deltaMp1d - deltaM00d) - (deltaM00d - deltaMm1d)));
                }

                ha = sTheta0 + gLon - alphaM;

                if (this.mf.mod(ha, 360) > 180) {
                    ha = this.mf.mod(ha, 360) - 360;
                } else {
                    ha = this.mf.mod(ha, 360);
                }

                h = this.mf.deg(
                    Math.asin(
                        Math.sin(this.mf.rad(gLat)) * Math.sin(this.mf.rad(deltaM)) +
                                Math.cos(this.mf.rad(gLat)) *
                                        Math.cos(this.mf.rad(deltaM)) *
                                        Math.cos(this.mf.rad(ha))
                    )
                );

                switch (trsType) {
                    case "TRANSIT":
                        dltm = -ha / 360;
                        break;
                    case "RISE":
                    case "SET":
                        dltm =
                                (h - h0) /
                                (360 *
                                        Math.cos(this.mf.rad(deltaM)) *
                                        Math.cos(this.mf.rad(gLat)) *
                                        Math.sin(this.mf.rad(ha)));
                        break;
                    default:
                        break;
                }

                m = this.mf.mod(m + dltm, 1);
            }

            jdTRS = jd00UT + m;
            jd00LT = this.jd.kmjd(tglM, blnM, thnM, 0, tmZn);
            ttrs = Dart.parseFloat(this.jd.jdkm(jdTRS, tmZn, "JAMDES"));

            if ((jdTRS >= (jd00LT + 0)) && (jdTRS <= (jd00LT + 1))) {
                ttrs = Dart.parseFloat(this.jd.jdkm(jdTRS, tmZn, "JAMDES"));
            } else {
                jd00UT = jd00UT + 1;
                ttrs = 0;
            }
        }
        return ttrs;
    }
}
