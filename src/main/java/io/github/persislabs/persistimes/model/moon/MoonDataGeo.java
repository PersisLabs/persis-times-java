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
/** Port {@code MoonDataGeo} (persis_times/lib/src/model/moon/moon_data_geo.dart). Data geosentrik Bulan. */
public record MoonDataGeo(
        double longitudeTrue,
        double longitudeApparent,
        double latitudeTrue,
        double latitudeApparent,
        double rightAscension,
        double declination,
        double distanceAU,
        double distanceKm,
        double distanceER,
        double greenwichHourAngle,
        double localHourAngle,
        double horizontalParallax,
        double semidiameter,
        double azimuth,
        double altitude,
        double phaseAngle,
        double diskIlluminationFraction,
        double brightLimbAngle) {
}
