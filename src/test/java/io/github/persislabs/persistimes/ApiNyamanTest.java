package io.github.persislabs.persistimes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.core.astronomy.TanggalHijriah;
import io.github.persislabs.persistimes.core.prayer.PrayerMethod;
import io.github.persislabs.persistimes.model.salat.Ihtiyath;
import io.github.persislabs.persistimes.model.salat.SalatDailyResult;
import io.github.persislabs.persistimes.model.salat.SalatHarian;
import io.github.persislabs.persistimes.model.salat.SalatValue;
import io.github.persislabs.persistimes.service.SalatService;
import java.time.LocalDate;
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
 * Time: 09.02
 */
/** API bertipe ({@link Ihtiyath}, {@link SalatHarian}, {@link TanggalHijriah}) harus identik dengan API paritas. */
class ApiNyamanTest {
    private static final double JAKARTA_LON = 106.8456;
    private static final double JAKARTA_LAT = -6.2088;

    private final JulianDay jd = new JulianDay();
    private final SalatService salat = new SalatService();

    @Test
    void jdKeHijriahSamaDenganJdkh() {
        int n = 0;
        for (double j = 1_948_000.3; j < 2_600_000; j += 97.37) {
            for (double tz : new double[] {-11, 0, 3.5, 7, 14}) {
                for (int e = 1; e <= 2; e++) {
                    for (int l = 1; l <= 4; l++) {
                        TanggalHijriah h = jd.jdKeHijriah(j, tz, e, l);
                        assertEquals(jd.jdkh(j, tz, e, l, "TGLH"), h.tanggal());
                        assertEquals(jd.jdkh(j, tz, e, l, "BLNH"), h.bulan());
                        assertEquals(jd.jdkh(j, tz, e, l, "THNH"), h.tahun());
                        assertEquals(jd.jdkh(j, tz, e, l, "NMBLNH"), h.namaBulan());
                        assertEquals(jd.jdkh(j, tz, e, l, "HRH"), h.namaHari());
                        assertEquals(jd.jdkh(j, tz, e, l), h.format());
                        n++;
                    }
                }
            }
        }
        assertEquals(TanggalHijriah.class, jd.jdKeHijriah(2_461_377.5, 7).getClass());
        assertEquals(jd.jdkh(2_461_377.5, 7, 2, 2), jd.jdKeHijriah(2_461_377.5, 7).format());
        assertEquals(true, n > 100_000);
    }

    @Test
    void cjdnKeHijriahSamaDenganCjdnkh() {
        for (double c = 1_948_000; c < 2_600_000; c += 13) {
            for (int e = 1; e <= 2; e++) {
                for (int l = 1; l <= 4; l++) {
                    TanggalHijriah h = jd.cjdnKeHijriah(c, e, l);
                    assertEquals(jd.cjdnkh(c, e, l, "TGLH"), h.tanggal());
                    assertEquals(jd.cjdnkh(c, e, l, "BLNH"), h.bulan());
                    assertEquals(jd.cjdnkh(c, e, l, "THNH"), h.tahun());
                    assertEquals(jd.cjdnkh(c, e, l, "NMBLNH"), h.namaBulan());
                    assertEquals(jd.cjdnkh(c, e, l, "HARI"), h.namaHari());
                    assertEquals(jd.cjdnkh(c, e, l, "PASARAN"), h.pasaran());
                }
            }
            assertEquals(jd.cjdnKeHijriah(c, 2, 2), jd.cjdnKeHijriah(c));
        }
    }

    @Test
    void ihtiyathBuilder() {
        assertEquals(new Ihtiyath(2, 0, 0, 0, 3, 0), Ihtiyath.builder().subuh(2).magrib(3).build());
        assertEquals(new Ihtiyath(2, 2, 2, 2, 2, 2), Ihtiyath.semua(2));
        assertEquals(new Ihtiyath(2, 2, 2, 2, 2, 5), Ihtiyath.builder().semua(2).isya(5).build());
        assertEquals(new Ihtiyath(2, 2, 2, 2, 2, 7), Ihtiyath.semua(2).toBuilder().isya(7).build());
        assertEquals(Ihtiyath.NONE, Ihtiyath.builder().build());
    }

