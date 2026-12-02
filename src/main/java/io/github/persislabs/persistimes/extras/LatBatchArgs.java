package io.github.persislabs.persistimes.extras;

import java.util.List;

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
 * Port {@code LatBatchArgs} (extras/visibility-engine.ts): argumen {@code processLatBatch}.
 *
 * @param tglM         tanggal Masehi
 * @param blnM         bulan Masehi
 * @param thnM         tahun Masehi
 * @param blnH         bulan Hijriah
 * @param thnH         tahun Hijriah
 * @param jdIjtimakGeo JD ijtimak geosentris
 * @param method       metode (lihat {@link VisibilityMethod#value()}; nilai lain → tanpa zona)
 * @param akurasi      akurasi ({@code null} → {@code "Akurasi Sedang"})
 * @param latList      daftar lintang
 */
public record LatBatchArgs(int tglM, int blnM, int thnM, int blnH, int thnH, double jdIjtimakGeo, String method,
        String akurasi, List<Double> latList) {
}
