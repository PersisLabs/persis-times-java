package io.github.persislabs.persistimes.service;

import io.github.persislabs.persistimes.core.Dart;
import io.github.persislabs.persistimes.core.astronomy.DynamicalTime;
import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.core.astronomy.MoonDistance;
import io.github.persislabs.persistimes.core.astronomy.MoonFunction;
import io.github.persislabs.persistimes.core.astronomy.MoonLatitude;
import io.github.persislabs.persistimes.core.astronomy.MoonLongitude;
import io.github.persislabs.persistimes.core.astronomy.SunFunction;
import io.github.persislabs.persistimes.core.math.MathFunction;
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
 * Port {@code CalendarService} (persis_times/lib/src/service/calendar_service.dart).
 *
 * <p>{@code abq*} mengembalikan JD (pukul 00 lokal → dibulatkan ke atas) awal bulan Hijriah;
 * {@code serviceKalenderHijriah*} mengonversi tanggal Masehi → string
 * {@code "<Hari, tgl Bulan tahun> M | <tgl> <Bulan Hijriah> <tahun> H"}.
 */
public class CalendarService {
    /**
     * Port variabel top-level Dart {@code ab}. Method {@code serviceKalenderHijriah*} memanggil {@code abq*} lewat
     * instance global ini (bukan {@code this}), sama seperti Dart.
     */
    public static final CalendarService AB = new CalendarService();

    public final JulianDay julDay = new JulianDay();
    public final DynamicalTime dyTme = new DynamicalTime();
    public final SunFunction sn = new SunFunction();
    public final MathFunction mf = new MathFunction();
    public final MoonLongitude ml = new MoonLongitude();
    public final MoonLatitude mb = new MoonLatitude();
    public final MoonDistance md = new MoonDistance();
    public final MoonFunction mo = new MoonFunction();

    /** Fungsi {@code abq*}: (bulan Hijriah, tahun Hijriah) → JD awal bulan. */
    @FunctionalInterface
    private interface Abq {
        double apply(int blnH, int thnH);
    }

    /** Hisab awal bulan Hijriah menurut MABIMS (tinggi ≥ 3°, elongasi ≥ 6,4°) di 6 titik Indonesia. */
    public double abqMabims(int blnH, int thnH) {
        Lokasi[] lokasi = {
            // A. Empat titik paling barat (utara–selatan)
            new Lokasi(5 + 54.0 / 60 + 26.32 / 3600, 95 + 13.0 / 60 + 1.01 / 3600, 7), // 1. Sabang, Banda Aceh
            new Lokasi(-(5 + 22.0 / 60 + 28.8 / 3600), 102 + 13.0 / 60 + 54.86 / 3600, 7), // 2. Enggano, Bengkulu Utara
            new Lokasi(4 + 47.0 / 60 + 45.14 / 3600, 108 + 1.0 / 60 + 16.46 / 3600, 7), // 3. Natuna, Kepulauan Riau
            new Lokasi(-(7 + 4.0 / 60 + 26.1 / 3600), 106 + 31.0 / 60 + 53.71 / 3600, 7), // 4. Cibeas, Jawa Barat
            // B. Poros tengah (selatan–utara)
            new Lokasi(-(8 + 50.0 / 60 + 59.7 / 3600), 115 + 9.0 / 60 + 41.73 / 3600, 8), // 5. Pecatu, Bali
            new Lokasi(4 + 9.0 / 60 + 9.62 / 3600, 117 + 42.0 / 60 + 3.47 / 3600, 8), // 6. Sebatik, Kalimantan Utara
        };

        // Dart membuat instance lokal baru (membayangi field); hasilnya sama.
        SunFunction sn = new SunFunction();
        MoonFunction mo = new MoonFunction();

        double jdNM = mo.geocentricConjunction(blnH, thnH, 0.0, "Ijtimak");
        double delT = this.dyTme.deltaT(jdNM);
        double jdNM2 = mo.geocentricConjunction(blnH, thnH, delT, "Ijtimak");

        int irMabims = 2; // default, diganti bila syarat terpenuhi
        double jdGSBase = sn.jdGhurubSyams(jdNM2, lokasi[0].gLat(), lokasi[0].gLon(), 10.0, lokasi[0].tmZn());
        double tmZnBase = lokasi[0].tmZn();

        for (Lokasi loc : lokasi) {
            double jdGS = sn.jdGhurubSyams(jdNM2, loc.gLat(), loc.gLon(), 10.0, loc.tmZn());
            double tHlal00 = mo.moonTopocentricAltitude(jdGS, delT, loc.gLon(), loc.gLat(), 10.0, 1010.0, 10.0,
                    "htoc");
            double elong00 = mo.moonSunGeocentricElongation(jdGS, delT);

            if (elong00 >= 6.4 && tHlal00 >= 3) {
                irMabims = 1;
                jdGSBase = jdGS; // pakai ghurub lokasi yang memenuhi syarat
                tmZnBase = loc.tmZn();
                break;
            }
        }

        double jdAbqMabims = this.mf.floor(jdGSBase + 0.5 + tmZnBase / 24.0) - 0.5 + tmZnBase / 24.0 + irMabims;

        return Math.ceil(jdAbqMabims);
    }

