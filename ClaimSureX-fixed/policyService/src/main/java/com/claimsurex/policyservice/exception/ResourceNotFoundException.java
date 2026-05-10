package com.claimsurex.policyservice.exception;

public class ResourceNotFoundException extends RuntimeException {

    // Thrown when a requested Policy or Coverage does not exist in the database
    // Extends RuntimeException so it does NOT need to be declared with 'throws'
    // GlobalExceptionHandler catches this and returns a clean 404 response

    private final String resourceName;
    private final String fieldName;
    private final Object fieldValue;

    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        // Builds a readable message e.g. "Policy not found with policyId : 99"
        super(String.format("%s not found with %s : %s", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName    = fieldName;
        this.fieldValue   = fieldValue;
    }

    public String getResourceName() { return resourceName; }
    public String getFieldName()    { return fieldName; }
    public Object getFieldValue()   { return fieldValue; }
}
