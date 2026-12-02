package io.github.persislabs.persistimes.model.awalbulan;

import io.github.persislabs.persistimes.model.moon.MoonDataGeo;
import io.github.persislabs.persistimes.model.moon.MoonDataTopo;
import io.github.persislabs.persistimes.model.sun.SunDataGeo;
import io.github.persislabs.persistimes.model.sun.SunDataTopo;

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
 * Port {@code HisabAwalBulanResult} (persis_times/lib/src/model/awal_bulan/hisab_awal_bulan_result.dart).
 * {@code moonsetJD} {@code null} bila Bulan tidak terbenam ({@code moonTransitRiseSet} = 0).
 */
public record HisabAwalBulanResult(
        double jd,
        double deltaT,
        double geojdIjtimak,
        double topojdIjtimak,
        double sunsetJD,
        Double moonsetJD,
        double imkanMabimsStatus,
        double imkanTurkiStatus,
        double wujudHilalStatus,
        SunDataGeo sunGeo,
        SunDataTopo sunTopo,
        MoonDataGeo moonGeo,
        MoonDataTopo moonTopo,
        HilalData hilal) {
}
