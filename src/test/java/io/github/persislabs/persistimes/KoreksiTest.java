package io.github.persislabs.persistimes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.persislabs.persistimes.core.astronomy.DeltaTModel;
import io.github.persislabs.persistimes.core.astronomy.DynamicalTime;
import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.core.astronomy.MoonFunction;
import io.github.persislabs.persistimes.core.prayer.PrayerMethod;
import io.github.persislabs.persistimes.core.qibla.ArahKiblat;
import io.github.persislabs.persistimes.model.moon.MoonDataGeo;
import io.github.persislabs.persistimes.model.qibla.QiblaEventResult;
import io.github.persislabs.persistimes.service.CalendarService;
import io.github.persislabs.persistimes.service.HisabAwalBulanService;
import io.github.persislabs.persistimes.service.QiblaService;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.DoubleUnaryOperator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 05/12/26
 * Time: 18.58
 */
/**
 * Opsi koreksi (opt-in) untuk perilaku Dart {@code persis_times} 1.0.47 yang menyimpang dari rujukan (falak-libs#21,
 * #22). Perilaku bawaan tetap identik dengan Dart (diuji paritas di test lain); di sini hanya jalur koreksinya.
 * Cermin {@code test/koreksi.test.ts} di port TypeScript.
 */
class KoreksiTest {
    private static final double JAKARTA_LON = 106.8456;
    private static final double JAKARTA_LAT = -6.2088;

    private final JulianDay jd = new JulianDay();
    private final DynamicalTime dt = new DynamicalTime();

    @AfterEach
    void kembalikanModel() {
        DynamicalTime.setModel(DeltaTModel.PERSIS);
    }

    @Test
    void deltaTBawaanTetapModelDart() {
        assertEquals(DeltaTModel.PERSIS, DynamicalTime.model());
        assertTrue(dt.deltaT(jd.kmjd(1, 4, 1857)) < -50000);
    }

    @Test
    void deltaTKoreksiKoefisienNasaDanIers() {
        DynamicalTime.setModel(DeltaTModel.KOREKSI);
        // Nilai acuan NASA (deltatpoly2004) untuk awal tahun (toBeCloseTo(x, 0) = selisih < 0,5).
        assertEquals(7.6, dt.deltaT2(jd.kmjd(1, 1, 1830)), 0.5); // 1800–1860 (Dart: suku t⁶ ×10)
        assertEquals(-6.2, dt.deltaT2(jd.kmjd(1, 1, 1890)), 0.5); // 1860–1900 (Dart: suku t⁵ ×10)
        assertEquals(17.3, dt.deltaT2(jd.kmjd(1, 1, 1915)), 0.5); // 1900–1920 (Dart: suku t⁴ hilang)
        // Rentang tabel IERS: 2026 = 32,184 + 37 − (UT1−UTC) ≈ 69,2 s.
        assertEquals(69.2, dt.deltaT(jd.kmjd(1, 7, 2026)), 0.05);
        // Tanpa lompatan saat keluar dari tabel dan di ujung peralihan 2050.
        assertTrue(Math.abs(dt.deltaT(jd.kmjd(1, 12, 2027)) - dt.deltaT(jd.kmjd(1, 2, 2028))) < 0.5);
        assertTrue(Math.abs(dt.deltaT(jd.kmjd(1, 11, 2049)) - dt.deltaT(jd.kmjd(1, 2, 2050))) < 0.5);
        // Di luar 1600–2005 (dan di luar tabel) sama dengan polinomial Dart.
        double far = jd.kmjd(1, 1, 1500);
        DynamicalTime.setModel(DeltaTModel.PERSIS);
        double dart = dt.deltaT(far);
        assertEquals(dart, new DynamicalTime().deltaTKoreksi(far));
    }

    @Test
    void kalenderPanjangBulan1246Sampai1276WajarDenganKoreksi() {
        DynamicalTime.setModel(DeltaTModel.KOREKSI);
        CalendarService c = new CalendarService();
        List<BiFunction<Integer, Integer, Double>> kriteria = List.of(
                c::abqMabims, c::abqWujudulHilal, c::abqUmmulQura, c::abqTurki);
        for (BiFunction<Integer, Integer, Double> abq : kriteria) {
            double prev = Math.floor(abq.apply(12, 1245) + 0.5);
            for (int y = 1246; y <= 1276; y++) {
                for (int m = 1; m <= 12; m++) {
                    double s = Math.floor(abq.apply(m, y) + 0.5);
                    double panjang = s - prev;
                    assertTrue(panjang == 29 || panjang == 30, "bulan " + m + "/" + y + " = " + panjang + " hari");
                    prev = s;
                }
            }
        }
    }

