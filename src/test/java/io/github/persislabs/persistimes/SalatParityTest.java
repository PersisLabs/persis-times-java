package io.github.persislabs.persistimes;

import io.github.persislabs.persistimes.core.prayer.PrayerMethod;
import io.github.persislabs.persistimes.core.prayer.WaktuSalat;
import io.github.persislabs.persistimes.model.salat.SalatDailyResult;
import io.github.persislabs.persistimes.model.salat.SalatValue;
import io.github.persislabs.persistimes.service.CalendarService;
import io.github.persislabs.persistimes.service.MoonService;
import io.github.persislabs.persistimes.service.SalatService;
import io.github.persislabs.persistimes.service.SunService;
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
 * Time: 04.04
 */
/**
 * Paritas PrayerMethod, WaktuSalat, SalatService, CalendarService, SunService, MoonService dengan Dart (fixture
 * {@code salat}). Terjemahan {@code test/salat.test.ts}, termasuk serialisasi eksplisitnya (sama dengan
 * generator/bin/gen_salat.dart di repo persis-times-fixtures).
 */
class SalatParityTest extends ParityTestBase {

    private static Map<String, Object> pmJson(PrayerMethod p) {
        Map<String, Object> m = new LinkedHashMap<>();
        if (p == null) {
            m.put("null", true);
            return m;
        }
        m.put("name", p.name);
        m.put("hmSubuh", p.hmSubuh);
        m.put("hmIsya", p.hmIsya);
        m.put("isCustom", p.isCustom);
        m.put("isyaMenitSetelahMagrib", p.isyaMenitSetelahMagrib);
        m.put("isyaMenitSetelahMagribRamadan", p.isyaMenitSetelahMagribRamadan);
        m.put("isyaBerbasisInterval", p.isyaBerbasisInterval());
        return m;
    }

