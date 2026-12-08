
package edu.team.market.repo;

import edu.team.market.model.Customer;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.*;

public interface CustomerRepository extends ReactiveMongoRepository<Customer, String> {

}
