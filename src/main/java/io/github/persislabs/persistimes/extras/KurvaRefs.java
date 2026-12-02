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
 * Port {@code KurvaRefs} (extras/kurva-visib.ts): nilai acuan diagram (rata-rata lokasi).
 *
 * @param sunAlt  tinggi hakiki Matahari
 * @param sunMari tinggi mar'i Matahari
 * @param delta   paralaks tinggi Bulan
 * @param moonSd  semidiameter Bulan
 * @param sunSd   semidiameter Matahari
 */
public record KurvaRefs(double sunAlt, double sunMari, double delta, double moonSd, double sunSd) {
}
