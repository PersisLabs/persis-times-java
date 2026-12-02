package io.github.persislabs.persistimes.service;

import io.github.persislabs.persistimes.core.astronomy.DynamicalTime;
import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.core.astronomy.MoonDistance;
import io.github.persislabs.persistimes.core.astronomy.MoonFunction;
import io.github.persislabs.persistimes.core.astronomy.MoonLatitude;
import io.github.persislabs.persistimes.core.astronomy.MoonLongitude;
import io.github.persislabs.persistimes.model.moon.MoonResult;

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
/** Port {@code MoonService} (persis_times/lib/src/service/moon_service.dart): ephemeris Bulan. */
public class MoonService {
    private final JulianDay julianDay = new JulianDay();
    private final DynamicalTime dynamicalTime = new DynamicalTime();
    private final MoonLongitude moonLon = new MoonLongitude();
    private final MoonLatitude moonLat = new MoonLatitude();
    private final MoonDistance moonDis = new MoonDistance();
    private final MoonFunction moonData = new MoonFunction();

    /** {@link #calculate(int, int, int, int, int, int, double, double, double, double, double, double, Double)}
     * dengan ΔT dihitung dari {@code DynamicalTime.deltaT}. */
    public MoonResult calculate(int tglM, int blnM, int thnM, int jam, int menit, int detik, double gLon, double gLat,
            double elev, double tmZn, double temp, double pres) {
        return calculate(tglM, blnM, thnM, jam, menit, detik, gLon, gLat, elev, tmZn, temp, pres, null);
    }

    /**
     * Ephemeris Bulan pada waktu lokal tertentu.
     *
     * @param temp suhu (°C)
     * @param pres tekanan udara (mbar)
     * @param deltaTOverride ΔT (detik) pengganti; bila {@code null} dihitung dari {@code DynamicalTime.deltaT}
     */
    public MoonResult calculate(int tglM, int blnM, int thnM, int jam, int menit, int detik, double gLon, double gLat,
            double elev, double tmZn, double temp, double pres, Double deltaTOverride) {
        double jamDes = jam + menit / 60.0 + detik / 3600.0;

        double jd = this.julianDay.kmjd(tglM, blnM, thnM, jamDes, tmZn);
        double dt = deltaTOverride != null ? deltaTOverride : this.dynamicalTime.deltaT(jd);
        MoonFunction m = this.moonData;

        double moonSet = m.moonTransitRiseSet(tglM, blnM, thnM, gLon, gLat, elev, tmZn, "SET", 2);
        double moonRise = m.moonTransitRiseSet(tglM, blnM, thnM, gLon, gLat, elev, tmZn, "RISE", 2);
        double moonTransit = m.moonTransitRiseSet(tglM, blnM, thnM, gLon, gLat, elev, tmZn, "TRANSIT", 2);

        Double moonRiseJD = moonRise != 0.0
                ? Double.valueOf(this.julianDay.kmjd(tglM, blnM, thnM, 0.0, 0.0) + (moonRise - tmZn) / 24.0) : null;

        Double moonTransitJD = moonTransit != 0.0
                ? Double.valueOf(this.julianDay.kmjd(tglM, blnM, thnM, 0.0, 0.0) + (moonTransit - tmZn) / 24.0) : null;

        Double moonSetJD = moonSet != 0.0
                ? Double.valueOf(this.julianDay.kmjd(tglM, blnM, thnM, 0.0, 0.0) + (moonSet - tmZn) / 24.0) : null;

        return new MoonResult(
                jd,
                dt,

                // ── GEOSENTRIK ──
                this.moonLon.moonGeocentricLongitude(jd, dt, "True"),
                this.moonLon.moonGeocentricLongitude(jd, dt, "Appa"),
                this.moonLat.moonGeocentricLatitude(jd, dt, "True"),
                this.moonLat.moonGeocentricLatitude(jd, dt, "Appa"),
                this.moonDis.moonGeocentricDistance(jd, dt, "KM"),
                this.moonDis.moonGeocentricDistance(jd, dt, "AU"),
                this.moonDis.moonGeocentricDistance(jd, dt, "ER"),
                m.moonGeocentricRightAscension(jd, dt),
                m.moonGeocentricDeclination(jd, dt),
                m.moonGeocentricGreenwichHourAngle(jd, dt),
                m.moonGeocentricLocalHourAngel(jd, dt, gLon),
                m.moonGeocentricAzimuth(jd, dt, gLon, gLat),
                m.moonGeocentricAltitude(jd, dt, gLon, gLat),
                m.moonEquatorialHorizontalParallax(jd, dt),
                m.moonGeocentricSemidiameter(jd, dt),
                m.moonGeocentricPhaseAngle(jd, dt),
                m.moonGeocentricDiskIlluminatedFraction(jd, dt),
                m.moonGeocentricBrightLimbAngle(jd, dt),
                m.moonSunGeocentricElongation(jd, dt),

                // ── TOPOSENTRIK ──
                m.moonTopocentricLongitude(jd, dt, gLon, gLat, elev),
                m.moonTopocentricLatitude(jd, dt, gLon, gLat, elev),
                m.moonTopocentricRightAscension(jd, dt, gLon, gLat, elev),
                m.moonTopocentricDeclination(jd, dt, gLon, gLat, elev),
                m.moonTopocentricGreenwichHourAngle(jd, dt, gLon, gLat, elev),
                m.moonTopocentricLocalHourAngel(jd, dt, gLon, gLat, elev),
                m.moonTopocentricSemidiameter(jd, dt, gLon, gLat, elev),
                m.moonTopocentricPhaseAngle(jd, dt, gLon, gLat, elev),
                m.moonTopocentricDiskIlluminatedFraction(jd, dt, gLon, gLat, elev),
                m.moonTopocentricBrightLimbAngle(jd, dt, gLon, gLat, elev),
                m.moonTopocentricAzimuth(jd, dt, gLon, gLat, elev),

                // Tanpa atmosfer
                m.moonTopocentricAltitude(jd, dt, gLon, gLat, elev, pres, temp, "htu"),
                m.moonTopocentricAltitude(jd, dt, gLon, gLat, elev, pres, temp, "htc"),
                m.moonTopocentricAltitude(jd, dt, gLon, gLat, elev, pres, temp, "htl"),

                // Apparent
                m.moonTopocentricAltitude(jd, dt, gLon, gLat, elev, pres, temp, "htau"),
                m.moonTopocentricAltitude(jd, dt, gLon, gLat, elev, pres, temp, "htac"),
                m.moonTopocentricAltitude(jd, dt, gLon, gLat, elev, pres, temp, "htal"),

                // Observed
                m.moonTopocentricAltitude(jd, dt, gLon, gLat, elev, pres, temp, "htou"),
                m.moonTopocentricAltitude(jd, dt, gLon, gLat, elev, pres, temp, "htoc"),
                m.moonTopocentricAltitude(jd, dt, gLon, gLat, elev, pres, temp, "htol"),

                m.moonSunTopocentricElongation(jd, dt, gLon, gLat, elev),

                moonRiseJD,
                moonTransitJD,
                moonSetJD);
    }
}
