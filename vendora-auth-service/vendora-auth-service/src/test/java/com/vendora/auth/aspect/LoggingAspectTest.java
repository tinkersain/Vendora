package com.vendora.auth.aspect;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/**
 * ============================================================================
 * UNIT TESTS: LOGGING ASPECT
 * ============================================================================
 * Tests AOP around-advice execution timing, argument extraction, and after-throwing
 * error logging.
 * ============================================================================
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class LoggingAspectTest {

    @Mock
    private ProceedingJoinPoint proceedingJoinPoint;

    @Mock
    private JoinPoint joinPoint;

    @Mock
    private Signature signature;

    @InjectMocks
    private LoggingAspect loggingAspect;

    @Test
    @DisplayName("Pointcut method invocation executes cleanly")
    void pointcutMethod_canBeCalled() {
        assertDoesNotThrow(() -> loggingAspect.applicationPackagePointcut());
    }

    @Test
    @DisplayName("logAround advice profiles successful execution")
    void logAround_successfulExecution() throws Throwable {
        when(signature.getDeclaringTypeName()).thenReturn("com.vendora.auth.service.AuthService");
        when(signature.getName()).thenReturn("login");
        when(proceedingJoinPoint.getSignature()).thenReturn(signature);
        when(proceedingJoinPoint.getArgs()).thenReturn(new Object[]{"test@example.com"});
        when(proceedingJoinPoint.proceed()).thenReturn("loginSuccess");

        Object result = loggingAspect.logAround(proceedingJoinPoint);

        assertEquals("loginSuccess", result);
        verify(proceedingJoinPoint).proceed();
    }

    @Test
    @DisplayName("logAround advice rethrows IllegalArgumentException on bad arguments")
    void logAround_throwsIllegalArgumentException() throws Throwable {
        when(signature.getDeclaringTypeName()).thenReturn("com.vendora.auth.service.AuthService");
        when(signature.getName()).thenReturn("login");
        when(proceedingJoinPoint.getSignature()).thenReturn(signature);
        when(proceedingJoinPoint.getArgs()).thenReturn(new Object[]{"bad-input"});
        when(proceedingJoinPoint.proceed()).thenThrow(new IllegalArgumentException("Invalid input"));

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            loggingAspect.logAround(proceedingJoinPoint);
        });

        assertEquals("Invalid input", thrown.getMessage());
    }

    @Test
    @DisplayName("logAfterThrowing logs exception cause when cause is present")
    void logAfterThrowing_withCause() {
        when(signature.getDeclaringTypeName()).thenReturn("com.vendora.auth.service.AuthService");
        when(signature.getName()).thenReturn("login");
        when(joinPoint.getSignature()).thenReturn(signature);
        Exception cause = new RuntimeException("Root cause");
        Exception ex = new RuntimeException("Outer error", cause);

        assertDoesNotThrow(() -> loggingAspect.logAfterThrowing(joinPoint, ex));
    }

    @Test
    @DisplayName("logAfterThrowing logs NULL when exception cause is absent")
    void logAfterThrowing_withoutCause() {
        when(signature.getDeclaringTypeName()).thenReturn("com.vendora.auth.service.AuthService");
        when(signature.getName()).thenReturn("login");
        when(joinPoint.getSignature()).thenReturn(signature);
        Exception ex = new RuntimeException("Error with no cause");

        assertDoesNotThrow(() -> loggingAspect.logAfterThrowing(joinPoint, ex));
    }
}