    /** Hisab awal bulan Hijriah menurut Wujudul Hilal (Yogyakarta). */
    public double abqWujudulHilal(int blnH, int thnH) {
        double gLon = 110 + 21.0 / 60;
        double gLat = -(7 + 48.0 / 60);
        double tmZn = 7;
        double elev = 30;

        double jdNM = this.mo.geocentricConjunction(blnH, thnH, 0.0, "Ijtimak");
        double delT = this.dyTme.deltaT(jdNM);
        double jdNM2 = this.mo.geocentricConjunction(blnH, thnH, delT, "Ijtimak");

        double jdGS = this.sn.jdGhurubSyams(jdNM2, gLat, gLon, elev, tmZn);
        // CATATAN: ghurub memakai elev 30 m, tetapi tinggi hilal memakai elev 10 m (sesuai Dart).
        double tHlal00 = this.mo.moonTopocentricAltitude(jdGS, delT, gLon, gLat, 10.0, 1010.0, 10.0, "htou");

        int wh = 2;

        if (tHlal00 > 0 && jdNM2 < jdGS) {
            wh = 1;
        }

        double jdAbqWH = this.mf.floor(jdGS + 0.5 + tmZn / 24.0) - 0.5 + tmZn / 24.0 + wh;

        return Math.ceil(jdAbqWH);
    }

    /** Hisab awal bulan Hijriah menurut kalender Ummul Qura (Makkah: Bulan terbenam setelah Matahari). */
    public double abqUmmulQura(int blnH, int thnH) {
        double gLon = 39 + 49.0 / 60 + 34.27 / 3600;
        double gLat = 21 + 25.0 / 60 + 21.02 / 3600;
        double tmZn = 3;
        double elev = 304;

        double jdNM = this.mo.geocentricConjunction(blnH, thnH, 0.0, "Ijtimak");
        double delT = this.dyTme.deltaT(jdNM);
        double jdNM2 = this.mo.geocentricConjunction(blnH, thnH, delT, "Ijtimak");
        double jdGS = this.sn.jdGhurubSyams(jdNM2, gLat, gLon, elev, tmZn);

        int tglM = Integer.parseInt(this.julDay.jdkm(jdGS, tmZn, "TGLM")); // tanggal LCT
        int blnM = Integer.parseInt(this.julDay.jdkm(jdGS, tmZn, "BLNM")); // bulan LCT
        int thnM = Integer.parseInt(this.julDay.jdkm(jdGS, tmZn, "THNM")); // tahun LCT

        double moonSet = this.mo.moonTransitRiseSet(tglM, blnM, thnM, gLon, gLat, elev, tmZn, "SET", 2);

        double sunSet = Dart.parseFloat(this.julDay.jdkm(jdGS, tmZn, "JAMDES"));

        // CATATAN: bila Bulan tidak terbenam, moonTransitRiseSet = 0 → dianggap "terbenam sebelum Matahari".
        int uQ = moonSet > sunSet && jdNM2 < jdGS ? 1 : 2;

        double jdAbqUQ = this.mf.floor(jdGS + 0.5 + tmZn / 24.0) - 0.5 + tmZn / 24.0 + uQ;

        return Math.ceil(jdAbqUQ);
    }

