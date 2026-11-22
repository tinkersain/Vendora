package com.vendora.helpdesk.aspect;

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
 * Centralizes cross-cutting concerns (logging, method performance tracking,
 * and error capture) across all Controllers and Services without cluttering
 * business logic with repetitive log statements.
 *
 * HOW IT WORKS:
 * - Spring AOP creates runtime proxies around target beans matching pointcuts.
 * - @Around intercepts execution before and after the method, timing its duration.
 * - @AfterThrowing catches unhandled exceptions to record critical diagnostic logs.
 * ============================================================================
 */
@Aspect
@Component
public class LoggingAspect {

    // SLF4J logger instance for this aspect class
    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    /**
     * Pointcut definition: Matches any method in controller or service packages
     * under com.vendora.helpdesk.
     */
    @Pointcut("within(com.vendora.helpdesk.controller..*) || within(com.vendora.helpdesk.service..*)")
    public void applicationPackagePointcut() {
        // Pointcut signature - empty body as required by AspectJ
    }

    /**
     * Around advice: Wraps target method invocations to measure latency and log arguments.
     *
     * @param joinPoint Reflection handle to the target method being called
     * @return Result of the target method execution
     * @throws Throwable Re-throws any exception thrown by the target method
     */
    @Around("applicationPackagePointcut()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        // Extract declaring class name and method name for informative logs
        String className = joinPoint.getSignature().getDeclaringTypeName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        // Optional debug-level entry log with input arguments
        if (logger.isDebugEnabled()) {
            logger.debug("[ENTER] {}.{}() with argument[s] = {}", className, methodName, Arrays.toString(args));
        }

        // Capture start timestamp in milliseconds
        long start = System.currentTimeMillis();
        try {
            // Proceed with execution of the actual controller or service method
            Object result = joinPoint.proceed();
            long elapsedTime = System.currentTimeMillis() - start;

            // Log execution duration for performance monitoring
            logger.info("[SUCCESS] {}.{}() executed in {} ms", className, methodName, elapsedTime);
            return result;
        } catch (IllegalArgumentException e) {
            // Log illegal argument violations specifically with input arguments
            logger.error("[ILLEGAL ARG] Illegal argument in {}.{}(): {}", className, methodName, Arrays.toString(args));
            throw e;
        }
    }

    /**
     * AfterThrowing advice: Runs when any method within pointcut throws an unhandled exception.
     *
     * @param joinPoint The join point where exception occurred
     * @param e The thrown exception instance
     */
    @AfterThrowing(pointcut = "applicationPackagePointcut()", throwing = "e")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable e) {
        String className = joinPoint.getSignature().getDeclaringTypeName();
        String methodName = joinPoint.getSignature().getName();

        // Log exception details including root cause message if present
        logger.error("[EXCEPTION] Exception in {}.{}() with cause = '{}' and message = '{}'",
                className, methodName, e.getCause() != null ? e.getCause() : "NULL", e.getMessage());
    }
}
