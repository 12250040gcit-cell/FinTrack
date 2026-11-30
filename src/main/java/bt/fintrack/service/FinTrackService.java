package bt.fintrack.service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import org.springframework.stereotype.Service;
import bt.fintrack.ds.*;
import bt.fintrack.model.Transaction;
import bt.fintrack.storage.CsvStorage;

@Service
public class FinTrackService {
    private final CsvStorage storage;
    private final MyLinkedList list = new MyLinkedList();
    private int nextId = 1;

    public FinTrackService(CsvStorage storage) {
        this.storage = storage;
        for (Transaction t : storage.load()) {
            list.add(t);
            nextId = Math.max(nextId, t.getId() + 1);
        }
    }

    public synchronized List<Transaction> all() { return list.toList(); }

    public synchronized Transaction findById(int id) {
        List<Transaction> sorted = new ArrayList<>(list.toList());
        sorted.sort(Comparator.comparingInt(Transaction::getId));
        int index = TransactionAlgorithms.binarySearchId(sorted, id);
        if (index < 0) throw new NoSuchElementException("Transaction not found: " + id);
        return sorted.get(index);
    }

    public synchronized Transaction add(Transaction t) {
        validate(t);
        t.setId(nextId++);
        list.add(t);
        persist();
        return t;
    }

    public synchronized Transaction update(int id, Transaction t) {
        validate(t);
        if (list.findById(id) == null) throw new NoSuchElementException("Transaction not found: " + id);
        list.removeById(id);
        t.setId(id);
        list.add(t);
        persist();
        return t;
    }

    public synchronized void delete(int id) {
        if (!list.removeById(id)) throw new NoSuchElementException("Transaction not found: " + id);
        persist();
    }

    private void validate(Transaction t) {
        if (t == null) throw new IllegalArgumentException("Transaction body is required");
        if (t.getTitle() == null || t.getTitle().isBlank()) throw new IllegalArgumentException("Description is required");
        if (t.getCategory() == null || t.getCategory().isBlank()) throw new IllegalArgumentException("Category is required");
        if (t.getDate() == null) t.setDate(LocalDate.now());
        if (!"Income".equalsIgnoreCase(t.getType()) && !"Expense".equalsIgnoreCase(t.getType()))
            throw new IllegalArgumentException("Type must be Income or Expense");
        t.setType(Character.toUpperCase(t.getType().charAt(0)) + t.getType().substring(1).toLowerCase(Locale.ROOT));
        if (!Double.isFinite(t.getAmount()) || t.getAmount() <= 0) throw new IllegalArgumentException("Amount must be greater than zero");
        t.setTitle(t.getTitle().trim());
        t.setCategory(t.getCategory().trim());
    }

    private void persist() { storage.save(list.toList()); }

