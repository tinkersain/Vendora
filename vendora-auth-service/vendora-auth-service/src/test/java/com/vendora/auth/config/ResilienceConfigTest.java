package com.vendora.auth.config;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JCircuitBreakerFactory;
import org.springframework.cloud.client.circuitbreaker.Customizer;

/**
 * ============================================================================
 * UNIT TESTS: RESILIENCE CONFIGURATION
 * ============================================================================
 * Verifies that the default Resilience4j circuit breaker customizer bean
 * initializes and can configure Resilience4JCircuitBreakerFactory without errors.
 * ============================================================================
 */
class ResilienceConfigTest {

    @Test
    @DisplayName("defaultCustomizer - Configures Resilience4j circuit breaker factory successfully")
    void testDefaultCustomizer() {
        ResilienceConfig config = new ResilienceConfig();
        Customizer<Resilience4JCircuitBreakerFactory> customizer = config.defaultCustomizer();

        assertNotNull(customizer);

        // Mock factory to verify customizer invokes configureDefault
        Resilience4JCircuitBreakerFactory factory = mock(Resilience4JCircuitBreakerFactory.class);
        customizer.customize(factory);

        verify(factory).configureDefault(any());
    }
}
