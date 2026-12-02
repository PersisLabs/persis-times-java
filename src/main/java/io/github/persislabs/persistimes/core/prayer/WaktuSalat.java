package io.github.persislabs.persistimes.core.prayer;

import io.github.persislabs.persistimes.core.astronomy.DynamicalTime;
import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.core.astronomy.SunFunction;
import io.github.persislabs.persistimes.core.math.MathFunction;
import io.github.persislabs.persistimes.model.salat.SalatStatus;
import io.github.persislabs.persistimes.model.salat.SalatValue;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 04.01
 */
/**
 * Port {@code WaktuSalat} (persis_times/lib/src/core/prayer/waktu_salat.dart).
 *
 * <p>Semua waktu dalam jam desimal waktu lokal ({@code tmZn}). Iterasi 3 kali dengan ΔT, perata waktu (EoT), dan
 * deklinasi Matahari pada saat perkiraan.
 */
public class WaktuSalat {
    public final JulianDay julianDay = new JulianDay();
    public final MathFunction mf = new MathFunction();
    public final DynamicalTime dt = new DynamicalTime();
    public final SunFunction sn = new SunFunction();

    // ── ZUHUR ──
    public SalatValue zuhur(int tglM, int blnM, int thnM, double gLon, double tmZn) {
        double zhr = 12.0;

        for (int i = 1; i <= 3; i++) {
            double jd = this.julianDay.kmjd(tglM, blnM, thnM, zhr, tmZn);
            double jde = jd + this.dt.deltaT(jd) / 86400;
            double eoT = this.sn.equationOfTime(jde, 0.0);
            double kwd = (gLon - tmZn * 15.0) / 15.0;

            zhr = 12 - eoT - kwd;
        }

        return new SalatValue(zhr, SalatStatus.NORMAL);
    }

    // ── ASAR ──
    public SalatValue asar(int tglM, int blnM, int thnM, double gLon, double gLat, double tmZn) {
        MathFunction mf = this.mf;
        double asr = 15.0;

        for (int i = 1; i <= 3; i++) {
            double jd = this.julianDay.kmjd(tglM, blnM, thnM, asr, tmZn);
            double jde = jd + this.dt.deltaT(jd) / 86400;
            double eoT = this.sn.equationOfTime(jde, 0.0);
            double dec = this.sn.sunGeocentricDeclination(jde, 0.0);
            double kwd = (gLon - tmZn * 15.0) / 15.0;

            double zm = Math.abs(gLat - dec);
            double hm = mf.deg(Math.atan(1 / (Math.tan(mf.rad(zm)) + 1)));

            double cost = -Math.tan(mf.rad(gLat)) * Math.tan(mf.rad(dec));

            double costm = cost + Math.sin(mf.rad(hm)) / Math.cos(mf.rad(gLat)) / Math.cos(mf.rad(dec));

            // CATATAN: Dart memeriksa `cost` (tanpa suku ketinggian), bukan `costm`;
            // bila |costm| > 1 hasilnya NaN dengan status normal. Dipertahankan demi paritas.
            if (cost < -1) {
                return new SalatValue(null, SalatStatus.UP);
            }

            if (cost > 1) {
                return new SalatValue(null, SalatStatus.DOWN);
            }

            double tm = mf.deg(Math.acos(costm));
            asr = 12 - eoT + tm / 15.0 - kwd;
        }

        return new SalatValue(asr, SalatStatus.NORMAL);
    }

