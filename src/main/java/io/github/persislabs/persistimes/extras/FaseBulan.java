package io.github.persislabs.persistimes.extras;

import io.github.persislabs.persistimes.core.Dart;
import io.github.persislabs.persistimes.core.astronomy.DynamicalTime;
import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.core.astronomy.MoonFunction;
import java.util.ArrayList;
import java.util.List;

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
 * Port {@code extras/fase-bulan.ts} ({@code _computeYearEvents} dari {@code moon_phase_page.dart}, aplikasi PERSIS
 * TIMES, lib/pages/lainnya_page/) — daftar fase utama Bulan (Bulan Baru, Kuartir Pertama, Purnama, Kuartir Akhir)
 * dalam satu tahun Masehi pada zona waktu tertentu.
 */
public final class FaseBulan {
    /** Bulan sinodis rata-rata (hari). */
    public static final double SYNODIC_MONTH = 29.530588861;
    /** JDE Bulan Baru acuan (k = 0, 6 Jan 2000). */
    public static final double JDE2000_NEW_MOON = 2451550.09766;

    /**
     * Nama fase (indeks = jenis: 1 = Bulan Baru, 2 = Kuartir Pertama, 3 = Purnama, 4 = Kuartir Akhir; TS
     * {@code JenisFaseBulan}).
     */
    public static final List<String> NAMA_FASE_BULAN = List.of(
            "",
            "Bulan Baru (New Moon)",
            "Kuartir Pertama",
            "Bulan Purnama (Full Moon)",
            "Kuartir Akhir");

    private FaseBulan() {
    }

    /**
     * Semua fase utama Bulan pada tahun Masehi {@code year} (zona waktu {@code tmZn} jam), terurut menurut waktu.
     * Waktu fase dari {@code MoonFunction.moonPhasesModified} (JDE) dikurangi ΔT.
     */
    public static List<MoonPhaseEvent> faseBulanSetahun(int year, double tmZn) {
        JulianDay jdc = new JulianDay();
        MoonFunction mf = new MoonFunction();
        DynamicalTime dt = new DynamicalTime();
        List<MoonPhaseEvent> events = new ArrayList<>();

        double jdYearStart = jdc.kmjd(1, 1, year, 0, tmZn);
        double kApprox = (jdYearStart - JDE2000_NEW_MOON) / SYNODIC_MONTH;
        double kStart = Math.floor(kApprox) - 1;

        // ~15 lunasi cukup untuk menutupi 1 tahun penuh + buffer
        for (int i = 0; i <= 14; i++) {
            double k = kStart + i;
            for (int kind = 1; kind <= 4; kind++) {
                double jde = mf.moonPhasesModified(Dart.toInt(k + 17050), 0, kind);
                double deltaTApprox = dt.deltaT(jde);
                double jdUT = jde - deltaTApprox / 86400.0;

                double thn = Internal.parseIntJs(jdc.jdkm(jdUT, tmZn, "THN"));
                if (Double.isNaN(thn) || thn != year) {
                    continue;
                }

                double bln = Internal.parseIntJs(jdc.jdkm(jdUT, tmZn, "BLN"));
                double tgl = Internal.parseIntJs(jdc.jdkm(jdUT, tmZn, "TGL"));
                double jam = Dart.parseFloat(jdc.jdkm(jdUT, tmZn, "JAMDES"));

                events.add(new MoonPhaseEvent(
                        (int) thn,
                        Double.isNaN(bln) ? 1 : (int) bln,
                        Double.isNaN(tgl) ? 1 : (int) tgl,
                        Double.isNaN(jam) ? 0 : jam,
                        kind,
                        jdUT));
            }
        }

        events.sort((a, b) -> {
            int cmp = a.tahun() - b.tahun();
            if (cmp == 0) {
                cmp = a.bulan() - b.bulan();
            }
            if (cmp == 0) {
                cmp = a.tanggal() - b.tanggal();
            }
            if (cmp != 0) {
                return cmp;
            }
            double d = a.hour() - b.hour();
            return d < 0 ? -1 : (d > 0 ? 1 : 0);
        });

        return events;
    }
}
