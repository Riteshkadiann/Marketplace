
package edu.team.market.web;

import edu.team.market.model.*;
import edu.team.market.repo.OrderRepository;
import edu.team.market.service.OrderService;
import static edu.team.market.service.Rules.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import static org.springframework.http.HttpStatus.*;
import reactor.core.publisher.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    public record Change(String shippingAddress, String status) {}
    private final OrderRepository orders;
    private final OrderService service;
    public OrderController(OrderRepository orders, OrderService service) {
        this.orders = orders;
        this.service = service;
    }
    @GetMapping
    public Flux<Order> list(@RequestParam(defaultValue="") String customerId) {
        return customerId.isEmpty() ? orders.findAll() : orders.findByCustomerId(customerId);
    }
    @GetMapping("/{id}")
    public Mono<Order> get(@PathVariable String id) {
        return required(orders.findById(id), "Order");
    }
    @PostMapping @ResponseStatus(CREATED)
    public Mono<Order> place(@Valid @RequestBody Checkout input) {
        return service.place(input);
    }
    @PutMapping("/{id}")
    public Mono<Order> update(@PathVariable String id, @RequestBody Change change) {
        return service.update(id, change.shippingAddress(), change.status());
    }
    @DeleteMapping("/{id}") @ResponseStatus(NO_CONTENT)
    public Mono<Void> delete(@PathVariable String id) {
        return service.delete(id);
    }
}
