package io.github.persislabs.persistimes.extras;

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
/**
 * Port {@code VisibilityResult} (extras/visibility-engine.ts). Titik peta {@code LatLon} TS ({@code [lat, lon]})
 * = {@code double[2]}.
 *
 * @param polygons          poligon zona: indeks 0..n−1 = zona kriteria (urutan ambang), indeks terakhir = zona
 *                          merah; poligon kosong = zona tidak ada
 * @param altitudeLines     garis ketinggian 0..5° (sudah dihaluskan); kosong bila &lt; 2 titik
 * @param sunset00UTLine    garis ghurub = 00:00 UT (hanya IR Turki/KHGT)
 * @param firstVisibleCoord titik paling timur zona visibel (hanya IR Turki/KHGT), atau {@code null}
 * @param info              info ijtimak, tanggal hitung, dan fajar NZ
 */
public record VisibilityResult(List<List<double[]>> polygons, List<List<double[]>> altitudeLines,
        List<double[]> sunset00UTLine, TitikPeta firstVisibleCoord, VisibilityInfo info) {
}
