package io.github.persislabs.persistimes.model.qibla;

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
 * Port {@code QiblaResult} (persis_times/lib/src/model/qibla/qibla_result.dart). {@code bayangan1}/{@code bayangan2}
 * {@code null} bila bayangan kiblat tidak terjadi pada hari itu.
 */
public record QiblaResult(
        double arahSpherical,
        double arahEllipsoid,
        double arahVincenty,
        double jarakSphericalKm,
        double jarakEllipsoidKm,
        double jarakVincentyKm,
        Double bayangan1,
        Double bayangan2,
        QiblaEventResult rashdul1,
        QiblaEventResult rashdul2,
        QiblaEventResult antipoda1,
        QiblaEventResult antipoda2) {
}
