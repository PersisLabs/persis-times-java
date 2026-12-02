package io.github.persislabs.persistimes.service;

import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.core.prayer.PrayerMethod;
import io.github.persislabs.persistimes.core.prayer.WaktuSalat;
import io.github.persislabs.persistimes.model.salat.SalatDailyResult;
import io.github.persislabs.persistimes.model.salat.SalatStatus;
import io.github.persislabs.persistimes.model.salat.SalatValue;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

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
 * Port {@code SalatService} (persis_times/lib/src/service/salat_service.dart).
 *
 * <p>Parameter bernama Dart ({@code ihty*}, {@code isRamadan}) → overload: versi tanpa opsi dan versi lengkap
 * dengan parameter boxed nullable (urutan sama dengan TS).
 */
public class SalatService {
    private final JulianDay julianDay = new JulianDay();

    /** {@link #waktuSalatHarian(int, int, int, double, double, double, double, PrayerMethod, Integer, Integer,
     * Integer, Integer, Integer, Integer, Integer, Integer, Boolean)} tanpa ihtiyath, Ramadan dideteksi otomatis. */
    public SalatDailyResult waktuSalatHarian(int tglM, int blnM, int thnM, double gLon, double gLat, double elev,
            double tmZn, PrayerMethod prayerMethod) {
        return waktuSalatHarian(tglM, blnM, thnM, gLon, gLat, elev, tmZn, prayerMethod,
                null, null, null, null, null, null, null, null, null);
    }

    /**
     * Waktu salat harian.
     *
     * @param prayerMethod opsi hm Subuh dan Isya
     * @param ihtyDuha diabaikan (Dart memakai {@code ihtySyuruk} untuk Duha)
     * @param ihtyNisfu diabaikan (Dart memakai {@code ihtyMagrib} untuk Nisfu Lail)
     * @param isRamadan {@code null} = deteksi otomatis dari tanggal (hanya dipakai untuk metode yang Isya-nya
     *     berbasis interval setelah Magrib, mis. Ummul Qura)
     */
    public SalatDailyResult waktuSalatHarian(int tglM, int blnM, int thnM, double gLon, double gLat, double elev,
            double tmZn, PrayerMethod prayerMethod, Integer ihtySubuh, Integer ihtySyuruk, Integer ihtyDuha,
            Integer ihtyZuhur, Integer ihtyAsar, Integer ihtyMagrib, Integer ihtyIsya, Integer ihtyNisfu,
            Boolean isRamadan) {
        WaktuSalat ws = new WaktuSalat();

        SalatValue subuh = applyIhtiyath(ws,
                ws.subuh(tglM, blnM, thnM, gLon, gLat, tmZn, prayerMethod.hmSubuh), orZero(ihtySubuh));
        SalatValue syuruk = applyIhtiyath(ws, ws.syuruk(tglM, blnM, thnM, gLon, gLat, elev, tmZn),
                orZero(ihtySyuruk));
        // CATATAN: Dart memakai ihtySyuruk untuk Duha (ihtyDuha diabaikan).
        SalatValue duha = applyIhtiyath(ws, ws.duha(tglM, blnM, thnM, gLon, gLat, elev, tmZn), orZero(ihtySyuruk));

        SalatValue zuhur = applyIhtiyath(ws, ws.zuhur(tglM, blnM, thnM, gLon, tmZn), orZero(ihtyZuhur));
        SalatValue asar = applyIhtiyath(ws, ws.asar(tglM, blnM, thnM, gLon, gLat, tmZn), orZero(ihtyAsar));
        SalatValue magrib = applyIhtiyath(ws, ws.magrib(tglM, blnM, thnM, gLon, gLat, elev, tmZn),
                orZero(ihtyMagrib));

        // ISYA
        // - Metode berbasis sudut: dari ketinggian Matahari (hmIsya).
        // - Metode berbasis interval (Ummul Qura): Magrib + 90 menit, atau + 120 menit saat Ramadan.
        SalatValue isya;
        if (prayerMethod.isyaBerbasisInterval()) {
            // Magrib mentah (sebelum ihtiyath), supaya tepat 90/120 menit.
            SalatValue magribRaw = ws.magrib(tglM, blnM, thnM, gLon, gLat, elev, tmZn);
            if (!magribRaw.isNormal()) {
                isya = magribRaw;
            } else {
                boolean ramadan = isRamadan != null ? isRamadan : this.isRamadanMalam(tglM, blnM, thnM);
                int menit = ramadan
                        ? (prayerMethod.isyaMenitSetelahMagribRamadan != null
                                ? prayerMethod.isyaMenitSetelahMagribRamadan
                                : prayerMethod.isyaMenitSetelahMagrib)
                        : prayerMethod.isyaMenitSetelahMagrib;
                isya = applyIhtiyath(ws, new SalatValue(magribRaw.time() + menit / 60.0, SalatStatus.NORMAL),
                        orZero(ihtyIsya));
            }
        } else {
            isya = applyIhtiyath(ws, ws.isya(tglM, blnM, thnM, gLon, gLat, tmZn, prayerMethod.hmIsya),
                    orZero(ihtyIsya));
        }

        // CATATAN: Dart memakai ihtyMagrib untuk Nisfu Lail (ihtyNisfu diabaikan).
        SalatValue nisfu = applyIhtiyath(ws,
                ws.nisfuLail(tglM, blnM, thnM, gLon, gLat, elev, tmZn, prayerMethod), orZero(ihtyMagrib));

        return new SalatDailyResult(subuh, syuruk, duha, zuhur, asar, magrib, isya, nisfu);
    }

