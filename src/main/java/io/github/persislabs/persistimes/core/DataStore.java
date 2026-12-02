package io.github.persislabs.persistimes.core;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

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
 * Pemuat tabel koefisien VSOP87D &amp; ELPMPP02 (resource biner {@code data/*.bin}, dihasilkan
 * {@code scripts/ConvertData.java}). Setiap file dimuat sekali saat pertama dipakai, aman dipakai lintas thread.
 *
 * <p>Array yang dikembalikan dipakai bersama; <b>jangan diubah</b>.
 */
public final class DataStore {
    private static final Pattern NAME = Pattern.compile("(Moon|Sun)Data[A-Z]\\d+");
    private static final Map<String, Map<String, double[][]>> CACHE = new ConcurrentHashMap<>();

    private DataStore() {
    }

    /** Semua tabel dalam satu kelas data Dart, mis. {@code get("MoonDataL101")}. */
    public static Map<String, double[][]> get(String name) {
        return CACHE.computeIfAbsent(name, DataStore::load);
    }

    /** Satu tabel: {@code DataStore.table("MoonDataL101", "elpMpp02MtL1")}. */
    public static double[][] table(String name, String field) {
        double[][] t = get(name).get(field);
        if (t == null) {
            throw new IllegalArgumentException("Tabel tidak dikenal: " + name + "." + field);
        }
        return t;
    }

    private static Map<String, double[][]> load(String name) {
        if (!NAME.matcher(name).matches()) {
            throw new IllegalArgumentException("Nama data tidak dikenal: " + name);
        }
        String path = "/io/github/persislabs/persistimes/data/" + name + ".bin";
        try (InputStream raw = DataStore.class.getResourceAsStream(path)) {
            if (raw == null) {
                throw new IllegalArgumentException("Resource data tidak ada: " + path);
            }
            DataInputStream in = new DataInputStream(new BufferedInputStream(raw, 1 << 16));
            byte[] magic = new byte[4];
            in.readFully(magic);
            if (!"PTD1".equals(new String(magic, StandardCharsets.US_ASCII))) {
                throw new IllegalStateException("Format data tidak dikenal: " + path);
            }
            int tables = in.readInt();
            Map<String, double[][]> out = new LinkedHashMap<>();
            for (int t = 0; t < tables; t++) {
                String field = in.readUTF();
                double[][] rows = new double[in.readInt()][];
                for (int r = 0; r < rows.length; r++) {
                    double[] row = new double[in.readInt()];
                    for (int c = 0; c < row.length; c++) {
                        row[c] = in.readDouble();
                    }
                    rows[r] = row;
                }
                out.put(field, rows);
            }
            return Collections.unmodifiableMap(out);
        } catch (IOException e) {
            throw new UncheckedIOException("Gagal memuat " + path, e);
        }
    }
}
