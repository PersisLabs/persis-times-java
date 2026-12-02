package io.github.persislabs.persistimes.model.solareclipse;

import io.github.persislabs.persistimes.model.helpereclipse.EclipseEphemerisBodyGlobal;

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
 * Port {@code SolarEclipseGlobalResult} (persis_times/lib/src/model/solar_eclipse/solar_eclipse_global_result.dart).
 * Hasil hisab gerhana Matahari global (kontak P/U/C, koordinat, azimut/altitude, magnitudo, lebar jalur).
 * Waktu dalam JD.
 *
 * <p>Komponen bertipe boxed boleh {@code null} (field opsional TS/Dart yang tidak diisi).
 */
public record SolarEclipseGlobalResult(
        boolean ada,
        String keterangan,
        SolarBesselianResult besselian,
        Double p1TD,
        Double u1TD,
        Double c1TD,
        Double u2TD,
        Double p2TD,
        Double mxTD,
        Double p3TD,
        Double u3TD,
        Double c2TD,
        Double u4TD,
        Double p4TD,
        Double p1UT,
        Double u1UT,
        Double c1UT,
        Double u2UT,
        Double p2UT,
        Double mxUT,
        Double p3UT,
        Double u3UT,
        Double c2UT,
        Double u4UT,
        Double p4UT,
        Double lonP1,
        Double lonU1,
        Double lonC1,
        Double lonU2,
        Double lonP2,
        Double lonMx,
        Double lonP3,
        Double lonU3,
        Double lonC2,
        Double lonU4,
        Double lonP4,
        Double latP1,
        Double latU1,
        Double latC1,
        Double latU2,
        Double latP2,
        Double latMx,
        Double latP3,
        Double latU3,
        Double latC2,
        Double latU4,
        Double latP4,
        Double azmP1,
        Double azmU1,
        Double azmC1,
        Double azmU2,
        Double azmP2,
        Double azmMx,
        Double azmP3,
        Double azmU3,
        Double azmC2,
        Double azmU4,
        Double azmP4,
        Double altP1,
        Double altU1,
        Double altC1,
        Double altU2,
        Double altP2,
        Double altMx,
        Double altP3,
        Double altU3,
        Double altC2,
        Double altU4,
        Double altP4,
        Double magnitude,
        String jenis,
        Double durasiTotalitas,
        Double lebar,
        EclipseEphemerisBodyGlobal sunEphemeris,
        EclipseEphemerisBodyGlobal moonEphemeris) {
}
