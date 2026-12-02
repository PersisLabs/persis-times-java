package io.github.persislabs.persistimes.examples;

import io.github.persislabs.persistimes.core.math.MathFunction;
import io.github.persislabs.persistimes.core.prayer.PrayerMethod;
import io.github.persislabs.persistimes.model.salat.SalatDailyResult;
import io.github.persislabs.persistimes.model.salat.SalatValue;
import io.github.persislabs.persistimes.service.SalatService;
import java.util.List;
import java.util.Locale;
import java.util.Map;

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
        // Catatan Java: parameter bernama Dart diganti overload; urutan argumen = urutan parameter Dart.
        SalatDailyResult hari = salat.waktuSalatHarian(2, 12, 2026, gLon, gLat, elev, tmZn,
                PrayerMethod.PERSATUAN_ISLAM);
        System.out.println("Jakarta, 2 Desember 2026 (Persatuan Islam):");
        Map<String, SalatValue> jadwal = Map.of(
                "subuh", hari.subuh(), "syuruk", hari.syuruk(), "duha", hari.duha(), "zuhur", hari.zuhur(),
                "asar", hari.asar(), "magrib", hari.magrib(), "isya", hari.isya(), "nisfuLail", hari.nisfuLail());
        for (String nama : List.of("subuh", "syuruk", "duha", "zuhur", "asar", "magrib", "isya", "nisfuLail")) {
            SalatValue v = jadwal.get(nama);
            System.out.printf(Locale.ROOT, "  %-9s %s%n", nama,
                    v.isNormal() ? mf.dhhm(v.time()) : v.status().value());
        }

        // 2) Bandingkan metode: sudut Subuh/Isya berbeda.
        System.out.println("\nSubuh & Isya per metode:");
        for (PrayerMethod m : List.of(PrayerMethod.KEMENAG_RI, PrayerMethod.MUHAMMADIYAH,
                PrayerMethod.MUSLIM_WORLD_LEAGUE, PrayerMethod.UMMUL_QURA)) {
            SalatDailyResult r = salat.waktuSalatHarian(2, 12, 2026, gLon, gLat, elev, tmZn, m);
            System.out.printf(Locale.ROOT, "  %-20s subuh %s  isya %s%n", m.name,
                    mf.dhhm(r.subuh().time()), mf.dhhm(r.isya().time()));
        }

        // 3) Metode kustom + ihtiyath (menit pengaman) per waktu. Versi lengkap: ihtySubuh, ihtySyuruk, ihtyDuha,
        //    ihtyZuhur, ihtyAsar, ihtyMagrib, ihtyIsya, ihtyNisfu, isRamadan (null = default).
        SalatDailyResult kustom = salat.waktuSalatHarian(2, 12, 2026, gLon, gLat, elev, tmZn,
                PrayerMethod.custom("Kustom -19/-17", -19, -17),
                3, null, null, null, null, 3, null, null, null);
        System.out.printf(Locale.ROOT, "%nKustom -19/-17 (+3 menit): subuh %s, magrib %s%n",
                mf.dhhm(kustom.subuh().time()), mf.dhhm(kustom.magrib().time()));

        // 4) Jadwal rentang tanggal (mis. awal Ramadhan 1448 H). Nilai = jam desimal (Double) atau nama status.
        List<Map<String, Object>> rentang = salat.getSalatRange(8, 2, 2027, 12, 2, 2027, gLon, gLat, elev, tmZn,
                PrayerMethod.PERSATUAN_ISLAM);
        System.out.println("\nTanggal      Subuh  Magrib Isya");
        for (int i = 0; i < rentang.size(); i++) {
            Map<String, Object> row = rentang.get(i);
            System.out.printf(Locale.ROOT, "  %02d-02-2027 %s  %s  %s%n", 8 + i,
                    mf.dhhm((Double) row.get("subuh")),
                    mf.dhhm((Double) row.get("magrib")),
                    mf.dhhm((Double) row.get("isya")));
        }

        // 5) Lintang tinggi: status bukan "normal" ketika Matahari tidak cukup turun.
        SalatDailyResult oslo = salat.waktuSalatHarian(21, 6, 2027, 10.75, 59.91, 0, 2,
                PrayerMethod.MUSLIM_WORLD_LEAGUE);
        System.out.println("\nOslo, 21 Juni 2027: subuh = " + oslo.subuh().status().value()
                + ", isya = " + oslo.isya().status().value());
    }
}
