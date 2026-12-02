package io.github.persislabs.persistimes.extras;

import io.github.persislabs.persistimes.core.astronomy.MoonCalculator;
import io.github.persislabs.persistimes.core.astronomy.MoonFunction;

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
 * Port interface {@code MoonLike} (extras/visibility-engine.ts): kontrak minimum objek Bulan. Dipenuhi
 * {@link MoonCalculator} (Meeus) dan {@link MoonFunction} (ELPMPP02) lewat adaptor {@link #of(MoonCalculator)} /
 * {@link #of(MoonFunction)} (class core tidak diubah).
 */
public interface MoonLike {
    double moonTopocentricAltitude(double jd, double deltaT, double gLon, double gLat, double elev, double pres,
            double temp, String opt);

    double moonGeocentricAltitude(double jd, double deltaT, double gLon, double gLat);

    double moonTopocentricAzimuth(double jd, double deltaT, double gLon, double gLat, double elev);

    double moonSunGeocentricElongation(double jd, double deltaT);

    double moonSunTopocentricElongation(double jd, double deltaT, double gLon, double gLat, double elev);

    double moonTopocentricSemidiameter(double jd, double deltaT, double gLon, double gLat, double elev);

    double topocentricConjunction(int hijriMonth, int hijriYear, double deltaT, double gLon, double gLat,
            double elev, String optR);

    /** Adaptor {@link MoonCalculator}. */
    static MoonLike of(MoonCalculator m) {
        return new MoonLike() {
            @Override
            public double moonTopocentricAltitude(double jd, double deltaT, double gLon, double gLat, double elev,
                    double pres, double temp, String opt) {
                return m.moonTopocentricAltitude(jd, deltaT, gLon, gLat, elev, pres, temp, opt);
            }

            @Override
            public double moonGeocentricAltitude(double jd, double deltaT, double gLon, double gLat) {
                return m.moonGeocentricAltitude(jd, deltaT, gLon, gLat);
            }

            @Override
            public double moonTopocentricAzimuth(double jd, double deltaT, double gLon, double gLat, double elev) {
                return m.moonTopocentricAzimuth(jd, deltaT, gLon, gLat, elev);
            }

            @Override
            public double moonSunGeocentricElongation(double jd, double deltaT) {
                return m.moonSunGeocentricElongation(jd, deltaT);
            }

            @Override
            public double moonSunTopocentricElongation(double jd, double deltaT, double gLon, double gLat,
                    double elev) {
                return m.moonSunTopocentricElongation(jd, deltaT, gLon, gLat, elev);
            }

            @Override
            public double moonTopocentricSemidiameter(double jd, double deltaT, double gLon, double gLat,
                    double elev) {
                return m.moonTopocentricSemidiameter(jd, deltaT, gLon, gLat, elev);
            }

            @Override
            public double topocentricConjunction(int hijriMonth, int hijriYear, double deltaT, double gLon,
                    double gLat, double elev, String optR) {
                return m.topocentricConjunction(hijriMonth, hijriYear, deltaT, gLon, gLat, elev, optR);
            }
        };
    }

    /** Adaptor {@link MoonFunction}. */
    static MoonLike of(MoonFunction m) {
        return new MoonLike() {
            @Override
            public double moonTopocentricAltitude(double jd, double deltaT, double gLon, double gLat, double elev,
                    double pres, double temp, String opt) {
                return m.moonTopocentricAltitude(jd, deltaT, gLon, gLat, elev, pres, temp, opt);
            }

            @Override
            public double moonGeocentricAltitude(double jd, double deltaT, double gLon, double gLat) {
                return m.moonGeocentricAltitude(jd, deltaT, gLon, gLat);
            }

            @Override
            public double moonTopocentricAzimuth(double jd, double deltaT, double gLon, double gLat, double elev) {
                return m.moonTopocentricAzimuth(jd, deltaT, gLon, gLat, elev);
            }

            @Override
            public double moonSunGeocentricElongation(double jd, double deltaT) {
                return m.moonSunGeocentricElongation(jd, deltaT);
            }

            @Override
            public double moonSunTopocentricElongation(double jd, double deltaT, double gLon, double gLat,
                    double elev) {
                return m.moonSunTopocentricElongation(jd, deltaT, gLon, gLat, elev);
            }

            @Override
            public double moonTopocentricSemidiameter(double jd, double deltaT, double gLon, double gLat,
                    double elev) {
                return m.moonTopocentricSemidiameter(jd, deltaT, gLon, gLat, elev);
            }

            @Override
            public double topocentricConjunction(int hijriMonth, int hijriYear, double deltaT, double gLon,
                    double gLat, double elev, String optR) {
                return m.topocentricConjunction(hijriMonth, hijriYear, deltaT, gLon, gLat, elev, optR);
            }
        };
    }
}
