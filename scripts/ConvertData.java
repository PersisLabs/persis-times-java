import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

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
/**
 * Konversi tabel koefisien VSOP87D &amp; ELPMPP02 dari package Dart {@code persis_times} (lib/src/data/*.dart)
 * menjadi resource biner {@code src/main/resources/io/github/persislabs/persistimes/data/<Kelas>.bin}
 * yang dimuat {@code DataStore}.
 *
 * <pre>
 *   java scripts/ConvertData.java [path/ke/persis_times-x.y.z]
 *   Default: ~/.pub-cache/hosted/pub.dev/persis_times-1.0.47
 * </pre>
 *
 * <p>Format (big-endian, {@link DataOutputStream}): magic {@code "PTD1"}, int jumlah tabel; per tabel: UTF nama,
 * int jumlah baris; per baris: int jumlah kolom lalu double-nya. Literal Dart di-parse dengan
 * {@link Double#parseDouble} (pembulatan benar, sama dengan Dart), jadi nilainya identik bit per bit.
 */
public class ConvertData {
    private static final Pattern CLASS = Pattern.compile("class\\s+(\\w+)\\s*\\{");
    private static final Pattern TABLE =
            Pattern.compile("static\\s+const\\s+List<List<double>>\\s+(\\w+)\\s*=\\s*(\\[[\\s\\S]*?\\]);");
    private static final Pattern ROW = Pattern.compile("\\[([^\\[\\]]+)\\]");
    private static final Pattern NUMBER = Pattern.compile("-?\\d+(\\.\\d+)?([eE][-+]?\\d+)?");

    public static void main(String[] args) throws IOException {
        Path pkg = Path.of(args.length > 0 ? args[0]
                : System.getProperty("user.home") + "/.pub-cache/hosted/pub.dev/persis_times-1.0.47");
        Path srcDir = pkg.resolve("lib/src/data");
        Path outDir = Path.of("src/main/resources/io/github/persislabs/persistimes/data");
        if (!Files.isDirectory(srcDir)) {
            System.err.println("Folder data Dart tidak ada: " + srcDir
                    + " (jalankan `dart pub get` pada proyek yang memakai persis_times)");
            System.exit(1);
        }
        Files.createDirectories(outDir);
        List<Path> files;
        try (Stream<Path> s = Files.list(srcDir)) {
            files = s.filter(p -> p.toString().endsWith(".dart")).sorted().toList();
        }
        int count = 0;
        long numbers = 0;
        for (Path file : files) {
            String dart = Files.readString(file);
            Matcher cm = CLASS.matcher(dart);
            if (!cm.find()) {
                throw new IllegalStateException("Format tidak dikenali: " + file);
            }
            List<String> names = new ArrayList<>();
            List<List<double[]>> tables = new ArrayList<>();
            Matcher tm = TABLE.matcher(dart);
            while (tm.find()) {
                names.add(tm.group(1));
                List<double[]> rows = new ArrayList<>();
                Matcher rm = ROW.matcher(tm.group(2));
                while (rm.find()) {
                    List<Double> vals = new ArrayList<>();
                    for (String v : rm.group(1).split(",")) {
                        v = v.trim();
                        if (v.isEmpty()) {
                            continue;
                        }
                        if (!NUMBER.matcher(v).matches()) {
                            throw new IllegalStateException("Literal tidak valid di " + file + ": " + v);
                        }
                        vals.add(Double.parseDouble(v));
                    }
                    rows.add(vals.stream().mapToDouble(Double::doubleValue).toArray());
                }
                tables.add(rows);
            }
            if (names.isEmpty()) {
                throw new IllegalStateException("Tidak ada tabel di " + file);
            }
            Path out = outDir.resolve(cm.group(1) + ".bin");
            try (DataOutputStream o = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(out)))) {
                o.writeBytes("PTD1");
                o.writeInt(names.size());
                for (int i = 0; i < names.size(); i++) {
                    o.writeUTF(names.get(i));
                    o.writeInt(tables.get(i).size());
                    for (double[] row : tables.get(i)) {
                        o.writeInt(row.length);
                        for (double d : row) {
                            o.writeDouble(d);
                            numbers++;
                        }
                    }
                }
            }
            count++;
        }
        System.out.println(count + " file data (" + numbers + " angka) dikonversi ke " + outDir);
    }
}
