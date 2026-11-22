package com.vendora.marketplace;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * ============================================================================
 * VENDORA MARKETPLACE SERVICE - SPRING BOOT MAIN ENTRY POINT
 * ============================================================================
 * 
 * ROLE & ARCHITECTURAL OVERVIEW:
 * ----------------------------------------------------------------------------
 * The Marketplace Service powers peer-to-peer campus item commerce within the
 * Vendora microservice ecosystem.
 *
 * KEY RESPONSIBILITIES:
 * 1. Product Listings Catalog:
 *    - Allows student sellers to list textbooks, lab equipment, electronics,
 *      furniture, and accessories with pictures, pricing, and condition grades.
 *    - Provides multi-field keyword search across titles, descriptions, and categories.
 * 2. Purchase Requests:
 *    - Allows student buyers to submit formal purchase requests with desired quantities.
 *    - Manages inventory decrement and status progression (AVAILABLE -> RESERVED -> SOLD).
 * 3. Microservice Service Discovery:
 *    - Registers itself with Netflix Eureka so the API Gateway can dynamically
 *      route traffic to `/api/listings/**`.
 * ============================================================================
 */
@SpringBootApplication
@EnableDiscoveryClient
public class VendoraMarketplaceServiceApplication {

    /**
     * Main method that launches the Spring Boot application and embedded web container.
     *
     * @param args Startup arguments passed via command-line
     */
    public static void main(String[] args) {
        SpringApplication.run(VendoraMarketplaceServiceApplication.class, args);
    }
}
