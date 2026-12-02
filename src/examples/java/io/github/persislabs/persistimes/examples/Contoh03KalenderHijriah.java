package io.github.persislabs.persistimes.examples;

import io.github.persislabs.persistimes.core.Dart;
import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.service.CalendarService;
import java.util.LinkedHashMap;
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
/** Kalender Hijriah: konversi Masehi ↔ Hijriah dengan 4 kriteria + kalender aritmetik. */
public final class Contoh03KalenderHijriah {
    private Contoh03KalenderHijriah() {
    }

    /** Fungsi abq*: (bulan Hijriah, tahun Hijriah) → JD tanggal 1 bulan tersebut. */
    @FunctionalInterface
    interface Abq {
        double apply(int blnH, int thnH);
    }

    public static void main(String[] args) {
        CalendarService cal = new CalendarService();
        JulianDay jd = new JulianDay();

        // 1) Masehi → Hijriah (tanggal sipil, Hijriah berganti saat ghurub tidak diperhitungkan di sini).
        System.out.println("2 Desember 2026 menurut tiap kriteria:");
        System.out.println("  MABIMS         " + cal.serviceKalenderHijriahMABIMS(2, 12, 2026));
        System.out.println("  Wujudul Hilal  " + cal.serviceKalenderHijriahWH(2, 12, 2026));
        System.out.println("  Ummul Qura     " + cal.serviceKalenderHijriahUQ(2, 12, 2026));
        System.out.println("  Turki / KHGT   " + cal.serviceKalenderHijriahTURKI(2, 12, 2026));

        // 2) Hijriah → Masehi: abq*(bulan, tahun) = JD tanggal 1 bulan Hijriah tersebut.
        System.out.println("\nAwal bulan penting 1448 H:");
        Map<String, Abq> kriteria = new LinkedHashMap<>();
        kriteria.put("MABIMS", cal::abqMabims);
        kriteria.put("Wujudul Hilal", cal::abqWujudulHilal);
        kriteria.put("Ummul Qura", cal::abqUmmulQura);
        kriteria.put("Turki/KHGT", cal::abqTurki);
        Map<String, Integer> bulanPenting = new LinkedHashMap<>();
        bulanPenting.put("1 Ramadhan", 9);
        bulanPenting.put("1 Syawal", 10);
        bulanPenting.put("1 Zulhijjah", 12);
        bulanPenting.forEach((bulan, b) -> {
            System.out.println("  " + bulan);
            kriteria.forEach((nama, abq) ->
                    System.out.printf(Locale.ROOT, "    %-14s %s%n", nama, jd.jdkm(abq.apply(b, 1448), 7)));
        });

        // 3) Julian Day & kalender aritmetik (urfi).
        double jdNow = jd.kmjd(2, 12, 2026, 19.5, 7); // 2 Des 2026 pukul 19.30 WIB
        System.out.println("\nJD 2 Des 2026 19:30 WIB = " + Dart.jsStr(jdNow));
        System.out.println("Kembali ke Masehi       = " + jd.jdkm(jdNow, 7) + " (jam " + jd.jdkm(jdNow, 7, "JAMDES")
                + ")");
        // jdkh/cjdnkh mengembalikan Object: String untuk teks, Integer untuk TGLH/BLNH/THNH.
        System.out.println("Hijriah aritmetik       = " + jd.jdkh(jdNow, 7, 2, 2));
        double cjdn = Math.floor(jdNow + 0.5 + 7.0 / 24);
        System.out.println("Hari pasaran            = " + jd.cjdnkh(cjdn, "HARI") + " " + jd.cjdnkh(cjdn, "PASARAN"));
    }
}
