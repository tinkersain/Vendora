package com.vendora.scrap.aspect;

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
 * Centralizes cross-cutting concerns (logging, performance metrics, and error
 * capture) across all controller and service beans in the Scrap Service.
 *
 * HOW IT WORKS:
 * - Intercepts methods in com.vendora.scrap.controller and com.vendora.scrap.service.
 * - Measures execution latency in milliseconds.
 * - Captures unhandled exceptions and logs diagnostic stack traces.
 * ============================================================================
 */
@Aspect
@Component
public class LoggingAspect {

    // SLF4J Logger instance for this aspect
    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    /**
     * Pointcut definition: Matches any execution of methods in controllers or services.
     */
    @Pointcut("within(com.vendora.scrap.controller..*) || within(com.vendora.scrap.service..*)")
    public void applicationPackagePointcut() {
        // Pointcut signature - body empty by convention
    }

    /**
     * Around advice: Times execution and logs entry and exit details.
     *
     * @param joinPoint Proceeding join point representing intercepted method
     * @return Result of the method execution
     * @throws Throwable Any exception thrown by the target method
     */
    @Around("applicationPackagePointcut()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        String className = joinPoint.getSignature().getDeclaringTypeName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        // Optional debug logging of input parameters
        if (logger.isDebugEnabled()) {
            logger.debug("[ENTER] {}.{}() with argument[s] = {}", className, methodName, Arrays.toString(args));
        }

        // Measure execution time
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
     * AfterThrowing advice: Runs when an intercepted method throws an exception.
     *
     * @param joinPoint Point of execution where error occurred
     * @param e Exception instance thrown
     */
    @AfterThrowing(pointcut = "applicationPackagePointcut()", throwing = "e")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable e) {
        String className = joinPoint.getSignature().getDeclaringTypeName();
        String methodName = joinPoint.getSignature().getName();

        logger.error("[EXCEPTION] Exception in {}.{}() with cause = '{}' and message = '{}'",
                className, methodName, e.getCause() != null ? e.getCause() : "NULL", e.getMessage());
    }
}
