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
/** Port {@code SalatDailyResult} (persis_times/lib/src/model/salat/salat_daily_result.dart). */
public record SalatDailyResult(
        SalatValue subuh,
        SalatValue syuruk,
        SalatValue duha,
        SalatValue zuhur,
        SalatValue asar,
        SalatValue magrib,
        SalatValue isya,
        SalatValue nisfuLail) {
}
