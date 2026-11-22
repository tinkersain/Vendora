package com.vendora.payment.aspect;

import java.util.Arrays;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * ============================================================================
 * LOGGING ASPECT (ASPECT-ORIENTED PROGRAMMING)
 * ============================================================================
 * Centralized logging aspect for the Payment microservice.
 * Logs method entries, execution time in milliseconds, arguments, and uncaught exceptions.
 *
 * Concepts for Beginners:
 * - AOP (Aspect-Oriented Programming): Separates cross-cutting concerns (like logging
 *   and profiling) from core business logic so service classes remain clean.
 * - Pointcut: A pattern defining which methods the aspect intercepts (here, all classes
 *   in controller and service packages).
 * - @Around Advice: Wraps execution around targeted methods, allowing pre-processing,
 *   elapsed execution time calculation, and post-processing.
 * - @AfterThrowing: Fires only when an intercepted method throws an exception.
 * ============================================================================
 */
@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    /**
     * Pointcut selecting all methods in controller and service packages.
     */
    @Pointcut("within(com.vendora.payment.controller..*) || within(com.vendora.payment.service..*)")
    public void applicationPackagePointcut() {
        // Pointcut signature method; body is empty by design
    }

    /**
     * Surrounds method execution to log execution time and argument signatures.
     *
     * @param joinPoint ProceedingJoinPoint allowing invocation of the target method
     * @return Result of the method execution
     * @throws Throwable Re-throws any exception encountered during execution
     */
    @Around("applicationPackagePointcut()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        String className = joinPoint.getSignature().getDeclaringTypeName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        // Log input arguments if debug level is active
        if (logger.isDebugEnabled()) {
            logger.debug("[ENTER] {}.{}() with argument[s] = {}", className, methodName, Arrays.toString(args));
        }

        long start = System.currentTimeMillis();
        try {
            // Proceed with the actual target method execution
            Object result = joinPoint.proceed();
            long elapsedTime = System.currentTimeMillis() - start;

            // Log successful completion and performance metric
            logger.info("[SUCCESS] {}.{}() executed in {} ms", className, methodName, elapsedTime);
            return result;
        } catch (IllegalArgumentException e) {
            // Log illegal argument errors specifically
            logger.error("[ILLEGAL ARG] Illegal argument in {}.{}(): {}", className, methodName, Arrays.toString(args));
            throw e;
        }
    }

    /**
     * Logs exceptions thrown by any controller or service method.
     *
     * @param joinPoint Intercepted method location
     * @param e Thrown exception
     */
    @AfterThrowing(pointcut = "applicationPackagePointcut()", throwing = "e")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable e) {
        String className = joinPoint.getSignature().getDeclaringTypeName();
        String methodName = joinPoint.getSignature().getName();

        logger.error("[EXCEPTION] Exception in {}.{}() with cause = '{}' and message = '{}'",
                className, methodName, e.getCause() != null ? e.getCause() : "NULL", e.getMessage());
    }
}
