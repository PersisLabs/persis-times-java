package io.github.persislabs.persistimes.examples;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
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
 * Time: 04.00
 */
/**
 * Jalankan setiap {@code ContohNN*.java} di paket ini dan tulis kode + output aslinya ke README.md di antara penanda
 * {@code <!-- contoh:ContohNN....java -->} ... {@code <!-- /contoh -->}.
 *
 * <pre>
 *   ./gradlew examples         # perbarui README.md
 *   ./gradlew examplesCheck    # gagal bila README tidak sama dengan output terbaru (dijalankan oleh ./gradlew check)
 * </pre>
 *
 * <p>Di README, baris {@code package} dan header file tidak ditampilkan agar contoh ringkas.
 */
public final class ReadmeExamples {
    private static final Pattern HEADER =
            Pattern.compile("/\\*\\*\\n \\* Created by IntelliJ IDEA\\.[\\s\\S]*?\\*/\\n");

    private ReadmeExamples() {
    }

    public static void main(String[] args) throws Exception {
        boolean check = List.of(args).contains("--check");
        Path root = Path.of(System.getProperty("persis.projectDir", "."));
        Path dir = root.resolve("src/examples/java/io/github/persislabs/persistimes/examples");
        Path readmePath = root.resolve("README.md");
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        Locale.setDefault(Locale.ROOT);

        List<Path> files;
        try (Stream<Path> s = Files.list(dir)) {
            files = s.filter(p -> p.getFileName().toString().matches("Contoh\\d+.*\\.java")).sorted().toList();
        }
        String readme = Files.readString(readmePath);
        String original = readme;
        for (Path file : files) {
            String name = file.getFileName().toString();
            Pattern re = Pattern.compile("<!-- contoh:" + Pattern.quote(name) + " -->[\\s\\S]*?<!-- /contoh -->");
            Matcher m = re.matcher(readme);
            if (!m.find()) {
                throw new IllegalStateException("Penanda <!-- contoh:" + name + " --> tidak ada di README.md");
            }
            String block = String.join("\n",
                    "<!-- contoh:" + name + " -->",
                    "```java",
                    display(Files.readString(file)),
                    "```",
                    "",
                    "Hasil:",
                    "",
                    "```text",
                    run(name.replace(".java", "")),
                    "```",
                    "<!-- /contoh -->");
            readme = readme.substring(0, m.start()) + block + readme.substring(m.end());
        }
        if (check) {
            if (!readme.equals(original)) {
                System.err.println("README.md tidak sinkron dengan src/examples. Jalankan: ./gradlew examples");
                System.exit(1);
            }
            System.out.println("README.md sinkron (" + files.size() + " contoh).");
        } else {
            Files.writeString(readmePath, readme);
            System.out.println("README.md diperbarui dari " + files.size() + " contoh.");
        }
    }

    /** Kode contoh tanpa baris package dan header file. */
    static String display(String src) {
        String s = HEADER.matcher(src).replaceFirst("");
        s = s.replaceFirst("^package [\\w.]+;\\n\\n", "");
        return s.stripTrailing();
    }

    /** Jalankan main() contoh di proses ini dan tangkap System.out-nya. */
    static String run(String simpleName) throws Exception {
        Class<?> c = Class.forName(ReadmeExamples.class.getPackageName() + "." + simpleName);
        Method main = c.getMethod("main", String[].class);
        PrintStream saved = System.out;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        try (PrintStream ps = new PrintStream(buf, true, StandardCharsets.UTF_8)) {
            System.setOut(ps);
            main.invoke(null, (Object) new String[0]);
        } finally {
            System.setOut(saved);
        }
        return buf.toString(StandardCharsets.UTF_8).stripTrailing();
    }
}
