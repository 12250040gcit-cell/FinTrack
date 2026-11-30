package bt.fintrack.controller;

import java.time.LocalDate;
import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import bt.fintrack.model.Transaction;
import bt.fintrack.service.FinTrackService;

@RestController
@RequestMapping("/api")
public class FinTrackController {
    private final FinTrackService service;
    public FinTrackController(FinTrackService service) { this.service = service; }

    @GetMapping("/transactions") public List<Transaction> all() { return service.all(); }
    @GetMapping("/transactions/search")
    public List<Transaction> search(@RequestParam(defaultValue = "") String q,
            @RequestParam(required = false) LocalDate dateFrom,
            @RequestParam(required = false) LocalDate dateTo,
            @RequestParam(required = false) Double minAmount,
            @RequestParam(required = false) Double maxAmount,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String type) {
        if (dateFrom != null && dateTo != null && dateFrom.isAfter(dateTo)) throw new IllegalArgumentException("Start date must be on or before end date");
        if (minAmount != null && minAmount < 0 || maxAmount != null && maxAmount < 0) throw new IllegalArgumentException("Amount filters cannot be negative");
        if (minAmount != null && maxAmount != null && minAmount > maxAmount) throw new IllegalArgumentException("Minimum amount cannot exceed maximum amount");
        return service.search(q, dateFrom, dateTo, minAmount, maxAmount, category, type);
    }
    @GetMapping("/transactions/sorted") public List<Transaction> sorted(@RequestParam(defaultValue = "date") String by) { return service.sorted(by); }
    @GetMapping("/transactions/{id}") public Transaction find(@PathVariable int id) { return service.findById(id); }
    @PostMapping("/transactions") public ResponseEntity<Transaction> add(@RequestBody Transaction t) { return ResponseEntity.status(HttpStatus.CREATED).body(service.add(t)); }
    @PutMapping("/transactions/{id}") public Transaction update(@PathVariable int id, @RequestBody Transaction t) { return service.update(id, t); }
    @DeleteMapping("/transactions/{id}") public ResponseEntity<Void> delete(@PathVariable int id) { service.delete(id); return ResponseEntity.noContent().build(); }
    @GetMapping("/summary") public Map<String, Object> summary() { return service.summary(); }
    @GetMapping("/categories/top")
    public List<Map<String, Object>> top(@RequestParam(required = false) Integer limit) {
        if (limit != null && limit < 1) throw new IllegalArgumentException("Limit must be at least 1");
        return service.topCategories(limit);
    }
    @GetMapping("/savings/history") public List<Map<String, Object>> savingsHistory() { return service.savingsHistory(); }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> badInput(IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> missing(NoSuchElementException e) { return ResponseEntity.status(404).body(Map.of("error", e.getMessage())); }
}
