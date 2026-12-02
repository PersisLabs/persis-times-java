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
 * Port {@code MoonPhaseEvent} (extras/fase-bulan.ts). Tanggal &amp; jam dalam waktu lokal {@code tmZn}.
 *
 * @param tahun   tahun
 * @param bulan   bulan
 * @param tanggal tanggal
 * @param hour    jam desimal lokal
 * @param kind    1 = Bulan Baru, 2 = Kuartir Pertama, 3 = Purnama, 4 = Kuartir Akhir
 * @param jdUT    JD (UT) peristiwa
 */
public record MoonPhaseEvent(int tahun, int bulan, int tanggal, double hour, int kind, double jdUT) {
}
