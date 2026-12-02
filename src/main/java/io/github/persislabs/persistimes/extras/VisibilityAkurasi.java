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
 * Port tipe {@code VisibilityAkurasi} (extras/visibility-engine.ts): {@code "Akurasi Sedang"} = Meeus
 * (SunCalculator/MoonCalculator, cepat); lainnya = VSOP87/ELPMPP02. API menerima {@code String}; pakai
 * {@link #value()}.
 */
public enum VisibilityAkurasi {
    AKURASI_SEDANG("Akurasi Sedang"),
    AKURASI_TINGGI("Akurasi Tinggi");

    private final String value;

    VisibilityAkurasi(String value) {
        this.value = value;
    }

    /** Nilai string TS persis. */
    public String value() {
        return value;
    }
}