    private static Map<String, Object> svJson(SalatValue v) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("time", v.time());
        m.put("status", v.status().value());
        m.put("label", v.status().label());
        m.put("isNormal", v.isNormal());
        return m;
    }

    private static Map<String, Object> dailyJson(SalatDailyResult r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("subuh", svJson(r.subuh()));
        m.put("syuruk", svJson(r.syuruk()));
        m.put("duha", svJson(r.duha()));
        m.put("zuhur", svJson(r.zuhur()));
        m.put("asar", svJson(r.asar()));
        m.put("magrib", svJson(r.magrib()));
        m.put("isya", svJson(r.isya()));
        m.put("nisfuLail", svJson(r.nisfuLail()));
        return m;
    }

    /** Argumen metode di fixture: nama predefined atau {@code {custom: [nama, hmSubuh, hmIsya]}}. */
    private static PrayerMethod pm(Object spec) {
        if (spec instanceof String s) {
            PrayerMethod p = PrayerMethod.fromName(s);
            if (p == null) {
                throw new IllegalArgumentException("metode tidak dikenal: " + s);
            }
            return p;
        }
        @SuppressWarnings("unchecked")
        List<Object> c = (List<Object>) ((Map<String, Object>) spec).get("custom");
        return PrayerMethod.custom((String) c.get(0), toDouble(c.get(1)), toDouble(c.get(2)));
    }

    private static int i(Map<String, Object> o, String k) {
        return (int) toDouble(o.get(k));
    }

    private static double d(Map<String, Object> o, String k) {
        return toDouble(o.get(k));
    }

    private static Integer in(Map<String, Object> o, String k) {
        return o.get(k) == null ? null : i(o, k);
    }

    private static Double dn(Map<String, Object> o, String k) {
        return o.get(k) == null ? null : d(o, k);
    }

    @Test
    void salat() {
        WaktuSalat ws = new WaktuSalat();
        SalatService svc = new SalatService();
        CalendarService cal = new CalendarService();
        SunService sun = new SunService();
        MoonService moon = new MoonService();

        runParity("salat", (fn, a) -> switch (fn) {
            case "pm.predefined" -> PrayerMethod.PREDEFINED.stream().map(SalatParityTest::pmJson).toList();
            case "pm.fromName" -> pmJson(PrayerMethod.fromName(a.s(0)));
            case "pm.custom" -> pmJson(PrayerMethod.custom(a.s(0), a.d(1), a.d(2)));
            case "ws.nisfuLail" -> svJson(ws.nisfuLail(a.i(0), a.i(1), a.i(2), a.d(3), a.d(4), a.d(5), a.d(6),
                    pm(a.raw(7))));
            case "ws.ihtiyathShalat" -> ws.ihtiyathShalat(a.d(0), a.i(1));
            case "svc.waktuSalatHarian" -> {
                Map<String, Object> o = a.map(0);
                Object r = o.get("isRamadan");
                yield dailyJson(svc.waktuSalatHarian(i(o, "tglM"), i(o, "blnM"), i(o, "thnM"), d(o, "gLon"),
                        d(o, "gLat"), d(o, "elev"), d(o, "tmZn"), pm(o.get("prayerMethod")), in(o, "ihtySubuh"),
                        in(o, "ihtySyuruk"), in(o, "ihtyDuha"), in(o, "ihtyZuhur"), in(o, "ihtyAsar"),
                        in(o, "ihtyMagrib"), in(o, "ihtyIsya"), in(o, "ihtyNisfu"), (Boolean) r));
            }
            case "svc.getSalatRange" -> {
                Map<String, Object> o = a.map(0);
                yield svc.getSalatRange(i(o, "tglAwal"), i(o, "blnAwal"), i(o, "thnAwal"), i(o, "tglAkhir"),
                        i(o, "blnAkhir"), i(o, "thnAkhir"), d(o, "gLon"), d(o, "gLat"), d(o, "elev"), d(o, "tmZn"),
                        pm(o.get("prayerMethod")), in(o, "ihtySubuh"), in(o, "ihtySyuruk"), in(o, "ihtyDuha"),
                        in(o, "ihtyZuhur"), in(o, "ihtyAsar"), in(o, "ihtyMagrib"), in(o, "ihtyIsya"),
                        in(o, "ihtyNisfu"));
            }
            case "cal.namaBulanHijriah" -> cal.namaBulanHijriah;
            case "sun.calculate" -> {
                Map<String, Object> o = a.map(0);
                yield sun.calculate(i(o, "tglM"), i(o, "blnM"), i(o, "thnM"), i(o, "jam"), i(o, "menit"),
                        i(o, "detik"), d(o, "gLon"), d(o, "gLat"), d(o, "elev"), d(o, "tmZn"), d(o, "temp"),
                        d(o, "pres"), dn(o, "deltaTOverride"));
            }
            case "moon.calculate" -> {
                Map<String, Object> o = a.map(0);
                yield moon.calculate(i(o, "tglM"), i(o, "blnM"), i(o, "thnM"), i(o, "jam"), i(o, "menit"),
                        i(o, "detik"), d(o, "gLon"), d(o, "gLat"), d(o, "elev"), d(o, "tmZn"), d(o, "temp"),
                        d(o, "pres"), dn(o, "deltaTOverride"));
            }

            // ── WaktuSalat (dispatch generik TS → svJson) ──
            case "ws.zuhur" -> svJson(ws.zuhur(a.i(0), a.i(1), a.i(2), a.d(3), a.d(4)));
            case "ws.asar" -> svJson(ws.asar(a.i(0), a.i(1), a.i(2), a.d(3), a.d(4), a.d(5)));
            case "ws.magrib" -> svJson(ws.magrib(a.i(0), a.i(1), a.i(2), a.d(3), a.d(4), a.d(5), a.d(6)));
            case "ws.isya" -> svJson(ws.isya(a.i(0), a.i(1), a.i(2), a.d(3), a.d(4), a.d(5), a.dn(6)));
            case "ws.subuh" -> svJson(ws.subuh(a.i(0), a.i(1), a.i(2), a.d(3), a.d(4), a.d(5), a.dn(6)));
            case "ws.syuruk" -> svJson(ws.syuruk(a.i(0), a.i(1), a.i(2), a.d(3), a.d(4), a.d(5), a.d(6)));
            case "ws.duha" -> svJson(ws.duha(a.i(0), a.i(1), a.i(2), a.d(3), a.d(4), a.d(5), a.d(6)));

            // ── CalendarService (dispatch generik TS) ──
            case "cal.abqMabims" -> cal.abqMabims(a.i(0), a.i(1));
            case "cal.abqWujudulHilal" -> cal.abqWujudulHilal(a.i(0), a.i(1));
            case "cal.abqUmmulQura" -> cal.abqUmmulQura(a.i(0), a.i(1));
            case "cal.abqTurki" -> cal.abqTurki(a.i(0), a.i(1));
            case "cal.serviceKalenderHijriahMABIMS" -> cal.serviceKalenderHijriahMABIMS(a.i(0), a.i(1), a.i(2));
            case "cal.serviceKalenderHijriahWH" -> cal.serviceKalenderHijriahWH(a.i(0), a.i(1), a.i(2));
            case "cal.serviceKalenderHijriahUQ" -> cal.serviceKalenderHijriahUQ(a.i(0), a.i(1), a.i(2));
            case "cal.serviceKalenderHijriahTURKI" -> cal.serviceKalenderHijriahTURKI(a.i(0), a.i(1), a.i(2));
            default -> throw new IllegalArgumentException("fn tidak dikenal: " + fn);
        });
    }
}
