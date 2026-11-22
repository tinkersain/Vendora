package com.vendora.eureka;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * =========================================================================================
 * VENDORA EUREKA SERVER APPLICATION TESTS
 * =========================================================================================
 * 
 * Purpose:
 * Verifies that the Eureka Server Spring application context loads properly and tests the
 * main method execution in isolation using Mockito's mockStatic feature.
 */
@SpringBootTest
class VendoraEurekaServerApplicationTests {

    /**
     * Verifies that the Spring Boot ApplicationContext can start up and initialize
     * all required beans (Eureka Server configuration, registry controllers) without errors.
     */
    @Test
    @DisplayName("Verify Eureka Server context loads successfully")
    void contextLoads() {
        // Test passes if the application context starts up without throwing any exception.
    }

    /**
     * Verifies that invoking the main() entry point triggers SpringApplication.run()
     * with the correct class and argument parameters.
     */
    @Test
    @DisplayName("Verify main method invokes SpringApplication.run")
    void mainMethodTest() {
        // Use Mockito to mock static method SpringApplication.run to avoid booting a duplicate server
        try (MockedStatic<SpringApplication> mocked = Mockito.mockStatic(SpringApplication.class)) {
            mocked.when(() -> SpringApplication.run(VendoraEurekaServerApplication.class, new String[]{})).thenReturn(null);
            
            // Execute the main method
            VendoraEurekaServerApplication.main(new String[]{});
            
            // Verify that SpringApplication.run was called exactly once with expected arguments
            mocked.verify(() -> SpringApplication.run(VendoraEurekaServerApplication.class, new String[]{}));
        }
    }
}
