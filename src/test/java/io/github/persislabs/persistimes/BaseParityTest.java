package io.github.persislabs.persistimes;

import io.github.persislabs.persistimes.core.astronomy.DynamicalTime;
import io.github.persislabs.persistimes.core.astronomy.JulianDay;
import io.github.persislabs.persistimes.core.math.MathFunction;
import org.junit.jupiter.api.Test;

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
/** Paritas JulianDay, DynamicalTime, MathFunction dengan Dart (fixture {@code base}). */
class BaseParityTest extends ParityTestBase {

    @Test
    void base() {
        JulianDay jd = new JulianDay();
        DynamicalTime dt = new DynamicalTime();
        MathFunction mf = new MathFunction();
        runParity("base", (fn, a) -> {
            switch (fn) {
                case "kmjd":
                    return jd.kmjd(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "jdkm":
                    return jd.jdkm(a.d(0), a.d(1), a.s(2));
                case "deltaT":
                    return dt.deltaT(a.d(0));
                case "deltaT2":
                    return dt.deltaT2(a.d(0));
                case "jdkh":
                    return jd.jdkh(a.d(0), a.d(1), a.d(2), a.d(3), a.s(4));
                case "khcjdn":
                    return jd.khcjdn(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4));
                case "cjdnkh":
                    return jd.cjdnkh(a.d(0), a.s(1));
                case "dhhms":
                    return mf.dhhms(a.d(0), a.s(1), a.i(2), a.s(3));
                case "dhhm":
                    return mf.dhhm(a.d(0), a.s(1), a.i(2), a.s(3));
                case "dddms":
                    return mf.dddms(a.d(0), a.s(1), a.in(2), a.s(3));
                case "dddms2":
                    return mf.dddms2(a.d(0), a.s(1), a.i(2), a.s(3));
                case "roundTo":
                    return mf.roundTo(a.d(0), a.d(1));
                case "mod":
                    return mf.mod(a.d(0), a.d(1));
                case "trunc":
                    return mf.trunc(a.d(0), a.d(1));
                case "roundUp":
                    return mf.roundUp(a.d(0), a.d(1));
                case "interp5":
                    return mf.interp5(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4), a.i(5));
                case "interp5Angle":
                    return mf.interp5Angle(a.d(0), a.d(1), a.d(2), a.d(3), a.d(4), a.i(5));
                default:
                    throw new IllegalArgumentException("fn tidak dikenal: " + fn);
            }
        });
    }
}
