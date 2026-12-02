package io.github.persislabs.persistimes;

import io.github.persislabs.persistimes.extras.ContactCircle;
import io.github.persislabs.persistimes.extras.FaseBulan;
import io.github.persislabs.persistimes.extras.GerhanaBulanPeta;
import io.github.persislabs.persistimes.extras.HariRaya;
import io.github.persislabs.persistimes.extras.Kastner;
import io.github.persislabs.persistimes.extras.KastnerCalculator;
import io.github.persislabs.persistimes.extras.KastnerInput;
import io.github.persislabs.persistimes.extras.KastnerMode;
import io.github.persislabs.persistimes.extras.KastnerObserver;
import io.github.persislabs.persistimes.extras.KastnerOptics;
import io.github.persislabs.persistimes.extras.KastnerResult;
import io.github.persislabs.persistimes.extras.KurvaCity;
import io.github.persislabs.persistimes.extras.KurvaPoint;
import io.github.persislabs.persistimes.extras.KurvaVisib;
import io.github.persislabs.persistimes.extras.KurvaVisibParams;
import io.github.persislabs.persistimes.extras.KurvaVisibResult;
import io.github.persislabs.persistimes.extras.MoonLike;
import io.github.persislabs.persistimes.extras.RamadanHelper;
import io.github.persislabs.persistimes.extras.SunLike;
import io.github.persislabs.persistimes.extras.TanggalSipil;
import io.github.persislabs.persistimes.extras.TitikPeta;
import io.github.persislabs.persistimes.extras.Vincenty;
import io.github.persislabs.persistimes.extras.VisibilityAstro;
import io.github.persislabs.persistimes.extras.VisibilityComputeParams;
import io.github.persislabs.persistimes.extras.VisibilityEngine;
import java.util.ArrayList;
import java.util.HashMap;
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
 * Time: 04.11
 */
/**
 * Paritas {@code extras} (rumus level aplikasi PERSIS TIMES) dengan Dart (fixture {@code extras}). Terjemahan
 * {@code dispatch} dari {@code test/extras.test.ts}, termasuk serialisasi eksplisitnya.
 */
class ExtrasParityTest extends ParityTestBase {

    private final VisibilityAstro meeus = VisibilityEngine.astroUntukAkurasi("Akurasi Sedang");
    private final VisibilityAstro vsop = VisibilityEngine.astroUntukAkurasi("Akurasi Tinggi");
    private final Map<String, RamadanHelper> ramadan = new HashMap<>();

    private SunLike sn(String a) {
        return "meeus".equals(a) ? meeus.sn() : vsop.sn();
    }

    private MoonLike mo(String a) {
        return "meeus".equals(a) ? meeus.mo() : vsop.mo();
    }

    /** Fixture: null / angka / "NaN" / "Infinity" → Double. */
    private static Double num(Object v) {
        return v == null ? null : toDouble(v);
    }

    private static double d(Map<String, Object> o, String k, double def) {
        return o.get(k) == null ? def : toDouble(o.get(k));
    }

    private static Double dn(Map<String, Object> o, String k) {
        return o.get(k) == null ? null : toDouble(o.get(k));
    }

