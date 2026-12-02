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
/**
 * Kontak gerhana lokal: JD beserta azimut &amp; altitude (persis_times helper_eclipse.dart).
 * Nilai boleh {@code null}.
 */
public record EclipseContact(Double jd, Double azimuth, Double altitude) {
}
