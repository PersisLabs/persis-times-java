package io.github.persislabs.persistimes.service;

import io.github.persislabs.persistimes.core.Dart;
import io.github.persislabs.persistimes.core.astronomy.DynamicalTime;
import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.core.astronomy.MoonDistance;
import io.github.persislabs.persistimes.core.astronomy.MoonFunction;
import io.github.persislabs.persistimes.core.astronomy.MoonLatitude;
import io.github.persislabs.persistimes.core.astronomy.MoonLongitude;
import io.github.persislabs.persistimes.core.astronomy.SunFunction;
import io.github.persislabs.persistimes.core.math.MathFunction;
import io.github.persislabs.persistimes.model.awalbulan.HilalData;
import io.github.persislabs.persistimes.model.awalbulan.HisabAwalBulanResult;
import io.github.persislabs.persistimes.model.moon.MoonDataGeo;
import io.github.persislabs.persistimes.model.moon.MoonDataTopo;
import io.github.persislabs.persistimes.model.sun.SunDataGeo;
import io.github.persislabs.persistimes.model.sun.SunDataTopo;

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
 * Port {@code HisabAwalBulanService} (persis_times/lib/src/service/hisab_awal_bulan_service.dart). Data
 * Matahari/Bulan (geo &amp; topo) saat ghurub setelah ijtimak, serta parameter &amp; kriteria hilal.
 */
public class HisabAwalBulanService {

    /**
     * Hisab awal bulan Hijriah {@code blnH}/{@code thnH} di lokasi pengamat. {@code tbhHari}: tambahan hari dari JD
     * ijtimak sebelum mencari ghurub. {@code optKriteria} tidak dipakai (sama dengan Dart).
     */
    public HisabAwalBulanResult hitung(int blnH, int thnH, double gLon, double gLat, double tmZn, double elev,
            double pres, double temp, int tbhHari, int optKriteria) {
        return hitung(blnH, thnH, gLon, gLat, tmZn, elev, pres, temp, tbhHari, optKriteria, false);
    }

