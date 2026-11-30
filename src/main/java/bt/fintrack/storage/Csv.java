package bt.fintrack.storage;

import java.util.ArrayList;
import java.util.List;

/** Tiny CSV helpers (quoted fields, escaped quotes) shared by the storage classes. */
final class Csv {
    private Csv() {}

    static String quote(String s) { return "\"" + s.replace("\"", "\"\"") + "\""; }

    static List<String> parse(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder b = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') { b.append('"'); i++; }
                else inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) { out.add(b.toString()); b.setLength(0); }
            else b.append(c);
        }
        out.add(b.toString());
        return out;
    }
}
