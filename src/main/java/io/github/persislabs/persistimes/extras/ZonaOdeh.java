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
/** Zona Odeh (extras/kurva-visib.ts, union {@code "A" | "B" | "C" | "D"}). */
public enum ZonaOdeh {
    /** q ≥ 5,65. */
    A("A"),
    /** q ≥ 2. */
    B("B"),
    /** q ≥ −0,96. */
    C("C"),
    /** Lainnya. */
    D("D");

    private final String value;

    ZonaOdeh(String value) {
        this.value = value;
    }

    /** Nilai string TS persis. */
    public String value() {
        return value;
    }
}
