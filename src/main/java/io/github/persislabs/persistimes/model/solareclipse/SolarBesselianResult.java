package io.github.persislabs.persistimes.model.solareclipse;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 04.02
 */
/**
 * Port {@code SolarBesselianResult} (persis_times/lib/src/model/solar_eclipse/solar_besselian_result.dart).
 * Elemen Besselian gerhana Matahari: koefisien polinom derajat 4 (indeks 0..4) terhadap t (jam dari t0).
 * Semua field boleh {@code null}.
 */
public final class SolarBesselianResult {
    public final Double jde;
    public final Double deltaT;
    public final Double t0;

    public final double[] x;
    public final double[] y;
    public final double[] d;
    public final double[] mu;
    public final double[] l1;
    public final double[] l2;

    public final Double tanf1;
    public final Double tanf2;

    /** Semua field {@code null} (konstruktor TS tanpa opsi). */
    public SolarBesselianResult() {
        this(null, null, null, null, null, null, null, null, null, null, null);
    }

    public SolarBesselianResult(Double jde, Double deltaT, Double t0, double[] x, double[] y, double[] d,
            double[] mu, double[] l1, double[] l2, Double tanf1, Double tanf2) {
        this.jde = jde;
        this.deltaT = deltaT;
        this.t0 = t0;
        this.x = x;
        this.y = y;
        this.d = d;
        this.mu = mu;
        this.l1 = l1;
        this.l2 = l2;
        this.tanf1 = tanf1;
        this.tanf2 = tanf2;
    }

    /** Valid bila jde dan semua koefisien (x, y, d, mu, l1, l2) tidak null. */
    public boolean isValid() {
        return this.jde != null
                && this.x != null
                && this.y != null
                && this.d != null
                && this.mu != null
                && this.l1 != null
                && this.l2 != null;
    }
}