    // ── MAGRIB ──
    public SalatValue magrib(int tglM, int blnM, int thnM, double gLon, double gLat, double elev, double tmZn) {
        MathFunction mf = this.mf;
        double mgr = 18.0;

        for (int i = 1; i <= 3; i++) {
            double jd = this.julianDay.kmjd(tglM, blnM, thnM, mgr, tmZn);
            double jde = jd + this.dt.deltaT(jd) / 86400.0;
            double eoT = this.sn.equationOfTime(jde, 0.0);
            double dec = this.sn.sunGeocentricDeclination(jde, 0.0);
            double sd = this.sn.sunGeocentricSemidiameter(jde, 0.0);
            double kwd = (gLon - tmZn * 15.0) / 15.0;

            double dip = (1.76 / 60.0) * Math.sqrt(elev);
            double hm = -(sd + 34.5 / 60.0 + dip);

            double costm = -Math.tan(mf.rad(gLat)) * Math.tan(mf.rad(dec))
                    + Math.sin(mf.rad(hm)) / Math.cos(mf.rad(gLat)) / Math.cos(mf.rad(dec));

            if (costm < -1) {
                return new SalatValue(null, SalatStatus.UP);
            }

            if (costm > 1) {
                return new SalatValue(null, SalatStatus.DOWN);
            }

            double tm = mf.deg(Math.acos(costm));
            mgr = 12 - eoT + tm / 15.0 - kwd;
        }

        return new SalatValue(mgr, SalatStatus.NORMAL);
    }

    // ── ISYA ──
    public SalatValue isya(int tglM, int blnM, int thnM, double gLon, double gLat, double tmZn) {
        return isya(tglM, blnM, thnM, gLon, gLat, tmZn, null);
    }

    /** {@code hm} = ketinggian Matahari saat Isya (opsional, default -18°). */
    public SalatValue isya(int tglM, int blnM, int thnM, double gLon, double gLat, double tmZn, Double hm) {
        MathFunction mf = this.mf;
        double isy = 19.0;
        double hmValue = hm != null ? hm : -18.0;

        for (int i = 1; i <= 3; i++) {
            double jd = this.julianDay.kmjd(tglM, blnM, thnM, isy, tmZn);
            double jde = jd + this.dt.deltaT(jd) / 86400.0;
            double eoT = this.sn.equationOfTime(jde, 0.0);
            double dec = this.sn.sunGeocentricDeclination(jde, 0.0);
            double kwd = (gLon - tmZn * 15.0) / 15.0;

            double costm = -Math.tan(mf.rad(gLat)) * Math.tan(mf.rad(dec))
                    + Math.sin(mf.rad(hmValue)) / Math.cos(mf.rad(gLat)) / Math.cos(mf.rad(dec));

            if (costm < -1) {
                return new SalatValue(null, SalatStatus.BRIGHT);
            }

            if (costm > 1) {
                return new SalatValue(null, SalatStatus.DARK);
            }

            double tm = mf.deg(Math.acos(costm));
            isy = 12 - eoT + tm / 15.0 - kwd;
        }

        return new SalatValue(isy, SalatStatus.NORMAL);
    }

    // ── SUBUH ──
    public SalatValue subuh(int tglM, int blnM, int thnM, double gLon, double gLat, double tmZn) {
        return subuh(tglM, blnM, thnM, gLon, gLat, tmZn, null);
    }

    /** {@code hm} = ketinggian Matahari saat Subuh (opsional, default -20°). */
    public SalatValue subuh(int tglM, int blnM, int thnM, double gLon, double gLat, double tmZn, Double hm) {
        MathFunction mf = this.mf;
        double sbh = 4.0;
        double hmValue = hm != null ? hm : -20.0;

        for (int i = 1; i <= 3; i++) {
            double jd = this.julianDay.kmjd(tglM, blnM, thnM, sbh, tmZn);
            double jde = jd + this.dt.deltaT(jd) / 86400.0;
            double eoT = this.sn.equationOfTime(jde, 0.0);
            double dec = this.sn.sunGeocentricDeclination(jde, 0.0);
            double kwd = (gLon - tmZn * 15.0) / 15.0;

            double costm = -Math.tan(mf.rad(gLat)) * Math.tan(mf.rad(dec))
                    + Math.sin(mf.rad(hmValue)) / Math.cos(mf.rad(gLat)) / Math.cos(mf.rad(dec));

            if (costm < -1) {
                return new SalatValue(null, SalatStatus.BRIGHT);
            }

            if (costm > 1) {
                return new SalatValue(null, SalatStatus.DARK);
            }

            double tm = mf.deg(Math.acos(costm));
            sbh = 12 - eoT - tm / 15.0 - kwd;
        }

        return new SalatValue(sbh, SalatStatus.NORMAL);
    }

