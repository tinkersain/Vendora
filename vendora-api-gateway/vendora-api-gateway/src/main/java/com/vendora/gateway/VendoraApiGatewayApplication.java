package com.vendora.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * =========================================================================================
 * VENDORA CENTRAL API GATEWAY APPLICATION
 * =========================================================================================
 * 
 * Purpose and Architectural Role:
 * --------------------------------
 * This class is the bootstrap entry point for the Vendora API Gateway, running on port 8080.
 * Built on Spring Cloud Gateway and Spring WebFlux (Project Reactor), it acts as the single
 * perimeter reverse proxy, edge load balancer, and security gatekeeper for all external clients.
 * 
 * Key Responsibilities:
 * 1. Perimeter Routing: Routes incoming client paths (/api/users/**, /api/auth/**, /api/marketplace/**,
 *    /api/scrap/**, /api/payments/**, /api/helpdesk/**) to downstream microservices using Eureka service discovery (lb://).
 * 2. Edge Authentication: Validates HMAC-SHA256 JWT tokens on every protected request via JwtAuthenticationFilter.
 * 3. Identity Header Propagation: Decodes validated JWT claims and securely injects trusted headers
 *    (X-User-Id, X-User-Email, X-User-Role) for downstream microservices while stripping client-supplied headers.
 * 4. Centralized Swagger Aggregation: Aggregates OpenAPI v3 documentation endpoints from all microservices into
 *    a single unified portal accessible at http://localhost:8080/swagger-ui.html.
 * 5. Global CORS Management: Applies centralized Cross-Origin Resource Sharing policies for frontend apps.
 * 
 * Annotations:
 * - @SpringBootApplication: Configures Spring Boot component scanning, auto-configuration, and property loading.
 */
@SpringBootApplication
public class VendoraApiGatewayApplication {

    /**
     * Main method acting as the entry point for starting the reactive Netty-based Gateway server.
     * 
     * @param args Command-line arguments passed at runtime.
     */
    public static void main(String[] args) {
        // Starts the Spring WebFlux application context and boots the Netty HTTP web server on port 8080.
        SpringApplication.run(VendoraApiGatewayApplication.class, args);
    }
}
