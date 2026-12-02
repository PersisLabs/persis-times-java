package io.github.persislabs.persistimes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.RecordComponent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.DoublePredicate;
import java.util.function.UnaryOperator;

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
 * Uji paritas: bandingkan hasil port Java dengan fixture JSON yang dihasilkan package Dart {@code persis_times}
 * asli (https://github.com/PersisLabs/persis-times-fixtures, versi dipin di src/test/fixtures.lock.json,
 * diunduh oleh task Gradle {@code fetchFixtures}).
 *
 * <p>Fixture dan hasil Java sama-sama diubah ke bentuk "polos": {@code Map<String,Object>}, {@code List<Object>},
 * {@link Long}/{@link Double}, {@link String}, {@link Boolean}, {@code null}. NaN/&plusmn;&infin; ditulis sebagai string
 * {@code "NaN"}, {@code "Infinity"}, {@code "-Infinity"} (sama dengan normalisasi fixture).
 */
public abstract class ParityTestBase {
    /**
     * Toleransi relatif default untuk angka. libm/intrinsik JVM bisa beda 1 ULP pada sin/cos/atan2; setelah
     * dijumlahkan ribuan suku VSOP/ELP selisihnya tetap ~1e-12.
     */
    public static final double REL_TOL = 1e-9;

    private static final ObjectMapper JSON = new ObjectMapper();

    /** Dispatch satu kasus fixture: nama fungsi + argumen → hasil Java (objek apa saja; dinormalisasi otomatis). */
    @FunctionalInterface
    protected interface Dispatch {
        Object call(String fn, Args a) throws Exception;
    }

    /** Satu kasus fixture. */
    public record Case(String fn, List<Object> args, Object result) {
    }

    /** Argumen fixture dengan akses bertipe. */
    public static final class Args {
        private final List<Object> values;

        Args(List<Object> values) {
            this.values = values;
        }

        public int size() {
            return values.size();
        }

        public Object raw(int i) {
            return values.get(i);
        }

        public boolean isNull(int i) {
            return i >= values.size() || values.get(i) == null;
        }

        /** Angka (juga string "NaN"/"Infinity"/"-Infinity"). */
        public double d(int i) {
            return toDouble(values.get(i));
        }

        /** Angka nullable. */
        public Double dn(int i) {
            return isNull(i) ? null : d(i);
        }

        public int i(int i) {
            return (int) toDouble(values.get(i));
        }

        public Integer in(int i) {
            return isNull(i) ? null : i(i);
        }

        public long l(int i) {
            return (long) toDouble(values.get(i));
        }

        public String s(int i) {
            return (String) values.get(i);
        }

        public boolean b(int i) {
            return (Boolean) values.get(i);
        }

        public Boolean bn(int i) {
            return isNull(i) ? null : b(i);
        }

        @SuppressWarnings("unchecked")
        public Map<String, Object> map(int i) {
            return (Map<String, Object>) values.get(i);
        }

        @SuppressWarnings("unchecked")
        public List<Object> list(int i) {
            return (List<Object>) values.get(i);
        }

        /** Array angka (elemen boleh "NaN"/"Infinity"). */
        public double[] doubles(int i) {
            return list(i).stream().mapToDouble(ParityTestBase::toDouble).toArray();
        }

        @Override
        public String toString() {
            return values.toString();
        }
    }

    /** Angka polos atau string NaN/Infinity → double. */
    public static double toDouble(Object v) {
        if (v instanceof Number n) {
            return n.doubleValue();
        }
        if (v instanceof String s) {
            switch (s) {
                case "NaN":
                    return Double.NaN;
                case "Infinity":
                    return Double.POSITIVE_INFINITY;
                case "-Infinity":
                    return Double.NEGATIVE_INFINITY;
                default:
                    break;
            }
        }
        throw new IllegalArgumentException("Bukan angka: " + v);
    }

    public static Path fixtureDir() {
        String env = System.getenv("PERSIS_TIMES_FIXTURES");
        if (env != null && !env.isEmpty()) {
            return Path.of(env);
        }
        return Path.of(System.getProperty("persis.fixtures", "build/fixtures"));
    }

