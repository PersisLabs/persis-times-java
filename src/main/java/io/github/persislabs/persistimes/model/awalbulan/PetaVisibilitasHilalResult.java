package io.github.persislabs.persistimes.model.awalbulan;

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
 * Port {@code PetaVisibilitasHilalResult} (persis_times/lib/src/model/awal_bulan/peta_visibilitas_hilal_result.dart).
 */
public record PetaVisibilitasHilalResult(
        double geojdIjtimak,
        double sunsetJD,
        // Parameter dasar
        double elongGeo,
        double elongasi,
        double arcv,
        double daz,
        double crescentWidth,
        double moonAltitude,
        double moonTopoAltitudeObsCenter,
        double moonGeoAltitude,
        double moonLowerLimbAltitude,
        // Kriteria Odeh
        double qOdeh,
        String zonaOdeh,
        // Kriteria Yallop
        double wPrime,
        double qYallop,
        String zonaYallop,
        // Kriteria SAAO
        double dalt1,
        double dalt2,
        String saaoStatus,
        // Kriteria Maunder
        double maunderMinimum,
        boolean maunderVisible,
        // Kriteria Bruin
        double bruinMinimum,
        boolean bruinVisible,
        // Kriteria IR MABIMS
        boolean mabimsVisible,
        String mabimsStatus,
        // Kriteria Turki/KHGT
        boolean turkiVisible,
        String turkiStatus) {
}
