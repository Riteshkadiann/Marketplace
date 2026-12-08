/* Krisha Patel (301475869), Ritesh Kumar (301487763), Nisha Kumari (301502108), Niome Dominic (REPLACE_NIOME_ID) | Submission date: REPLACE_DATE */
package edu.team.gateway;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class ClientConfig {
    @Bean @LoadBalanced
    WebClient.Builder serviceClient() {
        return WebClient.builder();
    }
}
