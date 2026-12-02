package io.github.persislabs.persistimes.model.moon;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 04.01
 */
/**
 * Port {@code MoonResult} (persis_times/lib/src/model/moon/moon_result.dart). Hasil {@code MoonService.calculate}.
 *
 * <p>{@code jdMoonRise}/{@code jdMoonTransit}/{@code jdMoonSet}: JD terbit/transit/terbenam Bulan; {@code null} bila
 * {@code moonTransitRiseSet} = 0.
 */
public record MoonResult(
        double jd,
        double deltaT,

        // ── GEOSENTRIK ──
        double geoLongitudeTrue,
        double geoLongitudeApparent,
        double geoLatitudeTrue,
        double geoLatitudeApparent,

        double geoDistanceKm,
        double geoDistanceAu,
        double geoDistanceEr,

        double geoRightAscensionApparent,
        double geoDeclinationApparent,

        double geoGreenwichHourAngleApparent,
        double geoLocalHourAngleApparent,

        double geoAzimuthApparent,
        double geoAltitudeApparent,

        double geoHorizontalParallax,
        double geoSemidiameter,

        double geoPhaseAngle,
        double geoIlluminatedFraction,
        double geoBrightLimbAngle,

        double geoSunElongation,

        // ── TOPOSENTRIK ──
        double topoLongitudeApparent,
        double topoLatitudeApparent,
        double topoRightAscensionApparent,
        double topoDeclinationApparent,
        double topoGreenwichHourAngleApparent,
        double topoLocalHourAngleApparent,
        double topoSemidiameterApparent,
        double topoPhaseAngleApparent,
        double topoIlluminatedFractionApparent,
        double topoBrightLimbAngleApparent,
        double topoAzimuthApparent,

        // Tinggi toposentrik tanpa atmosfer
        double topoAltitudeUpperAirless,
        double topoAltitudeCenterAirless,
        double topoAltitudeLowerAirless,

        // Tinggi toposentrik apparent
        double topoAltitudeUpperApparent,
        double topoAltitudeCenterApparent,
        double topoAltitudeLowerApparent,

        // Tinggi toposentrik observed
        double topoAltitudeUpperObserved,
        double topoAltitudeCenterObserved,
        double topoAltitudeLowerObserved,

        /* Elongasi Bulan–Matahari toposentrik (apparent). */
        double topoSunElongationApparent,

        Double jdMoonRise,
        Double jdMoonTransit,
        Double jdMoonSet) {
}
