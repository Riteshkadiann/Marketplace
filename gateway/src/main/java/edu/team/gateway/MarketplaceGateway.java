/* Krisha Patel (301475869), Ritesh Kumar (301487763), Nisha Kumari (301502108), Niome Dominic (REPLACE_NIOME_ID) | Submission date: REPLACE_DATE */
package edu.team.gateway;

import java.net.URI;
import java.time.Duration;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;

import reactor.core.publisher.Mono;

@RestController
public class MarketplaceGateway {
    private final WebClient market;
    public MarketplaceGateway(WebClient.Builder builder) {
        market = builder.build();
    }

    @RequestMapping(value={"/api/{resource:sellers|products|customers|orders|session}",
        "/api/{resource:sellers|products|customers|orders}/{id}"},
        method={RequestMethod.GET,RequestMethod.POST,RequestMethod.PUT,RequestMethod.DELETE})
    public Mono<ResponseEntity<byte[]>> forward(ServerHttpRequest incoming, @RequestBody(required=false) byte[] body) {
        URI uri = incoming.getURI();
        String query = uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery();
        var request = market.method(incoming.getMethod()).uri(URI.create("http://market" + uri.getRawPath() + query))
            .headers(headers -> copy(incoming.getHeaders(),headers,List.of("Authorization","Cookie","X-CSRF-TOKEN","Content-Type","Accept")));
        var outgoing = body == null ? request : request.bodyValue(body);
        return outgoing.exchangeToMono(response -> response.bodyToMono(byte[].class).defaultIfEmpty(new byte[0]).map(bytes -> {
            HttpHeaders headers = new HttpHeaders();
            copy(response.headers().asHttpHeaders(),headers,List.of("Content-Type","Set-Cookie","WWW-Authenticate","Cache-Control"));
            return new ResponseEntity<>(bytes,headers,response.statusCode());
        })).timeout(Duration.ofSeconds(10)).onErrorResume(WebClientRequestException.class, ex -> unavailable())
            .onErrorResume(java.util.concurrent.TimeoutException.class, ex -> unavailable());
    }
    private static void copy(HttpHeaders source, HttpHeaders target, List<String> names) {
        names.forEach(name -> { if (source.containsKey(name)) target.put(name,source.get(name)); });
    }
    private Mono<ResponseEntity<byte[]>> unavailable() {
        return Mono.just(ResponseEntity.status(503).contentType(MediaType.APPLICATION_JSON)
            .body("{\"message\":\"Marketplace service unavailable\"}".getBytes(java.nio.charset.StandardCharsets.UTF_8)));
    }
}
