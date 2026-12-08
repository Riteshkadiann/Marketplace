
package edu.team.market.web;

import edu.team.market.model.Seller;
import edu.team.market.repo.SellerRepository;
import edu.team.market.service.CatalogService;
import static edu.team.market.service.Rules.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import static org.springframework.http.HttpStatus.*;
import reactor.core.publisher.*;

@RestController
@RequestMapping("/api/sellers")
public class SellerController {
    private final SellerRepository repo;
    private final CatalogService catalog;
    public SellerController(SellerRepository repo, CatalogService catalog) {
        this.repo = repo;
        this.catalog = catalog;
    }
    @GetMapping
    public Flux<Seller> list() {
        return repo.findAll();
    }
    @GetMapping("/{id}")
    public Mono<Seller> get(@PathVariable String id) {
        return required(repo.findById(id), "Seller");
    }
    @PostMapping @ResponseStatus(CREATED)
    public Mono<Seller> create(@Valid @RequestBody Seller input) {
        return catalog.save(repo, null, input);
    }
    @PutMapping("/{id}")
    public Mono<Seller> update(@PathVariable String id, @Valid @RequestBody Seller input) {
        return catalog.save(repo, id, input);
    }
    @DeleteMapping("/{id}") @ResponseStatus(NO_CONTENT)
    public Mono<Void> delete(@PathVariable String id) {
        return catalog.deleteSeller(id);
    }
}
