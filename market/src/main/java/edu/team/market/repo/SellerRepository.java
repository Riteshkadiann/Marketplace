
package edu.team.market.repo;

import edu.team.market.model.Seller;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.*;

public interface SellerRepository extends ReactiveMongoRepository<Seller, String> {

}
