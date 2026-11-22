package com.vendora.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.vendora.auth.security.JwtAuthenticationFilter;

/**
 * ============================================================================
 * SPRING SECURITY CONFIGURATION
 * ============================================================================
 * Configures stateless JWT security, password hashing, route permissions,
 * and security filter chain ordering.
 *
 * Concepts for Beginners:
 * - Stateless Session Policy (STATELESS): Spring Security does not create or store
 *   HttpSession objects on the server; every request must authenticate independently via token.
 * - CSRF (Cross-Site Request Forgery): Disabled because REST APIs authenticating via
 *   HTTP Bearer headers are inherently immune to browser cookie-based CSRF attacks.
 * - PasswordEncoder: Registers BCryptPasswordEncoder bean for hashing and verifying passwords.
 * ============================================================================
 */
@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * Injects the custom JwtAuthenticationFilter bean.
     */
    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    /**
     * BCrypt password encoder bean used for verifying user passwords during login.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Configures the HTTP security filter chain: routes, CSRF, sessions, and filters.
     */
    @Bean
    @SuppressWarnings("java:S4502") // CSRF is not applicable for stateless REST API with JWT bearer tokens
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            // 1. Disable CSRF since we use stateless token-based authentication
            .csrf(csrf -> csrf.disable())

            // 2. Configure session management to STATELESS
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // 3. Define endpoint URL authorization rules
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/api/auth/login",
                    "/api/auth/validate",
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/v3/api-docs/**",
                    "/actuator/**"
                ).permitAll() // Public routes accessible without token
                .anyRequest().authenticated() // All other routes require authentication
            )

            // 4. Place JWT authentication filter ahead of the default UsernamePasswordAuthenticationFilter
            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
