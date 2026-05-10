package com.claimsurex.policyservice.validation;


import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * Custom constraint annotation to validate policy number format.
 *
 * <p>A valid policy number must match the pattern: {@code POL-} followed
 * by 1 to 10 digits. Examples: {@code POL-1001}, {@code POL-9999}.</p>
 *
 * <p>Usage on a DTO field:
 * <pre>
 *   {@code @ValidPolicyNumber(message = "{...}")}
 *   private String policyNumber;
 * </pre>
 * </p>
 */
@Constraint(validatedBy = PolicyNumberValidator.class)
@Retention(RUNTIME)
@Target(FIELD)
public @interface ValidPolicyNumber {

    String message() default "Policy number must follow the format POL-XXXX";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
