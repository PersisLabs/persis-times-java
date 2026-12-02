package io.github.persislabs.persistimes.model.sun;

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
/** Port {@code SunResult} (persis_times/lib/src/model/sun/sun_result.dart). Hasil {@code SunService.calculate}. */
public record SunResult(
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

        double equationOfTime,

        // ── TOPOSENTRIK ──
        double topoLongitudeApparent,
        double topoLatitudeApparent,
        double topoRightAscensionApparent,
        double topoDeclinationApparent,
        double topoGreenwichHourAngleApparent,
        double topoLocalHourAngleApparent,
        double topoSemidiameterApparent,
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
        double topoAltitudeLowerObserved) {
}
