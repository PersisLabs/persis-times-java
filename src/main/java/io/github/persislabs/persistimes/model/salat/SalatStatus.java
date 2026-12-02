package io.github.persislabs.persistimes.model.salat;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 04.01
 */
/** Port {@code SalatStatus} (persis_times/lib/src/model/salat/salat_status.dart). */
public enum SalatStatus {
    /** Waktu terhitung normal. */
    NORMAL("normal"),
    /** Matahari selalu di atas ufuk (tidak terbenam/terbit). */
    UP("up"),
    /** Matahari selalu di bawah ufuk. */
    DOWN("down"),
    /** Langit tidak pernah cukup gelap (fajar/syafak tidak hilang). */
    BRIGHT("bright"),
    /** Matahari tidak pernah mencapai ketinggian yang diminta (selalu gelap). */
    DARK("dark"),
    /** Tidak dapat dihitung karena waktu acuannya tidak normal. */
    INVALID("invalid");

    private final String value;

    SalatStatus(String value) {
        this.value = value;
    }

    /** Nama enum Dart/TS persis. */
    public String value() {
        return value;
    }

    /** Port extension {@code SalatStatusExtension.label} (TS {@code salatStatusLabel}): hanya nama enum. */
    public String label() {
        return value;
    }
}
