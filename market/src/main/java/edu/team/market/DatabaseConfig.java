
package edu.team.market;

import org.springframework.context.annotation.*;
import org.springframework.data.mongodb.*;

@Configuration
public class DatabaseConfig {
    @Bean
    ReactiveMongoTransactionManager transactions(ReactiveMongoDatabaseFactory factory) {
        return new ReactiveMongoTransactionManager(factory);
    }
}
