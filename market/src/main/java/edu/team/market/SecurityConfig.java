
package edu.team.market;

import org.springframework.context.annotation.*;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.http.HttpMethod;
import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class SecurityConfig {
    @Bean
    MapReactiveUserDetailsService users() {
        var encoder = new BCryptPasswordEncoder();
        return new MapReactiveUserDetailsService(
            User.withUsername("manager").password("{bcrypt}"+encoder.encode(System.getenv().getOrDefault("MARKET_MANAGER_PASSWORD","MarketLab21!"))).roles("MANAGER").build(),
            User.withUsername("viewer").password("{bcrypt}"+encoder.encode(System.getenv().getOrDefault("MARKET_VIEWER_PASSWORD","BrowseLab21!"))).roles("VIEWER").build());
    }
    @Bean
    SecurityWebFilterChain routes(ServerHttpSecurity http) {
        return http.authorizeExchange(auth -> auth
            .pathMatchers(HttpMethod.GET, "/**").authenticated()
            .anyExchange().hasRole("MANAGER"))
            .httpBasic(withDefaults()).build();
    }
}
