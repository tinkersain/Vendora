package com.vendora.marketplace.config;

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
 * OPENAPI & SWAGGER UI DOCUMENTATION CONFIGURATION
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Configures interactive Swagger documentation available at:
 * http://localhost:8083/swagger-ui/index.html or routed through the API Gateway.
 *
 * Configures:
 * 1. API Title, Description, and Version metadata.
 * 2. Gateway vs Direct service server URL endpoints.
 * 3. JWT Bearer token authentication header for Swagger testing.
 * ============================================================================
 */
@Configuration
public class OpenApiConfig {

    /**
     * Builds and registers the custom OpenAPI configuration bean in Spring context.
     *
     * @return OpenAPI configuration object
     */
    @Bean
    public OpenAPI marketplaceServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Vendora Marketplace Service API")
                        .description("Campus Marketplace: Listings and Buyer Purchase Requests APIs")
                        .version("1.0.0"))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("API Gateway (Port 8080)"),
                        new Server().url("http://localhost:8083").description("Direct Marketplace Service (Port 8083)"),
                        new Server().url("/").description("Current Server (Relative)")
                ))
                .addSecurityItem(new SecurityRequirement().addList("BearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("BearerAuth", new SecurityScheme()
                                .name("BearerAuth")
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Enter your JWT token obtained from /api/auth/login")));
    }
}
