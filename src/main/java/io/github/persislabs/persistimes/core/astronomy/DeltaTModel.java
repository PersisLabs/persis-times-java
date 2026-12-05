package io.github.persislabs.persistimes.core.astronomy;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 05/12/26
 * Time: 18.58
 */
/** Model ΔT yang dipakai {@link DynamicalTime} (dipilih lewat {@link DynamicalTime#setModel(DeltaTModel)}). */
public enum DeltaTModel {
    /** Bawaan: identik dengan Dart {@code persis_times} 1.0.47, termasuk salah ketik koefisiennya. */
    PERSIS,
    /** Polinomial Espenak–Meeus dengan koefisien NASA yang benar, ditambah observasi IERS 1973–2027. */
    KOREKSI
}
