package com.vendora.payment.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;

/**
 * ============================================================================
 * OPENAPI / SWAGGER CONFIGURATION
 * ============================================================================
 * Configures interactive API documentation accessible via `/swagger-ui.html`.
 *
 * Concepts for Beginners:
 * - OpenAPI 3.0: Standard specification for describing RESTful APIs in JSON/YAML.
 * - Swagger UI: Interactive browser frontend that renders endpoints, request schemas,
 *   and allows direct testing with a "Try it out" button.
 * - JWT Security Scheme: Configures Swagger UI with an "Authorize" modal where developers
 *   can paste Bearer tokens for authenticated API requests.
 * ============================================================================
 */
@Configuration
public class OpenApiConfig {

    /**
     * Creates and registers the custom OpenAPI bean with security schemes and server URLs.
     */
    @Bean
    public OpenAPI paymentServiceOpenAPI() {
        return new OpenAPI()
                // Metadata: Title, Description, and Version for the Payment microservice
                .info(new Info()
                        .title("Vendora Payment Service API")
                        .description("Simulated Transactions and Idempotent Campus Payment Records APIs")
                        .version("1.0.0"))
                // Server endpoints accessible for testing
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("API Gateway (Port 8080)"),
                        new Server().url("http://localhost:8086").description("Direct Payment Service (Port 8086)"),
                        new Server().url("/").description("Current Server (Relative)")
                ))
                // Attach BearerAuth requirement globally to Swagger UI
                .addSecurityItem(new SecurityRequirement().addList("BearerAuth"))
                // Define JWT Bearer HTTP security scheme
                .components(new Components()
                        .addSecuritySchemes("BearerAuth", new SecurityScheme()
                                .name("BearerAuth")
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Enter your JWT token obtained from /api/auth/login")));
    }
}
