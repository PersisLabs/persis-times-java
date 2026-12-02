package io.github.persislabs.persistimes;

import io.github.persislabs.persistimes.core.astronomy.MoonDistance;
import io.github.persislabs.persistimes.core.astronomy.MoonFunction;
import io.github.persislabs.persistimes.core.astronomy.MoonLatitude;
import io.github.persislabs.persistimes.core.astronomy.MoonLongitude;
import io.github.persislabs.persistimes.core.astronomy.NutationAndObliquity;
import io.github.persislabs.persistimes.core.astronomy.SunFunction;
import org.junit.jupiter.api.Test;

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
 * Paritas NutationAndObliquity, SunFunction, MoonLongitude/Latitude/Distance, MoonFunction dengan Dart (fixture
 * {@code astro}). Dispatch generik TS {@code obj[method](...args)} ditulis eksplisit per {@code "alias.method"}.
 */
class AstroParityTest extends ParityTestBase {

    @Test
    void astro() {
        NutationAndObliquity nt = new NutationAndObliquity();
        SunFunction sn = new SunFunction();
        MoonLongitude ml = new MoonLongitude();
        MoonLatitude mb = new MoonLatitude();
        MoonDistance md = new MoonDistance();
        MoonFunction mn = new MoonFunction();
        runParity("astro", (fn, a) -> switch (fn) {
            // ── NutationAndObliquity ──
            case "nt.nutationInLongitude" -> nt.nutationInLongitude(a.d(0), a.d(1));
            case "nt.nutationInObliquity" -> nt.nutationInObliquity(a.d(0), a.d(1));
            case "nt.meanObliquityOfEcliptic" -> nt.meanObliquityOfEcliptic(a.d(0), a.d(1));
            case "nt.trueObliquityOfEcliptic" -> nt.trueObliquityOfEcliptic(a.d(0), a.d(1));

            // ── SunFunction ──
            case "sn.earthHeliocentricLongitude" -> sn.earthHeliocentricLongitude(a.d(0), a.d(1));
            case "sn.earthHeliocentricLatitude" -> sn.earthHeliocentricLatitude(a.d(0), a.d(1));
            case "sn.earthRadiusVector" -> sn.earthRadiusVector(a.d(0), a.d(1));
            case "sn.sunGeocentricLongitude" -> sn.sunGeocentricLongitude(a.d(0), a.d(1), a.s(2));
            case "sn.sunGeocentricLatitude" -> sn.sunGeocentricLatitude(a.d(0), a.d(1));
            case "sn.sunGeocentricDistance" -> sn.sunGeocentricDistance(a.d(0), a.d(1), a.s(2));
            case "sn.sunAberration" -> sn.sunAberration(a.d(0), a.d(1));
            case "sn.sunGeocentricRightAscension" -> sn.sunGeocentricRightAscension(a.d(0), a.d(1));
            case "sn.sunGeocentricDeclination" -> sn.sunGeocentricDeclination(a.d(0), a.d(1));
            case "sn.greenwichMeanSiderialTime" -> sn.greenwichMeanSiderialTime(a.d(0));
            case "sn.greenwichApparentSiderialTime" -> sn.greenwichApparentSiderialTime(a.d(0), a.d(1));
            case "sn.localApparentSiderialTime" -> sn.localApparentSiderialTime(a.d(0), a.d(1), a.d(2));
            case "sn.sunGeocentricGreenwichHourAngle" -> sn.sunGeocentricGreenwichHourAngle(a.d(0), a.d(1));
            case "sn.sunGeocentricLocalHourAngle" -> sn.sunGeocentricLocalHourAngle(a.d(0), a.d(1), a.d(2));
            case "sn.sunGeocentricAzimuth" -> sn.sunGeocentricAzimuth(a.d(0), a.d(1), a.d(2), a.d(3));
            case "sn.sunGeocentricAltitude" -> sn.sunGeocentricAltitude(a.d(0), a.d(1), a.d(2), a.d(3));
            case "sn.sunGeocentricSemidiameter" -> sn.sunGeocentricSemidiameter(a.d(0), a.d(1));
            case "sn.sunEquatorialHorizontalParallax" -> sn.sunEquatorialHorizontalParallax(a.d(0), a.d(1));
            case "sn.termU" -> sn.termU(a.d(0));
            case "sn.termX" -> sn.termX(a.d(0), a.d(1));
            case "sn.termY" -> sn.termY(a.d(0), a.d(1));
            case "sn.termN" -> sn.termN(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "sn.parallaxInTheSunRightAscension" ->
                    sn.parallaxInTheSunRightAscension(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "sn.parallaxInTheSunAltitude" ->
                    sn.parallaxInTheSunAltitude(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "sn.atmosphericRefractionFromAirlessAltitude" ->
                    sn.atmosphericRefractionFromAirlessAltitude(a.d(0), a.d(1), a.d(2));
            case "sn.sunTopocentricLongitude" -> sn.sunTopocentricLongitude(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "sn.sunTopocentricLatitude" -> sn.sunTopocentricLatitude(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "sn.sunTopocentricRightAscension" ->
                    sn.sunTopocentricRightAscension(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "sn.sunTopocentricDeclination" ->
                    sn.sunTopocentricDeclination(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "sn.sunTopocentricGreenwichHourAngle" ->
                    sn.sunTopocentricGreenwichHourAngle(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "sn.sunTopocentricLocalHourAngel" ->
                    sn.sunTopocentricLocalHourAngel(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "sn.sunTopocentricAzimuth" -> sn.sunTopocentricAzimuth(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "sn.sunTopocentricAltitude" ->
                    sn.sunTopocentricAltitude(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4), a.d(5), a.d(6), a.s(7));
            case "sn.sunTopocentricSemidiameter" ->
                    sn.sunTopocentricSemidiameter(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "sn.equationOfTime" -> sn.equationOfTime(a.d(0), a.d(1));
            case "sn.jdGhurubSyams" -> sn.jdGhurubSyams(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "sn.jdGhurubSyams2" -> sn.jdGhurubSyams2(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));

            // ── MoonLongitude / MoonLatitude / MoonDistance ──
            case "ml.moonGeocentricLongitude" -> ml.moonGeocentricLongitude(a.d(0), a.d(1), a.s(2));
            case "mb.moonGeocentricLatitude" -> mb.moonGeocentricLatitude(a.d(0), a.d(1), a.s(2));
            case "md.moonGeocentricDistance" -> md.moonGeocentricDistance(a.d(0), a.d(1), a.s(2));

            // ── MoonFunction ──
            case "mn.moonGeocentricRightAscension" -> mn.moonGeocentricRightAscension(a.d(0), a.d(1));
            case "mn.moonGeocentricDeclination" -> mn.moonGeocentricDeclination(a.d(0), a.d(1));
            case "mn.moonGeocentricGreenwichHourAngle" -> mn.moonGeocentricGreenwichHourAngle(a.d(0), a.d(1));
            case "mn.moonGeocentricLocalHourAngel" -> mn.moonGeocentricLocalHourAngel(a.d(0), a.d(1), a.d(2));
            case "mn.moonGeocentricAzimuth" -> mn.moonGeocentricAzimuth(a.d(0), a.d(1), a.d(2), a.d(3));
            case "mn.moonGeocentricAltitude" -> mn.moonGeocentricAltitude(a.d(0), a.d(1), a.d(2), a.d(3));
            case "mn.moonEquatorialHorizontalParallax" -> mn.moonEquatorialHorizontalParallax(a.d(0), a.d(1));
            case "mn.moonGeocentricSemidiameter" -> mn.moonGeocentricSemidiameter(a.d(0), a.d(1));
            case "mn.moonSunGeocentricElongation" -> mn.moonSunGeocentricElongation(a.d(0), a.d(1));
            case "mn.moonGeocentricPhaseAngle" -> mn.moonGeocentricPhaseAngle(a.d(0), a.d(1));
            case "mn.moonGeocentricDiskIlluminatedFraction" ->
                    mn.moonGeocentricDiskIlluminatedFraction(a.d(0), a.d(1));
            case "mn.moonGeocentricBrightLimbAngle" -> mn.moonGeocentricBrightLimbAngle(a.d(0), a.d(1));
            case "mn.termN" -> mn.termN(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "mn.parallaxInTheMoonRightAscension" ->
                    mn.parallaxInTheMoonRightAscension(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "mn.atmosphericRefractionFromApparentAltitude" ->
                    mn.atmosphericRefractionFromApparentAltitude(a.d(0), a.d(1), a.d(2));
            case "mn.parallaxInTheMoonAltitude" ->
                    mn.parallaxInTheMoonAltitude(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "mn.moonTopocentricLongitude" ->
                    mn.moonTopocentricLongitude(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "mn.moonTopocentricLatitude" ->
                    mn.moonTopocentricLatitude(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "mn.moonTopocentricRightAscension" ->
                    mn.moonTopocentricRightAscension(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "mn.moonTopocentricDeclination" ->
                    mn.moonTopocentricDeclination(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "mn.moonTopocentricGreenwichHourAngle" ->
                    mn.moonTopocentricGreenwichHourAngle(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "mn.moonTopocentricLocalHourAngel" ->
                    mn.moonTopocentricLocalHourAngel(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "mn.moonTopocentricSemidiameter" ->
                    mn.moonTopocentricSemidiameter(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "mn.moonTopocentricAzimuth" ->
                    mn.moonTopocentricAzimuth(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "mn.moonTopocentricAltitude" ->
                    mn.moonTopocentricAltitude(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4), a.d(5), a.d(6), a.s(7));
            case "mn.moonSunTopocentricElongation" ->
                    mn.moonSunTopocentricElongation(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "mn.moonTopocentricPhaseAngle" ->
                    mn.moonTopocentricPhaseAngle(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "mn.moonTopocentricDiskIlluminatedFraction" ->
                    mn.moonTopocentricDiskIlluminatedFraction(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "mn.moonTopocentricBrightLimbAngle" ->
                    mn.moonTopocentricBrightLimbAngle(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
            case "mn.moonPhasesModified" -> mn.moonPhasesModified(a.i(0), a.i(1), a.i(2));
            case "mn.jdeEclipseModified" -> mn.jdeEclipseModified(a.i(0), a.i(1), a.i(2));
            case "mn.geocentricConjunction" -> mn.geocentricConjunction(a.i(0), a.i(1), a.d(2), a.s(3));
            case "mn.topocentricConjunction" ->
                    mn.topocentricConjunction(a.i(0), a.i(1), a.d(2), a.d(3), a.d(4), a.d(5), a.s(6));
            case "mn.moonTransitRiseSet" -> mn.moonTransitRiseSet(a.i(0), a.i(1), a.i(2), a.d(3), a.d(4), a.d(5),
                    a.d(6), a.s(7), a.i(8));
            default -> throw new IllegalArgumentException("fn tidak dikenal: " + fn);
        });
    }
}