    private static SalatValue applyIhtiyath(WaktuSalat ws, SalatValue value, int iht) {
        if (value.status() != SalatStatus.NORMAL) {
            return value;
        }
        double newTime = ws.ihtiyathShalat(value.time(), iht);
        return new SalatValue(newTime, SalatStatus.NORMAL);
    }

    private static int orZero(Integer x) {
        return x != null ? x : 0;
    }

    /**
     * Apakah malam setelah Magrib pada tanggal Masehi ini sudah Ramadan? Hari Hijriah dimulai saat Magrib, jadi Isya
     * pada sore tanggal D termasuk tanggal Hijriah D+1.
     *
     * <p>Dart: {@code DateTime(thn, bln, tgl).add(Duration(days: 1))} (waktu lokal). Di sini dipakai
     * {@link LocalDate} (tanpa zona waktu) agar hasil tidak bergantung zona waktu mesin (DST); karena hanya dipakai
     * untuk "tanggal besok", hasilnya sama dengan Dart di zona tanpa DST. Normalisasi overflow (mis. tgl 32 atau
     * bln 13) sama dengan Dart.
     */
    private boolean isRamadanMalam(int tgl, int bln, int thn) {
        try {
            LocalDate besok = LocalDate.of(thn, 1, 1).plusMonths(bln - 1L).plusDays(tgl - 1L).plusDays(1);
            String raw = new CalendarService().serviceKalenderHijriahMABIMS(
                    besok.getDayOfMonth(),
                    besok.getMonthValue(),
                    besok.getYear());
            String[] parts = raw.split("\\|", -1);
            String teks = (parts.length > 1 ? parts[1] : raw).toLowerCase(Locale.ROOT);
            return teks.contains("ramad"); // Ramadan / Ramadhan
        } catch (RuntimeException e) {
            return false;
        }
    }

    // ── SALAT TAHUNAN ATAU RENTANG ──

    /** {@link #getSalatRange(int, int, int, int, int, int, double, double, double, double, PrayerMethod, Integer,
     * Integer, Integer, Integer, Integer, Integer, Integer, Integer)} tanpa ihtiyath. */
    public List<Map<String, Object>> getSalatRange(int tglAwal, int blnAwal, int thnAwal, int tglAkhir, int blnAkhir,
            int thnAkhir, double gLon, double gLat, double elev, double tmZn, PrayerMethod prayerMethod) {
        return getSalatRange(tglAwal, blnAwal, thnAwal, tglAkhir, blnAkhir, thnAkhir, gLon, gLat, elev, tmZn,
                prayerMethod, null, null, null, null, null, null, null, null);
    }

    /**
     * Waktu salat untuk rentang tanggal. Satu baris per hari: {@code jd} ({@link Double}) lalu {@code subuh} …
     * {@code nisfuLail}, masing-masing jam desimal ({@link Double}) bila normal, atau nama status ({@link String},
     * {@link SalatStatus#value()}).
     *
     * <p>CATATAN: {@code ihtyDuha} &amp; {@code ihtyNisfu} tidak diteruskan (sama seperti Dart).
     */
    public List<Map<String, Object>> getSalatRange(int tglAwal, int blnAwal, int thnAwal, int tglAkhir, int blnAkhir,
            int thnAkhir, double gLon, double gLat, double elev, double tmZn, PrayerMethod prayerMethod,
            Integer ihtySubuh, Integer ihtySyuruk, Integer ihtyDuha, Integer ihtyZuhur, Integer ihtyAsar,
            Integer ihtyMagrib, Integer ihtyIsya, Integer ihtyNisfu) {
        List<Map<String, Object>> results = new ArrayList<>();

        double jdStart = this.julianDay.kmjd(tglAwal, blnAwal, thnAwal, 12.0, tmZn);
        double jdEnd = this.julianDay.kmjd(tglAkhir, blnAkhir, thnAkhir, 12.0, tmZn);

        for (double jd = jdStart; jd <= jdEnd; jd += 1.0) {
            int tgl = Integer.parseInt(this.julianDay.jdkm(jd, tmZn, "TGL"));
            int bln = Integer.parseInt(this.julianDay.jdkm(jd, tmZn, "BLN"));
            int thn = Integer.parseInt(this.julianDay.jdkm(jd, tmZn, "THN"));

            // isRamadan tidak diisi: dideteksi otomatis per hari.
            // CATATAN: ihtyDuha & ihtyNisfu tidak diteruskan (sama seperti Dart).
            SalatDailyResult daily = this.waktuSalatHarian(tgl, bln, thn, gLon, gLat, elev, tmZn, prayerMethod,
                    ihtySubuh, ihtySyuruk, null, ihtyZuhur, ihtyAsar, ihtyMagrib, ihtyIsya, null, null);

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("jd", jd);
            row.put("subuh", v(daily.subuh()));
            row.put("syuruk", v(daily.syuruk()));
            row.put("duha", v(daily.duha()));
            row.put("zuhur", v(daily.zuhur()));
            row.put("asar", v(daily.asar()));
            row.put("magrib", v(daily.magrib()));
            row.put("isya", v(daily.isya()));
            row.put("nisfuLail", v(daily.nisfuLail()));
            results.add(row);
        }

        return results;
    }

    private static Object v(SalatValue s) {
        return s.isNormal() ? s.time() : s.status().value();
    }
}
