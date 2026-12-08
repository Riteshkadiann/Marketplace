
package edu.team.market.web;

import org.springframework.security.web.server.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import java.util.Map;

@RestController
public class SessionController {
    @GetMapping("/api/session")
    public Mono<Map<String,String>> session(ServerWebExchange exchange) {
        Mono<CsrfToken> token = exchange.getAttribute(CsrfToken.class.getName());
        return token.map(value -> Map.of("token",value.getToken(),"header",value.getHeaderName()));
    }
}
