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
 * Port {@code TanggalHariRaya} (extras/hari-raya.ts): satu tanggal hari raya (TS memperluas {@code TanggalSipil}).
 *
 * @param tahun   tahun
 * @param bulan   bulan 1–12
 * @param tanggal tanggal 1–31
 * @param cjdn    CJDN tanggal itu
 * @param iso     format {@code yyyy-MM-ddT00:00:00.000}
 */
public record TanggalHariRaya(int tahun, int bulan, int tanggal, int cjdn, String iso) {
}
