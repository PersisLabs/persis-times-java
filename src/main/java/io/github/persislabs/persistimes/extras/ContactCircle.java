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
 * Port {@code ContactCircle} (extras/gerhana-bulan-peta.ts): satu lingkaran kontak gerhana Bulan.
 *
 * @param key    {@code p1}, {@code u1}, {@code u2}, {@code mx}, {@code u3}, {@code u4}, {@code p4}
 * @param points titik lingkaran
 */
public record ContactCircle(String key, List<TitikPeta> points) {
}
