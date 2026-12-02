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
 * Pasangan objek Matahari/Bulan hasil {@code astroUntukAkurasi} (extras/visibility-engine.ts).
 *
 * @param sn objek Matahari
 * @param mo objek Bulan
 */
public record VisibilityAstro(SunLike sn, MoonLike mo) {
}
