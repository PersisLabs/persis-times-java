package io.github.persislabs.persistimes.model.moon;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 03.58
 */
/** Port {@code MoonDataTopo} (persis_times/lib/src/model/moon/moon_data_topo.dart). Data toposentrik Bulan. */
public record MoonDataTopo(
        double longitudeApparent,
        double latitudeApparent,
        double rightAscension,
        double declination,
        double greenwichHourAngle,
        double localHourAngle,
        double horizontalParallax,
        double semidiameter,
        double azimuth,
        double altitudeAirlessUpper,
        double altitudeAirlessCenter,
        double altitudeAirlessLower,
        double altitudeApparentUpper,
        double altitudeApparentCenter,
        double altitudeApparentLower,
        double altitudeObservedUpper,
        double altitudeObservedCenter,
        double altitudeObservedLower,
        double phaseAngle,
        double diskIlluminationFraction,
        double brightLimbAngle) {
}
