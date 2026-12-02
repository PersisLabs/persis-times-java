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
/** Ephemeris satu benda: asensiorekta, deklinasi, semidiameter, paralaks horizontal. */
public record EclipseEphemerisBody(Double ra, Double dec, Double sd, Double hp) {
}
