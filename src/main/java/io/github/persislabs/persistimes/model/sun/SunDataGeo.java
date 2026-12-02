package io.github.persislabs.persistimes.model.sun;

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
/** Port {@code SunDataGeo} (persis_times/lib/src/model/sun/sun_data_geo.dart). Data geosentrik Matahari. */
public record SunDataGeo(
        double longitudeTrue,
        double longitudeApparent,
        double latitudeTrue,
        double latitudeApparent,
        double rightAscension,
        double declination,
        double greenwichApparentSiderealTime,
        double localApparentSiderealTime,
        double greenwichHourAngle,
        double localHourAngle,
        double azimuth,
        double altitude,
        double distanceAU,
        double distanceKm,
        double distanceER,
        double semidiameter,
        double horizontalParallax) {
}
