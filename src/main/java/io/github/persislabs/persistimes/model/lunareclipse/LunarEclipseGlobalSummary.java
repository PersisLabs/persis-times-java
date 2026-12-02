package io.github.persislabs.persistimes.model.lunareclipse;

import io.github.persislabs.persistimes.model.helpereclipse.EclipseEphemerisBody;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 04.00
 */
/**
 * Port {@code LunarEclipseGlobalSummary}
 * (persis_times/lib/src/model/lunar_eclipse/lunar_eclipse_global_range_result.dart).
 */
public record LunarEclipseGlobalSummary(
        int tahunHijri,
        int bulanHijri,
        Double p1,
        Double u1,
        Double u2,
        Double mx,
        Double u3,
        Double u4,
        Double p4,
        Double durasiPenumbral,
        Double durasiUmbral,
        Double durasiTotal,
        LunarBesselianResult besselian,
        EclipseEphemerisBody sun,
        EclipseEphemerisBody moon,
        String jenis) {
}
