package com.vendora.gateway;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * =========================================================================================
 * VENDORA CENTRAL API GATEWAY APPLICATION TESTS
 * =========================================================================================
 * 
 * Purpose:
 * Validates that the reactive Spring Cloud Gateway application context boots correctly,
 * all route definitions are parsed, and the main entry point method executes properly.
 */
@SpringBootTest
class VendoraApiGatewayApplicationTests {

    /**
     * Verifies that the reactive Spring Boot application context loads cleanly without exceptions.
     */
    @Test
    @DisplayName("Verify API Gateway application context loads successfully")
    void contextLoads() {
        // Test passes if the application context initializes without error
    }

    /**
     * Verifies that the main() method delegates to SpringApplication.run().
     */
    @Test
    @DisplayName("Verify main method invokes SpringApplication.run")
    void mainMethodTest() {
        try (MockedStatic<SpringApplication> mocked = Mockito.mockStatic(SpringApplication.class)) {
            mocked.when(() -> SpringApplication.run(VendoraApiGatewayApplication.class, new String[]{})).thenReturn(null);
            
            VendoraApiGatewayApplication.main(new String[]{});
            
            mocked.verify(() -> SpringApplication.run(VendoraApiGatewayApplication.class, new String[]{}));
        }
    }
}
