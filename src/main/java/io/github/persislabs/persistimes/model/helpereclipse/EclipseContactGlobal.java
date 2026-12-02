package io.github.persislabs.persistimes.model.helpereclipse;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 03.51
 */
/** Kontak gerhana global: JD (dan JD kedua), koordinat geografis, azimut &amp; altitude. */
public record EclipseContactGlobal(
        Double jd, Double jd2, Double longitude, Double latitude, Double azimuth, Double altitude) {
}
