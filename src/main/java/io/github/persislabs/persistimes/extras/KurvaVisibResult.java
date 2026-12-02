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
 * Hasil {@code computeKurvaVisib} (extras/kurva-visib.ts).
 *
 * @param points posisi hilal per lokasi (lokasi yang gagal dihitung dilewati)
 * @param meta   metadata judul, atau {@code null} bila tidak ada lokasi yang berhasil
 */
public record KurvaVisibResult(List<KurvaPoint> points, KurvaMeta meta) {
}
