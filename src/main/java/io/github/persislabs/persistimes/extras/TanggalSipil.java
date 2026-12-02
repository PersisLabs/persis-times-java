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
 * Port {@code TanggalSipil} (extras/internal.ts): tanggal sipil (kalender Masehi/Gregorian proleptik) tanpa jam
 * dan tanpa zona waktu.
 *
 * @param tahun   tahun (mis. 2026)
 * @param bulan   bulan 1–12
 * @param tanggal tanggal 1–31
 */
public record TanggalSipil(int tahun, int bulan, int tanggal) {
}
