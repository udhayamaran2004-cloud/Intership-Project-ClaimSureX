package com.claimsurex.notificationservice.exception;

/**
 * Exception thrown when a requested resource is not found in the database.
 *
 * <p>Extends {@link RuntimeException} so it is unchecked and does not
 * require a {@code throws} declaration on every method signature.</p>
 *
 * <p>Handled globally by {@link GlobalExceptionHandler} which converts
 * it into a {@code 404 NOT FOUND} HTTP response.</p>
 *
 * @see GlobalExceptionHandler
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Constructs a new {@code ResourceNotFoundException} with the given message.
     *
     * @param message a description of which resource was not found
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}