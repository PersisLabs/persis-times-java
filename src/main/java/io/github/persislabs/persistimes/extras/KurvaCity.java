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
 * Port {@code KurvaCity} (extras/kurva-visib.ts): lokasi input. {@code elev} default 0, {@code tz} default 7 (WIB)
 * bila {@code null}.
 *
 * @param key  kunci
 * @param name nama
 * @param prov provinsi/negara
 * @param lat  lintang
 * @param lon  bujur
 * @param elev ketinggian (m) atau {@code null}
 * @param tz   zona waktu (jam) atau {@code null}
 */
public record KurvaCity(String key, String name, String prov, double lat, double lon, Double elev, Double tz) {
    /** Lokasi tanpa elev/tz (default 0 dan 7). */
    public KurvaCity(String key, String name, String prov, double lat, double lon) {
        this(key, name, prov, lat, lon, null, null);
    }
}
