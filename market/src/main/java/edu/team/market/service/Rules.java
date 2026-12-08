
package edu.team.market.service;

import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;
import reactor.core.publisher.Mono;

public class Rules {
    public static <T> Mono<T> required(Mono<T> value, String label) {
        return value.switchIfEmpty(Mono.error(new ResponseStatusException(NOT_FOUND, label + " not found")));
    }
    public static ResponseStatusException conflict(String message) {
        return new ResponseStatusException(CONFLICT, message);
    }
    public static boolean matches(String value, String query) {
        return value.toLowerCase(java.util.Locale.ROOT).contains(query.strip().toLowerCase(java.util.Locale.ROOT));
    }
}
