
package edu.team.market.service;

import edu.team.market.model.*;
import edu.team.market.repo.*;
import org.springframework.stereotype.Service;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;
import static edu.team.market.service.Rules.*;

@Service
public class CatalogService {
    private final SellerRepository sellers;
    private final ProductRepository products;
    private final CustomerRepository customers;
    private final OrderRepository orders;

    public CatalogService(SellerRepository sellers, ProductRepository products, CustomerRepository customers, OrderRepository orders) {
        this.sellers = sellers;
        this.products = products;
        this.customers = customers;
        this.orders = orders;
    }

    public <T extends Entry> Mono<T> save(ReactiveMongoRepository<T,String> repo, String id, T input) {
        input.id = id;
        Mono<T> prepared = id == null ? Mono.just(input) : required(repo.findById(id), "Record")
            .map(old -> { input.version = old.version; return input; });
        return prepared.flatMap(record -> {
            if (record instanceof Product p) {
                if (!"Discontinued".equals(p.status)) p.status = p.quantity == 0 ? "Out of Stock" : "Available";
                return required(sellers.findById(p.sellerId), "Seller").then(repo.save(record));
            }
            return repo.save(record);
        });
    }

    public Mono<Void> deleteSeller(String id) {
        return products.existsBySellerId(id).flatMap(used -> used
            ? Mono.error(conflict("Remove this seller's products first")) : remove(sellers,id));
    }

    public Mono<Void> deleteCustomer(String id) {
        return orders.existsByCustomerId(id).flatMap(used -> used
            ? Mono.error(conflict("Customer has an order history")) : remove(customers,id));
    }

    public Mono<Void> deleteProduct(String id) {
        return orders.findAll().filter(o -> !o.status.equals("Delivered") && !o.status.equals("Cancelled"))
            .any(o -> o.items.stream().anyMatch(line -> line.productId().equals(id)))
            .flatMap(used -> used ? Mono.error(conflict("Product is in an open order")) : remove(products,id));
    }

    private <T extends Entry> Mono<Void> remove(ReactiveMongoRepository<T,String> repo, String id) {
        return required(repo.findById(id), "Record").flatMap(repo::delete);
    }
}
