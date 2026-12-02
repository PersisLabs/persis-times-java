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
 * Port tipe {@code VisibilityMethod} (extras/visibility-engine.ts): nama metode/kriteria yang dikenali mesin. API
 * menerima {@code String} (TS: {@code VisibilityMethod | string}); pakai {@link #value()}.
 */
public enum VisibilityMethod {
    ODEH("Odeh"),
    YALLOP("Yallop"),
    MAUNDER("Maunder"),
    SAAO("SAAO"),
    BRUIN("Bruin"),
    IR_MABIMS("IR MABIMS"),
    IR_TURKI_KHGT("IR Turki/KHGT");

    private final String value;

    VisibilityMethod(String value) {
        this.value = value;
    }

    /** Nilai string TS persis. */
    public String value() {
        return value;
    }
}
