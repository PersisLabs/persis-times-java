package io.github.persislabs.persistimes.service;

import io.github.persislabs.persistimes.core.astronomy.DynamicalTime;
import io.github.persislabs.persistimes.core.astronomy.MoonFunction;
import io.github.persislabs.persistimes.core.astronomy.SunFunction;
import io.github.persislabs.persistimes.core.math.MathFunction;
import io.github.persislabs.persistimes.model.awalbulan.PetaVisibilitasHilalResult;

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
 * Port {@code PetaVisibilitasService} (persis_times/lib/src/service/peta_visibilitas_service.dart). Parameter
 * visibilitas hilal per titik koordinat (Odeh, Yallop, SAAO, Maunder, Bruin, MABIMS, Turki/KHGT).
 */
public class PetaVisibilitasService {
    // Objek astronomi dibuat sekali, dipakai ulang
    private final MoonFunction mo = new MoonFunction();
    private final SunFunction sn = new SunFunction();
    private final DynamicalTime dt = new DynamicalTime();
    private final MathFunction mf = new MathFunction();

    /** Hasil {@link #preHitung} (Dart: record {@code ({double jdIjtimak, double deltaT})}). */
    public record PreHitungResult(double jdIjtimak, double deltaT) {
    }

    /** Pre-hitung JD ijtimak &amp; ΔT — panggil SEKALI sebelum loop peta, lalu teruskan ke {@link #hitung}. */
    public PreHitungResult preHitung(int blnH, int thnH) {
        double jd1 = mo.geocentricConjunction(blnH, thnH, 0.0, "Ijtima");
        double dT = dt.deltaT(Math.floor(jd1) + 0.5);
        double jd2 = mo.geocentricConjunction(blnH, thnH, dT, "Ijtima");
        return new PreHitungResult(jd2, dT);
    }

    /** {@link #hitung(int, int, double, double, double, int, Double, Double)} tanpa jdIjtimak/deltaT. */
    public PetaVisibilitasHilalResult hitung(int blnH, int thnH, double gLon, double gLat, double tmZn, int tbhHari) {
        return hitung(blnH, thnH, gLon, gLat, tmZn, tbhHari, null, null);
    }

