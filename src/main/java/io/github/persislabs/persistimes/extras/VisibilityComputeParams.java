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
 * Port {@code VisibilityComputeParams} (extras/visibility-engine.ts). Field opsional TS boleh {@code null}
 * (default: {@code latStep} 3, {@code method} {@code "Odeh"}, {@code subuhAngle} −18, {@code akurasi}
 * {@code "Akurasi Sedang"}).
 *
 * @param blnH       bulan Hijriah
 * @param thnH       tahun Hijriah
 * @param tbhHari    tambahan hari dari ijtimak geosentris (0 = hari ijtimak)
 * @param latStep    jarak antar baris lintang (derajat); lintang 65° s/d −65°
 * @param method     metode/kriteria (lihat {@link VisibilityMethod#value()})
 * @param subuhAngle sudut tinggi Matahari saat fajar/subuh (negatif)
 * @param akurasi    akurasi (lihat {@link VisibilityAkurasi#value()})
 */
public record VisibilityComputeParams(int blnH, int thnH, int tbhHari, Double latStep, String method,
        Double subuhAngle, String akurasi) {
    /** Parameter wajib saja; sisanya default. */
    public VisibilityComputeParams(int blnH, int thnH, int tbhHari) {
        this(blnH, thnH, tbhHari, null, null, null, null);
    }
}
