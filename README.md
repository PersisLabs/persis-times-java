# persis-times (Java)

Port Java dari library Dart [`persis_times`](https://pub.dev/packages/persis_times) **v1.0.47**, yaitu mesin hisab
aplikasi **PERSIS TIMES** (Dewan Hisab dan Rukyat PP Persatuan Islam). Backend dan aplikasi JVM (Spring Boot,
Quarkus, Micronaut, Jakarta EE, Kotlin, Android, atau Java murni) bisa memakai **rumus yang sama persis** dengan
aplikasi Android/iOS Flutter-nya:

- Posisi Matahari **VSOP87D** & Bulan **ELPMPP02** (38.326 suku koreksi), juga versi **Meeus**
- **Waktu salat** (9 metode bawaan + kustom, ihtiyath, status lintang tinggi)
- **Arah kiblat** (bola, ellipsoid, Vincenty), bayangan kiblat harian, **rashdul kiblat** & antipoda Ka'bah
- **Kalender Hijriah**: MABIMS, Wujudul Hilal, Ummul Qura, Turki/KHGT, juga kalender aritmetik
- **Hisab awal bulan** & data hilal, **peta visibilitas hilal**
- **Gerhana Bulan & Matahari**: elemen Besselian, global & lokal, daftar per rentang tahun Hijriah
- Rumus tingkat aplikasi (`extras`): kriteria Odeh, Yallop, Maunder, Bruin, SAAO, MABIMS, KHGT, peta zona
  visibilitas, model Kastner, jarak Vincenty, hari raya & Ramadan, fase Bulan (port sedang dikerjakan)

Tanpa dependency runtime: cukup JDK standar.

Port bahasa lain:

- JavaScript/TypeScript [`@persislabs/persis-times`](https://github.com/PersisLabs/falak-libs/tree/main/packages/persis-times)
- PHP [`persislabs/persis-times`](https://github.com/PersisLabs/persis-times-php)
- Go [`github.com/PersisLabs/persis-times-go`](https://github.com/PersisLabs/persis-times-go)
- Rust [`persis-times`](https://github.com/PersisLabs/persis-times-rust)
- Dart/Flutter [`persislabs_persis_times`](https://github.com/PersisLabs/persis-times-dart) (pelengkap `persis_times`: rumus tingkat aplikasi + API bertipe)

## Instalasi

Gradle (Kotlin DSL):

```kotlin
dependencies {
    implementation("io.github.persislabs:persis-times:0.3.0")
}
```

Maven:

```xml
<dependency>
    <groupId>io.github.persislabs</groupId>
    <artifactId>persis-times</artifactId>
    <version>0.3.0</version>
</dependency>
```

Butuh **Java 17** atau lebih baru (bytecode Java 17), jadi bisa dipakai juga dari **Kotlin** dan **Android**.

Tersedia di [Maven Central](https://central.sonatype.com/artifact/io.github.persislabs/persis-times).

## Akurasi: identik dengan versi Dart

Setiap modul diuji paritas terhadap package Dart asli memakai fixture dari
[persis-times-fixtures](https://github.com/PersisLabs/persis-times-fixtures): 16.073 kasus yang dihasilkan dengan
menjalankan `persis_times` 1.0.47 di Dart, dipakai bersama oleh semua port. Hasil Java cocok di semua area (toleransi
relatif 1e-9), dan untuk modul astronomi inti **identik bit per bit**. CI menjalankan uji paritas di runtime
**JDK 17, 21, dan 25**. Contoh di bawah juga menghasilkan output yang sama persis, baris per baris, dengan contoh di
port TypeScript dan PHP.

| Area | Isi | Kasus |
|---|---|---|
| `base` | Julian Day, ΔT, format sudut & jam | 1.370 |
| `astro` | VSOP87D, ELPMPP02, nutasi | 4.454 |
| `meeus` | algoritma Meeus | 3.718 |
| `salat` | waktu salat, kalender, efemeris | 2.982 |
| `hisab` | kiblat, hisab awal bulan, peta visibilitas | 1.498 |
| `lunar` | gerhana Bulan | 517 |
| `solar` | gerhana Matahari | 511 |
| `extras` | kriteria visibilitas, Kastner, Vincenty, hari raya, fase Bulan | 1.023 |

### Opsi koreksi (opt-in)

Beberapa perilaku Dart 1.0.47 menyimpang dari rujukan ([falak-libs#21](https://github.com/PersisLabs/falak-libs/issues/21),
[falak-libs#22](https://github.com/PersisLabs/falak-libs/issues/22)). Bawaannya dibiarkan identik dengan aplikasi
PERSIS TIMES (uji paritas tetap lulus); koreksinya bisa dipilih, sama seperti port TypeScript 0.3.0:

```java
import io.github.persislabs.persistimes.core.astronomy.DeltaTModel;
import io.github.persislabs.persistimes.core.astronomy.DynamicalTime;
import io.github.persislabs.persistimes.core.prayer.PrayerMethod;
import io.github.persislabs.persistimes.core.qibla.ArahKiblat;
import io.github.persislabs.persistimes.service.HisabAwalBulanService;
import io.github.persislabs.persistimes.service.QiblaService;

// ΔT dengan koefisien NASA yang benar + observasi IERS. Berlaku global untuk seluruh library
// (kalender, hisab, gerhana). Memperbaiki panjang bulan tidak wajar di 1246–1276 H.
DynamicalTime.setModel(DeltaTModel.KOREKSI);   // kembali ke bawaan: DeltaTModel.PERSIS

PrayerMethod.ISLAMIC_SOCIETY_NORTH_AMERICA_15;  // ISNA −15°/−15° (entri bawaan tetap −18°/−18°)
new ArahKiblat().jarakQiblatSphericalRataRata(106.8456, -6.2088); // jari-jari rata-rata 6.371,0088 km

// Argumen terakhir koreksiTrue = true: longitudeTrue/latitudeTrue Bulan bernilai geometris
new HisabAwalBulanService().hitung(9, 1447, 106.8456, -6.2088, 7, 8, 1010, 27, 0, 0, true);

// Argumen terakhir koreksi = true: rashdul Bulan pada kulminasi atas (bawaan: kulminasi bawah, seperti Dart)
new QiblaService().getRashdulBulanRange(2026, 2026, 7, true);
```

## Konvensi

- Paket `io.github.persislabs.persistimes.*`: `core` (`Dart`, `DataStore`), `core.astronomy`, `core.math`,
  `core.prayer`, `core.qibla`, `model.*`, `service`, `extras`.
- Nama class dan method **sama dengan versi Dart/TypeScript**. Parameter bernama/opsional Dart
  (`{required int blnH, ...}`) menjadi **overload** Java dengan urutan argumen sama dengan Dart: versi lengkap
  ditambah versi yang membuang parameter opsional dari belakang, mis. `mf.dhhms(x)`, `mf.dhhms(x, "HH:MM:SS", 0)`.
  Parameter opsional yang boleh kosong ditulis `null`.
- Selain API paritas itu, tersedia API bertipe yang lebih nyaman:
  - `Ihtiyath.builder().subuh(2).magrib(2).build()` (atau `Ihtiyath.semua(2)`) untuk
    `salat.waktuSalatHarian(LocalDate, gLon, gLat, elev, tmZn, metode, ihtiyath)`, menggantikan 8 argumen
    `Integer` nullable;
  - `salat.jadwalSalat(awal, akhir, ...)` → `List<SalatHarian>` sebagai pengganti `getSalatRange`
    (`List<Map<String, Object>>`);
  - `hasil.asMap()` untuk mengiterasi semua waktu salat secara berurutan;
  - `jd.jdKeHijriah(jd, tmZn)` / `jd.cjdnKeHijriah(cjdn)` → `TanggalHijriah` (tanggal, bulan, tahun, nama bulan,
    hari, pasaran) sebagai pengganti `jdkh`/`cjdnkh` yang mengembalikan `Object`.
- Model hasil berupa **`record`** (`hasil.subuh()`, `q.arahVincenty()`); enum memakai konstanta UPPER_SNAKE dengan
  `value()` yang mengembalikan nama Dart (`SalatStatus.BRIGHT.value()` → `"bright"`, `TimeScale.JD_UT`). Metode
  salat tersedia sebagai konstanta: `PrayerMethod.PERSATUAN_ISLAM`, `KEMENAG_RI`, `MUHAMMADIYAH`,
  `MUSLIM_WORLD_LEAGUE`, `UMMUL_QURA`, ..., atau `PrayerMethod.custom(nama, hmSubuh, hmIsya)`.
- Nilai yang bisa tidak ada (`double?` di Dart) bertipe **`Double`** dan bernilai `null` bila tidak ada (mis. waktu
  terbenam Bulan, kontak gerhana yang tidak terjadi); nilai pasti bertipe `double`.
- Bujur **timur positif**, lintang **utara positif**, dalam derajat desimal.
- `tmZn` = zona waktu dalam jam (WIB = 7, WITA = 8, WIT = 9).
- `elev` = ketinggian tempat (meter), `pres` = tekanan udara (mbar), `temp` = suhu (°C).
- `jd` = Julian Day (UT), `deltaT` = ΔT dalam detik (`new DynamicalTime().deltaT(jd)`).
- Waktu dikembalikan sebagai **jam desimal** lokal. Format dengan `new MathFunction().dhhm(jam)` → `"11:41"`,
  `dhhms(jam)` → `"11:41:07.12"`, sudut dengan `dddms(derajat)` → `"295° 09’ 06.258”"`.
- Untuk mencetak angka seperti Dart/JS, pakai `Dart.toFixed(x, 2)` atau `Dart.jsStr(x)`, bukan
  `String.format("%f")` / `"" + x` (beda pembulatan, locale, dan notasi `1.0E-7`).

## Cara pakai

Semua contoh di bawah dijalankan sungguhan (`src/examples/java/.../examples/ContohNN*.java`). Blok **Hasil** adalah
output aslinya, diperbarui dengan `./gradlew examples` dan dicek oleh `./gradlew check`.

### Waktu salat

<!-- contoh:Contoh01WaktuSalat.java -->
```java
import io.github.persislabs.persistimes.core.math.MathFunction;
import io.github.persislabs.persistimes.core.prayer.PrayerMethod;
import io.github.persislabs.persistimes.model.salat.Ihtiyath;
import io.github.persislabs.persistimes.model.salat.SalatDailyResult;
import io.github.persislabs.persistimes.model.salat.SalatHarian;
import io.github.persislabs.persistimes.service.SalatService;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/** Waktu salat harian &amp; bulanan (Jakarta, metode Persatuan Islam). */
public final class Contoh01WaktuSalat {
    private Contoh01WaktuSalat() {
    }

    public static void main(String[] args) {
        MathFunction mf = new MathFunction();
        SalatService salat = new SalatService();
        double gLon = 106.8456;
        double gLat = -6.2088;
        double elev = 8;
        double tmZn = 7;

        // 1) Jadwal satu hari. Setiap waktu berupa SalatValue(time: jam desimal | null, status).
        SalatDailyResult hari = salat.waktuSalatHarian(LocalDate.of(2026, 12, 2), gLon, gLat, elev, tmZn,
                PrayerMethod.PERSATUAN_ISLAM);
        System.out.println("Jakarta, 2 Desember 2026 (Persatuan Islam):");
        hari.asMap().forEach((nama, v) -> System.out.printf(Locale.ROOT, "  %-9s %s%n", nama,
                v.isNormal() ? mf.dhhm(v.time()) : v.status().value()));

        // 2) Bandingkan metode: sudut Subuh/Isya berbeda.
        System.out.println("\nSubuh & Isya per metode:");
        for (PrayerMethod m : List.of(PrayerMethod.KEMENAG_RI, PrayerMethod.MUHAMMADIYAH,
                PrayerMethod.MUSLIM_WORLD_LEAGUE, PrayerMethod.UMMUL_QURA)) {
            SalatDailyResult r = salat.waktuSalatHarian(2, 12, 2026, gLon, gLat, elev, tmZn, m);
            System.out.printf(Locale.ROOT, "  %-20s subuh %s  isya %s%n", m.name,
                    mf.dhhm(r.subuh().time()), mf.dhhm(r.isya().time()));
        }

        // 3) Metode kustom + ihtiyath (menit pengaman) per waktu; waktu yang tidak diisi = 0 menit.
        SalatDailyResult kustom = salat.waktuSalatHarian(LocalDate.of(2026, 12, 2), gLon, gLat, elev, tmZn,
                PrayerMethod.custom("Kustom -19/-17", -19, -17),
                Ihtiyath.builder().subuh(3).magrib(3).build());
        System.out.printf(Locale.ROOT, "%nKustom -19/-17 (+3 menit): subuh %s, magrib %s%n",
                mf.dhhm(kustom.subuh().time()), mf.dhhm(kustom.magrib().time()));

        // 4) Jadwal rentang tanggal (mis. awal Ramadhan 1448 H), satu SalatHarian per hari.
        List<SalatHarian> rentang = salat.jadwalSalat(LocalDate.of(2027, 2, 8), LocalDate.of(2027, 2, 12),
                gLon, gLat, elev, tmZn, PrayerMethod.PERSATUAN_ISLAM);
        System.out.println("\nTanggal      Subuh  Magrib Isya");
        for (SalatHarian h : rentang) {
            System.out.printf(Locale.ROOT, "  %02d-%02d-%d %s  %s  %s%n", h.tanggal(), h.bulan(), h.tahun(),
                    mf.dhhm(h.waktu().subuh().time()),
                    mf.dhhm(h.waktu().magrib().time()),
                    mf.dhhm(h.waktu().isya().time()));
        }

        // 5) Lintang tinggi: status bukan "normal" ketika Matahari tidak cukup turun.
        SalatDailyResult oslo = salat.waktuSalatHarian(21, 6, 2027, 10.75, 59.91, 0, 2,
                PrayerMethod.MUSLIM_WORLD_LEAGUE);
        System.out.println("\nOslo, 21 Juni 2027: subuh = " + oslo.subuh().status().value()
                + ", isya = " + oslo.isya().status().value());
    }
}
```

Hasil:

```text
Jakarta, 2 Desember 2026 (Persatuan Islam):
  subuh     04:03
  syuruk    05:27
  duha      05:42
  zuhur     11:41
  asar      15:07
  magrib    17:56
  isya      19:11
  nisfuLail 22:59

Subuh & Isya per metode:
  Kemenag RI           subuh 04:03  isya 19:11
  Muhammadiyah         subuh 04:12  isya 19:11
  Muslim World League  subuh 04:12  isya 19:06
  Ummul Qura           subuh 04:10  isya 19:26

Kustom -19/-17 (+3 menit): subuh 04:11, magrib 17:59

Tanggal      Subuh  Magrib Isya
  08-02-2027 04:35  18:17  19:28
  09-02-2027 04:36  18:17  19:28
  10-02-2027 04:36  18:17  19:28
  11-02-2027 04:36  18:16  19:28
  12-02-2027 04:37  18:16  19:27

Oslo, 21 Juni 2027: subuh = bright, isya = bright
```
<!-- /contoh -->

### Arah kiblat & rashdul kiblat

<!-- contoh:Contoh02Kiblat.java -->
```java
import io.github.persislabs.persistimes.core.Dart;
import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.core.math.MathFunction;
import io.github.persislabs.persistimes.core.qibla.ArahKiblat;
import io.github.persislabs.persistimes.model.qibla.QiblaEventResult;
import io.github.persislabs.persistimes.model.qibla.QiblaResult;
import io.github.persislabs.persistimes.service.QiblaService;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/** Arah &amp; jarak kiblat, bayangan kiblat harian, rashdul kiblat. */
public final class Contoh02Kiblat {
    private Contoh02Kiblat() {
    }

    public static void main(String[] args) {
        MathFunction mf = new MathFunction();
        JulianDay jd = new JulianDay();

        QiblaResult q = new QiblaService().getQibla(2, 12, 2026, 106.8456, -6.2088, 7);
        System.out.println("Kiblat dari Jakarta:");
        System.out.println("  arah (bola)      " + mf.dddms(q.arahSpherical(), "", 2));
        System.out.println("  arah (ellipsoid) " + mf.dddms(q.arahEllipsoid(), "", 2));
        System.out.println("  arah (Vincenty)  " + mf.dddms(q.arahVincenty(), "", 2) + "  = "
                + Dart.toFixed(q.arahVincenty(), 4) + "° dari utara");
        System.out.println("  jarak (Vincenty) " + Dart.toFixed(q.jarakVincentyKm(), 1) + " km");
        System.out.println("  bayangan kiblat 2 Des 2026: "
                + (q.bayangan1() == null ? "-" : mf.dhhms(q.bayangan1(), "HH:MM:SS", 0)) + " WIB");

        // Rashdul kiblat: Matahari tepat di atas Ka'bah (bayangan benda tegak mengarah kiblat).
        // jdkm(..., "JAMDES") mengembalikan String, jadi diurai dulu dengan Dart.parseFloat.
        Function<QiblaEventResult, String> fmt = e -> jd.jdkm(e.jd(), 7) + " pukul "
                + mf.dhhms(Dart.parseFloat(jd.jdkm(e.jd(), 7, "JAMDES")), "HH:MM:SS", 0) + " WIB";
        System.out.println("\nRashdul kiblat 2026 (tahun dari thnM):");
        System.out.println("  " + fmt.apply(q.rashdul1()));
        System.out.println("  " + fmt.apply(q.rashdul2()));

        // Kota lain, langsung lewat ArahKiblat.
        ArahKiblat ak = new ArahKiblat();
        System.out.println("\nArah kiblat (Vincenty) & jarak:");
        record Kota(String nama, double lon, double lat) {
        }
        for (Kota k : List.of(new Kota("London", -0.1276, 51.5072), new Kota("New York", -74.006, 40.7128),
                new Kota("Tokyo", 139.6917, 35.6895))) {
            double arah = ak.arahQiblaVincenty(k.lon(), k.lat(), "PtoQ");
            double jarak = ak.arahQiblaVincenty(k.lon(), k.lat(), "Dist") / 1000;
            System.out.printf(Locale.ROOT, "  %-9s %6s°  %s km%n", k.nama(), Dart.toFixed(arah, 2),
                    Dart.toFixed(jarak, 0));
        }
    }
}
```

Hasil:

```text
Kiblat dari Jakarta:
  arah (bola)      295° 09’ 06.26”
  arah (ellipsoid) 295° 00’ 20.56”
  arah (Vincenty)  295° 01’ 28.85”  = 295.0247° dari utara
  jarak (Vincenty) 7922.2 km
  bayangan kiblat 2 Des 2026: 08:49:02 WIB

Rashdul kiblat 2026 (tahun dari thnM):
  Kamis, 28 Mei 2026 pukul 16:17:58 WIB
  Rabu, 15 Juli 2026 pukul 16:26:42 WIB

Arah kiblat (Vincenty) & jarak:
  London    118.87°  4795 km
  New York   58.40°  10324 km
  Tokyo     293.09°  9491 km
```
<!-- /contoh -->

### Kalender Hijriah

<!-- contoh:Contoh03KalenderHijriah.java -->
```java
import io.github.persislabs.persistimes.core.Dart;
import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.core.astronomy.TanggalHijriah;
import io.github.persislabs.persistimes.service.CalendarService;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Kalender Hijriah: konversi Masehi ↔ Hijriah dengan 4 kriteria + kalender aritmetik. */
public final class Contoh03KalenderHijriah {
    private Contoh03KalenderHijriah() {
    }

    /** Fungsi abq*: (bulan Hijriah, tahun Hijriah) → JD tanggal 1 bulan tersebut. */
    @FunctionalInterface
    interface Abq {
        double apply(int blnH, int thnH);
    }

    public static void main(String[] args) {
        CalendarService cal = new CalendarService();
        JulianDay jd = new JulianDay();

        // 1) Masehi → Hijriah (tanggal sipil, Hijriah berganti saat ghurub tidak diperhitungkan di sini).
        System.out.println("2 Desember 2026 menurut tiap kriteria:");
        System.out.println("  MABIMS         " + cal.serviceKalenderHijriahMABIMS(2, 12, 2026));
        System.out.println("  Wujudul Hilal  " + cal.serviceKalenderHijriahWH(2, 12, 2026));
        System.out.println("  Ummul Qura     " + cal.serviceKalenderHijriahUQ(2, 12, 2026));
        System.out.println("  Turki / KHGT   " + cal.serviceKalenderHijriahTURKI(2, 12, 2026));

        // 2) Hijriah → Masehi: abq*(bulan, tahun) = JD tanggal 1 bulan Hijriah tersebut.
        System.out.println("\nAwal bulan penting 1448 H:");
        Map<String, Abq> kriteria = new LinkedHashMap<>();
        kriteria.put("MABIMS", cal::abqMabims);
        kriteria.put("Wujudul Hilal", cal::abqWujudulHilal);
        kriteria.put("Ummul Qura", cal::abqUmmulQura);
        kriteria.put("Turki/KHGT", cal::abqTurki);
        Map<String, Integer> bulanPenting = new LinkedHashMap<>();
        bulanPenting.put("1 Ramadhan", 9);
        bulanPenting.put("1 Syawal", 10);
        bulanPenting.put("1 Zulhijjah", 12);
        bulanPenting.forEach((bulan, b) -> {
            System.out.println("  " + bulan);
            kriteria.forEach((nama, abq) ->
                    System.out.printf(Locale.ROOT, "    %-14s %s%n", nama, jd.jdkm(abq.apply(b, 1448), 7)));
        });

        // 3) Julian Day & kalender aritmetik (urfi).
        double jdNow = jd.kmjd(2, 12, 2026, 19.5, 7); // 2 Des 2026 pukul 19.30 WIB
        System.out.println("\nJD 2 Des 2026 19:30 WIB = " + Dart.jsStr(jdNow));
        System.out.println("Kembali ke Masehi       = " + jd.jdkm(jdNow, 7) + " (jam " + jd.jdkm(jdNow, 7, "JAMDES")
                + ")");
        TanggalHijriah h = jd.jdKeHijriah(jdNow, 7); // record: tanggal, bulan, tahun, namaBulan, namaHari, pasaran
        System.out.println("Hijriah aritmetik       = " + h.format());
        System.out.println("Hari pasaran            = " + h.namaHari() + " " + h.pasaran());
    }
}
```

Hasil:

```text
2 Desember 2026 menurut tiap kriteria:
  MABIMS         Rabu, 2 Desember 2026 M | 22 Jumadal Akhirah 1448 H
  Wujudul Hilal  Rabu, 2 Desember 2026 M | 22 Jumadal Akhirah 1448 H
  Ummul Qura     Rabu, 2 Desember 2026 M | 22 Jumadal Akhirah 1448 H
  Turki / KHGT   Rabu, 2 Desember 2026 M | 23 Jumadal Akhirah 1448 H

Awal bulan penting 1448 H:
  1 Ramadhan
    MABIMS         Senin, 8 Februari 2027
    Wujudul Hilal  Senin, 8 Februari 2027
    Ummul Qura     Senin, 8 Februari 2027
    Turki/KHGT     Senin, 8 Februari 2027
  1 Syawal
    MABIMS         Rabu, 10 Maret 2027
    Wujudul Hilal  Rabu, 10 Maret 2027
    Ummul Qura     Selasa, 9 Maret 2027
    Turki/KHGT     Selasa, 9 Maret 2027
  1 Zulhijjah
    MABIMS         Sabtu, 8 Mei 2027
    Wujudul Hilal  Sabtu, 8 Mei 2027
    Ummul Qura     Jum'at, 7 Mei 2027
    Turki/KHGT     Jum'at, 7 Mei 2027

JD 2 Des 2026 19:30 WIB = 2461377.0208333335
Kembali ke Masehi       = Rabu, 2 Desember 2026 (jam 19.5)
Hijriah aritmetik       = Rabu, 21 Jumadal Akhirah 1448
Hari pasaran            = Rabu Pon
```
<!-- /contoh -->

### Hisab awal bulan (data hilal)

<!-- contoh:Contoh04HisabAwalBulan.java -->
```java
import io.github.persislabs.persistimes.core.Dart;
import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.core.math.MathFunction;
import io.github.persislabs.persistimes.model.awalbulan.HisabAwalBulanResult;
import io.github.persislabs.persistimes.service.HisabAwalBulanService;
import java.util.function.DoubleFunction;

/** Hisab awal bulan: data hilal Ramadhan 1448 H di Jakarta, saat ghurub hari ijtimak &amp; sehari sesudahnya. */
public final class Contoh04HisabAwalBulan {
    private Contoh04HisabAwalBulan() {
    }

    public static void main(String[] args) {
        MathFunction mf = new MathFunction();
        JulianDay jd = new JulianDay();
        double tmZn = 7;
        DoubleFunction<String> waktu = x -> jd.jdkm(x, tmZn) + " "
                + mf.dhhms(Dart.parseFloat(jd.jdkm(x, tmZn, "JAMDES")), "HH:MM:SS", 0) + " WIB";
        DoubleFunction<String> status = s -> s == 1 ? "memenuhi" : "tidak memenuhi";

        for (int tbhHari : new int[] {0, 1}) {
            HisabAwalBulanResult h = new HisabAwalBulanService().hitung(
                    9, 1448,              // bulan & tahun Hijriah yang dicari awalnya
                    106.8456, -6.2088,    // gLon, gLat
                    tmZn, 8,              // tmZn, elev
                    1010, 27,             // pres (mbar), temp (°C)
                    tbhHari,              // 0 = ghurub hari ijtimak, 1 = sehari sesudahnya
                    1);                   // optKriteria

            System.out.println("Hilal awal Ramadhan 1448 H, Jakarta (tbhHari = " + tbhHari + ")");
            System.out.println("  Ijtimak (geosentris)   " + waktu.apply(h.geojdIjtimak()));
            System.out.println("  Ghurub Matahari        " + waktu.apply(h.sunsetJD()));
            System.out.println("  Terbenam Bulan         "
                    + (h.moonsetJD() == null ? "-" : waktu.apply(h.moonsetJD())));
            System.out.println("  Umur hilal             " + mf.dhhm((h.sunsetJD() - h.geojdIjtimak()) * 24, "HHMM"));
            System.out.println("  Tinggi hilal hakiki    " + mf.dddms(h.moonTopo().altitudeAirlessCenter(), "", 0)
                    + " (toposentris, pusat piringan)");
            System.out.println("  Tinggi hilal mar'i     " + mf.dddms(h.moonTopo().altitudeObservedUpper(), "", 0)
                    + " (+refraksi, piringan atas)");
            System.out.println("  Elongasi (geo / topo)  " + Dart.toFixed(h.hilal().elongationGeo(), 2) + "° / "
                    + Dart.toFixed(h.hilal().elongationTopo(), 2) + "°");
            System.out.println("  q Odeh                 " + Dart.toFixed(h.hilal().qOdeh(), 3));
            System.out.println("  Kriteria MABIMS        " + status.apply(h.imkanMabimsStatus()));
            System.out.println("  Kriteria Turki/KHGT    " + status.apply(h.imkanTurkiStatus()));
            System.out.println("  Wujudul hilal          " + status.apply(h.wujudHilalStatus()) + "\n");
        }
    }
}
```

Hasil:

```text
Hilal awal Ramadhan 1448 H, Jakarta (tbhHari = 0)
  Ijtimak (geosentris)   Sabtu, 6 Februari 2027 22:56:04 WIB
  Ghurub Matahari        Sabtu, 6 Februari 2027 18:17:31 WIB
  Terbenam Bulan         Sabtu, 6 Februari 2027 18:06:00 WIB
  Umur hilal             -04h 39m
  Tinggi hilal hakiki    -3° 34’ 28” (toposentris, pusat piringan)
  Tinggi hilal mar'i     -2° 52’ 14” (+refraksi, piringan atas)
  Elongasi (geo / topo)  2.18° / 2.95°
  q Odeh                 -9.678
  Kriteria MABIMS        tidak memenuhi
  Kriteria Turki/KHGT    tidak memenuhi
  Wujudul hilal          tidak memenuhi

Hilal awal Ramadhan 1448 H, Jakarta (tbhHari = 1)
  Ijtimak (geosentris)   Sabtu, 6 Februari 2027 22:56:04 WIB
  Ghurub Matahari        Ahad, 7 Februari 2027 18:17:25 WIB
  Terbenam Bulan         Ahad, 7 Februari 2027 18:46:33 WIB
  Umur hilal             19h 21m
  Tinggi hilal hakiki    5° 59’ 02” (toposentris, pusat piringan)
  Tinggi hilal mar'i     6° 26’ 36” (+refraksi, piringan atas)
  Elongasi (geo / topo)  8.93° / 8.15°
  q Odeh                 0.694
  Kriteria MABIMS        memenuhi
  Kriteria Turki/KHGT    memenuhi
  Wujudul hilal          memenuhi
```
<!-- /contoh -->

### Gerhana Matahari & Bulan

<!-- contoh:Contoh05Gerhana.java -->
```java
import io.github.persislabs.persistimes.core.Dart;
import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.core.astronomy.TimeScale;
import io.github.persislabs.persistimes.core.math.MathFunction;
import io.github.persislabs.persistimes.model.lunareclipse.LunarEclipseGlobalSummary;
import io.github.persislabs.persistimes.model.solareclipse.SolarEclipseGlobalResult;
import io.github.persislabs.persistimes.model.solareclipse.SolarEclipseGlobalSummary;
import io.github.persislabs.persistimes.model.solareclipse.SolarEclipseLocalResult;
import io.github.persislabs.persistimes.service.LunarEclipseService;
import io.github.persislabs.persistimes.service.SolarEclipseService;
import java.util.Locale;
import java.util.function.BiFunction;

/** Gerhana Matahari &amp; Bulan: global, lokal, dan daftar per rentang tahun Hijriah. */
public final class Contoh05Gerhana {
    private Contoh05Gerhana() {
    }

    public static void main(String[] args) {
        MathFunction mf = new MathFunction();
        JulianDay jd = new JulianDay();
        BiFunction<Double, Double, String> jam = (x, tz) -> x == null ? "-"
                : mf.dhhms(Dart.parseFloat(jd.jdkm(x, tz, "JAMDES")), "HH:MM:SS", 0);

        // 1) Gerhana Matahari global. blnH/thnH = bulan Hijriah tempat gerhana terjadi (akhir bulan).
        SolarEclipseService solar = new SolarEclipseService();
        SolarEclipseGlobalResult g = solar.solarEclipseGlobal(9, 1445);
        System.out.println("Gerhana Matahari Ramadhan 1445 H (global):");
        System.out.println("  jenis       " + g.jenis());
        System.out.println("  puncak      " + jd.jdkm(g.mxUT()) + " " + jam.apply(g.mxUT(), 0.0) + " UT");
        System.out.println("  di          " + mf.dddms(g.latMx(), "", 0, "LAT") + ", "
                + mf.dddms(g.lonMx(), "", 0, "LON"));
        System.out.println("  magnitudo   " + Dart.toFixed(g.magnitude(), 4));
        System.out.println("  totalitas   " + mf.dhhms(g.durasiTotalitas(), "MMSS", 0) + " (di titik puncak)");
        System.out.println("  lebar jalur " + Dart.toFixed(g.lebar(), 0) + " km");

        // 2) Gerhana Matahari lokal: 20 April 2023 dilihat dari Jakarta.
        //    Argumen: blnH, thnH, gLon, gLat, elev, pres, temp, tmZn.
        SolarEclipseLocalResult lokal = solar.solarEclipseLocal(9, 1444, 106.8456, -6.2088, 8, 1010, 27, 7);
        System.out.println("\nGerhana Matahari 20 April 2023 dari Jakarta:");
        System.out.println("  jenis       " + lokal.jenis());
        System.out.println("  mulai       " + jam.apply(lokal.u1UT(), 7.0) + " WIB");
        System.out.println("  puncak      " + jam.apply(lokal.mxUT(), 7.0) + " WIB (tinggi Matahari "
                + Dart.toFixed(lokal.altMx(), 1) + "°)");
        System.out.println("  selesai     " + jam.apply(lokal.u4UT(), 7.0) + " WIB");
        System.out.println("  magnitudo   " + Dart.toFixed(lokal.magnitude(), 3) + ", tertutup "
                + Dart.toFixed(lokal.obscuration(), 1) + "%");

        // 3) Daftar gerhana Bulan 1447–1448 H (waktu dalam UT; tampilkan dalam WIB).
        System.out.println("\nGerhana Bulan 1447–1448 H (WIB):");
        for (LunarEclipseGlobalSummary e : new LunarEclipseService().lunarEclipseGlobalRangeHijri(1447, 1448)) {
            String total = e.durasiTotal() != null && e.durasiTotal() != 0
                    ? ", total " + mf.dhhm(e.durasiTotal(), "HHMM") : "";
            System.out.printf(Locale.ROOT, "  %-26s puncak %s  %s%s%n", jd.jdkm(e.mx(), 7), jam.apply(e.mx(), 7.0),
                    e.jenis(), total);
        }

        // 4) Daftar gerhana Matahari global 1447–1450 H.
        System.out.println("\nGerhana Matahari 1447–1450 H:");
        for (SolarEclipseGlobalSummary e : solar.solarEclipseGlobalRangeHijri(1447, 1450, TimeScale.JD_UT)) {
            System.out.printf(Locale.ROOT, "  %-26s %s%n", jd.jdkm(e.mxUT()), e.jenis());
        }
    }
}
```

Hasil:

```text
Gerhana Matahari Ramadhan 1445 H (global):
  jenis       Sentral Total
  puncak      Senin, 8 April 2024 18:17:18 UT
  di          25° 17’ 24”N, 104° 08’ 21”W
  magnitudo   1.0566
  totalitas   04m 29s (di titik puncak)
  lebar jalur 198 km

Gerhana Matahari 20 April 2023 dari Jakarta:
  jenis       GERHANA MATAHARI SEBAGIAN
  mulai       09:29:22 WIB
  puncak      10:45:18 WIB (tinggi Matahari 65.9°)
  selesai     12:06:37 WIB
  magnitudo   0.498, tertutup 39.0%

Gerhana Bulan 1447–1448 H (WIB):
  Senin, 8 September 2025    puncak 01:11:46  GERHANA BULAN TOTAL, total 01h 22m
  Selasa, 3 Maret 2026       puncak 18:33:40  GERHANA BULAN TOTAL, total 00h 58m
  Jum'at, 28 Agustus 2026    puncak 11:12:52  GERHANA BULAN SEBAGIAN
  Ahad, 21 Februari 2027     puncak 06:12:52  GERHANA BULAN PENUMBRAL

Gerhana Matahari 1447–1450 H:
  Ahad, 21 September 2025    Non Sentral Sebagian
  Selasa, 17 Februari 2026   Sentral Cincin
  Rabu, 12 Agustus 2026      Sentral Total
  Sabtu, 6 Februari 2027     Sentral Cincin
  Senin, 2 Agustus 2027      Sentral Total
  Rabu, 26 Januari 2028      Sentral Cincin
  Sabtu, 22 Juli 2028        Sentral Total
  Ahad, 14 Januari 2029      Non Sentral Sebagian
```
<!-- /contoh -->

### Posisi Matahari & Bulan

<!-- contoh:Contoh06PosisiMatahariBulan.java -->
```java
import io.github.persislabs.persistimes.core.Dart;
import io.github.persislabs.persistimes.core.astronomy.DynamicalTime;
import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.core.astronomy.MoonFunction;
import io.github.persislabs.persistimes.core.astronomy.SunCalculator;
import io.github.persislabs.persistimes.core.astronomy.SunFunction;
import io.github.persislabs.persistimes.core.math.MathFunction;
import io.github.persislabs.persistimes.model.moon.MoonResult;
import io.github.persislabs.persistimes.model.sun.SunResult;
import io.github.persislabs.persistimes.service.MoonService;
import io.github.persislabs.persistimes.service.SunService;
import java.util.function.Function;

/** Posisi Matahari &amp; Bulan (VSOP87D + ELPMPP02), ringkasan efemeris, dan format sudut/jam. */
public final class Contoh06PosisiMatahariBulan {
    private Contoh06PosisiMatahariBulan() {
    }

    public static void main(String[] args) {
        MathFunction mf = new MathFunction();
        JulianDay jdc = new JulianDay();
        double gLon = 106.8456;
        double gLat = -6.2088;
        double elev = 8;

        // 1) Ringkasan efemeris siap pakai (geosentris & toposentris).
        //    Argumen: tglM, blnM, thnM, jam, menit, detik (06:00 WIB), gLon, gLat, elev, tmZn, temp, pres.
        SunResult sun = new SunService().calculate(2, 12, 2026, 6, 0, 0, gLon, gLat, elev, 7, 27, 1010);
        MoonResult moon = new MoonService().calculate(2, 12, 2026, 6, 0, 0, gLon, gLat, elev, 7, 27, 1010);
        System.out.println("2 Des 2026 06:00 WIB, Jakarta (JD " + Dart.jsStr(sun.jd()) + ", ΔT "
                + Dart.toFixed(sun.deltaT(), 2) + " s)");
        System.out.println("  Matahari: deklinasi " + mf.dddms(sun.geoDeclinationApparent(), "", 1) + ", jarak "
                + Dart.toFixed(sun.geoDistanceAu(), 6) + " AU");
        System.out.println("  Bulan   : RA " + mf.dhhms(moon.geoRightAscensionApparent() / 15, "HH:MM:SS", 1)
                + ", deklinasi " + mf.dddms(moon.geoDeclinationApparent(), "", 1));
        System.out.println("            jarak " + Dart.toFixed(moon.geoDistanceKm(), 0) + " km, iluminasi "
                + Dart.toFixed(moon.geoIlluminatedFraction(), 1) + "%");
        System.out.println("            tinggi " + Dart.toFixed(moon.topoAltitudeCenterObserved(), 2) + "°, azimut "
                + Dart.toFixed(moon.topoAzimuthApparent(), 2) + "°");
        Function<Double, String> jamLokal = x -> x == null || x == 0 ? "-"
                : mf.dhhm(Dart.parseFloat(jdc.jdkm(x, 7, "JAMDES")));
        System.out.println("            terbit " + jamLokal.apply(moon.jdMoonRise()) + ", transit "
                + jamLokal.apply(moon.jdMoonTransit()) + ", terbenam " + jamLokal.apply(moon.jdMoonSet()) + " WIB");

        // 2) Fungsi tingkat rendah: argumen (jd UT, deltaT, bujur, lintang, elevasi, ...).
        double jd = jdc.kmjd(2, 12, 2026, 6.0, 7);
        double dT = new DynamicalTime().deltaT(jd);
        SunFunction sf = new SunFunction();
        MoonFunction mo = new MoonFunction();
        System.out.println("\nFungsi tingkat rendah:");
        System.out.println("  bujur ekliptika Matahari (apparent) "
                + Dart.toFixed(sf.sunGeocentricLongitude(jd, dT, "Appa"), 6) + "°");
        System.out.println("  equation of time                   "
                + mf.dhhms(sf.equationOfTime(jd, dT), "MMSS", 1, "+-"));
        System.out.println("  tinggi Bulan toposentris (htc)     "
                + Dart.toFixed(mo.moonTopocentricAltitude(jd, dT, gLon, gLat, elev, 1010, 27, "htc"), 4) + "°");
        System.out.println("  elongasi Bulan–Matahari (geo)      "
                + Dart.toFixed(mo.moonSunGeocentricElongation(jd, dT), 4) + "°");

        // 3) Algoritma Meeus (lebih ringan, presisi sedikit di bawah VSOP87/ELP).
        System.out.println("  deklinasi Matahari Meeus vs VSOP   "
                + Dart.toFixed(new SunCalculator().sunGeocentricDeclination(jd, dT), 6) + "° vs "
                + Dart.toFixed(sf.sunGeocentricDeclination(jd, dT), 6) + "°");

        // 4) Format sudut & jam.
        System.out.println("\nFormat:");
        System.out.println("  dddms(-6.2088, LINTANG)  " + mf.dddms(-6.2088, "", 2, "L"));
        System.out.println("  dddms(106.8456, BUJUR)   " + mf.dddms(106.8456, "", 2, "B"));
        System.out.println("  dhhms(17.9333)           " + mf.dhhms(17.9333));
        System.out.println("  dhhm(17.9333)            " + mf.dhhm(17.9333));
    }
}
```

Hasil:

```text
2 Des 2026 06:00 WIB, Jakarta (JD 2461376.4583333335, ΔT 72.48 s)
  Matahari: deklinasi -21° 54’ 47.1”, jarak 0.986039 AU
  Bulan   : RA 11:14:15.6, deklinasi 2° 37’ 24.4”
            jarak 381275 km, iluminasi 42.6%
            tinggi 79.29°, azimut 33.90°
            terbit 00:15, transit 06:24, terbenam 12:35 WIB

Fungsi tingkat rendah:
  bujur ekliptika Matahari (apparent) 249.763035°
  equation of time                   +10m 49.4s
  tinggi Bulan toposentris (htc)     79.2012°
  elongasi Bulan–Matahari (geo)      81.3087°
  deklinasi Matahari Meeus vs VSOP   -21.912953° vs -21.913073°

Format:
  dddms(-6.2088, LINTANG)  6° 12’ 31.68” LS
  dddms(106.8456, BUJUR)   106° 50’ 44.16” BT
  dhhms(17.9333)           17:55:59.88
  dhhm(17.9333)            17:56
```
<!-- /contoh -->

### Rumus tingkat aplikasi (`extras`)

<!-- contoh:Contoh07Extras.java -->
```java
import io.github.persislabs.persistimes.core.Dart;
import io.github.persislabs.persistimes.core.math.MathFunction;
import io.github.persislabs.persistimes.extras.FaseBulan;
import io.github.persislabs.persistimes.extras.HariRaya;
import io.github.persislabs.persistimes.extras.HariRayaBerikutnya;
import io.github.persislabs.persistimes.extras.IjtimakGeo;
import io.github.persislabs.persistimes.extras.Kastner;
import io.github.persislabs.persistimes.extras.KastnerInput;
import io.github.persislabs.persistimes.extras.KastnerMode;
import io.github.persislabs.persistimes.extras.KastnerObserver;
import io.github.persislabs.persistimes.extras.KastnerOptics;
import io.github.persislabs.persistimes.extras.KastnerResult;
import io.github.persislabs.persistimes.extras.MoonPhaseEvent;
import io.github.persislabs.persistimes.extras.RamadanHelper;
import io.github.persislabs.persistimes.extras.SaaoResult;
import io.github.persislabs.persistimes.extras.SunsetValues;
import io.github.persislabs.persistimes.extras.TanggalSipil;
import io.github.persislabs.persistimes.extras.Vincenty;
import io.github.persislabs.persistimes.extras.VincentyResult;
import io.github.persislabs.persistimes.extras.VisibilityAstro;
import io.github.persislabs.persistimes.extras.VisibilityComputeParams;
import io.github.persislabs.persistimes.extras.VisibilityEngine;
import io.github.persislabs.persistimes.extras.VisibilityResult;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Rumus tingkat aplikasi PERSIS TIMES: kriteria visibilitas hilal, peta visibilitas, Kastner, jarak Vincenty,
 * hari raya &amp; Ramadan, fase Bulan.
 */
public final class Contoh07Extras {
    private Contoh07Extras() {
    }

    private static String f(double x, int n) {
        return Dart.toFixed(x, n);
    }

    private static String ya(double x) {
        return x >= 0 ? "ya" : "tidak";
    }

    public static void main(String[] args) {
        MathFunction mf = new MathFunction();

        // 1) Kriteria visibilitas hilal di satu titik (ghurub 7 Feb 2027, Jakarta).
        // "Akurasi Sedang" = Meeus; "Akurasi Tinggi" = VSOP87D/ELPMPP02.
        VisibilityAstro astro = VisibilityEngine.astroUntukAkurasi("Akurasi Sedang");
        IjtimakGeo ijt = VisibilityEngine.preHitungIjtimak(9, 1448); // ijtimak menjelang Ramadhan 1448 H
        SunsetValues v = VisibilityEngine.sunsetValues(7, 2, 2027, -6.2088, 106.8456, ijt.jdIjtimak(), astro.sn(),
                astro.mo());
        System.out.println("Visibilitas hilal, ghurub 7 Feb 2027, Jakarta:");
        System.out.println("  tinggi topo " + f(v.moonAltTopo(), 2) + "°, mar'i " + f(v.moonAltMari(), 2)
                + "°, ARCV " + f(v.arcv(), 2) + "°, DAZ " + f(v.daz(), 2) + "°, W " + f(v.w(), 3) + "'");
        System.out.println("  Odeh   q = " + f(VisibilityEngine.qOdeh(v.arcv(), v.w()), 3)
                + "   (≥ 5.65 mata telanjang, ≥ 2.00 alat bantu optik)");
        System.out.println("  Yallop q = " + f(VisibilityEngine.qYallop(v.arcvGeo(), v.wYallop()), 3)
                + "   (> 0.216 mudah terlihat)");
        double maunder = VisibilityEngine.maunder(v.arcv(), v.daz());
        System.out.println("  Maunder  = " + f(maunder, 3) + "   terpenuhi: " + ya(maunder));
        double bruin = VisibilityEngine.bruin(v.arcv(), v.w());
        System.out.println("  Bruin    = " + f(bruin, 3) + "   terpenuhi: " + ya(bruin));
        SaaoResult s = VisibilityEngine.saao(v.moonAltTopo(), v.daz());
        System.out.println("  SAAO     = optik " + f(s.v1(), 3) + ", mata " + f(s.v2(), 3));
        double mabims = VisibilityEngine.kriteriaMabims(v.moonAltMari(), v.eloGeo());
        System.out.println("  MABIMS   = " + f(mabims, 3) + "   terpenuhi: " + ya(mabims));
        double turki = VisibilityEngine.kriteriaTurki(v.moonAltGeo(), v.eloGeo());
        System.out.println("  Turki    = " + f(turki, 3) + "   terpenuhi: " + ya(turki));

        // 2) Peta zona visibilitas global (poligon [lat, lon] siap digambar di Leaflet/Mapbox/Google Maps).
        // Argumen: blnH, thnH, tbhHari, latStep, method, subuhAngle, akurasi (null = default).
        VisibilityResult peta = VisibilityEngine.computeVisibility(
                new VisibilityComputeParams(9, 1448, 1, 5.0, "Odeh", null, null));
        System.out.println();
        System.out.println("Peta Odeh 1 Ramadhan 1448 H (ghurub " + peta.info().tglM() + "-" + peta.info().blnM()
                + "-" + peta.info().thnM() + "):");
        List<String> zona = List.of("A: mata telanjang", "B: alat optik, bisa mata", "C: alat optik saja",
                "merah: tidak mungkin");
        for (int i = 0; i < zona.size(); i++) {
            System.out.printf(Locale.ROOT, "  zona %-26s poligon %d titik%n", zona.get(i),
                    peta.polygons().get(i).size());
        }
        long garis = peta.altitudeLines().stream().filter(l -> !l.isEmpty()).count();
        System.out.println("  garis ketinggian 0°–5°: " + garis + " garis");

        // 3) Model Kastner: kecerahan hilal relatif terhadap langit senja (Dm ≥ 1 = berpeluang terlihat).
        KastnerResult k = Kastner.hitungKastner(new KastnerInput(9, 1448, 1, 40, KastnerMode.KASAT_MATA,
                new KastnerObserver("INDONESIA Jakarta", -6.2088, 106.8456, 8, 7, 10, 1010),
                new KastnerOptics(), new KastnerOptics()));
        System.out.println();
        System.out.println("Kastner " + k.namaBulan + " " + k.thnH + " H, " + k.lokasi + ", " + k.masehi + ", ghurub "
                + k.sunsetStr + ":");
        List<String> langit = List.of("bersih (k=0.2)", "moderat (k=0.4)", "kotor (k=0.6)");
        for (int i = 0; i < langit.size(); i++) {
            System.out.printf(Locale.ROOT, "  langit %-16s Dm maks %s, pertama terlihat %s%n", langit.get(i),
                    f(Collections.max(k.dm.get(i)), 2), k.firstStr.get(i));
        }

        // 4) Jarak geodesik Vincenty (WGS84).
        VincentyResult d = Vincenty.vincentyDistance(-6.2088, 106.8456, -6.9175, 107.6191); // Jakarta → Bandung
        System.out.println();
        System.out.println("Jakarta → Bandung: " + f(d.jarakKm(), 2) + " km, azimut " + f(d.azimutAwal(), 2) + "°");

        // 5) Hari raya berikutnya & malam Ramadhan (kalender "mabims" | "turki" | "ummulqura").
        for (String key : List.of("mabims", "turki")) {
            HariRayaBerikutnya h = HariRaya.hariRayaBerikutnya(key, new TanggalSipil(2026, 12, 2));
            System.out.printf(Locale.ROOT, "Hari raya (%-6s): 1 Ramadhan %s, Idulfitri %s, Iduladha %s%n", key,
                    h.ramadan().iso().substring(0, 10), h.fitri().iso().substring(0, 10),
                    h.adha().iso().substring(0, 10));
        }
        RamadanHelper rh = new RamadanHelper();
        System.out.println("Malam 7 Feb 2027 sudah Ramadhan? " + rh.isRamadanMalam(7, 2, 2027, "mabims")
                + "; malam 6 Feb? " + rh.isRamadanMalam(6, 2, 2027, "mabims"));

        // 6) Fase Bulan setahun (waktu lokal).
        System.out.println();
        System.out.println("Fase Bulan Januari–Februari 2027 (WIB):");
        for (MoonPhaseEvent e : FaseBulan.faseBulanSetahun(2027, 7)) {
            if (e.bulan() <= 2) {
                System.out.printf(Locale.ROOT, "  %02d-%02d-%d %s  %s%n", e.tanggal(), e.bulan(), e.tahun(),
                        mf.dhhm(e.hour()), FaseBulan.NAMA_FASE_BULAN.get(e.kind()));
            }
        }
    }
}
```

Hasil:

```text
Visibilitas hilal, ghurub 7 Feb 2027, Jakarta:
  tinggi topo 6.07°, mar'i 6.21°, ARCV 6.91°, DAZ 4.30°, W 0.150'
  Odeh   q = 0.682   (≥ 5.65 mata telanjang, ≥ 2.00 alat bantu optik)
  Yallop q = -0.290   (> 0.216 mudah terlihat)
  Maunder  = -3.424   terpenuhi: tidak
  Bruin    = -4.150   terpenuhi: tidak
  SAAO     = optik 0.202, mata -1.695
  MABIMS   = 2.518   terpenuhi: ya
  Turki    = 0.918   terpenuhi: ya

Peta Odeh 1 Ramadhan 1448 H (ghurub 7-2-2027):
  zona A: mata telanjang          poligon 237 titik
  zona B: alat optik, bisa mata   poligon 237 titik
  zona C: alat optik saja         poligon 237 titik
  zona merah: tidak mungkin       poligon 237 titik
  garis ketinggian 0°–5°: 5 garis

Kastner Ramadhan 1448 H, JAKARTA, INDONESIA, Ahad, 7 Februari 2027 M, ghurub 18:17:25:
  langit bersih (k=0.2)   Dm maks 0.64, pertama terlihat -
  langit moderat (k=0.4)  Dm maks -2.95, pertama terlihat -
  langit kotor (k=0.6)    Dm maks -5.85, pertama terlihat -

Jakarta → Bandung: 116.02 km, azimut 132.54°
Hari raya (mabims): 1 Ramadhan 2027-02-08, Idulfitri 2027-03-10, Iduladha 2027-05-17
Hari raya (turki ): 1 Ramadhan 2027-02-08, Idulfitri 2027-03-09, Iduladha 2027-05-16
Malam 7 Feb 2027 sudah Ramadhan? true; malam 6 Feb? false

Fase Bulan Januari–Februari 2027 (WIB):
  08-01-2027 03:24  Bulan Baru (New Moon)
  16-01-2027 03:34  Kuartir Pertama
  22-01-2027 19:17  Bulan Purnama (Full Moon)
  29-01-2027 17:56  Kuartir Akhir
  06-02-2027 22:56  Bulan Baru (New Moon)
  14-02-2027 14:58  Kuartir Pertama
  21-02-2027 06:24  Bulan Purnama (Full Moon)
  28-02-2027 12:16  Kuartir Akhir
```
<!-- /contoh -->

## Performa

- Tabel VSOP87D/ELPMPP02 disimpan sebagai resource biner (±1,9 MB di dalam jar) dan dimuat dari classpath saat
  pertama dipakai, **sekali per JVM**. Pemanggilan berikutnya memakai tabel yang sama di memori.
- Pemuatan tabel aman dipakai dari banyak thread, dan service tidak menyimpan state antar-pemanggilan, sehingga
  satu instance bisa dipakai bersama (mis. sebagai bean singleton Spring).
- Fungsi yang mencari awal bulan Hijriah (`CalendarService.serviceKalenderHijriah*`, `abq*`) melakukan banyak hisab
  sekaligus. Simpan hasilnya (cache) bila dipanggil berulang.

## Pengembangan

```bash
./gradlew test                  # unduh fixture paritas (dipin di src/test/fixtures.lock.json) + uji paritas JUnit
./gradlew test -PtestJava=17    # uji dengan runtime JDK lain (17/21/25)
./gradlew fetchFixtures         # unduh fixture saja ke build/fixtures (sha256 diverifikasi)
./gradlew examples              # jalankan src/examples & perbarui blok "Hasil" di README
./gradlew check                 # test + Checkstyle + examplesCheck (gagal bila README tidak sinkron)
java scripts/ConvertData.java   # regenerasi resource biner dari package Dart di ~/.pub-cache
```

Library dikompilasi dengan JDK 25 (toolchain Gradle) untuk target bytecode Java 17. Panduan port & semantik angka
Dart vs Java ada di [PORTING.md](PORTING.md). Kejanggalan di kode Dart sengaja **dipertahankan** demi paritas, dan
ditandai `// CATATAN:` di sumber. Untuk menguji dengan fixture lokal, set `PERSIS_TIMES_FIXTURES=<folder>`.

## Lisensi

MIT. Lihat [LICENSE](LICENSE). Rumus dan data berasal dari package Dart `persis_times` (Abu Sabda: Dewan Hisab dan
Rukyat PP PERSIS).