    /** Hisab awal bulan Hijriah menurut Turki/KHGT (tinggi ≥ 5°, elongasi ≥ 8° sebelum 00 UT). */
    public double abqTurki(int blnH, int thnH) {
        Lokasi2[] lokasi = {
            new Lokasi2(65, -166.7, -9),
            new Lokasi2(54.47, -164.91, -9),
            new Lokasi2(60, -139.6304, -9),
            new Lokasi2(55.9182, -133.8442, -8),
            new Lokasi2(50, -127.45, -8),
            new Lokasi2(47, -124.21, -8),
            new Lokasi2(34, -118.92, -8),
            new Lokasi2(33, -117.33, -8),
            new Lokasi2(20, -105.5555, -6),
            new Lokasi2(14, -91.557, -6),
            new Lokasi2(13, -87.62, -6),
            new Lokasi2(9, -83.65, -6),
            new Lokasi2(7.25, -80.9333, -5),
            new Lokasi2(7, -77.692, -5),
            new Lokasi2(3, -77.674, -5),
            new Lokasi2(0, -80.1, -5),
            new Lokasi2(-3, -79.83, -5),
            new Lokasi2(-8, -79.235, -5),
            new Lokasi2(-16, -74.0254, -4),
            new Lokasi2(-24, -70.5235, -4),
            new Lokasi2(-32, -71.5397, -4),
            new Lokasi2(-40, -73.726, -4),
            new Lokasi2(-44, -73.2683, -3),
            new Lokasi2(-49, -75.6755, -3),
            new Lokasi2(-55.9385, -67.2877, -3),
        };

        // 1. Ijtimak
        double jdNM = this.mo.geocentricConjunction(blnH, thnH, 0.0, "Ijtimak"); // UT
        double dT = this.dyTme.deltaT(jdNM);
        double jdNM2 = this.mo.geocentricConjunction(blnH, thnH, dT, "Ijtimak"); // UT + ΔT

        // 2. Batas 00 UT hari berikutnya
        double jd0UTNextDay = Math.floor(jdNM2 + 0.5) - 0.5 + 1.0;

        // 3. Loop lokasi
        int irTurki = 2;
        boolean isBefore00UT = false;
        boolean isAfter00UT = false;

        for (Lokasi2 loc : lokasi) {
            // CATATAN: ghurub dihitung dari jdNM (tanpa ΔT), bukan jdNM2 — sesuai Dart.
            double jdGS = this.sn.jdGhurubSyams2(jdNM, loc.gLat(), loc.gLon(), 0, loc.tmZn());
            double tHlal = this.mo.moonGeocentricAltitude(jdGS, dT, loc.gLon(), loc.gLat());
            double elong = this.mo.moonSunGeocentricElongation(jdGS, dT);

            if (elong >= 8 && tHlal >= 5) {
                if (jdGS < jd0UTNextDay) {
                    // Terpenuhi sebelum 00 UT → langsung keluar
                    isBefore00UT = true;
                    irTurki = 1;
                    break;
                } else {
                    // Terpenuhi setelah 00 UT → catat, lanjut loop
                    isAfter00UT = true;
                }
            }
        }

        // 4. Cadangan: cek fajar New Zealand
        if (!isBefore00UT && isAfter00UT) {
            double jdFP = Math.floor(jdNM2 + 0.5) - 0.5 + 17.0 / 24.0;

            double lonNZ = 174 + 48 / 60.0; // 174.8°
            double latNZ = -(41 + 19 / 60.0); // -41.317°
            double tzNZ = 12.0;

            double kwd = (lonNZ - tzNZ * 15) / 15.0;

            double dek = this.sn.sunGeocentricDeclination(jdFP, 0);
            double eqt = this.sn.equationOfTime(jdFP, 0);

            double hmF = -18.0;

            MathFunction mf = this.mf;
            double hAm = mf.deg(
                    Math.acos(
                            (Math.sin(mf.rad(hmF)) - Math.sin(mf.rad(latNZ)) * Math.sin(mf.rad(dek)))
                                    / (Math.cos(mf.rad(latNZ)) * Math.cos(mf.rad(dek)))));

            double awf = 12.0 - eqt - hAm / 15.0 - kwd;

            double awfUTC = mf.mod(awf - 12.0, 24.0);

            double jdFUTC = Math.floor(jdNM2 + 0.5) - 0.5 + awfUTC / 24.0;

            irTurki = jdNM2 < jdFUTC ? 1 : 2;
        }

        // 5. ABQ akhir
        double abq = Math.floor(jdNM2 + 0.5) + irTurki;

        return abq;
    }

