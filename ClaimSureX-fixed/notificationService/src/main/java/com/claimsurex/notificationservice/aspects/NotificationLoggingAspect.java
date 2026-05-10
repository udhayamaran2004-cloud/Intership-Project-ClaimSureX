package com.claimsurex.notificationservice.aspects;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * AOP Logging Aspect for {@code NotificationControllerImpl}.
 *
 * <p>Intercepts all handler methods in the Notification controller and logs:
 * <ul>
 *   <li><b>@Before</b>  — method name and incoming arguments before execution</li>
 *   <li><b>@After</b>   — method name and arguments after execution (always runs)</li>
 *   <li><b>@AfterReturning</b> — method name and return value on success</li>
 *   <li><b>@AfterThrowing</b> — method name and exception details on failure</li>
 * </ul>
 * </p>
 *
 * <p>Uses {@code @Slf4j} (Lombok) which auto-generates a
 * {@code private static final Logger log} field.</p>
 */
@Component
@Aspect
@Slf4j
public class NotificationLoggingAspect {

    /**
     * Runs BEFORE every method in NotificationControllerImpl.
     * Logs the method name and all incoming arguments.
     *
     * @param joinPoint provides method signature and arguments
     */
    @Before(value = "execution(* com.claimsurex.notificationservice.controller.NotificationControllerImpl.*(..))")
    public void beforeMethod(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();
        log.info(">>> START: {}() | Args: {}", methodName, Arrays.toString(args));
    }

    /**
     * Runs AFTER every method in NotificationControllerImpl (always — success or failure).
     * Logs each argument passed to the method.
     *
     * @param joinPoint provides method signature and arguments
     */
    @After(value = "execution(* com.claimsurex.notificationservice.controller.NotificationControllerImpl.*(..))")
    public void afterMethod(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        Object[] arguments = joinPoint.getArgs();
        for (Object arg : arguments) {
            log.info("Arg: {}", arg);
        }
        log.info("Execution completed: {}", methodName);
    }

    /**
     * Runs AFTER a method returns successfully (no exception thrown).
     * Logs the method name and the return value.
     *
     * @param joinPoint provides method signature
     * @param result    the value returned by the method
     */
    @AfterReturning(
            value = "execution(* com.claimsurex.notificationservice.controller.NotificationControllerImpl.*(..))",
            returning = "result"
    )
    public void afterReturning(JoinPoint joinPoint, Object result) {
        String methodName = joinPoint.getSignature().getName();
        log.info("<<< END: {}() | Result: {}", methodName, result);
    }

    /**
     * Runs AFTER a method throws an exception.
     * Logs the method name, exception type, and exception message.
     *
     * @param joinPoint provides method signature
     * @param error     the exception thrown by the method
     */
    @AfterThrowing(
            value = "execution(* com.claimsurex.notificationservice.controller.NotificationControllerImpl.*(..))",
            throwing = "error"
    )
    public void afterThrowing(JoinPoint joinPoint, Throwable error) {
        String methodName = joinPoint.getSignature().getName();
        log.error("!!! EXCEPTION in {}() | Type: {} | Message: {}",
                methodName,
                error.getClass().getSimpleName(),
                error.getMessage());
    }
}