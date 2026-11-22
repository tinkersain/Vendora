package com.vendora.auth.config;

import java.time.Duration;

import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JCircuitBreakerFactory;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JConfigBuilder;
import org.springframework.cloud.client.circuitbreaker.Customizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;

/**
 * ============================================================================
 * RESILIENCE4J CIRCUIT BREAKER CONFIGURATION BEAN
 * ============================================================================
 * Defines default circuit breaker rules and timeout limits for all inter-service
 * remote calls initiated from the Auth Service.
 *
 * Concepts for Beginners:
 * - Resilience4JCircuitBreakerFactory: Spring Cloud's factory that builds circuit
 *   breaker instances wrapped around remote Feign or HTTP operations.
 * - Sliding Window: Keeps track of recent calls (e.g., 10 calls) to compute the
 *   percentage of failures without storing infinite history in memory.
 * - Time Limiter: Enforces a strict response time deadline (e.g., 5 seconds) so
 *   slow downstream services do not freeze upstream caller threads.
 * ============================================================================
 */
@Configuration
public class ResilienceConfig {

    /**
     * Configures global default policies for Resilience4j Circuit Breakers.
     *
     * @return Customizer bean applied to Resilience4JCircuitBreakerFactory
     */
    @Bean
    public Customizer<Resilience4JCircuitBreakerFactory> defaultCustomizer() {
        return factory -> factory.configureDefault(id -> new Resilience4JConfigBuilder(id)
                .timeLimiterConfig(TimeLimiterConfig.custom()
                        .timeoutDuration(Duration.ofSeconds(5))
                        .build())
                .circuitBreakerConfig(CircuitBreakerConfig.custom()
                        .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED)
                        .slidingWindowSize(10)
                        .minimumNumberOfCalls(5)
                        .failureRateThreshold(50.0f)
                        .waitDurationInOpenState(Duration.ofSeconds(10))
                        .permittedNumberOfCallsInHalfOpenState(3)
                        .automaticTransitionFromOpenToHalfOpenEnabled(true)
                        .build())
                .build());
    }
}
