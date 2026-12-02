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
 * Port {@code LatRowResult} (extras/visibility-engine.ts): hasil satu baris lintang.
 *
 * @param lat        lintang
 * @param zones      batas bujur per zona (urutan sesuai ambang metode); {@code 180} = seluruh baris, {@code null} =
 *                   kosong
 * @param merah      batas kurva merah (zona tak mungkin terlihat, di sisi timur)
 * @param altLines   batas garis ketinggian 0–5°
 * @param sunset00UT bujur ghurub = 00:00 UT (hanya IR Turki/KHGT, selain itu {@code null})
 */
public record LatRowResult(double lat, List<Double> zones, Double merah, List<Double> altLines, Double sunset00UT) {
}