    public static List<Case> loadFixture(String area) {
        Path file = fixtureDir().resolve(area + ".json");
        if (!Files.isRegularFile(file)) {
            throw new IllegalStateException("Fixture " + file + " tidak ada. Jalankan: ./gradlew fetchFixtures");
        }
        try {
            JsonNode root = JSON.readTree(file.toFile());
            List<Case> out = new ArrayList<>();
            for (JsonNode c : root) {
                @SuppressWarnings("unchecked")
                List<Object> args = (List<Object>) plain(c.get("args"));
                out.add(new Case(c.get("fn").asText(), args, plain(c.get("result"))));
            }
            return out;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** JSON → bentuk polos. Bilangan bulat JSON → {@link Long}, selain itu {@link Double}. */
    static Object plain(JsonNode n) {
        if (n == null || n.isNull()) {
            return null;
        }
        if (n.isIntegralNumber()) {
            return n.longValue();
        }
        if (n.isNumber()) {
            return n.doubleValue();
        }
        if (n.isTextual()) {
            return n.textValue();
        }
        if (n.isBoolean()) {
            return n.booleanValue();
        }
        if (n.isArray()) {
            List<Object> l = new ArrayList<>();
            n.forEach(x -> l.add(plain(x)));
            return l;
        }
        Map<String, Object> m = new LinkedHashMap<>();
        for (Map.Entry<String, JsonNode> e : n.properties()) {
            m.put(e.getKey(), plain(e.getValue()));
        }
        return m;
    }

    /**
     * Nilai Java → bentuk polos, sama dengan normalisasi fixture Dart. Urutan: angka (NaN/&infin; → string), enum
     * ({@code value()} bila ada, selain itu {@code name()}), {@code toJson()}/{@code toMap()}, Map, koleksi/array,
     * record (komponennya), objek lain (field publik non-static).
     */
    public static Object norm(Object v) {
        if (v == null || v instanceof String || v instanceof Boolean) {
            return v;
        }
        if (v instanceof Double || v instanceof Float) {
            double d = ((Number) v).doubleValue();
            if (Double.isNaN(d)) {
                return "NaN";
            }
            if (Double.isInfinite(d)) {
                return d > 0 ? "Infinity" : "-Infinity";
            }
            return d;
        }
        if (v instanceof Number n) {
            return n.longValue();
        }
        if (v instanceof Character c) {
            return c.toString();
        }
        if (v instanceof Enum<?> e) {
            Object value = invokeNoArg(e, "value");
            return value != null ? norm(value) : e.name();
        }
        for (String m : new String[] {"toJson", "toMap"}) {
            Method method = publicNoArg(v.getClass(), m);
            if (method != null) {
                return norm(invoke(v, method));
            }
        }
        if (v instanceof Map<?, ?> map) {
            Map<String, Object> out = new LinkedHashMap<>();
            map.forEach((k, x) -> out.put(String.valueOf(norm(k)), norm(x)));
            return out;
        }
        if (v instanceof Collection<?> col) {
            List<Object> out = new ArrayList<>();
            col.forEach(x -> out.add(norm(x)));
            return out;
        }
        if (v.getClass().isArray()) {
            List<Object> out = new ArrayList<>();
            for (int i = 0; i < Array.getLength(v); i++) {
                out.add(norm(Array.get(v, i)));
            }
            return out;
        }
        Map<String, Object> out = new LinkedHashMap<>();
        if (v.getClass().isRecord()) {
            for (RecordComponent rc : v.getClass().getRecordComponents()) {
                out.put(rc.getName(), norm(invoke(v, rc.getAccessor())));
            }
            return out;
        }
        for (Field f : v.getClass().getFields()) {
            if (!Modifier.isStatic(f.getModifiers())) {
                try {
                    out.put(f.getName(), norm(f.get(v)));
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException(e);
                }
            }
        }
        return out;
    }

    private static Method publicNoArg(Class<?> c, String name) {
        try {
            Method m = c.getMethod(name);
            return Modifier.isStatic(m.getModifiers()) ? null : m;
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    private static Object invokeNoArg(Object o, String name) {
        Method m = publicNoArg(o.getClass(), name);
        if (m == null && o instanceof Enum<?> e) {
            m = publicNoArg(e.getDeclaringClass(), name);
        }
        return m == null ? null : invoke(o, m);
    }

    private static Object invoke(Object o, Method m) {
        try {
            m.setAccessible(true);
            return m.invoke(o);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException(e.getCause());
        }
    }

    /** Ketidakcocokan paritas (pesan berisi path). */
    public static final class Mismatch extends RuntimeException {
        private static final long serialVersionUID = 1L;

        Mismatch(String msg) {
            super(msg);
        }
    }

    /** Bandingkan secara mendalam (keduanya bentuk polos); angka memakai toleransi relatif. */
    public static void assertCloseTo(Object a, Object expected, String path, double tol) {
        if (expected instanceof Number e && a instanceof Number x) {
            double ev = e.doubleValue();
            double av = x.doubleValue();
            double scale = Math.max(1.0, Math.abs(ev));
            if (!(Math.abs(av - ev) <= tol * scale)) {
                throw new Mismatch(path + ": " + show(a) + " ≠ " + show(expected) + " (selisih " + Math.abs(av - ev)
                        + ")");
            }
            return;
        }
        if (expected instanceof List<?> el) {
            if (!(a instanceof List<?> al) || al.size() != el.size()) {
                throw new Mismatch(path + ": panjang array beda (" + (a instanceof List<?> l ? l.size() : show(a))
                        + " vs " + el.size() + ")");
            }
            for (int i = 0; i < el.size(); i++) {
                assertCloseTo(al.get(i), el.get(i), path + "[" + i + "]", tol);
            }
            return;
        }
        if (expected instanceof Map<?, ?> em) {
            if (!(a instanceof Map<?, ?> am)) {
                throw new Mismatch(path + ": " + show(a) + " bukan objek");
            }
            for (Map.Entry<?, ?> e : em.entrySet()) {
                assertCloseTo(am.get(e.getKey()), e.getValue(), path + "." + e.getKey(), tol);
            }
            return;
        }
        boolean same = expected == null ? a == null : expected.equals(a);
        if (!same) {
            throw new Mismatch(path + ": " + show(a) + " ≠ " + show(expected));
        }
    }

    /**
     * Ganti nilai di bawah key {@code key} (rekursif) dengan penanda bila {@code isDegenerate(nilai)}. Untuk besaran
     * yang tidak terdefinisi secara fisik dan sangat sensitif terhadap selisih 1 ULP libm.
     */
    public static UnaryOperator<Object> markDegenerate(String key, DoublePredicate isDegenerate) {
        return new UnaryOperator<>() {
            @Override
            public Object apply(Object v) {
                if (v instanceof List<?> l) {
                    List<Object> out = new ArrayList<>();
                    l.forEach(x -> out.add(apply(x)));
                    return out;
                }
                if (v instanceof Map<?, ?> m) {
                    Map<String, Object> out = new LinkedHashMap<>();
                    m.forEach((k, x) -> out.put((String) k, key.equals(k) && x instanceof Number n
                            && isDegenerate.test(n.doubleValue()) ? "TIDAK_TERDEFINISI" : apply(x)));
                    return out;
                }
                return v;
            }
        };
    }

    protected void runParity(String area, Dispatch dispatch) {
        runParity(area, dispatch, REL_TOL, null);
    }

    /**
     * Jalankan semua kasus fixture {@code area} dan laporkan semua kegagalan sekaligus (maks. 25 pertama).
     * Kasus yang di Dart melempar exception ({@code {"error": ...}}) lolos bila port Java juga melempar.
     */
    protected void runParity(String area, Dispatch dispatch, double tol, UnaryOperator<Object> canonical) {
        List<Case> cases = loadFixture(area);
        assertFalse(cases.isEmpty(), "Fixture " + area + " kosong");
        List<String> failures = new ArrayList<>();
        for (Case c : cases) {
            String label = c.fn() + "(" + show(c.args()) + ")";
            boolean expectsError = c.result() instanceof Map<?, ?> m && m.containsKey("error");
            try {
                Object actual;
                try {
                    actual = dispatch.call(c.fn(), new Args(c.args()));
                } catch (Exception e) {
                    if (expectsError) {
                        continue;
                    }
                    throw e;
                }
                Object a = norm(actual);
                Object expected = c.result();
                if (canonical != null) {
                    a = canonical.apply(a);
                    expected = canonical.apply(expected);
                }
                assertCloseTo(a, expected, label, tol);
            } catch (Mismatch e) {
                failures.add(e.getMessage());
            } catch (Exception | AssertionError | StackOverflowError e) {
                failures.add(e.getClass().getSimpleName() + " di " + label + ": " + e.getMessage());
            }
        }
        assertEquals(List.of(), failures.subList(0, Math.min(25, failures.size())),
                failures.size() + " dari " + cases.size() + " kasus " + area + " gagal");
    }

    public static String show(Object v) {
        try {
            return JSON.writeValueAsString(v);
        } catch (IOException e) {
            return String.valueOf(v);
        }
    }
}