    public synchronized Map<String, Object> summary() {
        double in = 0, out = 0;
        for (Transaction t : list.toList()) {
            if ("Income".equals(t.getType())) in += t.getAmount(); else out += t.getAmount();
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("income", in); m.put("expenses", out); m.put("balance", in - out);
        m.put("savingsRate", in == 0 ? 0 : (in - out) / in * 100);
        m.put("transactionCount", list.size());
        return m;
    }

    public synchronized List<Map<String, Object>> topCategories() { return topCategories(null); }

    /** Expense categories ranked highest-first. {@code limit} keeps only the top N (null = all). */
    public synchronized List<Map<String, Object>> topCategories(Integer limit) {
        CategoryHashTable table = new CategoryHashTable();
        double totalExpenses = 0;
        for (Transaction t : list.toList()) {
            if ("Expense".equals(t.getType())) { table.add(t.getCategory(), t.getAmount()); totalExpenses += t.getAmount(); }
        }
        MaxHeap heap = new MaxHeap();
        for (String k : table.keys()) heap.add(k, table.get(k));
        List<Map<String, Object>> out = new ArrayList<>();
        while (!heap.isEmpty() && (limit == null || out.size() < limit)) {
            MaxHeap.Item x = heap.removeMax();
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("category", x.category); row.put("amount", x.amount);
            row.put("share", totalExpenses == 0 ? 0 : x.amount / totalExpenses * 100);
            out.add(row);
        }
        return out;
    }

    /** Used when a category is renamed: moves every matching transaction to the new name. */
    public synchronized int renameCategory(String type, String from, String to) {
        int changed = 0;
        for (Transaction t : list.toList()) {
            if (t.getType().equalsIgnoreCase(type) && t.getCategory().equalsIgnoreCase(from.trim())) { t.setCategory(to); changed++; }
        }
        if (changed > 0) persist();
        return changed;
    }

    public synchronized List<Transaction> search(String q, LocalDate dateFrom, LocalDate dateTo,
            Double minAmount, Double maxAmount, String category, String type) {
        String query = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        List<Transaction> out = new ArrayList<>();
        for (Transaction t : list.toList()) {
            if (!query.isEmpty() && !t.getTitle().toLowerCase(Locale.ROOT).contains(query)
                    && !t.getCategory().toLowerCase(Locale.ROOT).contains(query)
                    && !t.getType().toLowerCase(Locale.ROOT).contains(query)) continue;
            if (dateFrom != null && t.getDate().isBefore(dateFrom)) continue;
            if (dateTo != null && t.getDate().isAfter(dateTo)) continue;
            if (minAmount != null && t.getAmount() < minAmount) continue;
            if (maxAmount != null && t.getAmount() > maxAmount) continue;
            if (category != null && !category.isBlank() && !t.getCategory().equalsIgnoreCase(category.trim())) continue;
            if (type != null && !type.isBlank() && !t.getType().equalsIgnoreCase(type.trim())) continue;
            out.add(t);
        }
        return out;
    }

    public synchronized List<Transaction> sorted(String by) {
        List<Transaction> out = list.toList();
        String key = by == null ? "date" : by.toLowerCase(Locale.ROOT);
        switch (key) {
            case "date": return TransactionAlgorithms.mergeSortByDate(out);
            case "amount": TransactionAlgorithms.quickSortByAmount(out, 0, out.size() - 1); break;
            case "category": out.sort(Comparator.comparing(Transaction::getCategory, String.CASE_INSENSITIVE_ORDER)); break;
            case "title": case "description": out.sort(Comparator.comparing(Transaction::getTitle, String.CASE_INSENSITIVE_ORDER)); break;
            case "type": out.sort(Comparator.comparing(Transaction::getType, String.CASE_INSENSITIVE_ORDER)); break;
            case "id": out.sort(Comparator.comparingInt(Transaction::getId)); break;
            default: throw new IllegalArgumentException("Sort field must be date, amount, category, title, type, or id");
        }
        return out;
    }

    /** Monthly income, expenses and net savings; sorted chronologically. */
    public synchronized List<Map<String, Object>> savingsHistory() {
        Map<YearMonth, double[]> totals = new TreeMap<>();
        for (Transaction t : list.toList()) {
            YearMonth month = YearMonth.from(t.getDate());
            double[] values = totals.computeIfAbsent(month, ignored -> new double[2]);
            if ("Income".equals(t.getType())) values[0] += t.getAmount(); else values[1] += t.getAmount();
        }
        List<Map<String, Object>> result = new ArrayList<>();
        double cumulative = 0;
        for (Map.Entry<YearMonth, double[]> entry : totals.entrySet()) {
            double income = entry.getValue()[0], expenses = entry.getValue()[1], savings = income - expenses;
            cumulative += savings;
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("month", entry.getKey().toString()); row.put("income", income);
            row.put("expenses", expenses); row.put("savings", savings); row.put("cumulativeSavings", cumulative);
            result.add(row);
        }
        return result;
    }
}
