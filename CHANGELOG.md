# Changelog

Semua perubahan penting pada `io.github.persislabs:persis-times` dicatat di sini.
Format mengikuti [Keep a Changelog](https://keepachangelog.com/id-ID/1.1.0/), versi mengikuti [SemVer](https://semver.org/lang/id/).

## [Unreleased]

## [0.3.0] - 2026-12-05

Perilaku bawaan **tidak berubah** (tetap identik dengan Dart `persis_times` 1.0.47, seluruh uji paritas lulus).
Ditambahkan opsi koreksi opt-in, sama dengan port TypeScript `@persislabs/persis-times` 0.2.0 dan 0.3.0
([falak-libs#21](https://github.com/PersisLabs/falak-libs/issues/21),
[falak-libs#22](https://github.com/PersisLabs/falak-libs/issues/22)).

### Ditambahkan

- `DynamicalTime.setModel(DeltaTModel.KOREKSI)` (enum `DeltaTModel` = `PERSIS` | `KOREKSI`): ΔT memakai koefisien
  Espenak–Meeus NASA yang benar dan observasi IERS 1973–2027 (disambung bertahap ke polinomial sampai 2050).
  Berlaku global untuk seluruh library, termasuk kalender, hisab, dan gerhana. Versi Dart salah ketik di empat
  rentang (1800–1860, 1860–1900, 1900–1920, 1986–2005), sehingga ΔT 1800–1860 bernilai hingga −70.000 detik dan
  panjang bulan Hijriah 1246–1276 H menjadi tidak wajar. Dengan model koreksi, semua bulan di rentang itu bernilai
  29–30 hari. Juga `DynamicalTime.model()` dan `deltaTKoreksi(jd)`.
- `PrayerMethod.ISLAMIC_SOCIETY_NORTH_AMERICA_15`: ISNA dengan sudut ketetapannya, −15°/−15° (tidak masuk
  `PREDEFINED`).
- Overload `HisabAwalBulanService.hitung(..., boolean koreksiTrue)`: `moonGeo.longitudeTrue`/`latitudeTrue` berisi
  nilai geometris tanpa nutasi, bukan nilai apparent.
- `ArahKiblat.jarakQiblatSphericalRataRata(gLon, gLat[, radiusKm])` dan konstanta `ArahKiblat.R_RATA_RATA_KM`
  (6.371,0088 km).
- Overload `ArahKiblat.rashdulQiblatBulan(tahun, tmZn, boolean koreksi)` dan
  `QiblaService.getRashdulBulanRange(tahunAwal, tahunAkhir, tmZn, boolean koreksi)`: rashdul kiblat Bulan pada
  kulminasi atas. Versi Dart (bawaan) menghitung `jdTransit` 0,5 hari terlalu awal, sehingga waktu dan deklinasinya
  milik kulminasi bawah (sudut waktu Bulan di Makkah ±180°).

## [0.2.0] - 2026-12-03

### Ditambahkan

- API bertipe yang lebih nyaman di samping API paritas Dart (yang tetap ada dan tidak berubah):
  - `Ihtiyath` (record + builder, `Ihtiyath.NONE`, `Ihtiyath.semua(n)`) dan overload
    `SalatService.waktuSalatHarian(..., PrayerMethod, Ihtiyath[, boolean isRamadan])` serta versi `LocalDate`,
    menggantikan 8 argumen `Integer` nullable.
  - `SalatService.jadwalSalat(LocalDate awal, LocalDate akhir, ...)` → `List<SalatHarian>` sebagai pengganti bertipe
    `getSalatRange` (`List<Map<String, Object>>`).
  - `SalatDailyResult.asMap()`: semua waktu salat berurutan.
  - `TanggalHijriah` (record) + `JulianDay.jdKeHijriah(...)` / `cjdnKeHijriah(...)` sebagai pengganti bertipe
    `jdkh`/`cjdnkh` yang mengembalikan `Object`.
- Contoh README 01 dan 03 memakai API baru (output tidak berubah).

### Diubah

- `jdkh`/`cjdnkh` dan `getSalatRange` kini memakai implementasi yang sama dengan versi bertipenya; hasil tetap identik
  (diuji terhadap seluruh fixture paritas dan perbandingan langsung lama vs baru).

## [0.1.0] - 2026-12-03

Rilis pertama. Port Java 1:1 dari library Dart [`persis_times`](https://pub.dev/packages/persis_times) v1.0.47,
mesin hisab aplikasi PERSIS TIMES (Dewan Hisab dan Rukyat PP Persatuan Islam), lewat port TypeScript
[`@persislabs/persis-times`](https://www.npmjs.com/package/@persislabs/persis-times) dan PHP
[`persislabs/persis-times`](https://packagist.org/packages/persislabs/persis-times).

### Ditambahkan

- **Posisi benda langit**: Matahari VSOP87D dan Bulan ELPMPP02 (38.326 suku), nutasi & obliquity, ΔT,
  juga versi Meeus (`SunCalculator`, `MoonCalculator`, `NutationCalculator`). `SunService` dan `MoonService`
  untuk ringkasan efemeris.
- **Waktu salat** (`SalatService`): 9 metode bawaan + `PrayerMethod.custom()`, ihtiyath per waktu, jadwal harian
  dan rentang tanggal, status lintang tinggi.
- **Kiblat** (`QiblaService`, `ArahKiblat`): arah bola, ellipsoid, dan Vincenty, jarak, bayangan kiblat harian,
  rashdul kiblat dan antipoda Ka'bah.
- **Kalender Hijriah** (`CalendarService`): kriteria MABIMS, Wujudul Hilal, Ummul Qura, dan Turki/KHGT,
  konversi dua arah, kalender aritmetik, hari pasaran, utilitas Julian Day (`JulianDay`).
- **Hisab awal bulan** (`HisabAwalBulanService`): ijtimak, ghurub, data hilal toposentris/geosentris,
  status kriteria; **peta visibilitas hilal** (`PetaVisibilitasService`).
- **Gerhana** (`LunarEclipseService`, `SolarEclipseService`): elemen Besselian, gerhana global dan lokal,
  daftar gerhana per rentang tahun Hijriah.
- **Rumus tingkat aplikasi** (paket `extras`): kriteria Odeh, Yallop, Maunder, Bruin, SAAO, MABIMS, Turki/KHGT,
  peta zona visibilitas (`VisibilityEngine`), model Kastner, jarak Vincenty, hari raya & `RamadanHelper`,
  fase Bulan setahun.
- API Java 17 yang idiomatis: `record` untuk model, `enum` dengan `value()`, overload untuk parameter opsional.
  Tanpa dependency runtime; bisa dipakai dari Kotlin dan Android.
- Tabel koefisien VSOP87D/ELPMPP02 dikemas sebagai resource biner ringkas di dalam jar, dimuat malas dan aman
  lintas thread.
- README dengan 7 contoh siap jalan beserta output aslinya (identik dengan versi TypeScript dan PHP); contoh ini
  ikut dijalankan dan dicocokkan oleh `./gradlew check`.

### Akurasi

Diuji paritas terhadap package Dart asli dengan 16.073 kasus dari
[persis-times-fixtures](https://github.com/PersisLabs/persis-times-fixtures) v1.0.47 (base, astro, meeus,
salat, hisab, gerhana Bulan, gerhana Matahari, extras); hasilnya identik dalam toleransi relatif 1e-9, dan modul
astronomi inti identik bit per bit. CI menjalankan uji paritas di runtime JDK 17, 21, dan 25. Format string meniru
Dart/JS (`double.toString()`, `toStringAsFixed`). Kejanggalan perilaku versi Dart sengaja dipertahankan demi
paritas dan ditandai `// CATATAN:` di kode sumber.

### Catatan

- Untuk gerhana Matahari non-sentral, nilai `lebar` jalur bisa sangat besar dan tak bermakna (bayangan tidak
  mengenai Bumi); perlakukan nilai di atas ±1e5 km sebagai tidak terdefinisi.

[Unreleased]: https://github.com/PersisLabs/persis-times-java/compare/v0.3.0...HEAD
[0.3.0]: https://github.com/PersisLabs/persis-times-java/compare/v0.2.0...v0.3.0
[0.2.0]: https://github.com/PersisLabs/persis-times-java/compare/v0.1.0...v0.2.0
[0.1.0]: https://github.com/PersisLabs/persis-times-java/releases/tag/v0.1.0
