
package edu.team.market.web;

import edu.team.market.model.Product;
import edu.team.market.repo.ProductRepository;
import edu.team.market.service.CatalogService;
import static edu.team.market.service.Rules.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import static org.springframework.http.HttpStatus.*;
import reactor.core.publisher.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductRepository repo;
    private final CatalogService catalog;
    public ProductController(ProductRepository repo, CatalogService catalog) {
        this.repo = repo;
        this.catalog = catalog;
    }
    @GetMapping
    public Flux<Product> list(@RequestParam(defaultValue="") String name, @RequestParam(defaultValue="") String category, @RequestParam(defaultValue="") String sellerId) {
        return repo.findAll()
            .filter(p -> matches(p.name, name) && matches(p.category, category))
            .filter(p -> sellerId.isBlank() || p.sellerId.equals(sellerId));
    }
    @GetMapping("/{id}")
    public Mono<Product> get(@PathVariable String id) {
        return required(repo.findById(id), "Product");
    }
    @PostMapping @ResponseStatus(CREATED)
    public Mono<Product> create(@Valid @RequestBody Product input) {
        return catalog.save(repo, null, input);
    }
    @PutMapping("/{id}")
    public Mono<Product> update(@PathVariable String id, @Valid @RequestBody Product input) {
        return catalog.save(repo, id, input);
    }
    @DeleteMapping("/{id}") @ResponseStatus(NO_CONTENT)
    public Mono<Void> delete(@PathVariable String id) {
        return catalog.deleteProduct(id);
    }
}
