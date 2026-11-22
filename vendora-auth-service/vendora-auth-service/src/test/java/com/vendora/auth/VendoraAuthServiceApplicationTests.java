package com.vendora.auth;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * ============================================================================
 * INTEGRATION TESTS: AUTH SERVICE APPLICATION
 * ============================================================================
 * Verifies Spring ApplicationContext startup and static main() bootstrap logic.
 * ============================================================================
 */
@SpringBootTest
class VendoraAuthServiceApplicationTests {

    /**
     * Verifies that the entire application context and beans load cleanly.
     */
    @Test
    @DisplayName("Application context loads cleanly")
    void contextLoads() {
        // Test succeeds if Spring context boots without errors
    }

    /**
     * Verifies the static main method bootstrapping using static mocking.
     */
    @Test
    @DisplayName("Main method bootstraps SpringApplication cleanly")
    void mainMethodTest() {
        try (MockedStatic<SpringApplication> mocked = Mockito.mockStatic(SpringApplication.class)) {
            mocked.when(() -> SpringApplication.run(VendoraAuthServiceApplication.class, new String[]{})).thenReturn(null);
            VendoraAuthServiceApplication.main(new String[]{});
            mocked.verify(() -> SpringApplication.run(VendoraAuthServiceApplication.class, new String[]{}));
        }
    }
}
