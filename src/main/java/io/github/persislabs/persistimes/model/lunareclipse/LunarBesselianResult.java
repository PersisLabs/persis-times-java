package io.github.persislabs.persistimes.model.lunareclipse;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 04.00
 */
/**
 * Port {@code LunarBesselianResult} (persis_times/lib/src/model/lunar_eclipse/lunar_besselian_result.dart).
 * Elemen Besselian gerhana Bulan.
 */
public final class LunarBesselianResult {
    public final double jde;
    public final double deltaT;
    public final double t0;

    public final double[] x;
    public final double[] y;
    public final double[] d;

    public final double[] f1;
    public final double[] f2;
    public final double[] sm;

    public final double[] mu;

    public final double[] hp;
    public final double[] dm;

    public LunarBesselianResult(double jde, double deltaT, double t0, double[] x, double[] y, double[] d,
            double[] f1, double[] f2, double[] sm, double[] mu, double[] hp, double[] dm) {
        this.jde = jde;
        this.deltaT = deltaT;
        this.t0 = t0;
        this.x = x;
        this.y = y;
        this.d = d;
        this.f1 = f1;
        this.f2 = f2;
        this.sm = sm;
        this.mu = mu;
        this.hp = hp;
        this.dm = dm;
    }

    /** Valid bila koefisien x, y, f1, f2, sm masing-masing 5 dan jde/deltaT/t0 bukan NaN. */
    public boolean isValid() {
        return x.length == 5
                && y.length == 5
                && f1.length == 5
                && f2.length == 5
                && sm.length == 5
                && !Double.isNaN(jde)
                && !Double.isNaN(deltaT)
                && !Double.isNaN(t0);
    }
}
