package io.github.persislabs.persistimes.core.astronomy;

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
/** Port {@code TimeScale} (persis_times/lib/src/core/astronomy/time_scale.dart). Skala waktu hasil JD. */
public enum TimeScale {
    /** Julian Day dalam Dynamical Time (TD). */
    JD_TD("jdTD"),
    /** Julian Day dalam Universal Time (UT). */
    JD_UT("jdUT");

    private final String value;

    TimeScale(String value) {
        this.value = value;
    }

    /** Nama enum Dart (dipakai di toJson/fixture). */
    public String value() {
        return value;
    }
}
