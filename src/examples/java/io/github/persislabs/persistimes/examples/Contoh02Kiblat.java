package io.github.persislabs.persistimes.examples;

import io.github.persislabs.persistimes.core.Dart;
import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.core.math.MathFunction;
import io.github.persislabs.persistimes.core.qibla.ArahKiblat;
import io.github.persislabs.persistimes.model.qibla.QiblaEventResult;
import io.github.persislabs.persistimes.model.qibla.QiblaResult;
import io.github.persislabs.persistimes.service.QiblaService;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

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
/** Arah &amp; jarak kiblat, bayangan kiblat harian, rashdul kiblat. */
public final class Contoh02Kiblat {
    private Contoh02Kiblat() {
    }

    public static void main(String[] args) {
        MathFunction mf = new MathFunction();
        JulianDay jd = new JulianDay();

        QiblaResult q = new QiblaService().getQibla(2, 12, 2026, 106.8456, -6.2088, 7);
        System.out.println("Kiblat dari Jakarta:");
        System.out.println("  arah (bola)      " + mf.dddms(q.arahSpherical(), "", 2));
        System.out.println("  arah (ellipsoid) " + mf.dddms(q.arahEllipsoid(), "", 2));
        System.out.println("  arah (Vincenty)  " + mf.dddms(q.arahVincenty(), "", 2) + "  = "
                + Dart.toFixed(q.arahVincenty(), 4) + "° dari utara");
        System.out.println("  jarak (Vincenty) " + Dart.toFixed(q.jarakVincentyKm(), 1) + " km");
        System.out.println("  bayangan kiblat 2 Des 2026: "
                + (q.bayangan1() == null ? "-" : mf.dhhms(q.bayangan1(), "HH:MM:SS", 0)) + " WIB");

        // Rashdul kiblat: Matahari tepat di atas Ka'bah (bayangan benda tegak mengarah kiblat).
        // jdkm(..., "JAMDES") mengembalikan String, jadi diurai dulu dengan Dart.parseFloat.
        Function<QiblaEventResult, String> fmt = e -> jd.jdkm(e.jd(), 7) + " pukul "
                + mf.dhhms(Dart.parseFloat(jd.jdkm(e.jd(), 7, "JAMDES")), "HH:MM:SS", 0) + " WIB";
        System.out.println("\nRashdul kiblat 2026 (tahun dari thnM):");
        System.out.println("  " + fmt.apply(q.rashdul1()));
        System.out.println("  " + fmt.apply(q.rashdul2()));

        // Kota lain, langsung lewat ArahKiblat.
        ArahKiblat ak = new ArahKiblat();
        System.out.println("\nArah kiblat (Vincenty) & jarak:");
        record Kota(String nama, double lon, double lat) {
        }
        for (Kota k : List.of(new Kota("London", -0.1276, 51.5072), new Kota("New York", -74.006, 40.7128),
                new Kota("Tokyo", 139.6917, 35.6895))) {
            double arah = ak.arahQiblaVincenty(k.lon(), k.lat(), "PtoQ");
            double jarak = ak.arahQiblaVincenty(k.lon(), k.lat(), "Dist") / 1000;
            System.out.printf(Locale.ROOT, "  %-9s %6s°  %s km%n", k.nama(), Dart.toFixed(arah, 2),
                    Dart.toFixed(jarak, 0));
        }
    }
}
