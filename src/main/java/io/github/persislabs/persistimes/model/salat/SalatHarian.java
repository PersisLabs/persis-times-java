package io.github.persislabs.persistimes.model.salat;

import java.time.LocalDate;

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
/**
 * Satu baris jadwal salat dari {@code SalatService.jadwalSalat(...)}.
 *
 * <p>Tanggal mengikuti kalender Masehi library: Gregorian sejak 15 Oktober 1582, Julian sebelumnya.
 *
 * @param tanggal tanggal (1–31)
 * @param bulan bulan (1–12)
 * @param tahun tahun astronomis (0 = 1 SM)
 * @param jd Julian Day tengah hari lokal tanggal tersebut
 * @param waktu waktu-waktu salat hari itu
 */
public record SalatHarian(int tanggal, int bulan, int tahun, double jd, SalatDailyResult waktu) {

    /**
     * Tanggal sebagai {@link LocalDate} (kalender ISO/Gregorian proleptik). Untuk tanggal sebelum 15 Oktober 1582
     * nilainya bisa berbeda dari {@link #tanggal()}/{@link #bulan()}, atau melempar
     * {@link java.time.DateTimeException} bila tanggal Julian itu tidak ada di Gregorian (mis. 29 Februari 1500).
     */
    public LocalDate tanggalMasehi() {
        return LocalDate.of(tahun, bulan, tanggal);
    }
}
