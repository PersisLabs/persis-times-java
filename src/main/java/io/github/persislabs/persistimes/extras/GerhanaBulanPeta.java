package io.github.persislabs.persistimes.extras;

import io.github.persislabs.persistimes.core.Dart;
import io.github.persislabs.persistimes.core.astronomy.DynamicalTime;
import io.github.persislabs.persistimes.core.astronomy.MoonCalculator;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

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
 * Port {@code extras/gerhana-bulan-peta.ts} ({@code lunar_eclipse_map_service.dart}, aplikasi PERSIS TIMES,
 * lib/pages/gerhana_page/services/) — lingkaran kontak gerhana Bulan pada peta: batas wilayah tempat Bulan berada di
 * atas ufuk pada saat tiap kontak (P1, U1, U2, Mx, U3, U4, P4).
 */
public final class GerhanaBulanPeta {
    /** Urutan kunci kontak. */
    public static final List<String> K_CONTACT_KEYS = List.of("p1", "u1", "u2", "mx", "u3", "u4", "p4");

    private static final MoonCalculator MC = new MoonCalculator();
    private static final DynamicalTime DT = new DynamicalTime();

    private GerhanaBulanPeta() {
    }

    /** {@link #generateSphericalCircle(double, double, double, int)} dengan 360 langkah. */
    public static List<TitikPeta> generateSphericalCircle(double latDeg, double lonDeg, double rhoDeg) {
        return generateSphericalCircle(latDeg, lonDeg, rhoDeg, 360);
    }

    /**
     * Lingkaran kecil berpusat (latDeg, lonDeg) dengan jari-jari sudut {@code rhoDeg}, {@code steps + 1} titik
     * (titik pertama = terakhir). Bujur dinormalkan ke [−180, 180).
     */
    public static List<TitikPeta> generateSphericalCircle(double latDeg, double lonDeg, double rhoDeg, int steps) {
        double lat0 = (latDeg * Math.PI) / 180;
        double lon0 = (lonDeg * Math.PI) / 180;
        double rho = (rhoDeg * Math.PI) / 180;
        List<TitikPeta> pts = new ArrayList<>();

        for (int i = 0; i <= steps; i++) {
            double bearing = ((((double) i * 360) / steps) * Math.PI) / 180;
            double lat = Math.asin(Math.sin(lat0) * Math.cos(rho)
                    + Math.cos(lat0) * Math.sin(rho) * Math.cos(bearing));
            double lon = lon0
                    + Math.atan2(Math.sin(bearing) * Math.sin(rho) * Math.cos(lat0),
                            Math.cos(rho) - Math.sin(lat0) * Math.sin(lat));
            double lonOut = (lon * 180) / Math.PI;
            lonOut = Dart.mod(lonOut + 540, 360) - 180;
            pts.add(new TitikPeta((lat * 180) / Math.PI, lonOut));
        }
        return pts;
    }

    /** {@link #contactCircle(double, int)} dengan 720 langkah. */
    public static List<TitikPeta> contactCircle(double jdUT) {
        return contactCircle(jdUT, 720);
    }

    /**
     * Lingkaran kontak pada JD (UT) {@code jdUT}: pusat = titik sub-Bulan, jari-jari = 90° − h0 dengan
     * h0 = −34′ + 0,7275·HP (tinggi baku Bulan). Memakai {@code MoonCalculator} (Meeus).
     */
    public static List<TitikPeta> contactCircle(double jdUT, int steps) {
        double deltaT = DT.deltaT(jdUT);
        double jde = jdUT + deltaT / 86400.0;

        double ra = MC.moonGeocentricRightAscension(jde, deltaT);
        double dec = MC.moonGeocentricDeclination(jde, deltaT);
        double hp = MC.moonEquatorialHorizontalParallax(jde, deltaT);
        double gast = MC.sn.greenwichApparentSiderialTime(jde, deltaT);

        double subLat = dec;
        double subLon = ra - gast;
        subLon = Dart.mod(Dart.mod(subLon + 180, 360) + 360, 360) - 180;

        double h0 = -(34.0 / 60) + 0.7275 * hp;
        double rho = 90 - h0;

        return generateSphericalCircle(subLat, subLon, rho, steps);
    }

    /**
     * Bangun lingkaran untuk semua kontak ({@code buildContactCircles}). {@code getJdUT(key)} mengembalikan JD (UT)
     * kontak itu atau {@code null}/NaN bila tidak ada (mis. U2/U3 pada gerhana sebagian).
     */
    public static List<ContactCircle> buildContactCircles(Function<String, Double> getJdUT) {
        List<ContactCircle> result = new ArrayList<>();
        for (String key : K_CONTACT_KEYS) {
            Double jdUT = getJdUT.apply(key);
            if (jdUT == null || !Double.isFinite(jdUT)) {
                continue;
            }
            result.add(new ContactCircle(key, contactCircle(jdUT)));
        }
        return result;
    }

    /** Pecah polyline di garis 180° (lompatan bujur &gt; 180°) agar tidak ada garis yang melintang peta. */
    public static List<List<TitikPeta>> splitAtAntimeridian(List<TitikPeta> circle) {
        List<List<TitikPeta>> segments = new ArrayList<>();
        List<TitikPeta> current = new ArrayList<>();
        current.add(circle.get(0));
        for (int i = 1; i < circle.size(); i++) {
            if (Math.abs(circle.get(i).lon() - circle.get(i - 1).lon()) > 180) {
                segments.add(current);
                current = new ArrayList<>();
            }
            current.add(circle.get(i));
        }
        segments.add(current);
        return segments;
    }
}
