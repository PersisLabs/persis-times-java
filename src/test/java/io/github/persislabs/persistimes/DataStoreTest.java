package io.github.persislabs.persistimes;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.persislabs.persistimes.core.DataStore;
import org.junit.jupiter.api.Test;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 03.58
 */
/** Resource biner VSOP87D/ELPMPP02 termuat dari classpath dan identik dengan literal Dart. */
class DataStoreTest {

    @Test
    void memuatTabelDariClasspath() {
        double[][] b0 = DataStore.table("MoonDataB001", "elpMpp02MtB0");
        // Baris pertama literal Dart moon_data_b001.dart.
        assertArrayEquals(new double[] {18461.2403800009, 1.62790524340711, 8433.4661574916,
            -0.0000640061653764836, -5.34521627833696e-9, -2.94281904433488e-11}, b0[0], 0.0);
        double[][] l0 = DataStore.table("SunDataB00", "vsop87MtB0");
        assertEquals(3, l0[0].length);
        assertSame(b0, DataStore.table("MoonDataB001", "elpMpp02MtB0"), "dimuat sekali lalu di-cache");
    }

    @Test
    void semua59FileDataTermuatDenganTotal222681Angka() {
        long total = 0;
        int files = 0;
        for (String body : new String[] {"Moon", "Sun"}) {
            for (char kind : new char[] {'B', 'L', 'R'}) {
                for (int n = 0; n <= 301; n++) {
                    String name = body + "Data" + kind + (body.equals("Moon") ? String.format("%03d", n)
                            : String.format("%02d", n));
                    if (getClass().getResource("/io/github/persislabs/persistimes/data/" + name + ".bin") == null) {
                        continue;
                    }
                    files++;
                    for (double[][] t : DataStore.get(name).values()) {
                        for (double[] row : t) {
                            total += row.length;
                        }
                    }
                }
            }
        }
        assertEquals(59, files);
        assertEquals(222681, total, "sama dengan jumlah angka di sumber Dart (scripts/ConvertData.java)");
    }

    @Test
    void namaTidakValidDitolak() {
        assertThrows(IllegalArgumentException.class, () -> DataStore.get("../etc/passwd"));
        assertThrows(IllegalArgumentException.class, () -> DataStore.table("MoonDataB001", "tidakAda"));
    }
}
