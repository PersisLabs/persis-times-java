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
/** Port {@code SunDataTopo} (persis_times/lib/src/model/sun/sun_data_topo.dart). Data toposentrik Matahari. */
public record SunDataTopo(
        double longitudeApparent,
        double latitudeApparent,
        double rightAscension,
        double declination,
        double azimuth,
        double altitudeAirlessUpper,
        double altitudeAirlessCenter,
        double altitudeAirlessLower,
        double altitudeApparentUpper,
        double altitudeApparentCenter,
        double altitudeApparentLower,
        // CATATAN: ejaan "Observered" dipertahankan sesuai Dart.
        double altitudeObserveredUpper,
        double altitudeObserveredCenter,
        double altitudeObserveredLower,
        double semidiameter,
        double greenwichHourAngle,
        double localHourAngle) {
}
