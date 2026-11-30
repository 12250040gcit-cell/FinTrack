package bt.fintrack.storage;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import org.springframework.stereotype.Component;
import bt.fintrack.model.Category;

/** CSV persistence for categories. File: ./data/categories.csv (format: id,name,type). */
@Component
public class CategoryStorage {
    private final Path file = Paths.get("data", "categories.csv");

    public List<Category> load() {
        List<Category> out = new ArrayList<>();
        if (!Files.exists(file)) return out;
        try (BufferedReader br = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line; boolean header = true;
            while ((line = br.readLine()) != null) {
                if (header) { header = false; continue; }
                List<String> p = Csv.parse(line);
                if (p.size() != 3) continue;
                try {
                    String type = p.get(2).equalsIgnoreCase("income") ? "Income" : "Expense";
                    out.add(new Category(Integer.parseInt(p.get(0)), p.get(1), type));
                } catch (NumberFormatException ignored) { }
            }
        } catch (IOException e) { throw new RuntimeException("Could not read category storage", e); }
        return out;
    }

    public void save(List<Category> categories) {
        try {
            Files.createDirectories(file.getParent());
            try (BufferedWriter bw = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                bw.write("id,name,type\n");
                for (Category c : categories) bw.write(c.getId() + "," + Csv.quote(c.getName()) + "," + c.getType() + "\n");
            }
        } catch (IOException e) { throw new RuntimeException("Could not save category storage", e); }
    }
}
