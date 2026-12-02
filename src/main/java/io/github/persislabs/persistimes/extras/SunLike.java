package io.github.persislabs.persistimes.extras;

import io.github.persislabs.persistimes.core.astronomy.SunCalculator;
import io.github.persislabs.persistimes.core.astronomy.SunFunction;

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
 * Port interface {@code SunLike} (extras/visibility-engine.ts): kontrak minimum objek Matahari. Dipenuhi
 * {@link SunCalculator} (Meeus) dan {@link SunFunction} (VSOP87) lewat adaptor {@link #of(SunCalculator)} /
 * {@link #of(SunFunction)} (class core tidak diubah).
 */
public interface SunLike {
    double sunGeocentricDeclination(double jd, double deltaT);

    double sunGeocentricSemidiameter(double jd, double deltaT);

    double equationOfTime(double jd, double deltaT);

    double sunGeocentricAltitude(double jd, double deltaT, double gLon, double gLat);

    double sunTopocentricAzimuth(double jd, double deltaT, double gLon, double gLat, double elev);

    double sunTopocentricAltitude(double jd, double deltaT, double gLon, double gLat, double elev, double pres,
            double temp, String opt);

    /** Adaptor {@link SunCalculator} (Meeus). */
    static SunLike of(SunCalculator s) {
        return new SunLike() {
            @Override
            public double sunGeocentricDeclination(double jd, double deltaT) {
                return s.sunGeocentricDeclination(jd, deltaT);
            }

            @Override
            public double sunGeocentricSemidiameter(double jd, double deltaT) {
                return s.sunGeocentricSemidiameter(jd, deltaT);
            }

            @Override
            public double equationOfTime(double jd, double deltaT) {
                return s.equationOfTime(jd, deltaT);
            }

            @Override
            public double sunGeocentricAltitude(double jd, double deltaT, double gLon, double gLat) {
                return s.sunGeocentricAltitude(jd, deltaT, gLon, gLat);
            }

            @Override
            public double sunTopocentricAzimuth(double jd, double deltaT, double gLon, double gLat, double elev) {
                return s.sunTopocentricAzimuth(jd, deltaT, gLon, gLat, elev);
            }

            @Override
            public double sunTopocentricAltitude(double jd, double deltaT, double gLon, double gLat, double elev,
                    double pres, double temp, String opt) {
                return s.sunTopocentricAltitude(jd, deltaT, gLon, gLat, elev, pres, temp, opt);
            }
        };
    }

    /** Adaptor {@link SunFunction} (VSOP87). */
    static SunLike of(SunFunction s) {
        return new SunLike() {
            @Override
            public double sunGeocentricDeclination(double jd, double deltaT) {
                return s.sunGeocentricDeclination(jd, deltaT);
            }

            @Override
            public double sunGeocentricSemidiameter(double jd, double deltaT) {
                return s.sunGeocentricSemidiameter(jd, deltaT);
            }

            @Override
            public double equationOfTime(double jd, double deltaT) {
                return s.equationOfTime(jd, deltaT);
            }

            @Override
            public double sunGeocentricAltitude(double jd, double deltaT, double gLon, double gLat) {
                return s.sunGeocentricAltitude(jd, deltaT, gLon, gLat);
            }

            @Override
            public double sunTopocentricAzimuth(double jd, double deltaT, double gLon, double gLat, double elev) {
                return s.sunTopocentricAzimuth(jd, deltaT, gLon, gLat, elev);
            }

            @Override
            public double sunTopocentricAltitude(double jd, double deltaT, double gLon, double gLat, double elev,
                    double pres, double temp, String opt) {
                return s.sunTopocentricAltitude(jd, deltaT, gLon, gLat, elev, pres, temp, opt);
            }
        };
    }
}
