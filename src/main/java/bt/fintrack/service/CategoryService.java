package bt.fintrack.service;

import java.util.*;
import org.springframework.stereotype.Service;
import bt.fintrack.ds.CategoryHashTable;
import bt.fintrack.model.Category;
import bt.fintrack.model.Transaction;
import bt.fintrack.storage.CategoryStorage;

/** Add / edit (rename) / delete categories. Renaming also updates every transaction that uses the old name. */
@Service
public class CategoryService {
    private static final int MAX_NAME_LENGTH = 30;
    private static final String[] EXPENSE_DEFAULTS = {"Food & Dining", "Transport", "Education", "Housing",
            "Utilities", "Entertainment", "Shopping", "Health", "Other"};
    private static final String[] INCOME_DEFAULTS = {"Salary", "Allowance", "Gift", "Business", "Other"};

    private final CategoryStorage storage;
    private final FinTrackService transactions;
    private final List<Category> categories = new ArrayList<>();
    private int nextId = 1;

    public CategoryService(CategoryStorage storage, FinTrackService transactions) {
        this.storage = storage;
        this.transactions = transactions;
        categories.addAll(storage.load());
        for (Category c : categories) nextId = Math.max(nextId, c.getId() + 1);

        boolean changed = false;
        if (categories.isEmpty()) {
            for (String n : EXPENSE_DEFAULTS) create(n, "Expense");
            for (String n : INCOME_DEFAULTS) create(n, "Income");
            changed = true;
        }
        // Make sure categories already used by saved transactions (e.g. from the console app) are listed too.
        for (Transaction t : transactions.all()) {
            if (find(t.getType(), t.getCategory()) == null) { create(t.getCategory(), t.getType()); changed = true; }
        }
        if (changed) storage.save(categories);
    }

    /** Categories (optionally for one type) with how many transactions use them and their total amount. */
    public synchronized List<Map<String, Object>> list(String type) {
        CategoryHashTable counts = new CategoryHashTable(), totals = new CategoryHashTable();
        for (Transaction t : transactions.all()) {
            String key = t.getType() + "|" + t.getCategory().toLowerCase(Locale.ROOT);
            counts.add(key, 1);
            totals.add(key, t.getAmount());
        }
        List<Category> sorted = new ArrayList<>();
        for (Category c : categories) if (type == null || type.isBlank() || c.getType().equalsIgnoreCase(type.trim())) sorted.add(c);
        sorted.sort(Comparator.comparing((Category c) -> c.getName().equalsIgnoreCase("Other"))
                .thenComparing(Category::getName, String.CASE_INSENSITIVE_ORDER));

        List<Map<String, Object>> out = new ArrayList<>();
        for (Category c : sorted) {
            String key = c.getType() + "|" + c.getName().toLowerCase(Locale.ROOT);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", c.getId()); row.put("name", c.getName()); row.put("type", c.getType());
            row.put("count", (int) counts.get(key)); row.put("total", totals.get(key));
            out.add(row);
        }
        return out;
    }

    public synchronized Category add(String name, String type) {
        String cleanType = cleanType(type), cleanName = cleanName(name);
        if (find(cleanType, cleanName) != null)
            throw new IllegalArgumentException("A " + cleanType.toLowerCase(Locale.ROOT) + " category named \"" + cleanName + "\" already exists");
        Category c = create(cleanName, cleanType);
        storage.save(categories);
        return c;
    }

    public synchronized Category rename(int id, String newName) {
        Category c = byId(id);
        String cleanName = cleanName(newName);
        Category clash = find(c.getType(), cleanName);
        if (clash != null && clash.getId() != c.getId())
            throw new IllegalArgumentException("A " + c.getType().toLowerCase(Locale.ROOT) + " category named \"" + cleanName + "\" already exists");
        if (cleanName.equals(c.getName())) return c;
        String oldName = c.getName();
        c.setName(cleanName);
        transactions.renameCategory(c.getType(), oldName, cleanName);
        storage.save(categories);
        return c;
    }

    /**
     * Deletes a category. If transactions still use it, they must be moved to another category of the same type
     * (moveToId); otherwise the delete is refused so no transaction is left without a category.
     */
    public synchronized void delete(int id, Integer moveToId) {
        Category c = byId(id);
        int used = 0;
        for (Transaction t : transactions.all())
            if (t.getType().equalsIgnoreCase(c.getType()) && sameName(t.getCategory(), c.getName())) used++;

        if (used > 0) {
            if (moveToId == null)
                throw new IllegalStateException("\"" + c.getName() + "\" is used by " + used + " transaction" + (used == 1 ? "" : "s")
                        + ". Choose another category to move them to.");
            Category target = byId(moveToId);
            if (target.getId() == c.getId()) throw new IllegalArgumentException("Choose a different category to move the transactions to");
            if (!target.getType().equalsIgnoreCase(c.getType()))
                throw new IllegalArgumentException("Transactions can only be moved to a " + c.getType().toLowerCase(Locale.ROOT) + " category");
            transactions.renameCategory(c.getType(), c.getName(), target.getName());
        }
        categories.remove(c);
        storage.save(categories);
    }

    // ---- helpers ----
    private Category create(String name, String type) {
        Category c = new Category(nextId++, name, type);
        categories.add(c);
        return c;
    }

    private Category byId(int id) {
        for (Category c : categories) if (c.getId() == id) return c;
        throw new NoSuchElementException("Category not found: " + id);
    }

    private Category find(String type, String name) {
        if (name == null) return null;
        for (Category c : categories)
            if (c.getType().equalsIgnoreCase(type) && sameName(c.getName(), name)) return c;
        return null;
    }

    /** Names match ignoring case, extra spaces, and "&" vs "and" (so "Food & Dining" == "food and  dining"). */
    private static String normalize(String name) {
        return name.trim().toLowerCase(Locale.ROOT).replace("&", " and ").replaceAll("\\s+", " ").trim();
    }
    private static boolean sameName(String a, String b) { return a != null && b != null && normalize(a).equals(normalize(b)); }

    private static String cleanType(String type) {
        if ("Income".equalsIgnoreCase(type)) return "Income";
        if ("Expense".equalsIgnoreCase(type)) return "Expense";
        throw new IllegalArgumentException("Type must be Income or Expense");
    }

    private static String cleanName(String name) {
        String n = name == null ? "" : name.trim().replaceAll("\\s+", " ");
        if (n.isEmpty()) throw new IllegalArgumentException("Category name is required");
        if (n.length() > MAX_NAME_LENGTH) throw new IllegalArgumentException("Category name must be " + MAX_NAME_LENGTH + " characters or fewer");
        if (n.chars().anyMatch(Character::isISOControl)) throw new IllegalArgumentException("Category name contains invalid characters");
        return n;
    }
}
