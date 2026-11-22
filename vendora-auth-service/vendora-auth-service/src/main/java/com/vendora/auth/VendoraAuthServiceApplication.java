package com.vendora.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * ============================================================================
 * VENDORA AUTH SERVICE APPLICATION ENTRY POINT
 * ============================================================================
 * The central microservice responsible for authenticating users, generating
 * signed JSON Web Tokens (JWT), validating credentials against the User Service,
 * and performing token cryptographic verification across the campus ecosystem.
 *
 * Concepts for Beginners:
 * - @SpringBootApplication: Meta-annotation combining @Configuration,
 *   @EnableAutoConfiguration, and @ComponentScan. Boots up the embedded Tomcat server.
 * - @EnableFeignClients: Activates Spring Cloud OpenFeign scanning to enable declarative
 *   HTTP clients (e.g. UserServiceClient) for inter-service microservice communication.
 * ============================================================================
 */
@SpringBootApplication
@EnableFeignClients
public class VendoraAuthServiceApplication {

    /**
     * Standard Java main method that initiates Spring Boot's bootstrap sequence.
     *
     * @param args Command-line arguments passed at startup
     */
    public static void main(String[] args) {
        SpringApplication.run(VendoraAuthServiceApplication.class, args);
    }
}