    @Test
    void waktuSalatHarianDenganIhtiyath() {
        Ihtiyath iht = new Ihtiyath(2, 1, 3, 4, 2, 5);
        for (PrayerMethod m : PrayerMethod.PREDEFINED) {
            for (int bln = 1; bln <= 12; bln++) {
                for (double lat : new double[] {JAKARTA_LAT, 21.42, 59.91, 68.0}) {
                    SalatDailyResult lama = salat.waktuSalatHarian(15, bln, 2027, JAKARTA_LON, lat, 8, 7, m,
                            2, 1, 9, 3, 4, 2, 5, 9, null);
                    assertEquals(lama, salat.waktuSalatHarian(15, bln, 2027, JAKARTA_LON, lat, 8, 7, m, iht));
                    assertEquals(lama, salat.waktuSalatHarian(LocalDate.of(2027, bln, 15), JAKARTA_LON, lat, 8, 7,
                            m, iht));
                    for (boolean ramadan : new boolean[] {true, false}) {
                        assertEquals(salat.waktuSalatHarian(15, bln, 2027, JAKARTA_LON, lat, 8, 7, m,
                                        2, 1, null, 3, 4, 2, 5, null, ramadan),
                                salat.waktuSalatHarian(15, bln, 2027, JAKARTA_LON, lat, 8, 7, m, iht, ramadan));
                    }
                }
                assertEquals(salat.waktuSalatHarian(15, bln, 2027, JAKARTA_LON, JAKARTA_LAT, 8, 7, m),
                        salat.waktuSalatHarian(LocalDate.of(2027, bln, 15), JAKARTA_LON, JAKARTA_LAT, 8, 7, m));
            }
        }
    }

    @Test
    void jadwalSalatSamaDenganGetSalatRange() {
        Ihtiyath iht = new Ihtiyath(2, 1, 3, 4, 2, 5);
        // Melewati akhir Februari, awal Ramadhan 1448 H (deteksi Ramadan per hari), dan pergantian tahun.
        for (PrayerMethod m : List.of(PrayerMethod.PERSATUAN_ISLAM, PrayerMethod.UMMUL_QURA)) {
            List<Map<String, Object>> lama = salat.getSalatRange(25, 1, 2027, 15, 3, 2027, JAKARTA_LON, JAKARTA_LAT,
                    8, 7, m, 2, 1, 9, 3, 4, 2, 5, 9);
            List<SalatHarian> baru = salat.jadwalSalat(LocalDate.of(2027, 1, 25), LocalDate.of(2027, 3, 15),
                    JAKARTA_LON, JAKARTA_LAT, 8, 7, m, iht);
            assertEquals(lama.size(), baru.size());
            LocalDate t = LocalDate.of(2027, 1, 25);
            for (int i = 0; i < baru.size(); i++, t = t.plusDays(1)) {
                SalatHarian h = baru.get(i);
                assertEquals(t, h.tanggalMasehi());
                assertEquals(lama.get(i).get("jd"), h.jd());
                for (Map.Entry<String, SalatValue> e : h.waktu().asMap().entrySet()) {
                    SalatValue v = e.getValue();
                    assertEquals(lama.get(i).get(e.getKey()), v.isNormal() ? v.time() : v.status().value());
                }
            }
        }
        assertEquals(1, salat.jadwalSalat(LocalDate.of(2026, 12, 31), LocalDate.of(2026, 12, 31), JAKARTA_LON,
                JAKARTA_LAT, 8, 7, PrayerMethod.KEMENAG_RI).size());
        assertEquals(0, salat.jadwalSalat(LocalDate.of(2027, 1, 2), LocalDate.of(2027, 1, 1), JAKARTA_LON,
                JAKARTA_LAT, 8, 7, PrayerMethod.KEMENAG_RI).size());
    }

    @Test
    void asMapBerurutanDanTidakBisaDiubah() {
        SalatDailyResult r = salat.waktuSalatHarian(LocalDate.of(2026, 12, 2), JAKARTA_LON, JAKARTA_LAT, 8, 7,
                PrayerMethod.PERSATUAN_ISLAM);
        Map<String, SalatValue> m = r.asMap();
        assertEquals(List.of("subuh", "syuruk", "duha", "zuhur", "asar", "magrib", "isya", "nisfuLail"),
                List.copyOf(m.keySet()));
        assertEquals(r.isya(), m.get("isya"));
        assertThrows(UnsupportedOperationException.class, () -> m.put("subuh", r.isya()));
    }
}
