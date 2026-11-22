package com.vendora.user;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * ============================================================================
 * INTEGRATION TESTS: USER SERVICE APPLICATION
 * ============================================================================
 * Verifies Spring Boot application context startup and static main() method execution.
 * ============================================================================
 */
@SpringBootTest
class VendoraUserServiceApplicationTests {

    @Test
    @DisplayName("Application context loads cleanly")
    void contextLoads() {
        // Passes if Spring context initializes cleanly
    }

    @Test
    @DisplayName("Main method bootstraps SpringApplication cleanly")
    void mainMethodTest() {
        try (MockedStatic<SpringApplication> mocked = Mockito.mockStatic(SpringApplication.class)) {
            mocked.when(() -> SpringApplication.run(VendoraUserServiceApplication.class, new String[]{})).thenReturn(null);
            VendoraUserServiceApplication.main(new String[]{});
            mocked.verify(() -> SpringApplication.run(VendoraUserServiceApplication.class, new String[]{}));
        }
    }
}
