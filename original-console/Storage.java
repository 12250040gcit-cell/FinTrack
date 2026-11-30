import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Shares the same data/transactions.csv file and column format as the Spring Boot UI. */
public class Storage {
    static final String FILE = "data/transactions.csv";

    public static void save(MyList list) {
        try {
            Path path = Paths.get(FILE);
            Files.createDirectories(path.getParent());
            try (BufferedWriter out = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                out.write("id,title,category,date,type,amount\n");
                Transaction[] arr = list.toArray();
                for (Transaction t : arr) {
                    out.write(t.id + "," + quote(t.description) + "," + quote(t.category) + "," + t.date + ","
                            + ("INCOME".equalsIgnoreCase(t.type) ? "Income" : "Expense") + "," + t.amount + "\n");
                }
            }
        } catch (IOException e) {
            System.out.println("Could not save the shared CSV file: " + e.getMessage());
        }
    }

    public static void load(MyList list, CategoryTable table) {
        Path path = Paths.get(FILE);
        if (!Files.exists(path)) return;
        try (BufferedReader in = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            boolean first = true;
            while ((line = in.readLine()) != null) {
                if (first && line.toLowerCase(Locale.ROOT).startsWith("id,title,category")) { first = false; continue; }
                first = false;
                List<String> p = parseCsv(line);
                if (p.size() != 6) continue;
                try {
                    int id = Integer.parseInt(p.get(0));
                    String description = p.get(1), category = p.get(2), date = p.get(3);
                    double amount = Double.parseDouble(p.get(5));
                    String type = p.get(4).equalsIgnoreCase("income") ? "INCOME" : "EXPENSE";
                    Transaction t = new Transaction(id, date, amount, type, category, description);
                    list.add(t);
                    table.add(t);
                } catch (RuntimeException ignored) { /* skip malformed rows, keep loading valid records */ }
            }
        } catch (IOException e) {
            System.out.println("Could not read the shared CSV file: " + e.getMessage());
        }
    }

    private static String quote(String value) {
        String s = value == null ? "" : value;
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    private static List<String> parseCsv(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder value = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') { value.append('"'); i++; }
                else quoted = !quoted;
            } else if (c == ',' && !quoted) { fields.add(value.toString()); value.setLength(0); }
            else value.append(c);
        }
        fields.add(value.toString());
        return fields;
    }
}