    public final List<String> namaBulanHijriah = List.of(
            "Al-Muharram",
            "Shafar",
            "Rabiul Awwal",
            "Rabiul Akhir",
            "Jumadal Ula",
            "Jumadal Akhirah",
            "Rajab",
            "Syaban",
            "Ramadhan",
            "Syawwal",
            "Zulqadah",
            "Zulhijjah");

    /** Masehi → Hijriah menurut kriteria MABIMS. */
    public String serviceKalenderHijriahMABIMS(int tglM, int blnM, int thnM) {
        return this.serviceKalender(tglM, blnM, thnM, (b, t) -> AB.abqMabims(b, t));
    }

    /** Masehi → Hijriah menurut Wujudul Hilal. */
    public String serviceKalenderHijriahWH(int tglM, int blnM, int thnM) {
        return this.serviceKalender(tglM, blnM, thnM, (b, t) -> AB.abqWujudulHilal(b, t));
    }

    /** Masehi → Hijriah menurut Ummul Qura. */
    public String serviceKalenderHijriahUQ(int tglM, int blnM, int thnM) {
        return this.serviceKalender(tglM, blnM, thnM, (b, t) -> AB.abqUmmulQura(b, t));
    }

    /** Masehi → Hijriah menurut Turki/KHGT. */
    public String serviceKalenderHijriahTURKI(int tglM, int blnM, int thnM) {
        return this.serviceKalender(tglM, blnM, thnM, (b, t) -> AB.abqTurki(b, t));
    }

    /**
     * Badan bersama keempat {@code serviceKalenderHijriah*} (di Dart ditulis berulang, identik kecuali fungsi
     * {@code abq*} yang dipakai).
     */
    private String serviceKalender(int tglM, int blnM, int thnM, Abq abq) {
        double jd = this.julDay.kmjd(tglM, blnM, thnM);
        double jdTarget = this.jdToCJDN(jd);

        int thnH = Integer.parseInt(String.valueOf(this.julDay.cjdnkh(this.jdToCJDN(jd), 2, 2, "THNH")));

        List<Double> abqList = new ArrayList<>();

        // Buffer di awal dan akhir agar semua tanggal ter-cover
        abqList.add(abq.apply(12, thnH - 1)); // Zulhijjah tahun lalu

        for (int blnH = 1; blnH <= 12; blnH++) {
            abqList.add(abq.apply(blnH, thnH));
        }

        abqList.add(abq.apply(1, thnH + 1)); // Muharram tahun depan
        abqList.add(abq.apply(2, thnH + 1)); // Safar tahun depan (batas akhir)

        // Loop hari dari tiap ABQ ke ABQ berikutnya
        for (int i = 0; i < abqList.size() - 1; i++) {
            double cjdnStart = this.jdToCJDN(abqList.get(i));
            double cjdnEnd = this.jdToCJDN(abqList.get(i + 1));

            // Pemetaan indeks ke bulan/tahun Hijriah
            int blnH = i == 0 ? 12 : i == 13 ? 1 : i == 14 ? 2 : i;
            int thnHij = i == 0 ? thnH - 1 : i >= 13 ? thnH + 1 : thnH;

            String namaBlnH = this.namaBulanHijriah.get(blnH - 1);

            int nomorUrut = 1;
            for (double cjdn = cjdnStart; cjdn < cjdnEnd; cjdn++) {
                if (cjdn == jdTarget) {
                    return this.julDay.jdkm(this.cjdnToJD(cjdn)) + " M | " + nomorUrut + " " + namaBlnH + " "
                            + thnHij + " H";
                }
                nomorUrut++;
            }
        }

        return "Tidak ditemukan";
    }

    /** JD → CJDN (Chronological Julian Day Number, hari kalender tengah malam–tengah malam). */
    private double jdToCJDN(double jd) {
        return Math.floor(jd + 0.5);
    }

    /** CJDN → JD (untuk tampilan). */
    private double cjdnToJD(double cjdn) {
        return cjdn - 0.5;
    }
}
