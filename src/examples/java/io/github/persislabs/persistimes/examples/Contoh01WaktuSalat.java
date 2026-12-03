package io.github.persislabs.persistimes.examples;

import io.github.persislabs.persistimes.core.math.MathFunction;
import io.github.persislabs.persistimes.core.prayer.PrayerMethod;
import io.github.persislabs.persistimes.model.salat.Ihtiyath;
import io.github.persislabs.persistimes.model.salat.SalatDailyResult;
import io.github.persislabs.persistimes.model.salat.SalatHarian;
import io.github.persislabs.persistimes.service.SalatService;
import java.time.LocalDate;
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
 * Time: 04.09
 */
/** Waktu salat harian &amp; bulanan (Jakarta, metode Persatuan Islam). */
public final class Contoh01WaktuSalat {
    private Contoh01WaktuSalat() {
    }

    public static void main(String[] args) {
        MathFunction mf = new MathFunction();
        SalatService salat = new SalatService();
        double gLon = 106.8456;
        double gLat = -6.2088;
        double elev = 8;
        double tmZn = 7;

        // 1) Jadwal satu hari. Setiap waktu berupa SalatValue(time: jam desimal | null, status).
        SalatDailyResult hari = salat.waktuSalatHarian(LocalDate.of(2026, 12, 2), gLon, gLat, elev, tmZn,
                PrayerMethod.PERSATUAN_ISLAM);
        System.out.println("Jakarta, 2 Desember 2026 (Persatuan Islam):");
        hari.asMap().forEach((nama, v) -> System.out.printf(Locale.ROOT, "  %-9s %s%n", nama,
                v.isNormal() ? mf.dhhm(v.time()) : v.status().value()));

        // 2) Bandingkan metode: sudut Subuh/Isya berbeda.
        System.out.println("\nSubuh & Isya per metode:");
        for (PrayerMethod m : List.of(PrayerMethod.KEMENAG_RI, PrayerMethod.MUHAMMADIYAH,
                PrayerMethod.MUSLIM_WORLD_LEAGUE, PrayerMethod.UMMUL_QURA)) {
            SalatDailyResult r = salat.waktuSalatHarian(2, 12, 2026, gLon, gLat, elev, tmZn, m);
            System.out.printf(Locale.ROOT, "  %-20s subuh %s  isya %s%n", m.name,
                    mf.dhhm(r.subuh().time()), mf.dhhm(r.isya().time()));
        }

        // 3) Metode kustom + ihtiyath (menit pengaman) per waktu; waktu yang tidak diisi = 0 menit.
        SalatDailyResult kustom = salat.waktuSalatHarian(LocalDate.of(2026, 12, 2), gLon, gLat, elev, tmZn,
                PrayerMethod.custom("Kustom -19/-17", -19, -17),
                Ihtiyath.builder().subuh(3).magrib(3).build());
        System.out.printf(Locale.ROOT, "%nKustom -19/-17 (+3 menit): subuh %s, magrib %s%n",
                mf.dhhm(kustom.subuh().time()), mf.dhhm(kustom.magrib().time()));

        // 4) Jadwal rentang tanggal (mis. awal Ramadhan 1448 H), satu SalatHarian per hari.
        List<SalatHarian> rentang = salat.jadwalSalat(LocalDate.of(2027, 2, 8), LocalDate.of(2027, 2, 12),
                gLon, gLat, elev, tmZn, PrayerMethod.PERSATUAN_ISLAM);
        System.out.println("\nTanggal      Subuh  Magrib Isya");
        for (SalatHarian h : rentang) {
            System.out.printf(Locale.ROOT, "  %02d-%02d-%d %s  %s  %s%n", h.tanggal(), h.bulan(), h.tahun(),
                    mf.dhhm(h.waktu().subuh().time()),
                    mf.dhhm(h.waktu().magrib().time()),
                    mf.dhhm(h.waktu().isya().time()));
        }

        // 5) Lintang tinggi: status bukan "normal" ketika Matahari tidak cukup turun.
        SalatDailyResult oslo = salat.waktuSalatHarian(21, 6, 2027, 10.75, 59.91, 0, 2,
                PrayerMethod.MUSLIM_WORLD_LEAGUE);
        System.out.println("\nOslo, 21 Juni 2027: subuh = " + oslo.subuh().status().value()
                + ", isya = " + oslo.isya().status().value());
    }
}
