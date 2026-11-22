package com.vendora.payment;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * ============================================================================
 * SPRING BOOT INTEGRATION TESTS: PAYMENT SERVICE APPLICATION
 * ============================================================================
 * Verifies that the Spring application context loads successfully without dependency
 * injection failures, and verifies that the main() application entrypoint executes.
 * ============================================================================
 */
@SpringBootTest
class VendoraPaymentServiceApplicationTests {

    /**
     * Verifies that all Spring beans, repositories, services, and configurations load properly.
     */
    @Test
    @DisplayName("Application context loads successfully")
    void contextLoads() {
        // Empty test passes if Spring ApplicationContext initializes cleanly
    }

    /**
     * Verifies the static main() method bootstrapping logic using Mockito static mocking.
     */
    @Test
    @DisplayName("Main method bootstraps SpringApplication cleanly")
    void mainMethodTest() {
        try (MockedStatic<SpringApplication> mocked = Mockito.mockStatic(SpringApplication.class)) {
            mocked.when(() -> SpringApplication.run(VendoraPaymentServiceApplication.class, new String[]{})).thenReturn(null);
            VendoraPaymentServiceApplication.main(new String[]{});
            mocked.verify(() -> SpringApplication.run(VendoraPaymentServiceApplication.class, new String[]{}));
        }
    }
}
