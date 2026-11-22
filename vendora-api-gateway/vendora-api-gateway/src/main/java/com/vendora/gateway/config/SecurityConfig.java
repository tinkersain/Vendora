package com.vendora.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * =========================================================================================
 * REACTIVE SPRING SECURITY CONFIGURATION FOR API GATEWAY
 * =========================================================================================
 * 
 * Purpose:
 * Configures the reactive Spring Security WebFilter chain for Spring Cloud Gateway (WebFlux).
 * 
 * Architectural Design:
 * - CSRF is disabled because Vendora APIs are stateless REST endpoints using Bearer JWT tokens,
 *   making CSRF attacks inapplicable (no session cookies used for state).
 * - Underlying route authorization is delegated to our custom JwtAuthenticationFilter (GlobalFilter)
 *   so that request parsing, public endpoint whitelisting, anti-spoofing header manipulation,
 *   and custom JSON 401 ErrorResponses can be controlled in a single unified filter.
 * 
 * Annotations:
 * - @Configuration: Registers this class as a Spring configuration bean provider.
 * - @EnableWebFluxSecurity: Activates reactive Spring Security for WebFlux environments.
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    /**
     * Builds the reactive SecurityWebFilterChain.
     * 
     * @param http ServerHttpSecurity builder provided by Spring Security WebFlux.
     * @return Configured SecurityWebFilterChain instance.
     */
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                // Disable Cross-Site Request Forgery (CSRF) protection since APIs use stateless JWT headers
                .csrf(csrf -> csrf.disable())

                // Allow all exchanges through the base security chain; our custom GlobalFilter
                // (JwtAuthenticationFilter) enforces token validation and fine-grained endpoint guards
                .authorizeExchange(exchange -> exchange
                        .anyExchange().permitAll()
                )

                // Build and return the immutable reactive security filter chain
                .build();
    }
}
