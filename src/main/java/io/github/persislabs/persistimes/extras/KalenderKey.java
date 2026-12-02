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
 * Port tipe {@code KalenderKey} (extras/hari-raya.ts): kunci kalender. API menerima {@code String} (nilai lain
 * diperlakukan sebagai MABIMS); pakai {@link #value()}.
 */
public enum KalenderKey {
    MABIMS("mabims"),
    TURKI("turki"),
    UMMULQURA("ummulqura");

    private final String value;

    KalenderKey(String value) {
        this.value = value;
    }

    /** Nilai string TS persis. */
    public String value() {
        return value;
    }
}
