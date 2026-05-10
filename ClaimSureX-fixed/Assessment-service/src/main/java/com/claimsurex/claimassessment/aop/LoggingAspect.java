package com.claimsurex.claimassessment.aop;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger log =
            LoggerFactory.getLogger(LoggingAspect.class);

    @Pointcut("execution(* com.claimsurex"
            + ".claimassessment.controller.*.*(..))")
    public void controllerMethods() {
    }

    @Before("controllerMethods()")
    public void logBefore(JoinPoint joinPoint) {
        log.info("REQUEST | Method: {} | Class: {}",
                joinPoint.getSignature().getName(),
                joinPoint.getTarget()
                        .getClass().getSimpleName());
    }

    @After("controllerMethods()")
    public void logAfter(JoinPoint joinPoint) {
        log.info("COMPLETED | Method: {} | Class: {}",
                joinPoint.getSignature().getName(),
                joinPoint.getTarget()
                        .getClass().getSimpleName());
    }

    @AfterReturning("controllerMethods()")
    public void logAfterReturning(JoinPoint joinPoint) {
        log.info("RESPONSE | Method: {} | Class: {}"
                        + " | Returned Successfully",
                joinPoint.getSignature().getName(),
                joinPoint.getTarget()
                        .getClass().getSimpleName());
    }

    @AfterThrowing(
            pointcut = "controllerMethods()",
            throwing = "exception")
    public void logAfterThrowing(
            JoinPoint joinPoint,
            Throwable exception) {
        log.error("EXCEPTION | Method: {} | Class: {}"
                        + " | Exception: {} | Message: {}",
                joinPoint.getSignature().getName(),
                joinPoint.getTarget()
                        .getClass().getSimpleName(),
                exception.getClass().getSimpleName(),
                exception.getMessage());
    }

    @Around("controllerMethods()")
    public Object logAround(
            ProceedingJoinPoint joinPoint) throws Throwable {

        long startTime = System.currentTimeMillis();

        Object result = joinPoint.proceed();

        long timeTaken =
                System.currentTimeMillis() - startTime;

        log.info("TIMETAKEN | Method: {} | Class: {}"
                        + " | TimeTaken: {} ms",
                joinPoint.getSignature().getName(),
                joinPoint.getTarget()
                        .getClass().getSimpleName(),
                timeTaken);

        return result;
    }
}