    /**
     * Hitung satu titik koordinat. {@code jdIjtimak} &amp; {@code deltaT} opsional ({@code null}) — bila salah satunya
     * tidak diisi, keduanya dihitung otomatis.
     */
    public PetaVisibilitasHilalResult hitung(int blnH, int thnH, double gLon, double gLat, double tmZn, int tbhHari,
            Double jdIjtimak, Double deltaT) {
        // Gunakan nilai yang dipass, atau hitung sendiri jika null
        double geojdIjtimak2;
        double dT;

        if (jdIjtimak != null && deltaT != null) {
            // Pakai nilai yang sudah dihitung di luar → hemat 2 panggilan berat
            geojdIjtimak2 = jdIjtimak;
            dT = deltaT;
        } else {
            // Hitung sendiri (perilaku lama, backward-compatible)
            double jd1 = mo.geocentricConjunction(blnH, thnH, 0.0, "Ijtima");
            dT = dt.deltaT(Math.floor(jd1) + 0.5);
            geojdIjtimak2 = mo.geocentricConjunction(blnH, thnH, dT, "Ijtima");
        }

        double sunsetJD = sn.jdGhurubSyams(geojdIjtimak2 + tbhHari, gLat, gLon, 0.0, tmZn);

        double moonGeoAlt = mo.moonGeocentricAltitude(sunsetJD, dT, gLon, gLat);

        double moonTopoAirlessCenter = mo.moonTopocentricAltitude(sunsetJD, dT, gLon, gLat, 0.0, 1010.0, 10.0, "htc");

        double sunTopoAirlessCenter = sn.sunTopocentricAltitude(sunsetJD, dT, gLon, gLat, 0.0, 1010.0, 10.0, "htc");

        double moonTopoObsCenter = mo.moonTopocentricAltitude(sunsetJD, dT, gLon, gLat, 0.0, 1010.0, 10.0, "htoc");

        double elongGeo = mo.moonSunGeocentricElongation(sunsetJD, dT);
        double elongTopo = mo.moonSunTopocentricElongation(sunsetJD, dT, gLon, gLat, 0.0);

        double arcv = moonTopoAirlessCenter + Math.abs(sunTopoAirlessCenter);

        double sd = mo.moonTopocentricSemidiameter(sunsetJD, dT, gLon, gLat, 0.0);
        double crescentWidthDeg = sd * (1 - Math.cos(mf.rad(elongTopo)));
        double crescentWidthArcmin = crescentWidthDeg * 60;

        double moonHP = mo.moonEquatorialHorizontalParallax(sunsetJD, dT);

        double moonAz = mo.moonTopocentricAzimuth(sunsetJD, dT, gLon, gLat, 0.0);
        double sunAz = sn.sunTopocentricAzimuth(sunsetJD, dT, gLon, gLat, 0.0);
        // CATATAN: selisih azimut tidak dinormalisasi ke [0, 180] — sama dengan Dart.
        double daz = Math.abs(moonAz - sunAz);

        // ── Odeh ──────────────────────────────────────────────────────
        double qOdeh = arcv
                - (-0.1018 * Math.pow(crescentWidthArcmin, 3)
                + 0.7319 * Math.pow(crescentWidthArcmin, 2)
                - 6.3226 * crescentWidthArcmin
                + 7.1651);

        // ── Yallop ────────────────────────────────────────────────────
        // CATATAN: W' dihitung dalam satuan derajat (HP dalam derajat), bukan menit busur seperti Yallop asli — sama
        // dengan Dart.
        double wPrime = 0.27245
                * moonHP
                * (1 + Math.sin(mf.rad(moonGeoAlt)) * Math.sin(mf.rad(moonHP)))
                * (1 - Math.cos(mf.rad(elongTopo)));

        double qYallop =
                (arcv - (11.8371 - 6.3226 * wPrime + 0.7319 * Math.pow(wPrime, 2) - 0.1018 * Math.pow(wPrime, 3)))
                        / 10;

        // ── SAAO ──────────────────────────────────────────────────────
        double dalt1 = 6.36 - 0.0928 * daz - 0.0048 * Math.pow(daz, 2);
        double dalt2 = 8.257 - 0.0928 * daz - 0.0048 * Math.pow(daz, 2);
        double moonLowerLimb = moonTopoAirlessCenter - sd;

        String saaoStatus;
        if (moonLowerLimb > dalt2) {
            saaoStatus = "Terlihat dengan mata telanjang";
        } else if (moonLowerLimb >= dalt1) {
            saaoStatus = "Mungkin terlihat dengan alat optik";
        } else {
            saaoStatus = "Tidak terlihat";
        }

        // ── Maunder ───────────────────────────────────────────────────
        double maunderMin = 11 - daz / 20 - Math.pow(daz, 2) / 100;
        boolean maunderVisible = arcv > maunderMin;

        // ── Bruin ─────────────────────────────────────────────────────
        double bruinMin = 12.4023
                - 9.4878 * crescentWidthDeg
                + 3.9512 * Math.pow(crescentWidthDeg, 2)
                - 0.5632 * Math.pow(crescentWidthDeg, 3);
        boolean bruinVisible = arcv > bruinMin;

        // ── IR MABIMS ─────────────────────────────────────────────────
        boolean mabimsVisible = elongGeo >= 6.4 && moonTopoObsCenter >= 3.0;

        // ── Turki/KHGT ────────────────────────────────────────────────
        boolean turkiVisible = elongGeo >= 8.0 && moonGeoAlt >= 5.0;

        // ── Zona ──────────────────────────────────────────────────────
        String zonaOdeh;
        if (qOdeh >= 5.65) {
            zonaOdeh = "A (Mata telanjang)";
        } else if (qOdeh >= 2.0) {
            zonaOdeh = "B (Alat optik, mungkin mata)";
        } else if (qOdeh >= -0.96) {
            zonaOdeh = "C (Alat optik saja)";
        } else {
            zonaOdeh = "D (Tidak terlihat)";
        }

        String zonaYallop;
        if (qYallop > 0.216) {
            zonaYallop = "A (Mudah dilihat)";
        } else if (qYallop > -0.014) {
            zonaYallop = "B (Cuaca cerah)";
        } else if (qYallop > -0.16) {
            zonaYallop = "C (Perlu alat optik)";
        } else if (qYallop > -0.232) {
            zonaYallop = "D (Perlu alat optik)";
        } else if (qYallop > -0.293) {
            zonaYallop = "E (Tidak terlihat)";
        } else {
            zonaYallop = "F (Di bawah limit Danjon)";
        }

        return new PetaVisibilitasHilalResult(
                geojdIjtimak2,
                sunsetJD,
                elongGeo,
                elongTopo,
                arcv,
                daz,
                crescentWidthArcmin,
                moonTopoAirlessCenter,
                moonTopoObsCenter,
                moonGeoAlt,
                moonLowerLimb,
                qOdeh,
                zonaOdeh,
                wPrime,
                qYallop,
                zonaYallop,
                dalt1,
                dalt2,
                saaoStatus,
                maunderMin,
                maunderVisible,
                bruinMin,
                bruinVisible,
                mabimsVisible,
                mabimsVisible
                        ? "Terlihat (Memenuhi kriteria MABIMS)"
                        : "Tidak terlihat (Tidak memenuhi kriteria MABIMS)",
                turkiVisible,
                turkiVisible
                        ? "Terlihat (Memenuhi kriteria Turki/KHGT)"
                        : "Tidak terlihat (Tidak memenuhi kriteria Turki/KHGT)");
    }
}
