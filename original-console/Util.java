// Our own helper methods (instead of built-in String / Integer / Double / LocalDate methods)
public class Util {

    // ---------- strings ----------
    public static boolean same(String a, String b) {
        if (a.length() != b.length()) return false;
        for (int i = 0; i < a.length(); i++)
            if (a.charAt(i) != b.charAt(i)) return false;
        return true;
    }

    public static char lowerChar(char c) {
        if (c >= 'A' && c <= 'Z') return (char) (c + 32);
        return c;
    }

    public static String toLower(String s) {
        String result = "";
        for (int i = 0; i < s.length(); i++) result += lowerChar(s.charAt(i));
        return result;
    }

    // negative if a < b, 0 if equal, positive if a > b
    public static int compare(String a, String b) {
        int n = a.length();
        if (b.length() < n) n = b.length();
        for (int i = 0; i < n; i++)
            if (a.charAt(i) != b.charAt(i)) return a.charAt(i) - b.charAt(i);
        return a.length() - b.length();
    }

    public static int compareIgnoreCase(String a, String b) {
        return compare(toLower(a), toLower(b));
    }

    public static String substring(String s, int from, int to) {
        String result = "";
        for (int i = from; i < to; i++) result += s.charAt(i);
        return result;
    }

    public static String trim(String s) {
        int start = 0, end = s.length();
        while (start < end && s.charAt(start) <= ' ') start++;
        while (end > start && s.charAt(end - 1) <= ' ') end--;
        return substring(s, start, end);
    }

    public static boolean contains(String text, String part) {
        if (part.length() == 0) return true;
        for (int i = 0; i + part.length() <= text.length(); i++) {
            int j = 0;
            while (j < part.length() && text.charAt(i + j) == part.charAt(j)) j++;
            if (j == part.length()) return true;
        }
        return false;
    }

    public static String commasToSemicolons(String s) {
        String result = "";
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == ',') result += ';';
            else result += s.charAt(i);
        }
        return result;
    }

    // split a CSV line into exactly 6 fields (the 6th keeps any extra text); null if too short
    public static String[] splitCsv(String line) {
        String[] parts = new String[6];
        int count = 0;
        String current = "";
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == ',' && count < 5) {
                parts[count] = current;
                count++;
                current = "";
            } else {
                current += c;
            }
        }
        if (count < 5) return null;
        parts[5] = current;
        return parts;
    }

    // ---------- numbers ----------
    public static boolean isDigit(char c) { return c >= '0' && c <= '9'; }

    public static boolean isInt(String s) {
        if (s.length() == 0 || s.length() > 9) return false;
        for (int i = 0; i < s.length(); i++)
            if (!isDigit(s.charAt(i))) return false;
        return true;
    }

    public static int toInt(String s) {
        int result = 0;
        for (int i = 0; i < s.length(); i++) result = result * 10 + (s.charAt(i) - '0');
        return result;
    }

    // positive number like 120 or 120.5 (at most one dot)
    public static boolean isNumber(String s) {
        if (s.length() == 0 || s.length() > 12) return false;
        int dots = 0, digits = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '.') dots++;
            else if (isDigit(c)) digits++;
            else return false;
        }
        return digits > 0 && dots <= 1;
    }

    // keeps 2 decimal places; works in whole cents so equal inputs give equal doubles
    public static double toNumber(String s) {
        long whole = 0, fraction = 0;
        int fractionDigits = 0;
        boolean afterDot = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '.') afterDot = true;
            else if (!afterDot) whole = whole * 10 + (c - '0');
            else if (fractionDigits < 2) {
                fraction = fraction * 10 + (c - '0');
                fractionDigits++;
            }
        }
        if (fractionDigits == 1) fraction = fraction * 10;
        return (whole * 100 + fraction) / 100.0;
    }

    // 2 decimal places, e.g. 120 -> "120.00"
    public static String money(double d) {
        if (d < 0) return "-" + money(-d);          // negative amounts, e.g. overspending
        long cents = (long) (d * 100 + 0.5);
        long whole = cents / 100;
        long fraction = cents % 100;
        if (fraction < 10) return whole + ".0" + fraction;
        return whole + "." + fraction;
    }

    public static String padRight(String s, int width) {
        while (s.length() < width) s += " ";
        return s;
    }

    public static String padLeft(String s, int width) {
        while (s.length() < width) s = " " + s;
        return s;
    }

    // ---------- dates (format yyyy-MM-dd) ----------
    public static boolean isLeapYear(int y) {
        return (y % 4 == 0 && y % 100 != 0) || y % 400 == 0;
    }

    public static int daysInMonth(int y, int m) {
        if (m == 2) return isLeapYear(y) ? 29 : 28;
        if (m == 4 || m == 6 || m == 9 || m == 11) return 30;
        return 31;
    }

    public static boolean isDate(String s) {
        if (s.length() != 10 || s.charAt(4) != '-' || s.charAt(7) != '-') return false;
        for (int i = 0; i < 10; i++)
            if (i != 4 && i != 7 && !isDigit(s.charAt(i))) return false;
        int y = toInt(substring(s, 0, 4));
        int m = toInt(substring(s, 5, 7));
        int d = toInt(substring(s, 8, 10));
        if (m < 1 || m > 12 || d < 1) return false;
        return d <= daysInMonth(y, m);
    }
}
