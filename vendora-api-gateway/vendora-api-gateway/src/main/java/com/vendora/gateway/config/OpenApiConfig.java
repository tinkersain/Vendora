package com.vendora.gateway.config;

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
 * =========================================================================================
 * OPENAPI 3 / SWAGGER DOCUMENTATION CONFIGURATION FOR API GATEWAY
 * =========================================================================================
 * 
 * Purpose:
 * Configures the centralized Swagger documentation metadata for the API Gateway.
 * Defines the Bearer JWT security scheme so evaluators and developers can click the
 * "Authorize" button in the Swagger UI and execute authenticated requests directly.
 * 
 * Key Components:
 * - Info: Defines title, version, and descriptive text.
 * - Server: Defines base URLs (http://localhost:8080 and relative root /).
 * - SecurityScheme: Configures standard HTTP Bearer authentication with JWT format.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Builds and registers the OpenAPI specification bean for the API Gateway.
     * 
     * @return Fully configured OpenAPI instance with JWT security definitions.
     */
    @Bean
    public OpenAPI gatewayOpenAPI() {
        return new OpenAPI()
                // 1. API Metadata
                .info(new Info()
                        .title("Vendora Central API Gateway")
                        .description("Centralized API Gateway routing and documentation for Vendora Microservices")
                        .version("1.0.0"))
                // 2. Server endpoints where Swagger can execute test requests
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("API Gateway (Port 8080)"),
                        new Server().url("/").description("Current Server (Relative)")
                ))
                // 3. Global security requirement applying Bearer Authentication to all endpoints
                .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
                // 4. Component definitions configuring the JWT Bearer input dialog in Swagger UI
                .components(new Components().addSecuritySchemes("Bearer Authentication",
                        new SecurityScheme()
                                .name("Bearer Authentication")
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Enter your JWT token obtained from /api/auth/login")));
    }
}