    @Test
    void isna15MetodeTerpisahPredefinedTetap() {
        assertEquals(-15, PrayerMethod.ISLAMIC_SOCIETY_NORTH_AMERICA_15.hmSubuh);
        assertEquals(-15, PrayerMethod.ISLAMIC_SOCIETY_NORTH_AMERICA_15.hmIsya);
        assertEquals(-18, PrayerMethod.ISLAMIC_SOCIETY_NORTH_AMERICA.hmSubuh);
        assertFalse(PrayerMethod.PREDEFINED.contains(PrayerMethod.ISLAMIC_SOCIETY_NORTH_AMERICA_15));
    }

    @Test
    void hisabKoreksiTrueLongitudeTrueGeometris() {
        HisabAwalBulanService h = new HisabAwalBulanService();
        MoonDataGeo dart = h.hitung(9, 1447, JAKARTA_LON, JAKARTA_LAT, 7, 8, 1010, 27, 0, 0).moonGeo();
        MoonDataGeo fix = h.hitung(9, 1447, JAKARTA_LON, JAKARTA_LAT, 7, 8, 1010, 27, 0, 0, true).moonGeo();
        assertEquals(dart.longitudeApparent(), dart.longitudeTrue());
        assertEquals(dart.longitudeApparent(), fix.longitudeApparent());
        // Apparent − True = Δψ (+ aberasi kecil), beberapa detik busur.
        double diff = Math.abs(fix.longitudeApparent() - fix.longitudeTrue()) * 3600;
        assertTrue(diff > 1, "diff = " + diff);
        assertTrue(diff < 20, "diff = " + diff);
    }

    @Test
    void kiblatJarakSphericalJariJariRataRata() {
        ArahKiblat ak = new ArahKiblat();
        double eq = ak.jarakQiblatSpherical(JAKARTA_LON, JAKARTA_LAT);
        assertEquals(eq * ArahKiblat.R_RATA_RATA_KM / 6378.137,
                ak.jarakQiblatSphericalRataRata(JAKARTA_LON, JAKARTA_LAT), 1e-9);
        assertEquals(eq * 6371 / 6378.137, ak.jarakQiblatSphericalRataRata(JAKARTA_LON, JAKARTA_LAT, 6371), 1e-9);
        // Lebih dekat ke jarak elipsoid Vincenty daripada versi jari-jari ekuator.
        double vincenty = ak.arahQiblaVincenty(JAKARTA_LON, JAKARTA_LAT, "Dist") / 1000;
        assertTrue(Math.abs(ak.jarakQiblatSphericalRataRata(JAKARTA_LON, JAKARTA_LAT) - vincenty)
                < Math.abs(eq - vincenty));
    }

    @Test
    void rashdulBulanKoreksiKulminasiAtasBawaanKulminasiBawah() {
        ArahKiblat ak = new ArahKiblat();
        MoonFunction mo = new MoonFunction();
        double lonK = 39.0 + 49.0 / 60.0 + 34.27 / 3600.0;
        DoubleUnaryOperator lha = t -> {
            double v = (((mo.moonGeocentricGreenwichHourAngle(t, dt.deltaT(t)) + lonK) % 360) + 360) % 360;
            return v > 180 ? v - 360 : v;
        };
        List<QiblaEventResult> fix = ak.rashdulQiblatBulan(2026, 7, true);
        List<QiblaEventResult> dart = ak.rashdulQiblatBulan(2026, 7);
        assertEquals(5, fix.size());
        for (QiblaEventResult e : fix) {
            assertTrue(Math.abs(lha.applyAsDouble(e.jd())) < 1e-3);
            assertTrue(Math.abs(e.deklinasi() - 21.4225) <= 0.5);
        }
        for (QiblaEventResult e : dart) {
            assertTrue(Math.abs(lha.applyAsDouble(e.jd())) > 160);
        }
        // Lewat QiblaService.
        List<QiblaEventResult> r = new QiblaService().getRashdulBulanRange(2026, 2026, 7, true).data().get(0).events();
        assertEquals(fix.stream().map(QiblaEventResult::jd).toList(), r.stream().map(QiblaEventResult::jd).toList());
    }
}
