package io.github.persislabs.persistimes.service;

import io.github.persislabs.persistimes.core.astronomy.DynamicalTime;
import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.core.astronomy.SunFunction;
import io.github.persislabs.persistimes.model.sun.SunResult;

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
/** Port {@code SunService} (persis_times/lib/src/service/sun_service.dart): ephemeris Matahari. */
public class SunService {
    private final JulianDay julianDay = new JulianDay();
    private final DynamicalTime dynamicalTime = new DynamicalTime();
    private final SunFunction sunData = new SunFunction();

    /** {@link #calculate(int, int, int, int, int, int, double, double, double, double, double, double, Double)}
     * dengan ΔT dihitung dari {@code DynamicalTime.deltaT}. */
    public SunResult calculate(int tglM, int blnM, int thnM, int jam, int menit, int detik, double gLon, double gLat,
            double elev, double tmZn, double temp, double pres) {
        return calculate(tglM, blnM, thnM, jam, menit, detik, gLon, gLat, elev, tmZn, temp, pres, null);
    }

    /**
     * Ephemeris Matahari pada waktu lokal tertentu.
     *
     * @param temp suhu (°C)
     * @param pres tekanan udara (mbar)
     * @param deltaTOverride ΔT (detik) pengganti; bila {@code null} dihitung dari {@code DynamicalTime.deltaT}
     */
    public SunResult calculate(int tglM, int blnM, int thnM, int jam, int menit, int detik, double gLon, double gLat,
            double elev, double tmZn, double temp, double pres, Double deltaTOverride) {
        double jamDes = jam + menit / 60.0 + detik / 3600.0;

        double jd = this.julianDay.kmjd(tglM, blnM, thnM, jamDes, tmZn);
        double dt = deltaTOverride != null ? deltaTOverride : this.dynamicalTime.deltaT(jd);
        SunFunction s = this.sunData;

        // Urutan evaluasi mengikuti TS (equationOfTime terakhir); urutan komponen record mengikuti interface.
        double geoLongitudeTrue = s.sunGeocentricLongitude(jd, dt, "True");
        double geoLongitudeApparent = s.sunGeocentricLongitude(jd, dt, "Appa");
        double geoLatitudeTrue = s.sunGeocentricLatitude(jd, dt);
        // CATATAN: Dart mengisi lintang apparent dengan nilai yang sama dengan lintang true.
        double geoLatitudeApparent = s.sunGeocentricLatitude(jd, dt);
        double geoDistanceKm = s.sunGeocentricDistance(jd, dt, "KM");
        double geoDistanceAu = s.sunGeocentricDistance(jd, dt, "AU");
        double geoDistanceEr = s.sunGeocentricDistance(jd, dt, "ER");
        double geoRightAscensionApparent = s.sunGeocentricRightAscension(jd, dt);
        double geoDeclinationApparent = s.sunGeocentricDeclination(jd, dt);
        double geoGreenwichHourAngleApparent = s.sunGeocentricGreenwichHourAngle(jd, dt);
        double geoLocalHourAngleApparent = s.sunGeocentricLocalHourAngle(jd, dt, gLon);
        double geoAzimuthApparent = s.sunGeocentricAzimuth(jd, dt, gLon, gLat);
        double geoAltitudeApparent = s.sunGeocentricAltitude(jd, dt, gLon, gLat);
        double geoHorizontalParallax = s.sunEquatorialHorizontalParallax(jd, dt);
        double geoSemidiameter = s.sunGeocentricSemidiameter(jd, dt);

        // ── TOPOSENTRIK ──
        double topoLongitudeApparent = s.sunTopocentricLongitude(jd, dt, gLon, gLat, elev);
        double topoLatitudeApparent = s.sunTopocentricLatitude(jd, dt, gLon, gLat, elev);
        double topoRightAscensionApparent = s.sunTopocentricRightAscension(jd, dt, gLon, gLat, elev);
        double topoDeclinationApparent = s.sunTopocentricDeclination(jd, dt, gLon, gLat, elev);
        double topoGreenwichHourAngleApparent = s.sunTopocentricGreenwichHourAngle(jd, dt, gLon, gLat, elev);
        double topoLocalHourAngleApparent = s.sunTopocentricLocalHourAngel(jd, dt, gLon, gLat, elev);
        double topoSemidiameterApparent = s.sunTopocentricSemidiameter(jd, dt, gLon, gLat, elev);
        double topoAzimuthApparent = s.sunTopocentricAzimuth(jd, dt, gLon, gLat, elev);

        // Tanpa atmosfer
        double topoAltitudeUpperAirless = s.sunTopocentricAltitude(jd, dt, gLon, gLat, elev, pres, temp, "htu");
        double topoAltitudeCenterAirless = s.sunTopocentricAltitude(jd, dt, gLon, gLat, elev, pres, temp, "htc");
        double topoAltitudeLowerAirless = s.sunTopocentricAltitude(jd, dt, gLon, gLat, elev, pres, temp, "htl");

        // Apparent
        double topoAltitudeUpperApparent = s.sunTopocentricAltitude(jd, dt, gLon, gLat, elev, pres, temp, "htau");
        double topoAltitudeCenterApparent = s.sunTopocentricAltitude(jd, dt, gLon, gLat, elev, pres, temp, "htac");
        double topoAltitudeLowerApparent = s.sunTopocentricAltitude(jd, dt, gLon, gLat, elev, pres, temp, "htal");

        // Observed
        double topoAltitudeUpperObserved = s.sunTopocentricAltitude(jd, dt, gLon, gLat, elev, pres, temp, "htou");
        double topoAltitudeCenterObserved = s.sunTopocentricAltitude(jd, dt, gLon, gLat, elev, pres, temp, "htoc");
        double topoAltitudeLowerObserved = s.sunTopocentricAltitude(jd, dt, gLon, gLat, elev, pres, temp, "htol");

        double equationOfTime = s.equationOfTime(jd, dt);

        return new SunResult(
                jd,
                dt,
                geoLongitudeTrue,
                geoLongitudeApparent,
                geoLatitudeTrue,
                geoLatitudeApparent,
                geoDistanceKm,
                geoDistanceAu,
                geoDistanceEr,
                geoRightAscensionApparent,
                geoDeclinationApparent,
                geoGreenwichHourAngleApparent,
                geoLocalHourAngleApparent,
                geoAzimuthApparent,
                geoAltitudeApparent,
                geoHorizontalParallax,
                geoSemidiameter,
                equationOfTime,
                topoLongitudeApparent,
                topoLatitudeApparent,
                topoRightAscensionApparent,
                topoDeclinationApparent,
                topoGreenwichHourAngleApparent,
                topoLocalHourAngleApparent,
                topoSemidiameterApparent,
                topoAzimuthApparent,
                topoAltitudeUpperAirless,
                topoAltitudeCenterAirless,
                topoAltitudeLowerAirless,
                topoAltitudeUpperApparent,
                topoAltitudeCenterApparent,
                topoAltitudeLowerApparent,
                topoAltitudeUpperObserved,
                topoAltitudeCenterObserved,
                topoAltitudeLowerObserved);
    }
}
