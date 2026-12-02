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
 * Port {@code HariRayaBerikutnya} (extras/hari-raya.ts): tanggal hari raya berikutnya (atau hari ini);
 * {@code null} bila tidak ditemukan.
 *
 * @param ramadan 1 Ramadan
 * @param fitri   1 Syawal
 * @param adha    10 Zulhijah
 */
public record HariRayaBerikutnya(TanggalHariRaya ramadan, TanggalHariRaya fitri, TanggalHariRaya adha) {
}
