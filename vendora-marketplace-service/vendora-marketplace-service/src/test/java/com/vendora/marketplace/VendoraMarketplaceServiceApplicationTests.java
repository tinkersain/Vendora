package com.vendora.marketplace;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * VendoraMarketplaceServiceApplicationTests
 * -------------------------------------------------------------
 * Integration and sanity test suite for the Marketplace Microservice.
 * Verifies that the Spring application context loads without issues
 * and tests the main method entry point.
 */
@SpringBootTest
class VendoraMarketplaceServiceApplicationTests {

    /**
     * Verifies that the Spring IoC context bootstraps and initializes all beans successfully.
     */
    @Test
    @DisplayName("Verify Spring application context loads successfully")
    void contextLoads() {
        // If the Spring Boot context fails to configure or any essential bean fails,
        // this test method will fail automatically.
    }

    /**
     * Verifies that the main() static method starts the Spring application via SpringApplication.run().
     */
    @Test
    @DisplayName("Verify main() method delegates execution to SpringApplication.run")
    void mainMethodTest() {
        // Mock static method calls to SpringApplication.run() to prevent spinning up an extra live server
        try (MockedStatic<SpringApplication> mocked = Mockito.mockStatic(SpringApplication.class)) {
            mocked.when(() -> SpringApplication.run(VendoraMarketplaceServiceApplication.class, new String[]{})).thenReturn(null);
            
            // Invoke main method
            VendoraMarketplaceServiceApplication.main(new String[]{});
            
            // Verify that SpringApplication.run was invoked with expected arguments
            mocked.verify(() -> SpringApplication.run(VendoraMarketplaceServiceApplication.class, new String[]{}));
        }
    }
}
