package io.github.persislabs.persistimes.core.prayer;

import java.util.List;
import java.util.Locale;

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
/** Port {@code PrayerMethod} (persis_times/lib/src/core/prayer/prayer_method.dart). */
public final class PrayerMethod {
    public final String name;
    public final double hmSubuh;
    public final double hmIsya;
    public final boolean isCustom;

    /** Jika tidak null, Isya = Magrib + menit ini (hmIsya diabaikan). */
    public final Integer isyaMenitSetelahMagrib;

    /** Jika tidak null, dipakai menggantikan nilai di atas saat bulan Ramadan. */
    public final Integer isyaMenitSetelahMagribRamadan;

    private PrayerMethod(String name, double hmSubuh, double hmIsya) {
        this(name, hmSubuh, hmIsya, false, null, null);
    }

    private PrayerMethod(String name, double hmSubuh, double hmIsya, boolean isCustom,
            Integer isyaMenitSetelahMagrib, Integer isyaMenitSetelahMagribRamadan) {
        this.name = name;
        this.hmSubuh = hmSubuh;
        this.hmIsya = hmIsya;
        this.isCustom = isCustom;
        this.isyaMenitSetelahMagrib = isyaMenitSetelahMagrib;
        this.isyaMenitSetelahMagribRamadan = isyaMenitSetelahMagribRamadan;
    }

    /** True bila Isya dihitung dari interval setelah Magrib, bukan dari sudut. */
    public boolean isyaBerbasisInterval() {
        return this.isyaMenitSetelahMagrib != null;
    }

    // 🔹 Metode bawaan
    public static final PrayerMethod PERSATUAN_ISLAM = new PrayerMethod("Persatuan Islam", -20.0, -18.0);
    public static final PrayerMethod KEMENAG_RI = new PrayerMethod("Kemenag RI", -20.0, -18.0);
    public static final PrayerMethod NAHDLATUL_ULAMA = new PrayerMethod("Nahdlatul Ulama", -20.0, -18.0);
    public static final PrayerMethod MUHAMMADIYAH = new PrayerMethod("Muhammadiyah", -18.0, -18.0);
    public static final PrayerMethod EGYPTIAN_GENERAL_AUTHORITY =
            new PrayerMethod("Egyptian General Authority of Survey", -19.5, -17.5);
    public static final PrayerMethod ISLAMIC_SOCIETY_NORTH_AMERICA =
            new PrayerMethod("Islamic Society of North America", -18.0, -18.0);
    /**
     * ISNA dengan sudut ketetapannya, Subuh −15° dan Isya −15° (juga dipakai praytimes.org dan Adhan). Tidak termasuk
     * {@link #PREDEFINED}: entri {@link #ISLAMIC_SOCIETY_NORTH_AMERICA} (−18°/−18°) dipertahankan agar identik dengan
     * Dart.
     */
    public static final PrayerMethod ISLAMIC_SOCIETY_NORTH_AMERICA_15 =
            new PrayerMethod("Islamic Society of North America (15°)", -15.0, -15.0);
    public static final PrayerMethod MUSLIM_WORLD_LEAGUE = new PrayerMethod("Muslim World League", -18.0, -17.0);
    public static final PrayerMethod UNIVERSITY_ISLAMIC_SCIENCE_KARACHI =
            new PrayerMethod("University of Islamic Science, Karachi", -18.0, -18.0);

    /** Ummul Qura: Subuh -18.5°, Isya 90 menit (120 menit saat Ramadan) setelah Magrib. */
    public static final PrayerMethod UMMUL_QURA = new PrayerMethod(
            "Ummul Qura",
            -18.5,
            -18.0, // pengisi saja, tidak dipakai karena Isya berbasis interval
            false, 90, 120);

    /** Pabrik metode kustom. */
    public static PrayerMethod custom(String name, double hmSubuh, double hmIsya) {
        return new PrayerMethod(name, hmSubuh, hmIsya, true, null, null);
    }

    /** Cari metode bawaan berdasarkan nama (tidak peka huruf besar/kecil); {@code null} bila tidak ada. */
    public static PrayerMethod fromName(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        for (PrayerMethod method : PREDEFINED) {
            if (method.name.toLowerCase(Locale.ROOT).equals(lower)) {
                return method;
            }
        }
        return null;
    }

    /** Daftar semua metode bawaan (tidak bisa diubah). */
    public static final List<PrayerMethod> PREDEFINED = List.of(
            PERSATUAN_ISLAM,
            KEMENAG_RI,
            NAHDLATUL_ULAMA,
            MUHAMMADIYAH,
            EGYPTIAN_GENERAL_AUTHORITY,
            ISLAMIC_SOCIETY_NORTH_AMERICA,
            MUSLIM_WORLD_LEAGUE,
            UNIVERSITY_ISLAMIC_SCIENCE_KARACHI,
            UMMUL_QURA);
}
