package io.github.persislabs.persistimes.model.qibla;

import java.util.List;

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
/** Port {@code QiblaMoonYearlyEvent} (persis_times/lib/src/model/qibla/qibla_moon_yearly_result.dart). */
public record QiblaMoonYearlyEvent(int tahun, List<QiblaEventResult> events) {
}
