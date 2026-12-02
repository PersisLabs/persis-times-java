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
 * Port {@code KastnerInput} (extras/kastner.ts): input perhitungan Kastner.
 *
 * @param blnH        bulan Hijriah 1..12
 * @param thnH        tahun Hijriah
 * @param tambahHari  tambahan hari dari ijtimak
 * @param jumlahMenit jumlah menit setelah ghurub yang disimulasikan
 * @param mode        mode pengamatan
 * @param obs         pengamat
 * @param sky         optik untuk langit latar (VB: fkl*)
 * @param hilal       optik untuk hilal (VB: fkh*)
 */
public record KastnerInput(int blnH, int thnH, int tambahHari, int jumlahMenit, KastnerMode mode,
        KastnerObserver obs, KastnerOptics sky, KastnerOptics hilal) {
}
