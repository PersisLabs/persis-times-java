package io.github.persislabs.persistimes.extras;

import io.github.persislabs.persistimes.core.Dart;
import io.github.persislabs.persistimes.service.CalendarService;
import java.util.LinkedHashMap;
import java.util.Map;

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
 * Port {@code extras/hari-raya.ts} ({@code ramadan_helper.dart} dan {@code _cjdnAwalBulan} /
 * {@code hitungHariRayaIsolate} aplikasi PERSIS TIMES): tanggal hari raya berikutnya (1 Ramadan, 1 Syawal,
 * 10 Zulhijah) menurut kalender pilihan: {@code "mabims"} | {@code "turki"} | {@code "ummulqura"} (selain itu →
 * MABIMS; lihat {@link KalenderKey#value()}). Deteksi malam Ramadan ada di {@link RamadanHelper}.
 *
 * <p>TANGGAL: aslinya memakai {@code DateTime} lokal Dart (bergantung zona waktu perangkat). Di sini API memakai
 * TANGGAL SIPIL murni ({@link TanggalSipil}) — yaitu tanggal kalender lokal pengguna — dan semua aritmetika hari
 * dikerjakan tanpa zona ({@code java.time.LocalDate}), sehingga hasil tidak bergantung zona waktu mesin.
 */
public final class HariRaya {
    /** Urutan target: nama, bulan Hijriah, tanggal Hijriah. */
    private static final String[] NAMA = {"ramadan", "fitri", "adha"};
    private static final int[] BULAN = {9, 10, 12};
    private static final int[] HARI = {1, 1, 10};

    private HariRaya() {
    }

    /** Instance CalendarService dibuat saat pertama dipakai (TS: {@code cal()} lazy). */
    private static final class Cal {
        static final CalendarService INSTANCE = new CalendarService();
    }

    /** JD awal bulan Hijriah (abq) menurut kalender {@code key}. */
    public static double abqKalender(String key, int blnH, int thnH) {
        switch (key == null ? "" : key) {
            case "turki":
                return Cal.INSTANCE.abqTurki(blnH, thnH);
            case "ummulqura":
                return Cal.INSTANCE.abqUmmulQura(blnH, thnH);
            default:
                return Cal.INSTANCE.abqMabims(blnH, thnH);
        }
    }

    /** CJDN tanggal 1 bulan Hijriah {@code blnH}/{@code thnH} menurut kalender {@code key} ({@code _cjdnAwalBulan}). */
    public static int cjdnAwalBulan(String key, int blnH, int thnH) {
        return Dart.toInt(Math.floor(abqKalender(key, blnH, thnH) + 0.5));
    }

    /**
     * Cari tanggal Masehi berikutnya (≥ {@code hariIni}) untuk 1 Ramadan, 1 Syawal, dan 10 Zulhijah
     * ({@code hitungHariRayaIsolate}). {@code hariIni} = tanggal sipil lokal pengguna.
     *
     * <p>CATATAN: aslinya CJDN hari ini = {@code today.difference(DateTime(1970,1,1)).inDays + 2440588} pada waktu
     * lokal; di zona ber-DST selisih bisa kurang 1 jam sehingga {@code inDays} terpotong satu hari. Nilai itu hanya
     * untuk menaksir tahun Hijriah, jadi hasil akhir praktis tidak terpengaruh.
     */
    public static HariRayaBerikutnya hariRayaBerikutnya(String key, TanggalSipil hariIni) {
        TanggalSipil today = Internal.normalisasiTanggal(hariIni.tahun(), hariIni.bulan(), hariIni.tanggal());
        int cjdnToday = Internal.tanggalKeCjdn(today.tahun(), today.bulan(), today.tanggal());
        int hyEst = Dart.toInt(Math.floor((cjdnToday - 1948440) / 354.367) + 1);

        TanggalHariRaya[] out = new TanggalHariRaya[NAMA.length];
        for (int ti = 0; ti < NAMA.length; ti++) {
            int month = BULAN[ti];
            int day = HARI[ti];
            for (int hy = hyEst - 1; hy <= hyEst + 2; hy++) {
                int cjdn = cjdnAwalBulan(key, month, hy) + (day - 1);
                if (cjdn >= cjdnToday) {
                    TanggalSipil t = Internal.cjdnKeTanggalSipil(cjdn);
                    out[ti] = new TanggalHariRaya(t.tahun(), t.bulan(), t.tanggal(), cjdn, Internal.isoTanggal(t));
                    break;
                }
            }
        }
        return new HariRayaBerikutnya(out[0], out[1], out[2]);
    }

    /**
     * Bentuk keluaran persis {@code hitungHariRayaIsolate}: {@code {ramadan, fitri, adha}} → string ISO lokal
     * (kunci yang tidak ditemukan tidak ada).
     */
    public static Map<String, String> hitungHariRaya(String key, TanggalSipil hariIni) {
        HariRayaBerikutnya r = hariRayaBerikutnya(key, hariIni);
        TanggalHariRaya[] v = {r.ramadan(), r.fitri(), r.adha()};
        Map<String, String> out = new LinkedHashMap<>();
        for (int i = 0; i < NAMA.length; i++) {
            if (v[i] != null) {
                out.put(NAMA[i], v[i].iso());
            }
        }
        return out;
    }
}
