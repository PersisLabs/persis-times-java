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
 * Port {@code LunarEclipseLocalResult} (persis_times/lib/src/model/lunar_eclipse/lunar_eclipse_local_result.dart).
 */
public record LunarEclipseLocalResult(
        boolean isValid,
        boolean ada,
        Double p1,
        Double u1,
        Double u2,
        Double mx,
        Double u3,
        Double u4,
        Double p4,
        Double azmP1,
        Double azmU1,
        Double azmU2,
        Double azmMx,
        Double azmU3,
        Double azmU4,
        Double azmP4,
        Double altP1,
        Double altU1,
        Double altU2,
        Double altMx,
        Double altU3,
        Double altU4,
        Double altP4,
        Double durasiPenumbral,
        Double durasiUmbral,
        Double durasiTotal,
        Double magnitudePenumbral,
        Double magnitudeUmbral,
        Double radiusPenumbral,
        Double radiusUmbral,
        Double deltaT,
        LunarBesselianResult besselian,
        EclipseEphemerisBody sun,
        EclipseEphemerisBody moon,
        String jenis) {
}
