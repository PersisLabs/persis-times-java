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
 * Port objek {@code KastnerCalculator} (extras/kastner.ts): alias kompatibel dengan nama Dart
 * {@code KastnerCalculator.hitung} / {@code kastnerRun}.
 */
public final class KastnerCalculator {
    /** Ambang "hilal pertama terlihat" ({@link Kastner#KASTNER_AMBANG_DM}). */
    public static final double AMBANG_DM = Kastner.KASTNER_AMBANG_DM;

    private KastnerCalculator() {
    }

    /** = {@link Kastner#hitungKastner(KastnerInput)}. */
    public static KastnerResult hitung(KastnerInput inp) {
        return Kastner.hitungKastner(inp);
    }
}
