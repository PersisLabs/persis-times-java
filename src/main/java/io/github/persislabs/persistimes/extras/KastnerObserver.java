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
 * Port {@code KastnerObserver} (extras/kastner.ts): lokasi pengamat. {@code lon} timur positif, {@code lat} utara
 * positif (derajat desimal). {@code name} format VB {@code "NEGARA Kota"}.
 *
 * @param name nama lokasi
 * @param lat  lintang
 * @param lon  bujur
 * @param elev ketinggian (m), default 0
 * @param tz   zona waktu (jam), default 7
 * @param temp suhu (°C), default 10
 * @param pres tekanan (mbar), default 1010
 */
public record KastnerObserver(String name, double lat, double lon, double elev, double tz, double temp,
        double pres) {
    /** Pengamat dengan elev 0, tz 7, temp 10, pres 1010. */
    public KastnerObserver(String name, double lat, double lon) {
        this(name, lat, lon, 0, 7, 10, 1010);
    }
}
