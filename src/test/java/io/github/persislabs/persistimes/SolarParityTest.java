package io.github.persislabs.persistimes;

import io.github.persislabs.persistimes.core.astronomy.TimeScale;
import io.github.persislabs.persistimes.model.solareclipse.SolarBesselianResult;
import io.github.persislabs.persistimes.service.SolarEclipseService;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 04.02
 */
/**
 * Paritas {@link SolarEclipseService} (gerhana Matahari) dengan Dart (fixture {@code solar}). Terjemahan
 * {@code test/solar.test.ts}, termasuk serialisasi eksplisitnya.
 */
class SolarParityTest extends ParityTestBase {

    // Daftar field model, sama dengan serialisasi eksplisit di generator/bin/gen_solar.dart
    // (repo persis-times-fixtures).
    private static final List<String> GLOBAL_KEYS = List.of(
            "ada", "keterangan", "besselian", "p1TD", "u1TD", "c1TD", "u2TD", "p2TD", "mxTD", "p3TD", "u3TD", "c2TD",
            "u4TD", "p4TD", "p1UT", "u1UT", "c1UT", "u2UT", "p2UT", "mxUT", "p3UT", "u3UT", "c2UT", "u4UT", "p4UT",
            "lonP1", "lonU1", "lonC1", "lonU2", "lonP2", "lonMx", "lonP3", "lonU3", "lonC2", "lonU4", "lonP4", "latP1",
            "latU1", "latC1", "latU2", "latP2", "latMx", "latP3", "latU3", "latC2", "latU4", "latP4", "azmP1", "azmU1",
            "azmC1", "azmU2", "azmP2", "azmMx", "azmP3", "azmU3", "azmC2", "azmU4", "azmP4", "altP1", "altU1", "altC1",
            "altU2", "altP2", "altMx", "altP3", "altU3", "altC2", "altU4", "altP4", "magnitude", "jenis",
            "durasiTotalitas", "lebar", "sunEphemeris", "moonEphemeris");
    private static final List<String> GLOBAL_SUM_KEYS = List.of(
            "tahunHijri", "bulanHijri", "p1TD", "u1TD", "c1TD", "u2TD", "p2TD", "mxTD", "p3TD", "u3TD", "c2TD", "u4TD",
            "p4TD", "p1UT", "u1UT", "c1UT", "u2UT", "p2UT", "mxUT", "p3UT", "u3UT", "c2UT", "u4UT", "p4UT", "lonP1",
            "lonU1", "lonC1", "lonU2", "lonP2", "lonMx", "lonP3", "lonU3", "lonC2", "lonU4", "lonP4", "latP1", "latU1",
            "latC1", "latU2", "latP2", "latMx", "latP3", "latU3", "latC2", "latU4", "latP4", "azmP1", "azmU1", "azmC1",
            "azmU2", "azmP2", "azmMx", "azmP3", "azmU3", "azmC2", "azmU4", "azmP4", "altP1", "altU1", "altC1", "altU2",
            "altP2", "altMx", "altP3", "altU3", "altC2", "altU4", "altP4", "magnitude", "durasiTotalitas", "lebar",
            "jenis", "besselian", "sunEphemeris", "moonEphemeris");
    private static final List<String> LOCAL_KEYS = List.of(
            "ada", "keterangan", "besselian", "u1TD", "u2TD", "mxTD", "u3TD", "u4TD", "u1UT", "u2UT", "mxUT", "u3UT",
            "u4UT", "altU1", "altU2", "altMx", "altU3", "altU4", "azmU1", "azmU2", "azmMx", "azmU3", "azmU4",
            "sunEphemeris", "moonEphemeris", "magnitude", "obscuration", "jenis", "durasiGerhana", "durasiTotalitas");
    private static final List<String> LOCAL_SUM_KEYS = List.of(
            "tahunHijri", "bulanHijri", "u1TD", "u2TD", "mxTD", "u3TD", "u4TD", "u1UT", "u2UT", "mxUT", "u3UT", "u4UT",
            "altU1", "altU2", "altMx", "altU3", "altU4", "azmU1", "azmU2", "azmMx", "azmU3", "azmU4", "magnitude",
            "obscuration", "durasiTotalitas", "durasiGerhana", "sunEphemeris", "moonEphemeris", "besselian", "jenis");
    private static final List<String> EPH_KEYS = List.of("ra", "dec", "sd", "hp");

