
package edu.team.market.repo;

import edu.team.market.model.Product;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.*;

public interface ProductRepository extends ReactiveMongoRepository<Product, String> {
    Mono<Boolean> existsBySellerId(String sellerId);
}
