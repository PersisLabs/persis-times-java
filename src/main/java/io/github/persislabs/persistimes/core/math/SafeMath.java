package io.github.persislabs.persistimes.core.math;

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
/** Port {@code SafeMath} (persis_times/lib/src/core/math/safe_math.dart). */
public final class SafeMath {
    private SafeMath() {
    }

    public static double sqrt(double value) {
        if (value < 0 || !Double.isFinite(value)) {
            return 0.0;
        }
        return Math.sqrt(value);
    }

    public static double asin(double value) {
        if (!Double.isFinite(value)) {
            return 0.0;
        }
        if (value > 1.0) {
            value = 1.0;
        }
        if (value < -1.0) {
            value = -1.0;
        }
        return Math.asin(value);
    }

    public static double acos(double value) {
        if (!Double.isFinite(value)) {
            return 0.0;
        }
        if (value > 1.0) {
            value = 1.0;
        }
        if (value < -1.0) {
            value = -1.0;
        }
        return Math.acos(value);
    }

    public static double safeDiv(double a, double b) {
        return safeDiv(a, b, 0.0);
    }

    public static double safeDiv(double a, double b, double fallback) {
        if (!Double.isFinite(a) || !Double.isFinite(b) || b == 0) {
            return fallback;
        }
        double result = a / b;
        return Double.isFinite(result) ? result : fallback;
    }

    public static double clamp(double value, double min, double max) {
        if (!Double.isFinite(value)) {
            return min;
        }
        return value < min ? min : value > max ? max : value;
    }

    public static boolean isValid(Double value) {
        return value != null && Double.isFinite(value);
    }
}
