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
 * Port {@code KurvaPoint} (extras/kurva-visib.ts): posisi hilal saat ghurub di satu lokasi ({@code _CityPoint}).
 *
 * @param key     kunci lokasi
 * @param name    nama
 * @param prov    provinsi/negara
 * @param daz     beda azimut Bulan − Matahari (toposentris), dinormalkan ke (−180, 180]
 * @param altTopo tinggi hakiki (toposentris, tanpa refraksi) pusat Bulan
 * @param altMari tinggi mar'i pusat Bulan
 * @param eloGeo  elongasi geosentris
 * @param eloTopo elongasi toposentris
 * @param sunAlt  tinggi hakiki pusat Matahari
 * @param sunMari tinggi mar'i pusat Matahari
 * @param moonSd  semidiameter Bulan
 * @param sunSd   semidiameter Matahari
 * @param par     paralaks tinggi Bulan (derajat)
 * @param belum   {@code true} bila ghurub terjadi sebelum ijtimak geosentris
 */
public record KurvaPoint(String key, String name, String prov, double daz, double altTopo, double altMari,
        double eloGeo, double eloTopo, double sunAlt, double sunMari, double moonSd, double sunSd, double par,
        boolean belum) {
}
