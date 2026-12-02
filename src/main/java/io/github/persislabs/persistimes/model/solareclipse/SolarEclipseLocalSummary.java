package io.github.persislabs.persistimes.model.solareclipse;

import io.github.persislabs.persistimes.model.helpereclipse.EclipseEphemerisBody;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 04.02
 */
/**
 * Port {@code SolarEclipseLocalSummary}
 * (persis_times/lib/src/model/solar_eclipse/solar_eclipse_local_range_result.dart).
 * Ringkasan gerhana Matahari lokal per bulan Hijriah (hasil
 * {@code solarEclipseLocalRangeHijri}).
 *
 * <p>Komponen bertipe boxed boleh {@code null} (field opsional TS/Dart yang tidak diisi).
 */
public record SolarEclipseLocalSummary(
        int tahunHijri,
        int bulanHijri,
        Double u1TD,
        Double u2TD,
        Double mxTD,
        Double u3TD,
        Double u4TD,
        Double u1UT,
        Double u2UT,
        Double mxUT,
        Double u3UT,
        Double u4UT,
        Double altU1,
        Double altU2,
        Double altMx,
        Double altU3,
        Double altU4,
        Double azmU1,
        Double azmU2,
        Double azmMx,
        Double azmU3,
        Double azmU4,
        Double magnitude,
        Double obscuration,
        Double durasiTotalitas,
        Double durasiGerhana,
        EclipseEphemerisBody sunEphemeris,
        EclipseEphemerisBody moonEphemeris,
        SolarBesselianResult besselian,
        String jenis) {
}
