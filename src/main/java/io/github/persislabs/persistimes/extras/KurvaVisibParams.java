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
 * Port {@code KurvaVisibParams} (extras/kurva-visib.ts): parameter {@code computeKurvaVisib}.
 *
 * @param blnH    bulan Hijriah
 * @param thnH    tahun Hijriah
 * @param tbhHari tambahan hari dari ijtimak
 * @param cities  daftar lokasi
 */
public record KurvaVisibParams(int blnH, int thnH, int tbhHari, List<KurvaCity> cities) {
}
