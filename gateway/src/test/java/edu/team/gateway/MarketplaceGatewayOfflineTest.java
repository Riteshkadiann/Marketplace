/* Krisha Patel (301475869), Ritesh Kumar (301487763), Nisha Kumari (301502108), Niome Dominic (REPLACE_NIOME_ID) | Submission date: REPLACE_DATE */
package edu.team.gateway;

import java.net.ConnectException;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;

import reactor.core.publisher.Mono;

/** Ritesh Kumar: checks what the gateway tells React when the marketplace service is offline. */
class MarketplaceGatewayOfflineTest {

    /** Builds the gateway with a fake "marketplace" so no real network or Eureka is needed. */
    private WebTestClient gatewayWith(ExchangeFunction fakeMarketplace) {
        WebClient.Builder builder = WebClient.builder().exchangeFunction(fakeMarketplace);
        return WebTestClient.bindToController(new MarketplaceGateway(builder)).build();
    }

    @Test
    void returns503WhenMarketplaceRefusesConnection() {
        ExchangeFunction offline = request -> Mono.error(new WebClientRequestException(
            new ConnectException("Connection refused"), request.method(), request.url(), request.headers()));
        gatewayWith(offline).get().uri("/api/products").exchange()
            .expectStatus().isEqualTo(HttpStatus.SERVICE_UNAVAILABLE)
            .expectBody().jsonPath("$.message").isEqualTo("Marketplace service unavailable");
    }

    @Test
    void returns503WhenEurekaHasNoMarketplaceInstance() {
        // Spring Cloud LoadBalancer answers 503 by itself when no instance of MARKET is registered.
        ExchangeFunction noInstance = request -> Mono.just(ClientResponse.create(HttpStatus.SERVICE_UNAVAILABLE).build());
        gatewayWith(noInstance).get().uri("/api/orders").exchange()
            .expectStatus().isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
    }

    @Test
    void passesResponseThroughWhenMarketplaceIsOnline() {
        ExchangeFunction online = request -> Mono.just(ClientResponse.create(HttpStatus.OK)
            .header(HttpHeaders.CONTENT_TYPE, "application/json").body("[]").build());
        gatewayWith(online).get().uri("/api/sellers").exchange()
            .expectStatus().isOk()
            .expectBody().json("[]");
    }

    @Test
    void passesMarketplaceErrorsThroughUnchanged() {
        ExchangeFunction missing = request -> Mono.just(ClientResponse.create(HttpStatus.NOT_FOUND)
            .header(HttpHeaders.CONTENT_TYPE, "application/json").body("{\"message\":\"Not found\"}").build());
        gatewayWith(missing).get().uri("/api/products/no-such-id").exchange()
            .expectStatus().isNotFound();
    }
}
