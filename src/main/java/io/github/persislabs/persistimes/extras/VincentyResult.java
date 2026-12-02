package io.github.persislabs.persistimes.extras;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 04.11
 */
/**
 * Port {@code VincentyResult} (extras/vincenty.ts).
 *
 * @param jarakMeter  jarak geodesik (meter)
 * @param jarakKm     jarak geodesik (km)
 * @param azimutAwal  azimut awal di titik 1 menuju titik 2 (derajat dari utara, searah jarum jam)
 * @param azimutBalik azimut di titik 2 menuju titik 1 (derajat)
 */
public record VincentyResult(double jarakMeter, double jarakKm, double azimutAwal, double azimutBalik) {
}
