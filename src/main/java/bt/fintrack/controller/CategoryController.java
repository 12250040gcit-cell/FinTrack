package bt.fintrack.controller;

import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import bt.fintrack.model.Category;
import bt.fintrack.service.CategoryService;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    public record CategoryRequest(String name, String type) {}

    private final CategoryService service;
    public CategoryController(CategoryService service) { this.service = service; }

    @GetMapping
    public List<Map<String, Object>> list(@RequestParam(required = false) String type) { return service.list(type); }

    @PostMapping
    public ResponseEntity<Category> add(@RequestBody CategoryRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.add(r.name(), r.type()));
    }

    @PutMapping("/{id}")
    public Category rename(@PathVariable int id, @RequestBody CategoryRequest r) { return service.rename(id, r.name()); }

    /** Delete a category. If transactions use it, pass ?moveTo=<other category id> to reassign them first. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id, @RequestParam(required = false) Integer moveTo) {
        service.delete(id, moveTo);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> inUse(IllegalStateException e) { return ResponseEntity.status(409).body(Map.of("error", e.getMessage())); }
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> badInput(IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> missing(NoSuchElementException e) { return ResponseEntity.status(404).body(Map.of("error", e.getMessage())); }
}