    /**
     * Seperti {@link #hitung(int, int, double, double, double, double, double, double, int, int)}, dengan opsi
     * {@code koreksiTrue}: {@code true} = {@code moonGeo.longitudeTrue}/{@code latitudeTrue} berisi nilai geometris
     * (tanpa nutasi Δψ/aberasi), sesuai Meeus bab 47. {@code false} (bawaan) = identik dengan Dart, yang mengisinya
     * dengan nilai apparent.
     */
    public HisabAwalBulanResult hitung(int blnH, int thnH, double gLon, double gLat, double tmZn, double elev,
            double pres, double temp, int tbhHari, int optKriteria, boolean koreksiTrue) {
        // CATATAN: parameter optKriteria tidak dipakai di Dart (kode awalBulanJD dikomentari).
        MoonFunction mo = new MoonFunction();
        MoonLongitude ml = new MoonLongitude();
        MoonLatitude mb = new MoonLatitude();
        MoonDistance md = new MoonDistance();
        SunFunction sn = new SunFunction();
        DynamicalTime dt = new DynamicalTime();
        JulianDay jd = new JulianDay();
        MathFunction mf = new MathFunction();

        double geojdIjtimak = mo.geocentricConjunction(blnH, thnH, 0.0, "Ijtima");

        double deltaT = dt.deltaT(Math.floor(geojdIjtimak) + 0.5);

        double geojdIjtimak2 = mo.geocentricConjunction(blnH, thnH, deltaT, "Ijtima");

        double topojdIjtimak = mo.topocentricConjunction(blnH, thnH, deltaT, gLon, gLat, elev, "Ijtima");

        // CATATAN: ghurub dicari dari ijtimak tanpa ΔT (geojdIjtimak), bukan geojdIjtimak2 — sama dengan Dart.
        double sunsetJD = sn.jdGhurubSyams(geojdIjtimak + tbhHari, gLat, gLon, elev, tmZn);

        int tglM = Integer.parseInt(jd.jdkm(sunsetJD, tmZn, "TglM"));
        int blnM = Integer.parseInt(jd.jdkm(sunsetJD, tmZn, "BlnM"));
        int thnM = Integer.parseInt(jd.jdkm(sunsetJD, tmZn, "ThnM"));

        double mSet = mo.moonTransitRiseSet(tglM, blnM, thnM, gLon, gLat, elev, tmZn, "SET", 2);

        Double moonsetJD = mSet != 0.0 ? jd.kmjd(tglM, blnM, thnM, 0.0, 0.0) + (mSet - tmZn) / 24.0 : null;

        // Data Matahari Geosentris
        double sunGeocentricLongitudeTrue = sn.sunGeocentricLongitude(sunsetJD, deltaT, "True");
        double sunGeocentricLongitudeApparent = sn.sunGeocentricLongitude(sunsetJD, deltaT, "Appa");
        double sunGeocentricLatitudeTrue = sn.sunGeocentricLatitude(sunsetJD, deltaT);
        double sunGeocentricLatitudeApparent = sn.sunGeocentricLatitude(sunsetJD, deltaT);

        double sunGeocentricRightAscension = sn.sunGeocentricRightAscension(sunsetJD, deltaT);
        double sunGeocentricDeclination = sn.sunGeocentricDeclination(sunsetJD, deltaT);

        double sunGeocentricAzimuth = sn.sunGeocentricAzimuth(sunsetJD, deltaT, gLon, gLat);
        double sunGeocentricAltitude = sn.sunGeocentricAltitude(sunsetJD, deltaT, gLon, gLat);

        double sunGeocentricSemidiameter = sn.sunGeocentricSemidiameter(sunsetJD, deltaT);
        double sunEquatorialHorizontalParallax = sn.sunEquatorialHorizontalParallax(sunsetJD, deltaT);

        double sunGeocentricDistanceAU = sn.sunGeocentricDistance(sunsetJD, deltaT, "AU");
        double sunGeocentricDistanceKM = sn.sunGeocentricDistance(sunsetJD, deltaT, "KM");
        double sunGeocentricDistanceER = sn.sunGeocentricDistance(sunsetJD, deltaT, "ER");

        double greenwichApparentSiderealTime = sn.greenwichApparentSiderialTime(sunsetJD, deltaT);

        double localApparentSiderealTime = sn.localApparentSiderialTime(sunsetJD, deltaT, gLon);

        double sunGeocentricGreenwichHourAngle = sn.sunGeocentricGreenwichHourAngle(sunsetJD, deltaT);
        double sunGeocentricLocalHourAngle = sn.sunGeocentricLocalHourAngle(sunsetJD, deltaT, gLon);

        // Data Matahari Toposentris
        double sunTopocentricLongitudeApparent = sn.sunTopocentricLongitude(sunsetJD, deltaT, gLon, gLat, elev);
        double sunTopocentricLatitudeTrue = sn.sunTopocentricLatitude(sunsetJD, deltaT, gLon, gLat, elev);

        double sunTopocentricRightAscension = sn.sunTopocentricRightAscension(sunsetJD, deltaT, gLon, gLat, elev);
        double sunTopocentricDeclination = sn.sunTopocentricDeclination(sunsetJD, deltaT, gLon, gLat, elev);

        double sunTopocentricAzimuth = sn.sunTopocentricAzimuth(sunsetJD, deltaT, gLon, gLat, elev);

        double sunTopocentricAltitudeAirlessUpper =
                sn.sunTopocentricAltitude(sunsetJD, deltaT, gLon, gLat, elev, pres, temp, "htu");
        double sunTopocentricAltitudeAirlessCenter =
                sn.sunTopocentricAltitude(sunsetJD, deltaT, gLon, gLat, elev, pres, temp, "htc");
        double sunTopocentricAltitudeAirlessLower =
                sn.sunTopocentricAltitude(sunsetJD, deltaT, gLon, gLat, elev, pres, temp, "htl");
        double sunTopocentricAltitudeApparentsUpper =
                sn.sunTopocentricAltitude(sunsetJD, deltaT, gLon, gLat, elev, pres, temp, "htau");
        double sunTopocentricAltitudeApparentCenter =
                sn.sunTopocentricAltitude(sunsetJD, deltaT, gLon, gLat, elev, pres, temp, "htac");
        double sunTopocentricAltitudeApparentLower =
                sn.sunTopocentricAltitude(sunsetJD, deltaT, gLon, gLat, elev, pres, temp, "htal");
        double sunTopocentricAltitudeObserveredUpper =
                sn.sunTopocentricAltitude(sunsetJD, deltaT, gLon, gLat, elev, pres, temp, "htou");
        double sunTopocentricAltitudeObserveredCenter =
                sn.sunTopocentricAltitude(sunsetJD, deltaT, gLon, gLat, elev, pres, temp, "htoc");
        double sunTopocentricAltitudeObserveredLower =
                sn.sunTopocentricAltitude(sunsetJD, deltaT, gLon, gLat, elev, pres, temp, "htol");

        double sunTopocentricSemidiameter = sn.sunTopocentricSemidiameter(sunsetJD, deltaT, gLon, gLat, elev);

        double sunTopocentricGreenwichHourAngle =
                sn.sunTopocentricGreenwichHourAngle(sunsetJD, deltaT, gLon, gLat, elev);
        double sunTopocentricLocalHourAngle = sn.sunTopocentricLocalHourAngel(sunsetJD, deltaT, gLon, gLat, elev);

        // Data Bulan Geosentris
        // CATATAN: opsi "true"/"apparent" (huruf kecil) tidak cocok dengan "True"/"Appa" di MoonLongitude/MoonLatitude,
        // sehingga longitudeTrue & latitudeTrue sebenarnya bernilai apparent (cabang default) — sama dengan Dart.
        // Opsi koreksiTrue memakai "True" agar nilainya geometris.
        String optTrue = koreksiTrue ? "True" : "true";
        double moonGeocentricLongitudeTrue = ml.moonGeocentricLongitude(sunsetJD, deltaT, optTrue);
        double moonGeocentricLongitudeApparent = ml.moonGeocentricLongitude(sunsetJD, deltaT, "apparent");
        double moonGeocentricLatitudeTrue = mb.moonGeocentricLatitude(sunsetJD, deltaT, optTrue);
        double moonGeocentricLatitudeApparent = mb.moonGeocentricLatitude(sunsetJD, deltaT, "apparent");

        double moonGeocentricRightAscension = mo.moonGeocentricRightAscension(sunsetJD, deltaT);
        double moonGeocentricDeclination = mo.moonGeocentricDeclination(sunsetJD, deltaT);

        double moonGeocentricGreenwichHourAngle = mo.moonGeocentricGreenwichHourAngle(sunsetJD, deltaT);

        double moonGeocentricLocalHourAngle = mo.moonGeocentricLocalHourAngel(sunsetJD, deltaT, gLon);

        double moonGeocentricAzimuth = mo.moonGeocentricAzimuth(sunsetJD, deltaT, gLon, gLat);
        double moonGeocentricAltitude = mo.moonGeocentricAltitude(sunsetJD, deltaT, gLon, gLat);

        double moonGeocentricDistanceAU = md.moonGeocentricDistance(sunsetJD, deltaT, "AU");
        double moonGeocentricDistanceKM = md.moonGeocentricDistance(sunsetJD, deltaT, "KM");
        double moonGeocentricDistanceER = md.moonGeocentricDistance(sunsetJD, deltaT, "ER");

        double moonGeocentricSemidiameter = mo.moonGeocentricSemidiameter(sunsetJD, deltaT);
        double moonEquatorialHorizontalParallax = mo.moonEquatorialHorizontalParallax(sunsetJD, deltaT);

        double moonGeocentricPhaseAngle = mo.moonGeocentricPhaseAngle(sunsetJD, deltaT);
        double moonGeocentricDiskIlluminatedFraction = mo.moonGeocentricDiskIlluminatedFraction(sunsetJD, deltaT);

        double moonGeocentricBrightLimbAngle = mo.moonGeocentricBrightLimbAngle(sunsetJD, deltaT);

        // Data Bulan Toposentris
        double moonTopocentricLongitudeApparent = mo.moonTopocentricLongitude(sunsetJD, deltaT, gLon, gLat, elev);
        double moonTopocentricLatitudeApparent = mo.moonTopocentricLatitude(sunsetJD, deltaT, gLon, gLat, elev);

        double moonTopocentricRightAscension = mo.moonTopocentricRightAscension(sunsetJD, deltaT, gLon, gLat, elev);

        double moonTopocentricDeclination = mo.moonTopocentricDeclination(sunsetJD, deltaT, gLon, gLat, elev);

        double moonTopocentricGreenwichHourAngle =
                mo.moonTopocentricGreenwichHourAngle(sunsetJD, deltaT, gLon, gLat, elev);

        double moonTopocentricLocalHourAngle = mo.moonTopocentricLocalHourAngel(sunsetJD, deltaT, gLon, gLat, elev);

        double moonTopocentricSemidiameter = mo.moonTopocentricSemidiameter(sunsetJD, deltaT, gLon, gLat, elev);

        double moonTopocentricPhaseAngle = mo.moonTopocentricPhaseAngle(sunsetJD, deltaT, gLon, gLat, elev);
        double moonTopocentricDiskIlluminatedFraction =
                mo.moonTopocentricDiskIlluminatedFraction(sunsetJD, deltaT, gLon, gLat, elev);
        double moonTopocentricBrightLimbAngle =
                mo.moonTopocentricBrightLimbAngle(sunsetJD, deltaT, gLon, gLat, elev);

        double moonTopocentricAzimuth = mo.moonTopocentricAzimuth(sunsetJD, deltaT, gLon, gLat, elev);

        double moonTopocentricAltitudeAirlessUpper =
                mo.moonTopocentricAltitude(sunsetJD, deltaT, gLon, gLat, elev, pres, temp, "htu");
        double moonTopocentricAltitudeAirlessCenter =
                mo.moonTopocentricAltitude(sunsetJD, deltaT, gLon, gLat, elev, pres, temp, "htc");
        double moonTopocentricAltitudeAirlessLower =
                mo.moonTopocentricAltitude(sunsetJD, deltaT, gLon, gLat, elev, pres, temp, "htl");
        double moonTopocentricAltitudeApparentsUpper =
                mo.moonTopocentricAltitude(sunsetJD, deltaT, gLon, gLat, elev, pres, temp, "htau");
        double moonTopocentricAltitudeApparentCenter =
                mo.moonTopocentricAltitude(sunsetJD, deltaT, gLon, gLat, elev, pres, temp, "htac");
        double moonTopocentricAltitudeApparentLower =
                mo.moonTopocentricAltitude(sunsetJD, deltaT, gLon, gLat, elev, pres, temp, "htal");
        double moonTopocentricAltitudeObserveredUpper =
                mo.moonTopocentricAltitude(sunsetJD, deltaT, gLon, gLat, elev, pres, temp, "htou");
        double moonTopocentricAltitudeObserveredCenter =
                mo.moonTopocentricAltitude(sunsetJD, deltaT, gLon, gLat, elev, pres, temp, "htoc");
        double moonTopocentricAltitudeObserveredLower =
                mo.moonTopocentricAltitude(sunsetJD, deltaT, gLon, gLat, elev, pres, temp, "htol");

        double elongGeo = mo.moonSunGeocentricElongation(sunsetJD, deltaT);

        double elongTopo = mo.moonSunTopocentricElongation(sunsetJD, deltaT, gLon, gLat, elev);

        double relAltGeo = moonGeocentricAltitude + Math.abs(sunGeocentricAltitude);

        double relAltTopo = moonTopocentricAltitudeAirlessCenter + Math.abs(sunTopocentricAltitudeAirlessCenter);

        double crescentGeo = mo.moonGeocentricSemidiameter(sunsetJD, deltaT) * (1 - Math.cos(mf.rad(elongGeo)));

        double crescentTopo = mo.moonTopocentricSemidiameter(sunsetJD, deltaT, gLon, gLat, elev)
                * (1 - Math.cos(mf.rad(elongTopo)));

        double qOdeh = relAltTopo
                - (-0.1018 * Math.pow(crescentTopo * 60, 3)
                + 0.7319 * Math.pow(crescentTopo * 60, 2)
                - 6.3226 * (crescentTopo * 60)
                + 7.1651);

        Double bestTime = null;

        if (moonsetJD != null) {
            bestTime = Dart.parseFloat(jd.jdkm(sunsetJD, tmZn, "JAMDES"))
                    + (4.0 / 9) * ((moonsetJD - sunsetJD) * 24.0);
        }

        // ===================
        // KRITERIA
        // ===================

        double imkanMabimsStatus = moonTopocentricAltitudeObserveredCenter >= 3.0 && elongGeo >= 6.4 ? 1.0 : 2.0;

        double imkanTurkiStatus = moonGeocentricAltitude >= 5.0 && elongGeo >= 8 ? 1.0 : 2.0;

        double wujudHilalStatus = moonTopocentricAltitudeObserveredUpper > 0.0 ? 1.0 : 2.0;

        SunDataGeo sunGeo = new SunDataGeo(
                sunGeocentricLongitudeTrue,
                sunGeocentricLongitudeApparent,
                sunGeocentricLatitudeTrue,
                sunGeocentricLatitudeApparent,
                sunGeocentricRightAscension,
                sunGeocentricDeclination,
                greenwichApparentSiderealTime,
                localApparentSiderealTime,
                sunGeocentricGreenwichHourAngle,
                sunGeocentricLocalHourAngle,
                sunGeocentricAzimuth,
                sunGeocentricAltitude,
                sunGeocentricDistanceAU,
                sunGeocentricDistanceKM,
                sunGeocentricDistanceER,
                sunGeocentricSemidiameter,
                sunEquatorialHorizontalParallax);

        SunDataTopo sunTopo = new SunDataTopo(
                sunTopocentricLongitudeApparent,
                sunTopocentricLatitudeTrue,
                sunTopocentricRightAscension,
                sunTopocentricDeclination,
                sunTopocentricAzimuth,
                sunTopocentricAltitudeAirlessUpper,
                sunTopocentricAltitudeAirlessCenter,
                sunTopocentricAltitudeAirlessLower,
                sunTopocentricAltitudeApparentsUpper,
                sunTopocentricAltitudeApparentCenter,
                sunTopocentricAltitudeApparentLower,
                sunTopocentricAltitudeObserveredUpper,
                sunTopocentricAltitudeObserveredCenter,
                sunTopocentricAltitudeObserveredLower,
                sunTopocentricSemidiameter,
                sunTopocentricGreenwichHourAngle,
                sunTopocentricLocalHourAngle);

        MoonDataGeo moonGeo = new MoonDataGeo(
                moonGeocentricLongitudeTrue,
                moonGeocentricLongitudeApparent,
                moonGeocentricLatitudeTrue,
                moonGeocentricLatitudeApparent,
                moonGeocentricRightAscension,
                moonGeocentricDeclination,
                moonGeocentricDistanceAU,
                moonGeocentricDistanceKM,
                moonGeocentricDistanceER,
                moonGeocentricGreenwichHourAngle,
                moonGeocentricLocalHourAngle,
                moonEquatorialHorizontalParallax,
                moonGeocentricSemidiameter,
                moonGeocentricAzimuth,
                moonGeocentricAltitude,
                moonGeocentricPhaseAngle,
                moonGeocentricDiskIlluminatedFraction,
                moonGeocentricBrightLimbAngle);

        MoonDataTopo moonTopo = new MoonDataTopo(
                moonTopocentricLongitudeApparent,
                moonTopocentricLatitudeApparent,
                moonTopocentricRightAscension,
                moonTopocentricDeclination,
                moonTopocentricGreenwichHourAngle,
                moonTopocentricLocalHourAngle,
                // CATATAN: memakai paralaks horizontal geosentrik — sama dengan Dart.
                moonEquatorialHorizontalParallax,
                moonTopocentricSemidiameter,
                moonTopocentricAzimuth,
                moonTopocentricAltitudeAirlessUpper,
                moonTopocentricAltitudeAirlessCenter,
                moonTopocentricAltitudeAirlessLower,
                moonTopocentricAltitudeApparentsUpper,
                moonTopocentricAltitudeApparentCenter,
                moonTopocentricAltitudeApparentLower,
                moonTopocentricAltitudeObserveredUpper,
                moonTopocentricAltitudeObserveredCenter,
                moonTopocentricAltitudeObserveredLower,
                moonTopocentricPhaseAngle,
                moonTopocentricDiskIlluminatedFraction,
                moonTopocentricBrightLimbAngle);

        HilalData hilal = new HilalData(
                elongGeo,
                elongTopo,
                crescentGeo,
                crescentTopo,
                relAltGeo,
                relAltTopo,
                qOdeh,
                bestTime,
                imkanMabimsStatus,
                imkanTurkiStatus,
                wujudHilalStatus);

        return new HisabAwalBulanResult(
                sunsetJD,
                deltaT,
                geojdIjtimak2,
                topojdIjtimak,
                sunsetJD,
                moonsetJD,
                imkanMabimsStatus,
                imkanTurkiStatus,
                wujudHilalStatus,
                sunGeo,
                sunTopo,
                moonGeo,
                moonTopo,
                hilal);
    }
}
