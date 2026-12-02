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
/** Port enum {@code KastnerMode} (extras/kastner.ts): mode pengamatan. */
public enum KastnerMode {
    KASAT_MATA("kasatMata"),
    BINOKULAR("binokular"),
    TELESKOP("teleskop");

    /** Konstanta dari nilai TS; melempar {@link IllegalArgumentException} bila tidak dikenal. */
    public static KastnerMode fromValue(String v) {
        for (KastnerMode m : values()) {
            if (m.value.equals(v)) {
                return m;
            }
        }
        throw new IllegalArgumentException("KastnerMode tidak dikenal: " + v);
    }

    /** Label tampilan ({@code kastnerModeLabel}). */
    public String label() {
        return Kastner.kastnerModeLabel(this);
    }

    private final String value;

    KastnerMode(String value) {
        this.value = value;
    }

    /** Nilai string TS persis. */
    public String value() {
        return value;
    }
}
