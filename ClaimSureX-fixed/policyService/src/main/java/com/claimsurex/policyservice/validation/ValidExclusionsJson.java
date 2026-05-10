package com.claimsurex.policyservice.validation;


import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * Custom constraint annotation to validate exclusions JSON format.
 *
 * <p>The exclusions field must be either null/empty (no exclusions)
 * or a valid JSON array string.
 * Examples:
 * <ul>
 *   <li>Valid: {@code ["flood","earthquake"]}</li>
 *   <li>Valid: {@code null} (no exclusions)</li>
 *   <li>Invalid: {@code flood,earthquake} (not a JSON array)</li>
 *   <li>Invalid: {@code {flood: true}} (object, not array)</li>
 * </ul>
 * </p>
 */
@Constraint(validatedBy = ExclusionsJsonValidator.class)
@Retention(RUNTIME)
@Target(FIELD)
public @interface ValidExclusionsJson {

    String message() default "Exclusions must be a valid JSON array e.g. [\"flood\",\"earthquake\"]";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
