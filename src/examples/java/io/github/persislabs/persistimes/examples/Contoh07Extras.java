package io.github.persislabs.persistimes.examples;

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
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 04.20
 */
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
