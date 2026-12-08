
package edu.team.market.service;

import edu.team.market.model.*;
import edu.team.market.repo.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static edu.team.market.service.Rules.*;
import reactor.core.publisher.*;

@Service
public class OrderService {
    private final ProductRepository products;
    private final CustomerRepository customers;
    private final OrderRepository orders;

    public OrderService(ProductRepository products, CustomerRepository customers, OrderRepository orders) {
        this.products = products;
        this.customers = customers;
        this.orders = orders;
    }

    @Transactional
    public Mono<Order> place(Checkout input) {
        return required(customers.findById(input.customerId()), "Customer")
            .thenMany(Flux.fromIterable(input.items()))
            .concatMap(this::reserve)
            .collectList().flatMap(lines -> {
                Order order = new Order();
                order.customerId = input.customerId();
                order.shippingAddress = input.shippingAddress().strip();
                order.orderDate = Instant.now();
                order.items = lines;
                order.total = total(lines);
                order.status = "Placed";
                return orders.save(order);
            });
    }

    // Process one line at a time in the same transaction. Any failure rolls back every line.
    private Mono<Order.Line> reserve(Checkout.Item item) {
        return required(products.findById(item.productId()), "Product").flatMap(p -> {
            if (!"Available".equals(p.status) || p.quantity < item.quantity())
                return Mono.error(conflict("Insufficient stock or unavailable product: " + p.name));
            p.quantity -= item.quantity();
            if (p.quantity == 0) p.status = "Out of Stock";
            return products.save(p).map(saved -> new Order.Line(saved.id, saved.name, item.quantity(), saved.price));
        });
    }

    public static BigDecimal total(List<Order.Line> lines) {
        return lines.stream().map(line -> line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static boolean allowed(String current, String next) {
        return switch (current) {
            case "Placed" -> next.equals("Processing") || next.equals("Cancelled");
            case "Processing" -> next.equals("Shipped") || next.equals("Cancelled");
            case "Shipped" -> next.equals("Delivered");
            default -> false;
        };
    }

    @Transactional
    public Mono<Order> update(String id, String address, String next) {
        return required(orders.findById(id), "Order").flatMap(order -> {
            if (address == null && next == null)
                return Mono.error(new ResponseStatusException(BAD_REQUEST, "Supply a status or shipping address"));
            if (address != null) {
                if (address.isBlank()) return Mono.error(new ResponseStatusException(BAD_REQUEST, "Address is required"));
                if (!order.status.equals("Placed")) return Mono.error(conflict("Address can change only while Placed"));
                order.shippingAddress = address.strip();
            }
            if (next == null || next.equals(order.status)) return orders.save(order);
            if (!allowed(order.status, next)) return Mono.error(conflict("Invalid order status change"));
            order.status = next;
            Mono<Void> restock = next.equals("Cancelled") ? Flux.fromIterable(order.items)
                .concatMap(line -> required(products.findById(line.productId()), "Product").flatMap(p -> {
                    p.quantity = Math.addExact(p.quantity, line.quantity());
                    if (p.status.equals("Out of Stock")) p.status = "Available";
                    return products.save(p);
                })).then() : Mono.empty();
            return restock.then(orders.save(order));
        });
    }

    @Transactional
    public Mono<Void> delete(String id) {
        return required(orders.findById(id), "Order").flatMap(order -> {
            if (!order.status.equals("Cancelled")) return Mono.error(conflict("Cancel the order before deleting it"));
            return orders.delete(order);
        });
    }
}
