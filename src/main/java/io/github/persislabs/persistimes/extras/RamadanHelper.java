package io.github.persislabs.persistimes.extras;

import io.github.persislabs.persistimes.core.Dart;
import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import java.util.HashMap;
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
 * Port {@code RamadanHelper} (extras/hari-raya.ts, {@code ramadan_helper.dart}): deteksi Ramadan. Dipakai untuk
 * Isya berbasis interval (Ummul Qura): 90 menit setelah Magrib, atau 120 menit pada bulan Ramadan. Buat satu
 * instance per proses hitung; rentang Ramadan per tahun Hijriah di-cache (tidak thread-safe).
 */
public final class RamadanHelper {
    private final JulianDay jd = new JulianDay();
    private final Map<String, RentangRamadan> cache = new HashMap<>();

    /** CJDN 1 Ramadan (awal) dan 1 Syawal (akhir, eksklusif). */
    public RentangRamadan rentang(String key, int thnH) {
        String ck = key + ":" + thnH;
        RentangRamadan cached = cache.get(ck);
        if (cached != null) {
            return cached;
        }
        RentangRamadan r = new RentangRamadan(
                Dart.toInt(Math.floor(HariRaya.abqKalender(key, 9, thnH) + 0.5)),
                Dart.toInt(Math.floor(HariRaya.abqKalender(key, 10, thnH) + 0.5)));
        cache.put(ck, r);
        return r;
    }

    /**
     * Apakah malam setelah Magrib pada tanggal Masehi (tgl, bln, thn) sudah Ramadan? Hari Hijriah dimulai saat
     * Magrib, jadi Isya pada sore tanggal D termasuk tanggal Hijriah D+1.
     *
     * <p>CATATAN: aslinya {@code DateTime(thn, bln, tgl).add(Duration(days: 1))} (lokal) — di zona ber-DST bisa
     * tetap di tanggal yang sama pada hari pergantian DST. Di sini memakai hari sipil berikutnya.
     */
    public boolean isRamadanMalam(int tgl, int bln, int thn, String key) {
        try {
            TanggalSipil besok = Internal.normalisasiTanggal(thn, bln, tgl + 1);
            double jdv = jd.kmjd(besok.tanggal(), besok.bulan(), besok.tahun());
            double cjdn = Math.floor(jdv + 0.5);
            int thnH = ((Number) jd.cjdnkh(cjdn, 2, 2, "THNH")).intValue();
            RentangRamadan r = rentang(key, thnH);
            return cjdn >= r.awal() && cjdn < r.akhir();
        } catch (RuntimeException e) {
            return false;
        }
    }
}
