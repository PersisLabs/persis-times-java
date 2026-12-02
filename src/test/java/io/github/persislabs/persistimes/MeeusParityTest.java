package io.github.persislabs.persistimes;

import io.github.persislabs.persistimes.core.astronomy.MoonCalculator;
import io.github.persislabs.persistimes.core.astronomy.NutationCalculator;
import io.github.persislabs.persistimes.core.astronomy.SunCalculator;
import org.junit.jupiter.api.Test;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 03.54
 */
/** Paritas NutationCalculator, SunCalculator, MoonCalculator (Meeus) dengan Dart (fixture {@code meeus}). */
class MeeusParityTest extends ParityTestBase {

    @Test
    void meeus() {
        NutationCalculator nt = new NutationCalculator();
        SunCalculator sn = new SunCalculator();
        MoonCalculator mn = new MoonCalculator();
        runParity("meeus", (fn, a) -> {
            switch (fn) {
                // ── NutationCalculator ─────────────────────────────────────────
                case "nt.nutationInLongitude":
                    return nt.nutationInLongitude(a.d(0));
                case "nt.nutationInObliquity":
                    return nt.nutationInObliquity(a.d(0));
                case "nt.meanObliquityOfEcliptic":
                    return nt.meanObliquityOfEcliptic(a.d(0));
                case "nt.obliquityOfEcliptic":
                    return nt.obliquityOfEcliptic(a.d(0));

                // ── SunCalculator ──────────────────────────────────────────────
                case "sn.earthHeliocentricLongitude":
                    return sn.earthHeliocentricLongitude(a.d(0));
                case "sn.earthHeliocentricLatitude":
                    return sn.earthHeliocentricLatitude(a.d(0));
                case "sn.earthRadiusVector":
                    return sn.earthRadiusVector(a.d(0));
                case "sn.sunGeocentricLongitude":
                    return sn.sunGeocentricLongitude(a.d(0), a.d(1), a.s(2));
                case "sn.sunGeocentricLatitude":
                    return sn.sunGeocentricLatitude(a.d(0), a.d(1), a.s(2));
                case "sn.sunGeocentricDistance":
                    // Parameter bernama Dart `{String optResult}` → overload (jd, optResult).
                    return sn.sunGeocentricDistance(a.d(0), a.s(1));
                case "sn.sunGeocentricRightAscension":
                    return sn.sunGeocentricRightAscension(a.d(0), a.d(1));
                case "sn.sunGeocentricDeclination":
                    return sn.sunGeocentricDeclination(a.d(0), a.d(1));
                case "sn.greenwichMeanSiderialTime":
                    return sn.greenwichMeanSiderialTime(a.d(0));
                case "sn.greenwichApparentSiderialTime":
                    return sn.greenwichApparentSiderialTime(a.d(0), a.d(1));
                case "sn.localApparentSiderialTime":
                    return sn.localApparentSiderialTime(a.d(0), a.d(1), a.d(2));
                case "sn.sunGeocentricGreenwichHourAngle":
                    return sn.sunGeocentricGreenwichHourAngle(a.d(0), a.d(1));
                case "sn.sunGeocentricLocalHourAngle":
                    return sn.sunGeocentricLocalHourAngle(a.d(0), a.d(1), a.d(2));
                case "sn.sunGeocentricAzimuth":
                    return sn.sunGeocentricAzimuth(a.d(0), a.d(1), a.d(2), a.d(3));
                case "sn.sunGeocentricAltitude":
                    return sn.sunGeocentricAltitude(a.d(0), a.d(1), a.d(2), a.d(3));
                case "sn.sunGeocentricSemidiameter":
                    return sn.sunGeocentricSemidiameter(a.d(0), a.d(1));
                case "sn.sunEquatorialHorizontalParallax":
                    return sn.sunEquatorialHorizontalParallax(a.d(0), a.d(1));
                case "sn.termU":
                    return sn.termU(a.d(0));
                case "sn.termX":
                    return sn.termX(a.d(0), a.d(1));
                case "sn.termY":
                    return sn.termY(a.d(0), a.d(1));
                case "sn.termN":
                    return sn.termN(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "sn.parallaxInTheSunRightAscension":
                    return sn.parallaxInTheSunRightAscension(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "sn.parallaxInTheSunAltitude":
                    return sn.parallaxInTheSunAltitude(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "sn.atmosphericRefractionFromAirlessAltitude":
                    return sn.atmosphericRefractionFromAirlessAltitude(a.d(0), a.d(1), a.d(2));
                case "sn.sunTopocentricLongitude":
                    return sn.sunTopocentricLongitude(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "sn.sunTopocentricLatitude":
                    return sn.sunTopocentricLatitude(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "sn.sunTopocentricRightAscension":
                    return sn.sunTopocentricRightAscension(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "sn.sunTopocentricDeclination":
                    return sn.sunTopocentricDeclination(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "sn.sunTopocentricGreenwichHourAngle":
                    return sn.sunTopocentricGreenwichHourAngle(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "sn.sunTopocentricLocalHourAngel":
                    return sn.sunTopocentricLocalHourAngel(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "sn.sunTopocentricAzimuth":
                    return sn.sunTopocentricAzimuth(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "sn.sunTopocentricAltitude":
                    return sn.sunTopocentricAltitude(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4), a.d(5), a.d(6),
                            a.s(7));
                case "sn.sunTopocentricSemidiameter":
                    return sn.sunTopocentricSemidiameter(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "sn.equationOfTime":
                    return sn.equationOfTime(a.d(0), a.d(1));
                case "sn.jdGhurubSyams":
                    return sn.jdGhurubSyams(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "sn.jdGhurubSyams2":
                    return sn.jdGhurubSyams2(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));

                // ── MoonCalculator ─────────────────────────────────────────────
                case "mn.moonGeocentricLongitude":
                    return mn.moonGeocentricLongitude(a.d(0), a.d(1), a.s(2));
                case "mn.moonGeocentricLatitude":
                    return mn.moonGeocentricLatitude(a.d(0), a.d(1), a.s(2));
                case "mn.moonGeocentricDistance":
                    // Parameter bernama Dart `{String optResult}` → overload (jd, optResult).
                    return mn.moonGeocentricDistance(a.d(0), a.s(1));
                case "mn.moonGeocentricRightAscension":
                    return mn.moonGeocentricRightAscension(a.d(0), a.d(1));
                case "mn.moonGeocentricDeclination":
                    return mn.moonGeocentricDeclination(a.d(0), a.d(1));
                case "mn.moonGeocentricGreenwichHourAngle":
                    return mn.moonGeocentricGreenwichHourAngle(a.d(0), a.d(1));
                case "mn.moonGeocentricLocalHourAngel":
                    return mn.moonGeocentricLocalHourAngel(a.d(0), a.d(1), a.d(2));
                case "mn.moonGeocentricAzimuth":
                    return mn.moonGeocentricAzimuth(a.d(0), a.d(1), a.d(2), a.d(3));
                case "mn.moonGeocentricAltitude":
                    return mn.moonGeocentricAltitude(a.d(0), a.d(1), a.d(2), a.d(3));
                case "mn.moonEquatorialHorizontalParallax":
                    return mn.moonEquatorialHorizontalParallax(a.d(0), a.d(1));
                case "mn.moonGeocentricSemidiameter":
                    return mn.moonGeocentricSemidiameter(a.d(0), a.d(1));
                case "mn.moonSunGeocentricElongation":
                    return mn.moonSunGeocentricElongation(a.d(0), a.d(1));
                case "mn.moonGeocentricPhaseAngle":
                    return mn.moonGeocentricPhaseAngle(a.d(0), a.d(1));
                case "mn.moonGeocentricDiskIlluminatedFraction":
                    return mn.moonGeocentricDiskIlluminatedFraction(a.d(0), a.d(1));
                case "mn.moonGeocentricBrightLimbAngle":
                    return mn.moonGeocentricBrightLimbAngle(a.d(0), a.d(1));
                case "mn.termN":
                    return mn.termN(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "mn.parallaxInTheMoonRightAscension":
                    return mn.parallaxInTheMoonRightAscension(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "mn.atmosphericRefractionFromApparentAltitude":
                    return mn.atmosphericRefractionFromApparentAltitude(a.d(0), a.d(1), a.d(2));
                case "mn.parallaxInTheMoonAltitude":
                    return mn.parallaxInTheMoonAltitude(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "mn.moonTopocentricLongitude":
                    return mn.moonTopocentricLongitude(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "mn.moonTopocentricLatitude":
                    return mn.moonTopocentricLatitude(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "mn.moonTopocentricRightAscension":
                    return mn.moonTopocentricRightAscension(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "mn.moonTopocentricDeclination":
                    return mn.moonTopocentricDeclination(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "mn.moonTopocentricGreenwichHourAngle":
                    return mn.moonTopocentricGreenwichHourAngle(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "mn.moonTopocentricLocalHourAngel":
                    return mn.moonTopocentricLocalHourAngel(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "mn.moonTopocentricSemidiameter":
                    return mn.moonTopocentricSemidiameter(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "mn.moonTopocentricAzimuth":
                    return mn.moonTopocentricAzimuth(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "mn.moonTopocentricAltitude":
                    return mn.moonTopocentricAltitude(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4), a.d(5), a.d(6),
                            a.s(7));
                case "mn.moonSunTopocentricElongation":
                    return mn.moonSunTopocentricElongation(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "mn.moonTopocentricPhaseAngle":
                    return mn.moonTopocentricPhaseAngle(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "mn.moonTopocentricDiskIlluminatedFraction":
                    return mn.moonTopocentricDiskIlluminatedFraction(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "mn.moonTopocentricBrightLimbAngle":
                    return mn.moonTopocentricBrightLimbAngle(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "mn.moonPhasesModified":
                    return mn.moonPhasesModified(a.i(0), a.i(1), a.i(2));
                case "mn.jdeEclipseModified":
                    return mn.jdeEclipseModified(a.i(0), a.i(1), a.i(2));
                case "mn.moonPhasesModifiedJD":
                    return mn.moonPhasesModifiedJD(a.d(0), a.i(1));
                case "mn.geocentricConjunction":
                    return mn.geocentricConjunction(a.i(0), a.i(1), a.d(2), a.s(3));
                case "mn.topocentricConjunction":
                    return mn.topocentricConjunction(a.i(0), a.i(1), a.d(2), a.d(3), a.d(4), a.d(5), a.s(6));
                case "mn.moonTransitRiseSet":
                    return mn.moonTransitRiseSet(a.i(0), a.i(1), a.i(2), a.d(3), a.d(4), a.d(5), a.d(6), a.s(7),
                            a.i(8));
                default:
                    throw new IllegalArgumentException("fn tidak dikenal: " + fn);
            }
        });
    }
}
