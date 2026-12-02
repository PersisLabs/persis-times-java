package io.github.persislabs.persistimes.extras;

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
 * Port {@code KastnerOptics} (extras/kastner.ts): faktor koreksi optik (VB: fkl* untuk langit latar, fkh* untuk
 * hilal). Urutan di Form33: n, t, Ds/D, usia, D, M, (θs hanya untuk hilal).
 */
public final class KastnerOptics {
    /** Jumlah permukaan optik. */
    public final double n;
    /** Faktor transmisi per permukaan. */
    public final double t;
    /** Rasio obstruksi sekunder Ds/D. */
    public final double dsD;
    /** Usia pengamat (tahun). */
    public final double usia;
    /** Diameter objektif (mm). */
    public final double d;
    /** Perbesaran. */
    public final double m;
    /** Seeing (detik busur), dipakai untuk Fr hilal. */
    public final double thetaS;

    /** Semua nilai default: n 6, t 0,95, dsD 0, usia 23, d 66, m 50, thetaS 3. */
    public KastnerOptics() {
        this(6, 0.95, 0, 23, 66, 50, 3);
    }

    public KastnerOptics(double n, double t, double dsD, double usia, double d, double m, double thetaS) {
        this.n = n;
        this.t = t;
        this.dsD = dsD;
        this.usia = usia;
        this.d = d;
        this.m = m;
        this.thetaS = thetaS;
    }

    public double ft() {
        return 1 / (Math.pow(t, n) * (1 - dsD * dsD));
    }

    /** Diameter pupil mata (mm) menurut usia. */
    public double de() {
        return 7 * Math.exp(-0.5 * Math.pow(usia / 100, 2));
    }

    /** Diameter exit pupil. */
    public double dm() {
        return d / m;
    }

    public double fp() {
        return de() < dm() ? Math.pow(d / (m * de()), 2) : 1.0;
    }

    public double fa() {
        return Math.pow(de() / d, 2);
    }

    public double fm() {
        return m * m;
    }

    public double fr() {
        double x = 2 * m * thetaS;
        return x > 900 ? Math.sqrt(x / 900) : 1.0;
    }
}
