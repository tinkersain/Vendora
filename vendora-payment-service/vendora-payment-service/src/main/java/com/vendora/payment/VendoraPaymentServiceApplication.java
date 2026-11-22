package com.vendora.payment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * =========================================================================================
 * VENDORA PAYMENT MICROSERVICE APPLICATION
 * =========================================================================================
 * 
 * Purpose and Architectural Role:
 * --------------------------------
 * This class is the bootstrap entry point for the Vendora Payment Service, running on port 8086.
 * It manages financial transactions, simulated payments (UPI, CARD, NET_BANKING, WALLET, CASH),
 * idempotency protection, state machine lifecycles, and buyer/seller transaction ledgers.
 * 
 * Key Responsibilities:
 * 1. Transaction Management: Creates unique transaction references (VEN-<UUID>) for every charge.
 * 2. Idempotency Guard: Uses Idempotency-Key headers to prevent accidental duplicate charges.
 * 3. Finite State Machine: Strictly validates state transitions (PENDING -> SUCCESS/FAILED, SUCCESS -> REFUNDED).
 * 4. Multi-Domain References: Settles transactions for Marketplace listings (LISTING), Scrap recycling (SCRAP),
 *    or general campus fees (GENERAL) without tight database coupling.
 * 5. Database Persistence: Exclusively manages the 'payments' table inside vendora_db on MySQL port 3306.
 * 6. Service Discovery: Automatically registers with Eureka Server at http://localhost:8761.
 * 
 * Annotations:
 * - @SpringBootApplication: Activates Spring Boot auto-configuration, component scanning, and property loading.
 */
@SpringBootApplication
public class VendoraPaymentServiceApplication {

    /**
     * Main method acting as the entry point for starting the Payment microservice.
     * 
     * @param args Command-line arguments passed at runtime.
     */
    public static void main(String[] args) {
        // Starts the Spring application context and embedded Tomcat server on port 8086.
        SpringApplication.run(VendoraPaymentServiceApplication.class, args);
    }
}
