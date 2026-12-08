
package edu.team.market.web;

import edu.team.market.model.Customer;
import edu.team.market.repo.CustomerRepository;
import edu.team.market.service.CatalogService;
import static edu.team.market.service.Rules.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import static org.springframework.http.HttpStatus.*;
import reactor.core.publisher.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final CustomerRepository repo;
    private final CatalogService catalog;
    public CustomerController(CustomerRepository repo, CatalogService catalog) {
        this.repo = repo;
        this.catalog = catalog;
    }
    @GetMapping
    public Flux<Customer> list() {
        return repo.findAll();
    }
    @GetMapping("/{id}")
    public Mono<Customer> get(@PathVariable String id) {
        return required(repo.findById(id), "Customer");
    }
    @PostMapping @ResponseStatus(CREATED)
    public Mono<Customer> create(@Valid @RequestBody Customer input) {
        return catalog.save(repo, null, input);
    }
    @PutMapping("/{id}")
    public Mono<Customer> update(@PathVariable String id, @Valid @RequestBody Customer input) {
        return catalog.save(repo, id, input);
    }
    @DeleteMapping("/{id}") @ResponseStatus(NO_CONTENT)
    public Mono<Void> delete(@PathVariable String id) {
        return catalog.deleteCustomer(id);
    }
}
