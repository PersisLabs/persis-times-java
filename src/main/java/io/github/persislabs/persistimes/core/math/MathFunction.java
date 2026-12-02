package io.github.persislabs.persistimes.core.math;

import io.github.persislabs.persistimes.core.Dart;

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
/** Port {@code MathFunction} (persis_times/lib/src/core/math/math_utils.dart). */
public class MathFunction {

    /** Radian → derajat. */
    public double deg(double x) {
        return (x * 180.0) / Math.PI;
    }

    /** Derajat → radian. */
    public double rad(double x) {
        return (x * Math.PI) / 180.0;
    }

    /** Modulus ala {@code a - m * floor(a / m)}; 0 bila input tidak valid. */
    public double mod(double a, double m) {
        if (!Double.isFinite(a) || !Double.isFinite(m) || m == 0) {
            return 0.0;
        }
        double quotient = SafeMath.safeDiv(a, m);
        return a - m * Math.floor(quotient);
    }

    public double floor(double value) {
        if (!Double.isFinite(value)) {
            return 0.0;
        }
        return Math.floor(value);
    }

    public double abs(double x) {
        return Math.abs(x);
    }

    public double sign(double x) {
        return x > 0 ? 1 : x < 0 ? -1 : 0;
    }

    public String roundDouble(double value, int decimals) {
        return Dart.toFixed(value, decimals);
    }

    public double trunc(double value) {
        return trunc(value, 2);
    }

    public double trunc(double value, double decimals) {
        double mod = Math.pow(10.0, decimals);
        return Dart.trunc(value * mod) / mod;
    }

    public String roundTo(double xDec) {
        return roundTo(xDec, 2);
    }

    /** Pembulatan manual ala RoundTo; hasil berupa string ala {@code double.toString()} Dart. */
    public String roundTo(double xDec, double place) {
        double a = Math.pow(10.0, place);
        double h = xDec >= 0 ? floor(xDec * a + 0.5) / a : -floor(abs(xDec) * a + 0.5) / a;
        return Dart.str(h);
    }

    public double roundUp(double value, double decimals) {
        double mod = Math.pow(10.0, decimals);
        return Math.ceil(value * mod) / mod;
    }

    public String dhhms(double dHrs) {
        return dhhms(dHrs, "HH:MM:SS", 2, "");
    }

    public String dhhms(double dHrs, String optResult) {
        return dhhms(dHrs, optResult, 2, "");
    }

    public String dhhms(double dHrs, String optResult, int secDecPlaces) {
        return dhhms(dHrs, optResult, secDecPlaces, "");
    }

    /** Format jam desimal → {@code HH:MM:SS} (atau {@code HHMMSS}, {@code MMSS}, {@code HH:MM}). */
    public String dhhms(double dHrs, String optResult, int secDecPlaces, String posNegSign) {
        double uDHrs = abs(dHrs);
        double uHrs = floor(uDHrs);
        double uDMin = (uDHrs - uHrs) * 60.0;
        double uMin = floor(uDMin);
        double uDSec = (uDMin - uMin) * 60.0;

        String uSec = Dart.toFixed(uDSec, secDecPlaces);

        if (Dart.parseFloat(uSec) == 60.0) {
            uSec = Dart.toFixed(0.0, secDecPlaces);
            uMin += 1.0;
        }

        if (uMin == 60.0) {
            uMin = 0.0;
            uHrs += 1.0;
        }

        double h = Dart.trunc(uHrs);
        double m = Dart.trunc(uMin);
        String sHrs = h < 10 ? "0" + Dart.jsStr(h) : Dart.jsStr(h);
        String sMin = m < 10 ? "0" + Dart.jsStr(m) : Dart.jsStr(m);
        String sSec = Dart.parseFloat(uSec) < 10.0 ? "0" + uSec : uSec;

        String pns;
        if (posNegSign.equals("+-")) {
            pns = dHrs > 0.0 ? "+" : dHrs < 0.0 ? "-" : "";
        } else {
            pns = dHrs < 0.0 ? "-" : "";
        }

        switch (optResult) {
            case "HHMMSS":
                return pns + sHrs + "h " + sMin + "m " + sSec + "s";
            case "MMSS":
                return pns + sMin + "m " + sSec + "s";
            case "HH:MM":
                return pns + sHrs + ":" + sMin;
            case "HH:MM:SS":
            default:
                return pns + sHrs + ":" + sMin + ":" + sSec;
        }
    }

    public String dhhm(double dHrs) {
        return dhhm(dHrs, "HH:MM", 0, "");
    }

    public String dhhm(double dHrs, String optResult) {
        return dhhm(dHrs, optResult, 0, "");
    }

    public String dhhm(double dHrs, String optResult, int minDecPlaces) {
        return dhhm(dHrs, optResult, minDecPlaces, "");
    }

