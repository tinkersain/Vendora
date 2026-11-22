package com.vendora.auth.config;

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
 * Configures interactive Swagger API documentation for the Auth Service.
 * Accessible at `/swagger-ui.html`.
 *
 * Concepts for Beginners:
 * - OpenAPI 3.0: Standard specification for describing RESTful APIs in JSON/YAML.
 * - Swagger UI: Interactive browser frontend that renders endpoints, request schemas,
 *   and allows direct testing with a "Try it out" button.
 * - Security Scheme: Adds "BearerAuth" dialog in Swagger UI so developers can test
 *   authenticated APIs using a JWT token.
 * ============================================================================
 */
@Configuration
public class OpenApiConfig {

    /**
     * Creates and registers the custom OpenAPI bean with security schemes and server URLs.
     */
    @Bean
    public OpenAPI authServiceOpenAPI() {
        return new OpenAPI()
                // Metadata: Title, Description, and Version for the Auth microservice
                .info(new Info()
                        .title("Vendora Auth Service API")
                        .description("Authentication and Token Validation APIs for Vendora Ecosystem")
                        .version("1.0.0"))
                // Server endpoints accessible for testing
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("API Gateway (Port 8080)"),
                        new Server().url("http://localhost:8082").description("Direct Auth Service (Port 8082)"),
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
