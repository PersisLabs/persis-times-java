package io.github.persislabs.persistimes.extras;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 04.11
 */
/**
 * Port {@code SunsetValues} (extras/visibility-engine.ts): semua nilai astronomis saat ghurub yang dipakai kriteria.
 *
 * @param moonAltTopo tinggi toposentris pusat Bulan tanpa refraksi (htc)
 * @param moonAltMari tinggi mar'i (observed) Bulan (htoc)
 * @param moonAltGeo  tinggi geosentris Bulan
 * @param sunAltTopo  tinggi toposentris Matahari
 * @param arcv        ARCV Odeh (toposentris) = moonAltTopo + |sunAltTopo|
 * @param arcvGeo     ARCV Yallop (geosentris) = moonAltGeo − sunAltGeo
 * @param daz         |Az Bulan − Az Matahari| toposentris
 * @param eloGeo      elongasi geosentris (ARCL Yallop)
 * @param w           W Odeh (menit busur): SD_topo × (1 − cos ARCL_topo) × 60
 * @param wYallop     W' Yallop: SD_topo × (1 − cos ARCL_geo) × 60
 */
public record SunsetValues(double moonAltTopo, double moonAltMari, double moonAltGeo, double sunAltTopo, double arcv,
        double arcvGeo, double daz, double eloGeo, double w, double wYallop) {
}
