package com.claimsurex.policyservice.exception;

public class DuplicateResourceException extends RuntimeException {

    // Thrown when someone tries to create a Policy with a policyNumber that already exists
    // GlobalExceptionHandler catches this and returns a clean 409 Conflict response

    private final String resourceName;
    private final String fieldName;
    private final Object fieldValue;

    public DuplicateResourceException(String resourceName, String fieldName, Object fieldValue) {
        // Builds a readable message e.g. "Policy already exists with policyNumber : POL-1001"
        super(String.format("%s already exists with %s : %s", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName    = fieldName;
        this.fieldValue   = fieldValue;
    }

    public String getResourceName() { return resourceName; }
    public String getFieldName()    { return fieldName; }
    public Object getFieldValue()   { return fieldValue; }
}
