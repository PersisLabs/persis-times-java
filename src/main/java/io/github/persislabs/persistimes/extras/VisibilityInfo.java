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
 * Bagian {@code info} dari {@code VisibilityResult} (extras/visibility-engine.ts).
 *
 * @param jdIjtimak             JD ijtimak geosentris
 * @param tglM                  tanggal Masehi hitung
 * @param blnM                  bulan Masehi hitung
 * @param thnM                  tahun Masehi hitung
 * @param jdFajarNZ             JD (UT) fajar Selandia Baru (hanya IR Turki/KHGT, selain itu {@code null})
 * @param ijtimakSebelumFajarNZ ijtimak sebelum fajar NZ (hanya IR Turki/KHGT, selain itu {@code null})
 */
public record VisibilityInfo(double jdIjtimak, int tglM, int blnM, int thnM, Double jdFajarNZ,
        Boolean ijtimakSebelumFajarNZ) {
}
