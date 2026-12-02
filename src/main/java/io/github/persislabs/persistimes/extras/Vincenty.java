package io.github.persislabs.persistimes.extras;

import io.github.persislabs.persistimes.core.Dart;
import io.github.persislabs.persistimes.core.math.MathFunction;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
 * Port {@code extras/vincenty.ts} (rumus jarak dari {@code jarak_safar_page.dart}, aplikasi PERSIS TIMES,
 * lib/pages/lainnya_page/): Vincenty inverse pada ellipsoid WGS84 (pola {@code arahQiblaVincenty} persis_times dengan
 * titik acuan = lokasi 1), jarak km, dan parser koordinat teks (DMS / desimal).
 */
public final class Vincenty {
    private static final MathFunction MF = new MathFunction();

    private static final String WS = Internal.JS_WS;
    private static final String NUM = "(\\d+(?:\\.\\d+)?)";
    private static final Pattern P_DMS = Pattern.compile(
            NUM + WS + "*°" + WS + "*(?:" + NUM + WS + "*['′]" + WS + "*)?(?:" + NUM + WS + "*[\"″]" + WS
                    + "*)?(LU|LS|BT|BB|N|S|E|W)",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern P_ANGKA = Pattern.compile("-?\\d+(?:\\.\\d+)?");

    private Vincenty() {
    }

    /** {@link #vincentyLokasi1(double, double, double, double, String)} dengan {@code optResult = "Dist"}. */
    public static double vincentyLokasi1(double gLon, double gLat, double lat1, double lon1) {
        return vincentyLokasi1(gLon, gLat, lat1, lon1, "Dist");
    }

    /**
     * Port 1:1 {@code _vincentyLokasi1(gLon, gLat, lat1, lon1, optResult)}. (gLat, gLon) = lokasi 2 (tujuan),
     * (lat1, lon1) = lokasi 1 (asal).
     *
     * <p>{@code optResult}: {@code "Dist"} (default) = jarak meter; {@code "QtoP"} = azimut awal di lokasi 1 menuju
     * lokasi 2; {@code "PtoQ"} = azimut di lokasi 2 menuju lokasi 1 (back azimuth). Titik identik → 0.
     */
    public static double vincentyLokasi1(double gLon, double gLat, double lat1, double lon1, String optResult) {
        double gLatLokasi1 = lat1;
        double gLonLokasi1 = lon1;

        double f = 1.0 / 298.257223563;
        double ae = 6378137.0;
        double be = 6356752.31424518;

        double u1 = Math.atan((1 - f) * Math.tan(MF.rad(gLatLokasi1)));
        double u2 = Math.atan((1 - f) * Math.tan(MF.rad(gLat)));
        double l0 = MF.rad(gLon - gLonLokasi1);

        // Titik identik → jarak 0 (hindari NaN dari pembagian oleh sSigma = 0)
        if (gLat == gLatLokasi1 && gLon == gLonLokasi1) {
            return 0.0;
        }

        double lambda = l0;
        double lambda0;
        double sigma;
        double sAlpha;
        double c2Alpha;
        double c2SigmaM;
        double cSigma;
        double sSigma;
        int iterlimit = 0;

        do {
            iterlimit++;
            lambda0 = lambda;
            cSigma = Math.sin(u1) * Math.sin(u2) + Math.cos(u1) * Math.cos(u2) * Math.cos(lambda);
            sSigma = Math.sqrt(
                    Math.pow(Math.cos(u2) * Math.sin(lambda), 2.0)
                            + Math.pow(Math.cos(u1) * Math.sin(u2) - Math.sin(u1) * Math.cos(u2) * Math.cos(lambda),
                                    2.0));
            sigma = Math.atan2(sSigma, cSigma);
            sAlpha = (Math.cos(u1) * Math.cos(u2) * Math.sin(lambda)) / sSigma;
            c2Alpha = 1.0 - Math.pow(sAlpha, 2.0);
            c2SigmaM = cSigma - (2.0 * Math.sin(u1) * Math.sin(u2)) / c2Alpha;
            double c = (f / 16.0) * c2Alpha * (4.0 + f * (4.0 - 3.0 * c2Alpha));
            lambda = l0
                    + (1.0 - c) * f * sAlpha
                            * (sigma + c * sSigma * (c2SigmaM + c * cSigma * (-1.0 + 2.0 * Math.pow(c2SigmaM, 2.0))));
        } while (Math.abs(lambda - lambda0) > 1e-12 && iterlimit < 100);

        double alpha1 = Math.atan2(
                Math.cos(u2) * Math.sin(lambda),
                Math.cos(u1) * Math.sin(u2) - Math.sin(u1) * Math.cos(u2) * Math.cos(lambda));
        double alpha2 = Math.atan2(
                Math.cos(u1) * Math.sin(lambda),
                -Math.sin(u1) * Math.cos(u2) + Math.cos(u1) * Math.sin(u2) * Math.cos(lambda));

        double up2 = (c2Alpha * (Math.pow(ae, 2.0) - Math.pow(be, 2.0))) / Math.pow(be, 2.0);
        double a = 1 + (up2 / 16384) * (4096 + up2 * (-768 + up2 * (320 - 175 * up2)));
        double b = (up2 / 1024) * (256 + up2 * (-128 + up2 * (74 - 47 * up2)));

        double dSigma = b * sSigma
                * (c2SigmaM
                        + 0.25 * b
                                * (cSigma * (-1 + 2 * Math.pow(c2SigmaM, 2.0))
                                        - (1.0 / 6) * b * c2SigmaM * (-3 + 4 * Math.pow(sSigma, 2.0))
                                                * (-3 + 4 * Math.pow(c2SigmaM, 2.0))));
        double s = be * a * (sigma - dSigma);

        switch (optResult == null ? "" : optResult) {
            case "PtoQ":
                return MF.mod(180 + MF.deg(alpha2), 360.0);
            case "QtoP":
                return MF.mod(MF.deg(alpha1), 360.0);
            case "Dist":
                return s;
            default:
                return s;
        }
    }

    /**
     * Vincenty inverse WGS84 dari titik 1 (lat1, lon1) ke titik 2 (lat2, lon2). Nilai identik dengan
     * {@code _vincentyLokasi1} aplikasi (opsi "Dist", "QtoP", "PtoQ").
     */
    public static VincentyResult vincentyDistance(double lat1, double lon1, double lat2, double lon2) {
        double jarakMeter = vincentyLokasi1(lon2, lat2, lat1, lon1, "Dist");
        return new VincentyResult(
                jarakMeter,
                jarakMeter / 1000.0,
                vincentyLokasi1(lon2, lat2, lat1, lon1, "QtoP"),
                vincentyLokasi1(lon2, lat2, lat1, lon1, "PtoQ"));
    }

    /**
     * Jarak lokasi 1 → lokasi 2 dalam km ({@code _hitungKm}); {@code null} bila hasil NaN/∞ (mis. titik antipodal
     * tak konvergen).
     */
    public static Double hitungJarakKm(double lat1, double lon1, double lat2, double lon2) {
        double meter = vincentyLokasi1(lon2, lat2, lat1, lon1, "Dist");
        if (!Double.isFinite(meter)) {
            return null;
        }
        return meter / 1000.0;
    }

    /**
     * Baca koordinat dari teks ({@code _parseKoordinat}): format DMS ({@code 6° 58′ 15.87″ LS | 107° 31′ 2.77″ BT},
     * juga N/S/E/W) atau desimal ({@code -6.971087, 107.517437}). Hasil {@code [lintang, bujur]} atau {@code null}.
     * Rentang tidak divalidasi (aplikasi memeriksa |lat| ≤ 90, |lon| ≤ 180 terpisah).
     */
    public static double[] parseKoordinat(String teks) {
        List<MatchResult> dms = new ArrayList<>();
        Matcher dm = P_DMS.matcher(teks);
        while (dm.find()) {
            dms.add(dm.toMatchResult());
        }

        if (dms.size() >= 2) {
            Double lat = null;
            Double lon = null;
            for (MatchResult m : dms) {
                double d = Dart.parseFloat(m.group(1));
                double mn = m.group(2) == null ? 0.0 : Dart.parseFloat(m.group(2));
                double sc = m.group(3) == null ? 0.0 : Dart.parseFloat(m.group(3));
                String h = m.group(4).toUpperCase(Locale.ROOT);
                double v = d + mn / 60 + sc / 3600;
                if (h.equals("S") || h.equals("LS") || h.equals("W") || h.equals("BB")) {
                    v = -v;
                }
                boolean isLat = h.equals("N") || h.equals("S") || h.equals("LU") || h.equals("LS");
                if (isLat && lat == null) {
                    lat = v;
                } else if (!isLat && lon == null) {
                    lon = v;
                }
            }
            if (lat != null && lon != null) {
                return new double[] {lat, lon};
            }
        }

        List<Double> angka = new ArrayList<>();
        Matcher am = P_ANGKA.matcher(teks);
        while (am.find()) {
            angka.add(Dart.parseFloat(am.group()));
        }
        if (angka.size() < 2) {
            return null;
        }
        return new double[] {angka.get(0), angka.get(1)};
    }
}
