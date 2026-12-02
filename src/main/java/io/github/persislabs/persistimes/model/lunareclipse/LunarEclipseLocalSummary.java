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
 * Port {@code LunarEclipseLocalSummary}
 * (persis_times/lib/src/model/lunar_eclipse/lunar_eclipse_local_range_result.dart).
 */
public record LunarEclipseLocalSummary(
        int tahunHijri,
        int bulanHijri,
        // Kontak gerhana (JD)
        Double p1,
        Double u1,
        Double u2,
        Double mx,
        Double u3,
        Double u4,
        Double p4,
        // Altitude
        Double altP1,
        Double altU1,
        Double altU2,
        Double altMx,
        Double altU3,
        Double altU4,
        Double altP4,
        // Azimut
        Double azmP1,
        Double azmU1,
        Double azmU2,
        Double azmMx,
        Double azmU3,
        Double azmU4,
        Double azmP4,
        // Durasi
        Double durasiPenumbral,
        Double durasiUmbral,
        Double durasiTotal,
        // Magnitudo
        Double magnitudePenumbral,
        Double magnitudeUmbral,
        // Radius
        Double radiusPenumbral,
        Double radiusUmbral,
        // Delta T
        Double deltaT,
        // Elemen Besselian
        LunarBesselianResult besselian,
        // Data ephemeris saat puncak
        EclipseEphemerisBody sunData,
        EclipseEphemerisBody moonData,
        // Jenis gerhana
        String jenis) {
}
