package com.claimsurex.notificationservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for the Notification Service.
 *
 * <p>Intercepts exceptions thrown anywhere in the controller layer
 * and converts them into clean, consistent JSON error responses.
 * Eliminates the need for try-catch blocks in individual controllers.</p>
 *
 * <p>Handles three categories of exceptions:
 * <ul>
 *   <li>{@link ResourceNotFoundException} → {@code 404 NOT FOUND}</li>
 *   <li>{@link MethodArgumentNotValidException} → {@code 400 BAD REQUEST}</li>
 *   <li>{@link Exception} → {@code 500 INTERNAL SERVER ERROR}</li>
 * </ul>
 * </p>
 *
 * @see ResourceNotFoundException
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles {@link ResourceNotFoundException} thrown when a notification
     * is not found by ID.
     *
     * @param ex the exception containing the not-found message
     * @return a {@code 404 NOT FOUND} response with error details
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleResourceNotFoundException(
            ResourceNotFoundException ex) {
        Map<String, Object> error = new HashMap<>();
        error.put("timestamp", LocalDateTime.now());
        error.put("status", HttpStatus.NOT_FOUND.value());
        error.put("error", "Not Found");
        error.put("message", ex.getMessage());
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    /**
     * Handles {@link MethodArgumentNotValidException} thrown when
     * {@code @Valid} validation fails on a request body.
     *
     * <p>Collects all field-level validation errors into a single
     * response so the client sees all problems at once.</p>
     *
     * @param ex the exception containing all field validation errors
     * @return a {@code 400 BAD REQUEST} response with per-field error messages
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(
            MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        Map<String, Object> error = new HashMap<>();
        error.put("timestamp", LocalDateTime.now());
        error.put("status", HttpStatus.BAD_REQUEST.value());
        error.put("error", "Validation Failed");
        error.put("messages", fieldErrors);
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles any unhandled {@link Exception} as a generic fallback.
     *
     * <p>Acts as a safety net for unexpected errors that are not
     * caught by the more specific handlers above.</p>
     *
     * @param ex the unexpected exception
     * @return a {@code 500 INTERNAL SERVER ERROR} response with error details
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        Map<String, Object> error = new HashMap<>();
        error.put("timestamp", LocalDateTime.now());
        error.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        error.put("error", "Internal Server Error");
        error.put("message", ex.getMessage());
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}