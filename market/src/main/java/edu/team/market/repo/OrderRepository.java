
package edu.team.market.repo;

import edu.team.market.model.Order;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.*;

public interface OrderRepository extends ReactiveMongoRepository<Order, String> {
    Flux<Order> findByCustomerId(String customerId);
    Mono<Boolean> existsByCustomerId(String customerId);
}
