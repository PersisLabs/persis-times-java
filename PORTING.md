# Panduan port Java

Port Java ini menerjemahkan **port TypeScript** `@persislabs/persis-times`
([PersisLabs/falak-libs/packages/persis-times/src](https://github.com/PersisLabs/falak-libs/tree/main/packages/persis-times/src),
lokal: `~/WebstormProjects/falak-libs/packages/persis-times/src`), yang sudah terbukti identik dengan package Dart
`persis_times` 1.0.47. Bila TS meragukan, sumber Dart asli ada di `~/.pub-cache/hosted/pub.dev/persis_times-1.0.47/lib/src`.
Port PHP (`~/WebstormProjects/persis-times-php`) bisa dipakai sebagai pembanding keputusan API. Kebenaran diuji lewat
fixture paritas [PersisLabs/persis-times-fixtures](https://github.com/PersisLabs/persis-times-fixtures).

**Aturan utama:** terjemahkan baris per baris. Jangan "merapikan" rumus: urutan operasi floating-point harus sama
supaya hasil identik. Jangan memperbaiki bug Dart; pertahankan dan pindahkan komentar `// CATATAN:` dari TS.

## Target & build

- **Java 17** (bytecode & API; `options.release = 17`), dikompilasi dengan JDK 25 (toolchain Gradle). Boleh: `record`,
  `switch` expression/arrow, `instanceof` pattern, text block, `var` (hemat), `sealed`. **Tidak boleh** fitur Java 21+
  (pattern matching `switch` dengan `case Foo f`, record pattern, `List.getFirst()`, sequenced collections,
  `String.indexOf(ch, from, to)`, `Math.clamp`, virtual thread, dll.).
- Tanpa dependency runtime. Test: JUnit 6 + Jackson (test saja).
- Kompilasi memakai `-Xlint:all -Werror`: tidak boleh ada warning (unchecked, rawtypes, fallthrough, cast, dll.).
- Baris maksimal **120** karakter, indentasi 4 spasi, gaya Java standar (kurung kurawal K&R).
- Jalankan: `./gradlew test --tests '*AstroParityTest'` (fixture diunduh otomatis ke `build/fixtures`).

## Header file (wajib)

Setiap file `.java` (main **dan** test) diberi header ini **setelah statement import** (sebelum Javadoc class),
dengan tanggal & jam saat file dibuat (`date +%d/%m/%y` dan `date +%H.%M`):

```java
/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 03.44
 */
/** Port {@code SunFunction} (persis_times/lib/src/core/astronomy/sun_function.dart). ... */
public class SunFunction {
```

## Struktur

Paket akar: `io.github.persislabs.persistimes`.

| TS (`src/...`) | Java | Paket |
|---|---|---|
| `core/dart.ts` | `core/Dart.java` | `...core` |
| `core/math/*.ts` | `core/math/*.java` | `...core.math` |
| `core/astronomy/*.ts` | `core/astronomy/*.java` | `...core.astronomy` |
| `core/prayer/*.ts`, `core/qibla/*.ts` | `core/prayer/*.java`, `core/qibla/*.java` | `...core.prayer`, `...core.qibla` |
| `model/<grup>/*.ts` | `model/<grup>/*.java`, grup huruf kecil tanpa tanda hubung: `sun`, `moon`, `salat`, `qibla`, `awalbulan`, `helpereclipse`, `lunareclipse`, `solareclipse` | `...model.<grup>` |
| `service/*.ts` | `service/*.java` | `...service` |
| `extras/*.ts` | `extras/*.java` | `...extras` |
| `data/*.ts` | resource biner, via `DataStore.table("MoonDataL101", "elpMpp02MtL1")` → `double[][]` | – |

Satu class publik per file, nama file = nama class. Nama class dan method **sama dengan TS/Dart** (camelCase).
Fungsi bebas TS → method `static` pada `final class` dengan constructor `private`
(mis. `extras/visibility-engine.ts` → `extras.VisibilityEngine.qOdeh(...)`); konstanta modul → `public static final`.
Field publik TS yang berisi instance lain (`readonly mf = new MathFunction()`) → `public final MathFunction mf = ...`.

Sudah tersedia (jangan ditulis ulang): `core.Dart`, `core.DataStore`, `core.math.SafeMath`, `core.math.MathFunction`,
`core.astronomy.JulianDay`, `core.astronomy.DynamicalTime`, `core.astronomy.TimeScale` (enum `JD_TD`/`JD_UT`),
`model.helpereclipse.*` (record). Contoh gaya: `MathFunction.java`, `JulianDay.java`, `BaseParityTest.java`.

## API

- **Parameter opsional / objek opsi TS** (`{optResult = "..."}: {...} = {}`, `x = 0.0`) → *overload* berurutan:
  satu method lengkap dengan semua parameter (urutan = urutan field di TS), ditambah overload yang membuang parameter
  opsional dari belakang dan memanggil versi lengkap dengan nilai default. Contoh:
  `mf.dhhms(x)`, `mf.dhhms(x, "HH:MM")`, `mf.dhhms(x, "HH:MM", 0)`, `mf.dhhms(x, "HH:MM", 0, "+-")`.
  Untuk objek opsi yang besar (>4 opsi), cukup overload "tanpa opsi" + versi lengkap.
  Parameter opsional yang boleh `null`/`undefined` di TS → tipe boxed (`Double`, `Integer`, `Boolean`).
- **Model berisi field saja** (TS `interface`) → `record` (komponen = field TS, urutan sama). **Class model** dengan
  getter/method → `final class` dengan field `public final` (atau `record` bila semua field final dan tidak ada
  logika konstruksi). Getter TS `get foo()` → method `foo()`. Bila TS punya `toJson()`/`toMap()`, port juga dengan
  tipe `Map<String, Object>` (`LinkedHashMap`, urutan kunci sama dengan TS). Bila TS memodifikasi field objek model
  setelah dibuat, pakai `final class` dengan field publik non-final.
- `number | null | undefined` → `Double` (boxed, `null`); `number` pasti → `double`. `int` hanya bila TS/Dart jelas
  int (indeks, hari/bulan/tahun, hitungan, return Dart `int`).
- **Enum TS** → Java `enum` dengan konstanta UPPER_SNAKE dan method `public String value()` yang mengembalikan string
  TS/Dart persis (lihat `TimeScale`). Harness paritas memakai `value()` saat membandingkan.
- `string | number` (mis. `jdkh` dengan `optResult`) → `Object` (`String` atau `Integer`), didokumentasikan.
  Sediakan juga versi bertipe di sampingnya bila sering dipakai (mis. `jdKeHijriah` → `TanggalHijriah`) dan
  arahkan API paritas ke implementasi yang sama, supaya keduanya tidak bisa berbeda hasil.
- Array TS `number[]` → `double[]` bila panjang tetap/hanya dibaca; `List<Double>`/`List<T>` bila dibangun dinamis
  (`push`). `Record<string, T>`/`Map` → `Map<String, T>` (`LinkedHashMap` agar urutan sama).
- `undefined` dan `null` → `null`.
- Exception TS (`throw new Error(...)`) → `IllegalArgumentException` / `IllegalStateException`.
- Callback TS → `java.util.function.*` (`DoubleUnaryOperator`, `Function<T, R>`, ...).

## Semantik angka: WAJIB

| TS | Java | Catatan |
|---|---|---|
| `dmod(a, b)` | `Dart.mod(a, b)` | Euclidean, hasil ≥ 0 |
| `a % b` (remainder JS) | `a % b` | `%` Java untuk double = JS remainder ✔ |
| `dround(x)` | `Dart.round(x)` | double, .5 menjauhi nol. **Jangan** `Math.round` (ke +∞, return `long`) |
| `idiv(a, b)` | `Dart.idiv(a, b)` | double |
| `Math.trunc(x)` | `Dart.trunc(x)` (double); untuk indeks array: `Dart.toInt(x)` (melempar bila NaN/∞ seperti Dart) | |
| `Math.floor/ceil/abs/sqrt/sin/...` | `Math.floor/ceil/abs/sqrt/sin/...` | `Math.min/max` Java = JS untuk NaN ✔ |
| `a / b` | `a / b` | **pastikan operand double**: `1 / 2` di Java = 0! Tulis `1.0 / 2` atau cast. |
| `Math.round(x)` | `Math.floor(x + 0.5)` | hampir tidak dipakai di TS |
| `x.toFixed(n)` | `Dart.toFixed(x, n)` | **jangan** `String.format`/`DecimalFormat` (locale & pembulatan beda) |
| `dstr(x)` | `Dart.str(x)` | |
| `` `${x}` `` / `String(x)` untuk number | `Dart.jsStr(x)` | **jangan** `"" + x` / `String.valueOf(double)` (`1.0E-7`) |
| `` `${i}` `` untuk int Java | `"" + i` | aman untuk `int`/`long` |
| `Number.parseFloat(s)` | `Dart.parseFloat(s)` | |
| `Number.parseInt(s, 10)` | `Integer.parseInt(s)` | |
| `Number.isFinite(x)` / `isFiniteNum` | `Double.isFinite(x)` / `Dart.isFiniteNum(Double)` | |
| `Number.isNaN(x)` | `Double.isNaN(x)` | |
| `NaN.clamp` Dart | `Dart.clamp(x, lo, hi)` | |
| `Math.sign(x)` | `Math.signum(x)` | sama untuk ±0/NaN |
| `Math.hypot`, `Math.atan2`, `Math.pow`, `a ** b` | `Math.hypot`, `Math.atan2`, `Math.pow` | |
| `Math.log10`, `Math.cbrt`, `Math.log` | `Math.log10`, `Math.cbrt`, `Math.log` | |
| `Infinity`, `NaN`, `Number.MAX_VALUE` | `Double.POSITIVE_INFINITY`, `Double.NaN`, `Double.MAX_VALUE` | |
| `x === y` untuk number | `x == y` | `-0.0 == 0.0` true di keduanya ✔ |

Perhatikan **perbandingan boxed**: `Double a, b; a == b` membandingkan referensi! Unbox dulu (`a.doubleValue()`)
atau pakai `double`. Truthiness JS (`if (x)`, `x || y`, `x ?? y`) harus diterjemahkan eksplisit sesuai tipe
(`x != null && x != 0`, dsb.). Perhatikan juga perbedaan `?? ` (null saja) vs `||` (falsy: 0, NaN, "", null).

## String & koleksi

- `toUpperCase()` → `toUpperCase(Locale.ROOT)`, `replaceAll(a, b)` (literal) → `replace(a, b)`,
  `padStart(n, c)` → `Dart.padStart(s, n, c)`, `trim` → `trim()`.
- Simbol `°`, `’`, `”` adalah UTF-8; salin apa adanya (file sumber UTF-8).
- `arr.push(x)` → `list.add(x)`, `arr.length` → `.length`/`.size()`, `map/filter` → loop atau stream
  (`toList()` boleh, Java 16+), `sort((a, b) => ...)` → `list.sort(...)` (stabil).
- `Date`/`Date.UTC` → `java.time` dengan `ZoneOffset.UTC` eksplisit; jangan bergantung pada zona waktu default.

## Uji paritas

- `./gradlew test` mengunduh fixture yang dipin di `src/test/fixtures.lock.json` ke `build/fixtures/`.
- Setiap area punya `src/test/java/io/github/persislabs/persistimes/<Area>ParityTest.java` yang memperluas
  `ParityTestBase` dan memanggil `runParity("area", (fn, a) -> switch/if ...)`. Terjemahkan `dispatch` dari
  `~/WebstormProjects/falak-libs/packages/persis-times/test/<area>.test.ts`, termasuk serialisasi eksplisitnya.
  Argumen: `a.d(i)` double, `a.dn(i)` Double nullable, `a.i(i)` int, `a.in(i)` Integer nullable, `a.s(i)` String,
  `a.b(i)` boolean, `a.map(i)`, `a.list(i)`, `a.doubles(i)`, `a.isNull(i)`, `a.size()`.
  Dispatch generik TS (`obj[m](...a)`) → tulis `switch` eksplisit per `"alias.method"` (lihat daftar fn unik di
  fixture: `jq -r '.[].fn' build/fixtures/<area>.json | sort -u`).
- Perbandingan: angka toleransi relatif 1e-9; string/bool/null persis; objek: setiap kunci fixture harus ada.
  Hasil Java dinormalisasi otomatis: `toJson()`/`toMap()` bila ada, record → komponennya, objek lain → field publik,
  enum → `value()`, `double[]`/List → list, Map → map.
