package com.vendora.marketplace.aspect;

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
 * LOGGING ASPECT (ASPECT-ORIENTED PROGRAMMING - AOP)
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Centralizes cross-cutting concerns (method timing, argument logging, and
 * exception capture) across all controller and service components in the
 * Marketplace Service.
 *
 * HOW IT WORKS:
 * - Around advice measures method latency in milliseconds.
 * - AfterThrowing advice captures and logs unhandled exceptions.
 * ============================================================================
 */
@Aspect
@Component
public class LoggingAspect {

    // SLF4J logger instance
    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    /**
     * Pointcut definition: Matches any method in controller or service packages
     * under com.vendora.marketplace.
     */
    @Pointcut("within(com.vendora.marketplace.controller..*) || within(com.vendora.marketplace.service..*)")
    public void applicationPackagePointcut() {
        // Pointcut signature - empty body as required by AspectJ
    }

    /**
     * Around advice: Times execution and logs method parameters and duration.
     *
     * @param joinPoint Proceeding join point representing intercepted method
     * @return Result of the method execution
     * @throws Throwable Re-throws any exception encountered
     */
    @Around("applicationPackagePointcut()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        String className = joinPoint.getSignature().getDeclaringTypeName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        if (logger.isDebugEnabled()) {
            logger.debug("[ENTER] {}.{}() with argument[s] = {}", className, methodName, Arrays.toString(args));
        }

        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            long elapsedTime = System.currentTimeMillis() - start;

            logger.info("[SUCCESS] {}.{}() executed in {} ms", className, methodName, elapsedTime);
            return result;
        } catch (IllegalArgumentException e) {
            logger.error("[ILLEGAL ARG] Illegal argument in {}.{}(): {}", className, methodName, Arrays.toString(args));
            throw e;
        }
    }

    /**
     * AfterThrowing advice: Captures unhandled exceptions for logging.
     *
     * @param joinPoint Location where error occurred
     * @param e Exception thrown
     */
    @AfterThrowing(pointcut = "applicationPackagePointcut()", throwing = "e")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable e) {
        String className = joinPoint.getSignature().getDeclaringTypeName();
        String methodName = joinPoint.getSignature().getName();

        logger.error("[EXCEPTION] Exception in {}.{}() with cause = '{}' and message = '{}'",
                className, methodName, e.getCause() != null ? e.getCause() : "NULL", e.getMessage());
    }
}
