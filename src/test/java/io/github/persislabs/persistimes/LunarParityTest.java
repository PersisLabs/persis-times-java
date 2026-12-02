package io.github.persislabs.persistimes;

import io.github.persislabs.persistimes.core.astronomy.TimeScale;
import io.github.persislabs.persistimes.model.helpereclipse.EclipseEphemerisBody;
import io.github.persislabs.persistimes.model.lunareclipse.LunarBesselianResult;
import io.github.persislabs.persistimes.model.lunareclipse.LunarEclipseGlobalResult;
import io.github.persislabs.persistimes.model.lunareclipse.LunarEclipseGlobalSummary;
import io.github.persislabs.persistimes.model.lunareclipse.LunarEclipseLocalResult;
import io.github.persislabs.persistimes.model.lunareclipse.LunarEclipseLocalSummary;
import io.github.persislabs.persistimes.service.LunarEclipseService;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.junit.jupiter.api.Test;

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
 * Paritas {@link LunarEclipseService} dengan Dart (fixture {@code lunar}). Serialisasi eksplisit, cermin dari
 * test/lunar.test.ts (dan generator/bin/gen_lunar.dart di repo persis-times-fixtures).
 */
class LunarParityTest extends ParityTestBase {

    private static Map<String, Object> serBody(EclipseEphemerisBody b) {
        if (b == null) {
            return null;
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("ra", b.ra());
        m.put("dec", b.dec());
        m.put("sd", b.sd());
        m.put("hp", b.hp());
        return m;
    }

    private static Map<String, Object> serBessel(LunarBesselianResult b) {
        if (b == null) {
            return null;
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("jde", b.jde);
        m.put("deltaT", b.deltaT);
        m.put("t0", b.t0);
        m.put("x", b.x);
        m.put("y", b.y);
        m.put("d", b.d);
        m.put("f1", b.f1);
        m.put("f2", b.f2);
        m.put("sm", b.sm);
        m.put("mu", b.mu);
        m.put("hp", b.hp);
        m.put("dm", b.dm);
        m.put("isValid", b.isValid());
        return m;
    }

    /** Kunci angka {@code NUM_GLOBAL} (urutan sama dengan TS). */
    private static void putGlobalNums(Map<String, Object> m, Double p1, Double u1, Double u2, Double mx, Double u3,
            Double u4, Double p4, Double durP, Double durU, Double durT, Double magP, Double magU, Double radP,
            Double radU) {
        m.put("p1", p1);
        m.put("u1", u1);
        m.put("u2", u2);
        m.put("mx", mx);
        m.put("u3", u3);
        m.put("u4", u4);
        m.put("p4", p4);
        m.put("durasiPenumbral", durP);
        m.put("durasiUmbral", durU);
        m.put("durasiTotal", durT);
        m.put("magnitudePenumbral", magP);
        m.put("magnitudeUmbral", magU);
        m.put("radiusPenumbral", radP);
        m.put("radiusUmbral", radU);
    }

    /** Sisa kunci {@code NUM_LOCAL} setelah {@code NUM_GLOBAL}. */
    private static void putLocalNums(Map<String, Object> m, Double[] azm, Double[] alt, Double deltaT) {
        String[] suffix = {"P1", "U1", "U2", "Mx", "U3", "U4", "P4"};
        for (int i = 0; i < suffix.length; i++) {
            m.put("azm" + suffix[i], azm[i]);
        }
        for (int i = 0; i < suffix.length; i++) {
            m.put("alt" + suffix[i], alt[i]);
        }
        m.put("deltaT", deltaT);
    }

    private static Map<String, Object> serGlobal(LunarEclipseGlobalResult r) {
        if (r == null) {
            return null;
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("isValid", r.isValid());
        putGlobalNums(m, r.p1(), r.u1(), r.u2(), r.mx(), r.u3(), r.u4(), r.p4(), r.durasiPenumbral(),
                r.durasiUmbral(), r.durasiTotal(), r.magnitudePenumbral(), r.magnitudeUmbral(), r.radiusPenumbral(),
                r.radiusUmbral());
        m.put("besselian", serBessel(r.besselian()));
        m.put("sun", serBody(r.sun()));
        m.put("moon", serBody(r.moon()));
        m.put("jenis", r.jenis());
        return m;
    }

    private static Map<String, Object> serLocal(LunarEclipseLocalResult r) {
        if (r == null) {
            return null;
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("isValid", r.isValid());
        m.put("ada", r.ada());
        putGlobalNums(m, r.p1(), r.u1(), r.u2(), r.mx(), r.u3(), r.u4(), r.p4(), r.durasiPenumbral(),
                r.durasiUmbral(), r.durasiTotal(), r.magnitudePenumbral(), r.magnitudeUmbral(), r.radiusPenumbral(),
                r.radiusUmbral());
        putLocalNums(m,
                new Double[] {r.azmP1(), r.azmU1(), r.azmU2(), r.azmMx(), r.azmU3(), r.azmU4(), r.azmP4()},
                new Double[] {r.altP1(), r.altU1(), r.altU2(), r.altMx(), r.altU3(), r.altU4(), r.altP4()},
                r.deltaT());
        Map<String, Object> bessel = new LinkedHashMap<>();
        bessel.put("jde", r.besselian() == null ? null : r.besselian().jde);
        m.put("besselian", bessel);
        m.put("sun", serBody(r.sun()));
        m.put("moon", serBody(r.moon()));
        m.put("jenis", r.jenis());
        return m;
    }

    private static Map<String, Object> serGlobalSummary(LunarEclipseGlobalSummary r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("tahunHijri", r.tahunHijri());
        m.put("bulanHijri", r.bulanHijri());
        m.put("p1", r.p1());
        m.put("u1", r.u1());
        m.put("u2", r.u2());
        m.put("mx", r.mx());
        m.put("u3", r.u3());
        m.put("u4", r.u4());
        m.put("p4", r.p4());
        m.put("durasiPenumbral", r.durasiPenumbral());
        m.put("durasiUmbral", r.durasiUmbral());
        m.put("durasiTotal", r.durasiTotal());
        m.put("besselian", serBessel(r.besselian()));
        m.put("sun", serBody(r.sun()));
        m.put("moon", serBody(r.moon()));
        m.put("jenis", r.jenis());
        return m;
    }

    private static Map<String, Object> serLocalSummary(LunarEclipseLocalSummary r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("tahunHijri", r.tahunHijri());
        m.put("bulanHijri", r.bulanHijri());
        putGlobalNums(m, r.p1(), r.u1(), r.u2(), r.mx(), r.u3(), r.u4(), r.p4(), r.durasiPenumbral(),
                r.durasiUmbral(), r.durasiTotal(), r.magnitudePenumbral(), r.magnitudeUmbral(), r.radiusPenumbral(),
                r.radiusUmbral());
        putLocalNums(m,
                new Double[] {r.azmP1(), r.azmU1(), r.azmU2(), r.azmMx(), r.azmU3(), r.azmU4(), r.azmP4()},
                new Double[] {r.altP1(), r.altU1(), r.altU2(), r.altMx(), r.altU3(), r.altU4(), r.altP4()},
                r.deltaT());
        m.put("besselianJde", r.besselian() == null ? null : r.besselian().jde);
        m.put("sunData", serBody(r.sunData()));
        m.put("moonData", serBody(r.moonData()));
        m.put("jenis", r.jenis());
        return m;
    }

    private static <T> List<Object> mapList(List<T> l, Function<T, Object> f) {
        List<Object> out = new ArrayList<>();
        for (T x : l) {
            out.add(f.apply(x));
        }
        return out;
    }

    private static int i(Map<String, Object> o, String k) {
        return (int) toDouble(o.get(k));
    }

    private static double d(Map<String, Object> o, String k) {
        return toDouble(o.get(k));
    }

    private static TimeScale timeScale(Object v) {
        for (TimeScale ts : TimeScale.values()) {
            if (ts.value().equals(v)) {
                return ts;
            }
        }
        throw new IllegalArgumentException("timeScale tidak dikenal: " + v);
    }

    @Test
    void lunar() {
        LunarEclipseService svc = new LunarEclipseService();
        runParity("lunar", (fn, a) -> switch (fn) {
            case "lBesselian" -> serBessel(svc.lBesselian(a.i(0), a.i(1)));
            case "lunarEclipseGlobal" -> {
                Map<String, Object> o = a.map(0);
                yield serGlobal(svc.lunarEclipseGlobal(i(o, "blnH"), i(o, "thnH")));
            }
            case "lunarEclipseLocal" -> {
                Map<String, Object> o = a.map(0);
                yield serLocal(svc.lunarEclipseLocal(i(o, "blnH"), i(o, "thnH"), d(o, "gLon"), d(o, "gLat"),
                        d(o, "elev"), d(o, "pres"), d(o, "temp"), d(o, "tmZn")));
            }
            case "lunarEclipseGlobalRangeHijri" -> {
                Map<String, Object> o = a.map(0);
                yield mapList(svc.lunarEclipseGlobalRangeHijri(i(o, "tahunAwalH"), i(o, "tahunAkhirH")),
                        LunarParityTest::serGlobalSummary);
            }
            case "lunarEclipseLocalRangeHijri" -> {
                Map<String, Object> o = a.map(0);
                yield mapList(svc.lunarEclipseLocalRangeHijri(i(o, "tahunAwalH"), i(o, "tahunAkhirH"),
                        d(o, "gLon"), d(o, "gLat"), d(o, "elev"), d(o, "pres"), d(o, "temp"), d(o, "tmZn"),
                        timeScale(o.get("timeScale"))), LunarParityTest::serLocalSummary);
            }
            default -> throw new IllegalArgumentException("fn tidak dikenal: " + fn);
        });
    }
}
