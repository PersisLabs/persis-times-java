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
 * Port {@code KurvaKriteria} (extras/kurva-visib.ts): definisi kurva kriteria (tanpa atribut warna/gaya).
 *
 * @param id         id
 * @param label      label
 * @param shortLabel label pendek
 * @param altMari    syarat tinggi (pada sumbu tinggi mar'i); {@code null} = tanpa syarat tinggi
 * @param elong      syarat elongasi
 * @param geoElong   {@code true}: elongasi geosentris
 */
public record KurvaKriteria(String id, String label, String shortLabel, Double altMari, double elong,
        boolean geoElong) {
}
