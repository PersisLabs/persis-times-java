package io.github.persislabs.persistimes.service;

import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.core.qibla.ArahKiblat;
import io.github.persislabs.persistimes.model.qibla.QiblaEventResult;
import io.github.persislabs.persistimes.model.qibla.QiblaMoonYearlyEvent;
import io.github.persislabs.persistimes.model.qibla.QiblaMoonYearlyResult;
import io.github.persislabs.persistimes.model.qibla.QiblaResult;
import java.util.ArrayList;
import java.util.List;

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
 * Port {@code QiblaService} (persis_times/lib/src/service/qibla_service.dart). Parameter bernama Dart / objek opsi TS
 * menjadi parameter posisional (urutan = urutan field TS).
 */
public class QiblaService {
    private final ArahKiblat aq = new ArahKiblat();
    private final JulianDay jd = new JulianDay();

    /** Satu baris {@link #getQiblaRange} (Dart: {@code Map<String, dynamic>}). */
    public record QiblaRangeItem(double jd, Double bayangan1, Double bayangan2) {
    }

    /** Satu baris {@link #getRashdulRange} (Dart: {@code Map<String, dynamic>}). */
    public record RashdulRangeItem(int tahun, QiblaEventResult rashdul1, QiblaEventResult rashdul2) {
    }

    /** Satu baris {@link #getAntipodaRange} (Dart: {@code Map<String, dynamic>}). */
    public record AntipodaRangeItem(int tahun, QiblaEventResult antipoda1, QiblaEventResult antipoda2) {
    }

    /** {@link #getQibla(int, int, int, double, double, double, String)} dengan {@code azQiblat = "spherical"}. */
    public QiblaResult getQibla(int tglM, int blnM, int thnM, double gLon, double gLat, double tmZn) {
        return getQibla(tglM, blnM, thnM, gLon, gLat, tmZn, "spherical");
    }

    /** Arah, jarak, bayangan kiblat harian, rashdul kiblat &amp; antipoda untuk satu tanggal/lokasi. */
    public QiblaResult getQibla(int tglM, int blnM, int thnM, double gLon, double gLat, double tmZn,
            String azQiblat) {
        return new QiblaResult(
                aq.arahQiblatSpherical(gLon, gLat),
                aq.arahQiblaWithEllipsoidCorrection(gLon, gLat),
                aq.arahQiblaVincenty(gLon, gLat, "PtoQ"),
                aq.jarakQiblatSpherical(gLon, gLat),
                aq.jarakQiblatEllipsoid(gLon, gLat),
                aq.arahQiblaVincenty(gLon, gLat, "Dist") / 1000.0,
                aq.bayanganQiblatHarian(gLon, gLat, tglM, blnM, thnM, tmZn, azQiblat, 1),
                aq.bayanganQiblatHarian(gLon, gLat, tglM, blnM, thnM, tmZn, azQiblat, 2),
                aq.rashdulQiblat(thnM, tmZn, 1),
                aq.rashdulQiblat(thnM, tmZn, 2),
                aq.antipodaKabah(thnM, tmZn, 1),
                aq.antipodaKabah(thnM, tmZn, 2));
    }

    /** {@link #getQiblaRange(int, int, int, int, int, int, double, double, double, String)} dengan spherical. */
    public List<QiblaRangeItem> getQiblaRange(int tglAwal, int blnAwal, int thnAwal, int tglAkhir, int blnAkhir,
            int thnAkhir, double gLon, double gLat, double tmZn) {
        return getQiblaRange(tglAwal, blnAwal, thnAwal, tglAkhir, blnAkhir, thnAkhir, gLon, gLat, tmZn, "spherical");
    }

    /** Bayangan kiblat harian untuk rentang tanggal (inklusif). */
    public List<QiblaRangeItem> getQiblaRange(int tglAwal, int blnAwal, int thnAwal, int tglAkhir, int blnAkhir,
            int thnAkhir, double gLon, double gLat, double tmZn, String azQiblat) {
        List<QiblaRangeItem> results = new ArrayList<>();

        double jdStart = this.jd.kmjd(tglAwal, blnAwal, thnAwal, 12.0, tmZn);
        double jdEnd = this.jd.kmjd(tglAkhir, blnAkhir, thnAkhir, 12.0, tmZn);

        for (double jd = jdStart; jd <= jdEnd; jd += 1.0) {
            int tgl = Integer.parseInt(this.jd.jdkm(jd, tmZn, "TGL"));
            int bln = Integer.parseInt(this.jd.jdkm(jd, tmZn, "BLN"));
            int thn = Integer.parseInt(this.jd.jdkm(jd, tmZn, "THN"));

            Double bayangan1 = aq.bayanganQiblatHarian(gLon, gLat, tgl, bln, thn, tmZn, azQiblat, 1);
            Double bayangan2 = aq.bayanganQiblatHarian(gLon, gLat, tgl, bln, thn, tmZn, azQiblat, 2);

            results.add(new QiblaRangeItem(jd, bayangan1, bayangan2));
        }

        return results;
    }

    /** Rashdul kiblat Matahari (dua peristiwa) per tahun dalam rentang. */
    public List<RashdulRangeItem> getRashdulRange(int tahunAwal, int tahunAkhir, double tmZn) {
        List<RashdulRangeItem> results = new ArrayList<>();

        for (int tahun = tahunAwal; tahun <= tahunAkhir; tahun++) {
            QiblaEventResult rashdul1 = aq.rashdulQiblat(tahun, tmZn, 1);
            QiblaEventResult rashdul2 = aq.rashdulQiblat(tahun, tmZn, 2);

            results.add(new RashdulRangeItem(tahun, rashdul1, rashdul2));
        }

        return results;
    }

    /** Antipoda Ka'bah (dua peristiwa) per tahun dalam rentang. */
    public List<AntipodaRangeItem> getAntipodaRange(int tahunAwal, int tahunAkhir, double tmZn) {
        List<AntipodaRangeItem> results = new ArrayList<>();

        for (int tahun = tahunAwal; tahun <= tahunAkhir; tahun++) {
            QiblaEventResult antipoda1 = aq.antipodaKabah(tahun, tmZn, 1);
            QiblaEventResult antipoda2 = aq.antipodaKabah(tahun, tmZn, 2);

            results.add(new AntipodaRangeItem(tahun, antipoda1, antipoda2));
        }

        return results;
    }

    // RASHDUL QIBLAT DENGAN BULAN PER-RANGE

    /** Rashdul kiblat Bulan per tahun dalam rentang. */
    public QiblaMoonYearlyResult getRashdulBulanRange(int tahunAwal, int tahunAkhir, double tmZn) {
        return getRashdulBulanRange(tahunAwal, tahunAkhir, tmZn, false);
    }

    /**
     * Rashdul kiblat Bulan per tahun dalam rentang. {@code koreksi} = {@code true}: kulminasi atas (lihat
     * {@link ArahKiblat#rashdulQiblatBulan(int, double, boolean)}); {@code false} identik dengan Dart.
     */
    public QiblaMoonYearlyResult getRashdulBulanRange(int tahunAwal, int tahunAkhir, double tmZn, boolean koreksi) {
        List<QiblaMoonYearlyEvent> results = new ArrayList<>();

        for (int tahun = tahunAwal; tahun <= tahunAkhir; tahun++) {
            List<QiblaEventResult> events = aq.rashdulQiblatBulan(tahun, tmZn, koreksi);

            results.add(new QiblaMoonYearlyEvent(tahun, events));
        }

        return new QiblaMoonYearlyResult(results);
    }
}
