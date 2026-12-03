package io.github.persislabs.persistimes.core.astronomy;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 09.02
 */
/**
 * Tanggal Hijriah aritmetik (urfi) hasil {@link JulianDay#jdKeHijriah(double, double)} atau
 * {@link JulianDay#cjdnKeHijriah(double)}.
 *
 * @param tanggal tanggal Hijriah (1–30)
 * @param bulan bulan Hijriah (1–12)
 * @param tahun tahun Hijriah
 * @param namaBulan nama bulan, lihat {@link JulianDay#NAMA_BULAN_HIJRIAH}
 * @param namaHari nama hari (Senin … Ahad)
 * @param pasaran hari pasaran Jawa (Legi, Pahing, Pon, Wage, Kliwon)
 */
public record TanggalHijriah(int tanggal, int bulan, int tahun, String namaBulan, String namaHari, String pasaran) {

    /** Mis. {@code "Kamis, 22 Jumadal Akhirah 1448"} (sama dengan {@code jdkh(...)} tanpa {@code optResult}). */
    public String format() {
        return namaHari + ", " + tanggal + " " + namaBulan + " " + tahun;
    }
}
