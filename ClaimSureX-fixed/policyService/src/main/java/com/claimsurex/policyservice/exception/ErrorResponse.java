package com.claimsurex.policyservice.exception;

import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorResponse {

    // Standard error envelope returned by GlobalExceptionHandler
    // Every error response from this service has exactly this shape

    private int status;           // HTTP status code  e.g. 404, 409, 400
    private String error;         // Short label        e.g. "Not Found"
    private String message;       // Detailed message   e.g. "Policy not found with policyId : 99"
    private String path;          // Which endpoint     e.g. "/api/policies/99"
    private LocalDateTime timestamp;
}