    /** Format jam desimal → {@code HH:MM} dengan menit dibulatkan. */
    public String dhhm(double dHrs, String optResult, int minDecPlaces, String posNegSign) {
        boolean isNeg = dHrs < 0;
        double uDHrs = Math.abs(dHrs);

        double hrs = Math.floor(uDHrs);
        double decMin = (uDHrs - hrs) * 60.0;

        double minsRounded = minDecPlaces == 0 ? Dart.round(decMin)
                : Dart.parseFloat(Dart.toFixed(decMin, minDecPlaces));

        double hrs2 = hrs;
        double mins = minsRounded;
        if (mins >= 60) {
            mins -= 60;
            hrs2 += 1;
        }

        String sHrs = Dart.padStart(Dart.jsStr(hrs2), 2, '0');
        String sMin = minDecPlaces == 0
                ? Dart.padStart(Dart.jsStr(Dart.trunc(mins)), 2, '0')
                : Dart.padStart(Dart.toFixed(mins, minDecPlaces), 2 + 1 + minDecPlaces, '0');

        String pns = "";
        if (posNegSign.equals("+-")) {
            if (dHrs > 0) {
                pns = "+";
            }
            if (dHrs < 0) {
                pns = "-";
            }
        } else if (isNeg) {
            pns = "-";
        }

        if (optResult.equals("HHMM")) {
            return pns + sHrs + "h " + sMin + "m";
        }
        return pns + sHrs + ":" + sMin;
    }

    public String dddms(double xDecDeg) {
        return dddms(xDecDeg, "", null, "");
    }

    public String dddms(double xDecDeg, String optResult) {
        return dddms(xDecDeg, optResult, null, "");
    }

    public String dddms(double xDecDeg, String optResult, Integer sdp) {
        return dddms(xDecDeg, optResult, sdp, "");
    }

    /**
     * Derajat desimal → Derajat, Menit, Detik (DMS).
     *
     * @param optResult format: {@code DMMSS} (default), {@code DDMMSS}, {@code DDDMMSS}, {@code [D]}, {@code [M]},
     *     {@code [S]}, {@code D}, {@code M}, {@code S}, {@code MSS}, {@code DMM}, {@code DDMM}, {@code DDDMM},
     *     {@code DD}, {@code DDD}, {@code MM}, {@code MMSS}, {@code MS}, {@code SS}, {@code DM}, {@code DMS}.
     * @param sdp jumlah desimal detik ({@code null} = 3).
     * @param posNegSign {@code ""}, {@code "+/-"}, {@code "B"}/{@code "BUJUR"} (BT/BB), {@code "L"}/{@code "LINTANG"}
     *     (LU/LS), {@code "LON"} (E/W), {@code "LAT"} (N/S).
     */
    public String dddms(double xDecDeg, String optResult, Integer sdp, String posNegSign) {
        double absDecDeg = Math.abs(xDecDeg);
        double absDeg = Math.floor(absDecDeg);
        double absDecMin = (absDecDeg - absDeg) * 60.0;
        double absMin = Math.floor(absDecMin);
        double absDecSec = (absDecMin - absMin) * 60.0;

        int places = sdp != null ? sdp : 3;
        if (Math.abs(places) > 16) {
            places = 3;
        }
        places = Math.abs(places);

        String secStrFixed = Dart.toFixed(absDecSec, places);
        double absSec = Dart.parseFloat(secStrFixed);

        if (absSec == 60.0) {
            absMin += 1;
        }
        if (absMin == 60.0) {
            absMin = 0.0;
            absDeg += 1;
        }

        String pns = "";
        String lls = "";
        String cleanPosNeg = posNegSign.replace(" ", "").toUpperCase(java.util.Locale.ROOT);

        switch (cleanPosNeg) {
            case "+/-":
            case "-/+":
            case "+-":
            case "-+":
                pns = xDecDeg >= 0 ? "+" : "-";
                break;
            case "B":
            case "BUJUR":
                lls = xDecDeg >= 0 ? " BT" : " BB";
                break;
            case "L":
            case "LINTANG":
                lls = xDecDeg >= 0 ? " LU" : " LS";
                break;
            case "LON":
            case "LONG":
            case "LONGITUDE":
                lls = xDecDeg >= 0 ? "E" : "W";
                break;
            case "LAT":
            case "LATITUDE":
                lls = xDecDeg >= 0 ? "N" : "S";
                break;
            default:
                pns = xDecDeg >= 0 ? "" : "-";
        }

        String deg0 = Dart.jsStr(Dart.trunc(absDeg));
        String deg00 = Dart.padStart(deg0, 2, '0');
        String deg000 = Dart.padStart(deg0, 3, '0');
        String min0 = Dart.jsStr(Dart.trunc(absMin));
        String min00 = Dart.padStart(min0, 2, '0');

        int secWidth = places == 0 ? 2 : places + 3;
        String sec00x = Dart.padStart(secStrFixed, secWidth, '0');

        String cleanOpt = optResult.replace(" ", "").toUpperCase(java.util.Locale.ROOT);

        switch (cleanOpt) {
            case "DDMMSS":
                return pns + deg00 + "° " + min00 + "’ " + sec00x + "”" + lls;
            case "DDDMMSS":
                return pns + deg000 + "° " + min00 + "’ " + sec00x + "”" + lls;
            case "[D]":
                return pns + deg0;
            case "[M]":
                return pns + min0;
            case "[S]":
                return pns + secStrFixed;
            case "D":
                return pns + deg0 + "° " + lls;
            case "M":
                return pns + min0 + "’ " + lls;
            case "S":
                return pns + secStrFixed + "”" + lls;
            case "MSS":
                return pns + min0 + "’ " + sec00x + "”" + lls;
            case "DMM":
                return pns + deg0 + "° " + min00 + "’ " + lls;
            case "DDMM":
                return pns + deg00 + "° " + min00 + "’ " + lls;
            case "DDDMM":
                return pns + deg000 + "° " + min00 + "’ " + lls;
            case "DD":
                return pns + deg00 + "° " + lls;
            case "DDD":
                return pns + deg000 + "° " + lls;
            case "MM":
                return pns + min00 + "’ " + lls;
            case "MMSS":
                return pns + min00 + "’ " + sec00x + "”" + lls;
            case "MS":
                return pns + min0 + "’ " + secStrFixed + "”" + lls;
            case "SS":
                return pns + sec00x + "”" + lls;
            case "DM":
                return pns + deg0 + "° " + min0 + "’ " + lls;
            case "DMS":
                return pns + deg0 + "° " + min0 + "’ " + secStrFixed + "”" + lls;
            case "":
            case "DMMSS":
            default:
                return pns + deg0 + "° " + min00 + "’ " + sec00x + "”" + lls;
        }
    }

