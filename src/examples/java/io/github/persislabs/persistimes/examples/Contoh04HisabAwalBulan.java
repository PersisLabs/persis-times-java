package io.github.persislabs.persistimes.examples;

import io.github.persislabs.persistimes.core.Dart;
import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.core.math.MathFunction;
import io.github.persislabs.persistimes.model.awalbulan.HisabAwalBulanResult;
import io.github.persislabs.persistimes.service.HisabAwalBulanService;
import java.util.function.DoubleFunction;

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
/** Hisab awal bulan: data hilal Ramadhan 1448 H di Jakarta, saat ghurub hari ijtimak &amp; sehari sesudahnya. */
public final class Contoh04HisabAwalBulan {
    private Contoh04HisabAwalBulan() {
    }

    public static void main(String[] args) {
        MathFunction mf = new MathFunction();
        JulianDay jd = new JulianDay();
        double tmZn = 7;
        DoubleFunction<String> waktu = x -> jd.jdkm(x, tmZn) + " "
                + mf.dhhms(Dart.parseFloat(jd.jdkm(x, tmZn, "JAMDES")), "HH:MM:SS", 0) + " WIB";
        DoubleFunction<String> status = s -> s == 1 ? "memenuhi" : "tidak memenuhi";

        for (int tbhHari : new int[] {0, 1}) {
            HisabAwalBulanResult h = new HisabAwalBulanService().hitung(
                    9, 1448,              // bulan & tahun Hijriah yang dicari awalnya
                    106.8456, -6.2088,    // gLon, gLat
                    tmZn, 8,              // tmZn, elev
                    1010, 27,             // pres (mbar), temp (°C)
                    tbhHari,              // 0 = ghurub hari ijtimak, 1 = sehari sesudahnya
                    1);                   // optKriteria

            System.out.println("Hilal awal Ramadhan 1448 H, Jakarta (tbhHari = " + tbhHari + ")");
            System.out.println("  Ijtimak (geosentris)   " + waktu.apply(h.geojdIjtimak()));
            System.out.println("  Ghurub Matahari        " + waktu.apply(h.sunsetJD()));
            System.out.println("  Terbenam Bulan         "
                    + (h.moonsetJD() == null ? "-" : waktu.apply(h.moonsetJD())));
            System.out.println("  Umur hilal             " + mf.dhhm((h.sunsetJD() - h.geojdIjtimak()) * 24, "HHMM"));
            System.out.println("  Tinggi hilal hakiki    " + mf.dddms(h.moonTopo().altitudeAirlessCenter(), "", 0)
                    + " (toposentris, pusat piringan)");
            System.out.println("  Tinggi hilal mar'i     " + mf.dddms(h.moonTopo().altitudeObservedUpper(), "", 0)
                    + " (+refraksi, piringan atas)");
            System.out.println("  Elongasi (geo / topo)  " + Dart.toFixed(h.hilal().elongationGeo(), 2) + "° / "
                    + Dart.toFixed(h.hilal().elongationTopo(), 2) + "°");
            System.out.println("  q Odeh                 " + Dart.toFixed(h.hilal().qOdeh(), 3));
            System.out.println("  Kriteria MABIMS        " + status.apply(h.imkanMabimsStatus()));
            System.out.println("  Kriteria Turki/KHGT    " + status.apply(h.imkanTurkiStatus()));
            System.out.println("  Wujudul hilal          " + status.apply(h.wujudHilalStatus()) + "\n");
        }
    }
}