    private static int i(Map<String, Object> o, String k) {
        return (int) toDouble(o.get(k));
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> m(Object o) {
        return (Map<String, Object>) o;
    }

    /** {@code new KastnerOptics(o)} TS: field yang tidak ada memakai default. */
    private static KastnerOptics optics(Map<String, Object> o) {
        KastnerOptics def = new KastnerOptics();
        return new KastnerOptics(d(o, "n", def.n), d(o, "t", def.t), d(o, "dsD", def.dsD), d(o, "usia", def.usia),
                d(o, "d", def.d), d(o, "m", def.m), d(o, "thetaS", def.thetaS));
    }

    private static Map<String, Object> plainMap(Object normed) {
        Map<String, Object> out = new LinkedHashMap<>();
        ((Map<?, ?>) normed).forEach((k, v) -> out.put((String) k, v));
        return out;
    }

    private Object dispatch(String fn, Args a) {
        switch (fn) {
            // ── visibility engine ──
            case "ve.qOdeh":
                return VisibilityEngine.qOdeh(a.d(0), a.d(1));
            case "ve.qYallop":
                return VisibilityEngine.qYallop(a.d(0), a.d(1));
            case "ve.bruin":
                return VisibilityEngine.bruin(a.d(0), a.d(1));
            case "ve.maunder":
                return VisibilityEngine.maunder(a.d(0), a.d(1));
            case "ve.saao":
                return VisibilityEngine.saao(a.d(0), a.d(1));
            case "ve.bisectLinear": {
                double k = a.d(0);
                double c = a.d(1);
                double thr = a.d(2);
                double lim = a.d(3);
                return VisibilityEngine.bisect(lon -> lon > lim ? Double.NEGATIVE_INFINITY : lon * k + c, thr);
            }
            case "ve.calcSunset":
                return VisibilityEngine.calcSunset(a.i(0), a.i(1), a.i(2), a.d(3), a.d(4), sn(a.s(5)));
            case "ve.sunsetValues":
                return VisibilityEngine.sunsetValues(a.i(0), a.i(1), a.i(2), a.d(3), a.d(4), a.d(5), sn(a.s(6)),
                        mo(a.s(6)));
            case "ve.ghurub00UTCode":
                return VisibilityEngine.ghurub00UTCode(a.i(0), a.i(1), a.i(2), a.d(3), a.d(4), sn(a.s(5)));
            case "ve.bisectMoonAlt0":
                return VisibilityEngine.bisectMoonAlt0(a.i(0), a.i(1), a.i(2), a.d(3), sn(a.s(4)), mo(a.s(4)));
            case "ve.bisectIjtimakTopo":
                return VisibilityEngine.bisectIjtimakTopo(a.i(0), a.i(1), a.i(2), a.d(3), a.i(4), a.i(5),
                        sn(a.s(6)), mo(a.s(6)));
            case "ve.bisectAltLine":
                return VisibilityEngine.bisectAltLine(a.i(0), a.i(1), a.i(2), a.d(3), a.d(4), sn(a.s(5)),
                        mo(a.s(5)));
            case "ve.bisectSunset00UT":
                return VisibilityEngine.bisectSunset00UT(a.i(0), a.i(1), a.i(2), a.d(3), sn(a.s(4)));
            case "ve.calcFajarNZUTC":
                return VisibilityEngine.calcFajarNZUTC(a.d(0), a.d(1), sn(a.s(2)));
            case "ve.computeVisibility": {
                Map<String, Object> p = a.map(0);
                return VisibilityEngine.computeVisibility(new VisibilityComputeParams(i(p, "blnH"), i(p, "thnH"),
                        i(p, "tbhHari"), dn(p, "latStep"), (String) p.get("method"), dn(p, "subuhAngle"),
                        (String) p.get("akurasi")));
            }

            // ── Kastner ──
            case "ks.hitung": {
                Map<String, Object> p = a.map(0);
                Map<String, Object> o = m(p.get("obs"));
                KastnerObserver obs = new KastnerObserver((String) o.get("name"), d(o, "lat", 0), d(o, "lon", 0),
                        d(o, "elev", 0), d(o, "tz", 7), d(o, "temp", 10), d(o, "pres", 1010));
                KastnerResult r = KastnerCalculator.hitung(new KastnerInput(i(p, "blnH"), i(p, "thnH"),
                        i(p, "tambahHari"), i(p, "jumlahMenit"), KastnerMode.fromValue((String) p.get("mode")), obs,
                        optics(m(p.get("sky"))), optics(m(p.get("hilal")))));
                Map<String, Object> out = plainMap(norm(r));
                out.put("csv", r.toCsv());
                return out;
            }
            case "ks.optics": {
                KastnerOptics o = optics(a.map(0));
                Map<String, Object> out = new LinkedHashMap<>();
                out.put("ft", o.ft());
                out.put("de", o.de());
                out.put("dm", o.dm());
                out.put("fp", o.fp());
                out.put("fa", o.fa());
                out.put("fm", o.fm());
                out.put("fr", o.fr());
                return out;
            }
            case "ks.gabungkanKata":
                return Kastner.gabungkanKata(a.s(0));
            case "ks.lokasiUntukJudul":
                return Kastner.lokasiUntukJudul(a.s(0));

            // ── Vincenty ──
            case "vc.vincentyLokasi1":
                return Vincenty.vincentyLokasi1(a.d(0), a.d(1), a.d(2), a.d(3), a.s(4));
            case "vc.hitungKm":
                return Vincenty.hitungJarakKm(a.d(0), a.d(1), a.d(2), a.d(3));
            case "vc.parseKoordinat":
                return Vincenty.parseKoordinat(a.s(0));

            // ── Kurva visib ──
            case "kv.toMari":
                return KurvaVisib.toMari(a.d(0));
            case "kv.fromMari":
                return KurvaVisib.fromMari(a.d(0));
            case "kv.odehQ":
                return KurvaVisib.odehQ(a.d(0), a.d(1), a.d(2), a.d(3));
            case "kv.dazAt":
                return KurvaVisib.dazPadaTinggi(a.d(0), a.d(1), a.d(2));
            case "kv.odeh":
                return KurvaVisib.batasZonaOdeh(a.d(0), a.d(1), a.d(2), a.d(3));
            case "kv.compute": {
                Map<String, Object> p = a.map(0);
                List<KurvaCity> cities = new ArrayList<>();
                for (Object co : (List<?>) p.get("cities")) {
                    Map<String, Object> c = m(co);
                    cities.add(new KurvaCity((String) c.get("key"), (String) c.get("name"), (String) c.get("prov"),
                            d(c, "lat", 0), d(c, "lon", 0), dn(c, "elev"), dn(c, "tz")));
                }
                KurvaVisibResult r = KurvaVisib.computeKurvaVisib(new KurvaVisibParams(i(p, "blnH"),
                        i(p, "thnH"), i(p, "tbhHari"), cities));
                Map<String, Object> out = new LinkedHashMap<>();
                out.put("points", r.points());
                out.put("meta", r.meta());
                List<Object> zones = new ArrayList<>();
                List<Object> mabims = new ArrayList<>();
                for (KurvaPoint pt : r.points()) {
                    zones.add(KurvaVisib.zonaOdeh(pt));
                    mabims.add(KurvaVisib.memenuhiMabims364G(pt));
                }
                out.put("zones", zones);
                out.put("mabims364G", mabims);
                out.put("refs", KurvaVisib.refsFor(r.points()));
                return out;
            }

            // ── Hari raya ──
            case "hr.hitungHariRaya":
                return HariRaya.hitungHariRaya(a.s(0), new TanggalSipil(a.i(1), a.i(2), a.i(3)));
            case "hr.cjdnAwalBulan":
                return HariRaya.cjdnAwalBulan(a.s(0), a.i(1), a.i(2));
            case "hr.isRamadanMalam": {
                String key = a.s(3);
                return ramadan.computeIfAbsent(key, x -> new RamadanHelper())
                        .isRamadanMalam(a.i(0), a.i(1), a.i(2), key);
            }

            // ── Fase Bulan ──
            case "mp.computeYearEvents": {
                List<Object> out = new ArrayList<>();
                FaseBulan.faseBulanSetahun(a.i(0), a.d(1)).forEach(e -> {
                    Map<String, Object> x = new LinkedHashMap<>();
                    x.put("tahun", e.tahun());
                    x.put("bulan", e.bulan());
                    x.put("tanggal", e.tanggal());
                    x.put("hour", e.hour());
                    x.put("kind", e.kind());
                    out.add(x);
                });
                return out;
            }

            // ── Lingkaran kontak gerhana Bulan ──
            case "le.buildContactCircles": {
                Map<String, Object> contacts = a.map(0);
                List<Object> out = new ArrayList<>();
                for (ContactCircle c : GerhanaBulanPeta.buildContactCircles(k -> num(contacts.get(k)))) {
                    Map<String, Object> x = new LinkedHashMap<>();
                    x.put("key", c.key());
                    x.put("n", c.points().size());
                    List<TitikPeta> pts = new ArrayList<>();
                    for (int j = 0; j < c.points().size(); j++) {
                        if (j % 45 == 0) {
                            pts.add(c.points().get(j));
                        }
                    }
                    x.put("points", pts);
                    List<Integer> segments = new ArrayList<>();
                    GerhanaBulanPeta.splitAtAntimeridian(c.points()).forEach(s -> segments.add(s.size()));
                    x.put("segments", segments);
                    out.add(x);
                }
                return out;
            }
            default:
                throw new IllegalArgumentException("fn tidak dikenal: " + fn);
        }
    }

    @Test
    void extras() {
        runParity("extras", this::dispatch);
    }
}
