package io.github.persislabs.persistimes;

import io.github.persislabs.persistimes.core.qibla.ArahKiblat;
import io.github.persislabs.persistimes.service.HisabAwalBulanService;
import io.github.persislabs.persistimes.service.PetaVisibilitasService;
import io.github.persislabs.persistimes.service.QiblaService;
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
 * Time: 04.01
 */
/**
 * Paritas ArahKiblat, QiblaService, HisabAwalBulanService, PetaVisibilitasService dengan Dart (fixture
 * {@code hisab}). ArahKiblat memakai parameter posisi; service memakai satu objek opsi (parameter bernama Dart) di
 * {@code args[0]} yang di Java dipetakan ke parameter posisional. Dispatch generik TS ditulis eksplisit per
 * {@code "alias.method"}.
 */
class HisabParityTest extends ParityTestBase {

    private static double d(Map<String, Object> o, String k) {
        return toDouble(o.get(k));
    }

    private static Double dn(Map<String, Object> o, String k) {
        return o.get(k) == null ? null : toDouble(o.get(k));
    }

    private static int i(Map<String, Object> o, String k) {
        return (int) toDouble(o.get(k));
    }

    @Test
    void hisab() {
        ArahKiblat ak = new ArahKiblat();
        QiblaService qs = new QiblaService();
        HisabAwalBulanService hs = new HisabAwalBulanService();
        PetaVisibilitasService pv = new PetaVisibilitasService();
        runParity("hisab", (fn, a) -> {
            switch (fn) {
                // ── ArahKiblat ──
                case "ak.arahQiblatSpherical":
                    return ak.arahQiblatSpherical(a.d(0), a.d(1));
                case "ak.arahQiblaWithEllipsoidCorrection":
                    return ak.arahQiblaWithEllipsoidCorrection(a.d(0), a.d(1));
                case "ak.arahQiblaVincenty":
                    return ak.arahQiblaVincenty(a.d(0), a.d(1), a.s(2));
                case "ak.jarakQiblatSpherical":
                    return ak.jarakQiblatSpherical(a.d(0), a.d(1));
                case "ak.jarakQiblatEllipsoid":
                    return ak.jarakQiblatEllipsoid(a.d(0), a.d(1));
                case "ak.bayanganQiblatHarian":
                    return ak.bayanganQiblatHarian(a.d(0), a.d(1), a.i(2), a.i(3), a.i(4), a.d(5), a.s(6), a.i(7));
                case "ak.rashdulQiblat":
                    return ak.rashdulQiblat(a.i(0), a.d(1), a.i(2));
                case "ak.antipodaKabah":
                    return ak.antipodaKabah(a.i(0), a.d(1), a.i(2));
                case "ak.rashdulQiblatBulan":
                    return ak.rashdulQiblatBulan(a.i(0), a.d(1));
                default:
                    break;
            }
            Map<String, Object> o = a.map(0);
            switch (fn) {
                // ── QiblaService ──
                case "qs.getQibla":
                    return o.containsKey("azQiblat")
                            ? qs.getQibla(i(o, "tglM"), i(o, "blnM"), i(o, "thnM"), d(o, "gLon"), d(o, "gLat"),
                                    d(o, "tmZn"), (String) o.get("azQiblat"))
                            : qs.getQibla(i(o, "tglM"), i(o, "blnM"), i(o, "thnM"), d(o, "gLon"), d(o, "gLat"),
                                    d(o, "tmZn"));
                case "qs.getQiblaRange":
                    return o.containsKey("azQiblat")
                            ? qs.getQiblaRange(i(o, "tglAwal"), i(o, "blnAwal"), i(o, "thnAwal"), i(o, "tglAkhir"),
                                    i(o, "blnAkhir"), i(o, "thnAkhir"), d(o, "gLon"), d(o, "gLat"), d(o, "tmZn"),
                                    (String) o.get("azQiblat"))
                            : qs.getQiblaRange(i(o, "tglAwal"), i(o, "blnAwal"), i(o, "thnAwal"), i(o, "tglAkhir"),
                                    i(o, "blnAkhir"), i(o, "thnAkhir"), d(o, "gLon"), d(o, "gLat"), d(o, "tmZn"));
                case "qs.getRashdulRange":
                    return qs.getRashdulRange(i(o, "tahunAwal"), i(o, "tahunAkhir"), d(o, "tmZn"));
                case "qs.getAntipodaRange":
                    return qs.getAntipodaRange(i(o, "tahunAwal"), i(o, "tahunAkhir"), d(o, "tmZn"));
                case "qs.getRashdulBulanRange":
                    return qs.getRashdulBulanRange(i(o, "tahunAwal"), i(o, "tahunAkhir"), d(o, "tmZn"));

                // ── HisabAwalBulanService ──
                case "hs.hitung":
                    return hs.hitung(i(o, "blnH"), i(o, "thnH"), d(o, "gLon"), d(o, "gLat"), d(o, "tmZn"),
                            d(o, "elev"), d(o, "pres"), d(o, "temp"), i(o, "tbhHari"), i(o, "optKriteria"));

                // ── PetaVisibilitasService ──
                case "pv.preHitung":
                    return pv.preHitung(i(o, "blnH"), i(o, "thnH"));
                case "pv.hitung":
                    return pv.hitung(i(o, "blnH"), i(o, "thnH"), d(o, "gLon"), d(o, "gLat"), d(o, "tmZn"),
                            i(o, "tbhHari"), dn(o, "jdIjtimak"), dn(o, "deltaT"));
                default:
                    throw new IllegalArgumentException("fn tidak dikenal: " + fn);
            }
        });
    }
}
