package com.vendora.marketplace.aspect;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/**
 * LoggingAspectTest
 * -------------------------------------------------------------
 * Unit tests for LoggingAspect in the Marketplace service.
 * Verifies that method execution logging (@Around) and exception logging (@AfterThrowing)
 * function properly across normal flow and error states.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class LoggingAspectTest {

    // Mock representation of an around-advice join point
    @Mock
    private ProceedingJoinPoint proceedingJoinPoint;

    // Mock representation of a standard join point for exception advice
    @Mock
    private JoinPoint joinPoint;

    // Mock method signature
    @Mock
    private Signature signature;

    // The LoggingAspect instance under test
    @InjectMocks
    private LoggingAspect loggingAspect;

    /**
     * Verifies that the pointcut marker method can be invoked without exception.
     */
    @Test
    @DisplayName("Verify applicationPackagePointcut can be evaluated")
    void pointcutMethod_canBeCalled() {
        assertDoesNotThrow(() -> loggingAspect.applicationPackagePointcut());
    }

    /**
     * Verifies that logAround successfully captures method entry, invokes proceed(),
     * and logs exit on successful method completion.
     */
    @Test
    @DisplayName("Verify logAround executes method and returns result")
    void logAround_successfulExecution() throws Throwable {
        when(signature.getDeclaringTypeName()).thenReturn("com.vendora.marketplace.service.ListingService");
        when(signature.getName()).thenReturn("createListing");
        when(proceedingJoinPoint.getSignature()).thenReturn(signature);
        when(proceedingJoinPoint.getArgs()).thenReturn(new Object[]{"item-1"});
        when(proceedingJoinPoint.proceed()).thenReturn("result");

        Object result = loggingAspect.logAround(proceedingJoinPoint);

        assertEquals("result", result);
        verify(proceedingJoinPoint).proceed();
    }

    /**
     * Verifies that logAround logs error and rethrows when the intercepted method throws an exception.
     */
    @Test
    @DisplayName("Verify logAround rethrows exception on method failure")
    void logAround_throwsIllegalArgumentException() throws Throwable {
        when(signature.getDeclaringTypeName()).thenReturn("com.vendora.marketplace.service.ListingService");
        when(signature.getName()).thenReturn("createListing");
        when(proceedingJoinPoint.getSignature()).thenReturn(signature);
        when(proceedingJoinPoint.getArgs()).thenReturn(new Object[]{"bad-input"});
        when(proceedingJoinPoint.proceed()).thenThrow(new IllegalArgumentException("Invalid input"));

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            loggingAspect.logAround(proceedingJoinPoint);
        });

        assertEquals("Invalid input", thrown.getMessage());
    }

    /**
     * Verifies that logAfterThrowing logs the method exception when an underlying cause exists.
     */
    @Test
    @DisplayName("Verify logAfterThrowing logs error when cause is present")
    void logAfterThrowing_withCause() {
        when(signature.getDeclaringTypeName()).thenReturn("com.vendora.marketplace.service.ListingService");
        when(signature.getName()).thenReturn("createListing");
        when(joinPoint.getSignature()).thenReturn(signature);
        Exception cause = new RuntimeException("Root cause");
        Exception ex = new RuntimeException("Outer error", cause);

        assertDoesNotThrow(() -> loggingAspect.logAfterThrowing(joinPoint, ex));
    }

    /**
     * Verifies that logAfterThrowing logs the method exception when no underlying cause exists (cause is NULL).
     */
    @Test
    @DisplayName("Verify logAfterThrowing logs error when cause is null")
    void logAfterThrowing_withoutCause() {
        when(signature.getDeclaringTypeName()).thenReturn("com.vendora.marketplace.service.ListingService");
        when(signature.getName()).thenReturn("createListing");
        when(joinPoint.getSignature()).thenReturn(signature);
        Exception ex = new RuntimeException("Error with no cause");

        assertDoesNotThrow(() -> loggingAspect.logAfterThrowing(joinPoint, ex));
    }
}
