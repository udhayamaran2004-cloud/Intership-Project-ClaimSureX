package com.claimsurex.policyservice.validation;



import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validator logic for the {@link ValidPolicyNumber} annotation.
 *
 * <p>Validates that the policy number matches the format:
 * {@code POL-} followed by 1 to 10 digits.
 * Example valid values: {@code POL-1001}, {@code POL-99999}.</p>
 *
 * <p>Returns {@code true} (valid) if:
 * <ul>
 *   <li>The value is null — null is handled by {@code @NotBlank} separately</li>
 *   <li>The value matches the regex {@code ^POL-\d{1,10}$}</li>
 * </ul>
 * </p>
 */
public class PolicyNumberValidator implements ConstraintValidator<ValidPolicyNumber, String> {

    private static final String POLICY_NUMBER_REGEX = "^POL-\\d{1,10}$";

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {

        // Let @NotBlank handle the null/blank case separately
        // Returning true here avoids duplicate error messages
        if (value == null || value.isBlank()) {
            return true;
        }

        return value.matches(POLICY_NUMBER_REGEX);
    }
}
