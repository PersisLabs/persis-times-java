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
 * Port {@code KurvaMeta} (extras/kurva-visib.ts): metadata judul diagram.
 *
 * @param bulan       nama bulan Hijriah + tahun
 * @param ijtimakDate tanggal ijtimak (WIB)
 * @param ijtimakTime jam ijtimak (WIB)
 * @param hitungDate  tanggal hitung (WIB)
 */
public record KurvaMeta(String bulan, String ijtimakDate, String ijtimakTime, String hitungDate) {
}