    public String dddms2(double dDeg) {
        return dddms2(dDeg, "DDMMSS", 2, "");
    }

    public String dddms2(double dDeg, String optResult) {
        return dddms2(dDeg, optResult, 2, "");
    }

    public String dddms2(double dDeg, String optResult, int sdp) {
        return dddms2(dDeg, optResult, sdp, "");
    }

    /** Format derajat versi 2: {@code DDMMSS} (default), {@code MMSS}, {@code SS}, {@code BBBT}, {@code LULS}. */
    public String dddms2(double dDeg, String optResult, int sdp, String posNegSign) {
        double uDDeg = abs(dDeg);
        String uDeg = Dart.toFixed(floor(uDDeg), 0);
        double uDMin = (uDDeg - Dart.parseFloat(uDeg)) * 60.0;
        String uMin = Dart.toFixed(floor(uDMin), 0);
        double uDSec = (uDMin - Dart.parseFloat(uMin)) * 60.0;
        String uSec = Dart.toFixed(uDSec, sdp);

        if (Dart.parseFloat(uSec) == 60.0) {
            uSec = Dart.toFixed(0.0, sdp);
            uMin = Dart.toFixed(Dart.parseFloat(uMin) + 1.0, 0);
        }

        if (Dart.parseFloat(uMin) == 60.0) {
            uMin = "0";
            uDeg = Dart.toFixed(Dart.parseFloat(uDeg) + 1.0, 0);
        }

        String pns;
        if (posNegSign.equals("+-")) {
            pns = dDeg > 0.0 ? "+" : dDeg < 0.0 ? "-" : "";
        } else {
            pns = dDeg < 0.0 ? "-" : "";
        }

        String bbbt = dDeg > 0.0 ? "BT" : "BB";
        String luls = dDeg > 0.0 ? "LU" : "LS";

        switch (optResult) {
            case "MMSS":
                return pns + uMin + "’ " + uSec + "”";
            case "SS":
                return pns + uSec + "”";
            case "BBBT":
                return pns + uDeg + "° " + uMin + "’ " + uSec + "” " + bbbt;
            case "LULS":
                return pns + uDeg + "° " + uMin + "’ " + uSec + "” " + luls;
            case "DDMMSS":
            default:
                return pns + uDeg + "° " + uMin + "’ " + uSec + "”";
        }
    }

    /** Interpolasi dari lima nilai tabular ({@code optResult} 0..4). */
    public double interp5(double xM2, double xM1, double x00, double xP1, double xP2, int optResult) {
        return interp5Core(xM1 - xM2, x00 - xM1, xP1 - x00, xP2 - xP1, x00, optResult);
    }

    /** Seperti {@link #interp5} untuk sudut (selisih dimodulo 360). */
    public double interp5Angle(double xM2, double xM1, double x00, double xP1, double xP2, int optResult) {
        return interp5Core(
                mod(xM1 - xM2, 360),
                mod(x00 - xM1, 360),
                mod(xP1 - x00, 360),
                mod(xP2 - xP1, 360),
                x00,
                optResult);
    }

    /** Angka berhingga, selain itu {@code null}. */
    public Double safeNum(Object v) {
        if (v instanceof Number n) {
            double d = n.doubleValue();
            return Double.isFinite(d) ? d : null;
        }
        return null;
    }

    private static double interp5Core(double a, double b, double c, double d, double x00, int optResult) {
        double e = b - a;
        double f = c - b;
        double g = d - c;
        double h = f - e;
        double j = g - f;
        double k = j - h;
        switch (optResult) {
            case 1:
                return (b + c) / 2 - (h + j) / 12;
            case 2:
                return f / 2 - k / 24;
            case 3:
                return (h + j) / 12;
            case 4:
                return k / 24;
            case 0:
            default:
                return x00;
        }
    }
}