    /** Serialisasi Besselian sama dengan gen_solar.dart (termasuk getter isValid). */
    private static Object besselJson(SolarBesselianResult b) {
        if (b == null) {
            return null;
        }
        Map<String, Object> o = new LinkedHashMap<>();
        o.put("jde", b.jde);
        o.put("deltaT", b.deltaT);
        o.put("t0", b.t0);
        o.put("x", b.x);
        o.put("y", b.y);
        o.put("d", b.d);
        o.put("mu", b.mu);
        o.put("l1", b.l1);
        o.put("l2", b.l2);
        o.put("tanf1", b.tanf1);
        o.put("tanf2", b.tanf2);
        o.put("isValid", b.isValid());
        return o;
    }

    /**
     * Model hasil (record) → map berisi kunci {@code keys} saja, sama dengan {@code toJson} di solar.test.ts.
     * Komponen record dibaca lewat accessor-nya.
     */
    private static Object toJson(Object r, List<String> keys) {
        if (r == null) {
            return null;
        }
        Map<String, Object> o = new LinkedHashMap<>();
        for (String k : keys) {
            Object v = component(r, k);
            if (k.equals("besselian")) {
                o.put(k, besselJson((SolarBesselianResult) v));
            } else if (k.equals("sunEphemeris") || k.equals("moonEphemeris")) {
                o.put(k, toJson(v, EPH_KEYS));
            } else {
                o.put(k, v);
            }
        }
        return o;
    }

    private static Object component(Object r, String name) {
        try {
            Method m = r.getClass().getMethod(name);
            return m.invoke(r);
        } catch (NoSuchMethodException | IllegalAccessException e) {
            throw new IllegalStateException(e);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException(e.getCause());
        }
    }

    private static List<Object> mapAll(List<?> rs, List<String> keys) {
        List<Object> out = new ArrayList<>();
        for (Object r : rs) {
            out.add(toJson(r, keys));
        }
        return out;
    }

    private static TimeScale ts(String n) {
        for (TimeScale t : TimeScale.values()) {
            if (t.value().equals(n)) {
                return t;
            }
        }
        throw new IllegalArgumentException("TimeScale tidak dikenal: " + n);
    }

    @Test
    void solar() {
        SolarEclipseService s = new SolarEclipseService();
        runParity("solar", (fn, a) -> switch (fn) {
            case "sBesselian" -> besselJson(s.sBesselian(a.i(0), a.i(1)));
            case "solarEclipseGlobal" -> toJson(s.solarEclipseGlobal(a.i(0), a.i(1)), GLOBAL_KEYS);
            case "solarEclipseLocal" -> toJson(
                    s.solarEclipseLocal(a.i(0), a.i(1), a.d(2), a.d(3), a.d(4), a.d(5), a.d(6), a.d(7)),
                    LOCAL_KEYS);
            case "solarEclipseGlobalRangeHijri" ->
                    mapAll(s.solarEclipseGlobalRangeHijri(a.i(0), a.i(1), ts(a.s(2))), GLOBAL_SUM_KEYS);
            case "solarEclipseLocalRangeHijri" -> mapAll(s.solarEclipseLocalRangeHijri(a.i(0), a.i(1), a.d(2),
                    a.d(3), a.d(4), a.d(5), a.d(6), a.d(7), ts(a.s(8))), LOCAL_SUM_KEYS);
            default -> throw new IllegalArgumentException("fn tidak dikenal: " + fn);
        }, REL_TOL,
                // Gerhana non-sentral (mis. cincin non-sentral 29 April 2014): sumbu bayangan tidak mengenai Bumi,
                // sehingga `lebar` jalur tidak terdefinisi dan Dart menghasilkan angka ~1e17–1e18 dari pembagian
                // mendekati nol. Nilainya berbeda antara libm macOS dan Linux, jadi dibandingkan sebagai penanda saja.
                markDegenerate("lebar", v -> Math.abs(v) > 1e5));
    }
}
