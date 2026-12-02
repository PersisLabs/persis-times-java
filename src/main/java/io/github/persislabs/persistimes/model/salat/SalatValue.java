package io.github.persislabs.persistimes.model.salat;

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
 * Port {@code SalatValue} (persis_times/lib/src/model/salat/salat_value.dart).
 *
 * @param time jam desimal waktu lokal; {@code null} bila tidak ada waktu
 * @param status status perhitungan
 */
public record SalatValue(Double time, SalatStatus status) {

    public boolean isNormal() {
        return status == SalatStatus.NORMAL;
    }
}