    // ── SYURUK (terbit Matahari) ──
    public SalatValue syuruk(int tglM, int blnM, int thnM, double gLon, double gLat, double elev, double tmZn) {
        MathFunction mf = this.mf;
        double syk = 6.0;

        for (int i = 1; i <= 3; i++) {
            double jd = this.julianDay.kmjd(tglM, blnM, thnM, syk, tmZn);
            double jde = jd + this.dt.deltaT(jd) / 86400.0;
            double eoT = this.sn.equationOfTime(jde, 0.0);
            double dec = this.sn.sunGeocentricDeclination(jde, 0.0);
            double sd = this.sn.sunGeocentricSemidiameter(jde, 0.0);
            double kwd = (gLon - tmZn * 15.0) / 15.0;

            double dip = (1.76 / 60.0) * Math.sqrt(elev);
            double hm = -(sd + 34.5 / 60.0 + dip);

            double costm = -Math.tan(mf.rad(gLat)) * Math.tan(mf.rad(dec))
                    + Math.sin(mf.rad(hm)) / Math.cos(mf.rad(gLat)) / Math.cos(mf.rad(dec));

            if (costm < -1) {
                return new SalatValue(null, SalatStatus.UP);
            }

            if (costm > 1) {
                return new SalatValue(null, SalatStatus.DOWN);
            }

            double tm = mf.deg(Math.acos(costm));
            syk = 12 - eoT - tm / 15.0 - kwd;
        }

        return new SalatValue(syk, SalatStatus.NORMAL);
    }

    // ── DUHA (syuruk + 15 menit) ──
    public SalatValue duha(int tglM, int blnM, int thnM, double gLon, double gLat, double elev, double tmZn) {
        SalatValue wSyk = this.syuruk(tglM, blnM, thnM, gLon, gLat, elev, tmZn);

        if (!wSyk.isNormal()) {
            return new SalatValue(null, SalatStatus.INVALID);
        }

        double duh = wSyk.time() + 15 / 60.0;

        return new SalatValue(duh, SalatStatus.NORMAL);
    }

    // ── NISFU LAIL (tengah malam Magrib–Subuh) ──
    public SalatValue nisfuLail(int tglM, int blnM, int thnM, double gLon, double gLat, double elev, double tmZn,
            PrayerMethod prayerMethod) {
        SalatValue wMgb = this.magrib(tglM, blnM, thnM, gLon, gLat, elev, tmZn);
        SalatValue wSbh = this.subuh(tglM, blnM, thnM, gLon, gLat, tmZn, prayerMethod.hmSubuh);

        if (!wMgb.isNormal() || !wSbh.isNormal()) {
            return new SalatValue(null, SalatStatus.INVALID);
        }

        // CATATAN: Subuh yang dipakai adalah Subuh tanggal yang sama (pagi hari),
        // bukan Subuh esok hari — sama seperti Dart.
        double intr = this.mf.mod(wSbh.time() - wMgb.time(), 24.0) / 2.0;
        double nisf = wMgb.time() + intr;

        return new SalatValue(nisf, SalatStatus.NORMAL);
    }

    /**
     * Ihtiyath: buang detik (floor ke menit) lalu tambah {@code ihtiyath} menit.
     *
     * <p>CATATAN: seperti Dart, hanya kasus {@code uMin == 60} yang dinormalisasi; menit &gt; 60 (ihtiyath besar)
     * atau negatif tidak dirapikan, tetapi nilai jam desimal tetap benar.
     */
    public double ihtiyathShalat(double jamDesWs, int ihtiyath) {
        double uDHrs = jamDesWs;
        double uHrs = Math.floor(jamDesWs);
        double uDMin = (uDHrs - uHrs) * 60.0;
        double uMin = Math.floor(uDMin) + ihtiyath;

        if (uMin == 60.0) {
            uMin = 0.0;
            uHrs = uHrs + 1.0;
        }

        double iht = uHrs + uMin / 60;
        return iht;
    }
}
