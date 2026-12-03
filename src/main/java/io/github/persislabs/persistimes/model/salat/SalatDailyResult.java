package io.github.persislabs.persistimes.model.salat;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 04.01
 */
/** Port {@code SalatDailyResult} (persis_times/lib/src/model/salat/salat_daily_result.dart). */
public record SalatDailyResult(
        SalatValue subuh,
        SalatValue syuruk,
        SalatValue duha,
        SalatValue zuhur,
        SalatValue asar,
        SalatValue magrib,
        SalatValue isya,
        SalatValue nisfuLail) {

    /**
     * Semua waktu berurutan (subuh, syuruk, duha, zuhur, asar, magrib, isya, nisfuLail) dengan kunci nama
     * Dart/TS-nya. Map tidak bisa diubah.
     */
    public Map<String, SalatValue> asMap() {
        Map<String, SalatValue> m = new LinkedHashMap<>();
        m.put("subuh", subuh);
        m.put("syuruk", syuruk);
        m.put("duha", duha);
        m.put("zuhur", zuhur);
        m.put("asar", asar);
        m.put("magrib", magrib);
        m.put("isya", isya);
        m.put("nisfuLail", nisfuLail);
        return Collections.unmodifiableMap(m);
    }
}
