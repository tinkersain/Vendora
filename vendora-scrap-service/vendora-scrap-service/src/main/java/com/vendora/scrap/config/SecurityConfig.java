package com.vendora.scrap.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * ============================================================================
 * SPRING SECURITY FILTER CHAIN CONFIGURATION
 * ============================================================================
 * 
 * ROLE & ARCHITECTURAL PATTERN:
 * ----------------------------------------------------------------------------
 * In the Vendora microservice architecture, the API Gateway performs upstream
 * edge JWT validation and injects trusted user context headers (`X-User-Id`,
 * `X-User-Role`, `X-User-Email`) into downstream requests.
 *
 * For downstream microservices:
 * 1. CSRF is disabled because requests are stateless REST API calls.
 * 2. Session creation is set to STATELESS (no HTTP session cookies maintained).
 * 3. All internal requests are permitted at the transport layer, with business
 *    authorization checks performed in controllers/services using injected headers.
 * ============================================================================
 */
@Configuration
public class SecurityConfig {

    /**
     * Builds and registers the Spring Security filter chain bean.
     *
     * @param http Spring Security HttpSecurity configuration object
     * @return Configured SecurityFilterChain instance
     * @throws Exception If configuration encounters an error
     */
    @Bean
    @SuppressWarnings("java:S4502") // CSRF is disabled for stateless microservice communication
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .anyRequest().permitAll()
            );

        return http.build();
    }
}
