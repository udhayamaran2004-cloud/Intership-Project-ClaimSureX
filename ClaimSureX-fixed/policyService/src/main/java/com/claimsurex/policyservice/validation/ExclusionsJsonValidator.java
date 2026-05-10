package com.claimsurex.policyservice.validation;



import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validator logic for the {@link ValidExclusionsJson} annotation.
 *
 * <p>Checks that the exclusions field is either null/blank (acceptable —
 * means no exclusions apply) or a properly formatted JSON array string.</p>
 *
 * <p>Validation rules:
 * <ul>
 *   <li>Null or blank → valid (exclusions are optional)</li>
 *   <li>Must start with {@code [} and end with {@code ]}</li>
 *   <li>Must contain only quoted strings separated by commas</li>
 * </ul>
 * </p>
 */
public class ExclusionsJsonValidator implements ConstraintValidator<ValidExclusionsJson, String> {

    // Matches a JSON array of strings e.g. ["flood"] or ["flood","earthquake"] or []
    private static final String JSON_ARRAY_REGEX =
            "^\\[\\s*(\"[^\"]*\"\\s*(,\\s*\"[^\"]*\"\\s*)*)?\\]$";

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {

        // Null or blank is acceptable — exclusions are optional
        if (value == null || value.isBlank()) {
            return true;
        }

        return value.trim().matches(JSON_ARRAY_REGEX);
    }
}
