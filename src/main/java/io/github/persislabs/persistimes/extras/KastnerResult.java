package io.github.persislabs.persistimes.extras;

import io.github.persislabs.persistimes.core.Dart;
import java.util.List;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 04.11
 */
/** Port {@code KastnerResult} (extras/kastner.ts): hasil perhitungan Kastner. */
public final class KastnerResult {
    public final KastnerMode mode;
    public final String namaBulan;
    public final int thnH;
    /** Judul lokasi (sebelum tanggal). */
    public final String lokasi;
    public final String masehi;
    public final String sunsetStr;
    /** Menit sejak ghurub (sumbu x). */
    public final List<Integer> menit;
    /** Dm: {@code dm[0]} k = 0,2 (bersih); {@code dm[1]} k = 0,4 (moderat); {@code dm[2]} k = 0,6 (kotor). */
    public final List<List<Double>> dm;
    /** Menit akhir senja sipil (−1 = tidak tercapai). */
    public final int twSipil;
    /** Menit akhir senja nautikal (−1 = tidak tercapai). */
    public final int twNaut;
    /** Menit akhir senja astronomis (−1 = tidak tercapai). */
    public final int twAstro;
    /** Jam pertama Dm ≥ ambang (per k), {@code -} bila tidak ada. */
    public final List<String> firstStr;
    /** Jam Dm maksimum (per k), {@code -} bila Dm maks &lt; 0. */
    public final List<String> maxStr;

    public KastnerResult(KastnerMode mode, String namaBulan, int thnH, String lokasi, String masehi,
            String sunsetStr, List<Integer> menit, List<List<Double>> dm, int twSipil, int twNaut, int twAstro,
            List<String> firstStr, List<String> maxStr) {
        this.mode = mode;
        this.namaBulan = namaBulan;
        this.thnH = thnH;
        this.lokasi = lokasi;
        this.masehi = masehi;
        this.sunsetStr = sunsetStr;
        this.menit = menit;
        this.dm = dm;
        this.twSipil = twSipil;
        this.twNaut = twNaut;
        this.twAstro = twAstro;
        this.firstStr = firstStr;
        this.maxStr = maxStr;
    }

    /** CSV {@code Menit,Dm_Bersih,Dm_Moderat,Dm_Kotor} (8 desimal). */
    public String toCsv() {
        StringBuilder sb = new StringBuilder("Menit,Dm_Bersih,Dm_Moderat,Dm_Kotor\n");
        for (int i = 0; i < menit.size(); i++) {
            sb.append(menit.get(i)).append(',')
                    .append(Dart.toFixed(dm.get(0).get(i), 8)).append(',')
                    .append(Dart.toFixed(dm.get(1).get(i), 8)).append(',')
                    .append(Dart.toFixed(dm.get(2).get(i), 8)).append('\n');
        }
        return sb.toString();
    }
}
