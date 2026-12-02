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
 * Port {@code HilalData} (persis_times/lib/src/model/awal_bulan/hilal_data.dart). Parameter hilal saat ghurub.
 * Status kriteria: 1.0 = memenuhi, 2.0 = tidak. {@code bestTime} {@code null} bila Bulan tidak terbenam.
 */
public record HilalData(
        double elongationGeo,
        double elongationTopo,
        double crescentWidthGeo,
        double crescentWidthTopo,
        double relativeAltitudeGeo,
        double relativeAltitudeTopo,
        double qOdeh,
        Double bestTime,
        double imkanMabimsStatus,
        double imkanTurkiStatus,
        double wujudHilalStatus) {
}
