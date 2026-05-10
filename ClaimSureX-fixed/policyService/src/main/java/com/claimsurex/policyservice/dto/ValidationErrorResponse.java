package com.claimsurex.policyservice.dto;



import lombok.*;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ValidationErrorResponse {

    // Returned when @Valid fails on a request body
    // Shows exactly which fields failed and why
    private int status;
    private String message;
    private LocalDateTime timestamp;

    // e.g. { "policyNumber": "Policy number is required",
    //         "expiryDate":  "Expiry date must be in the future" }
    private Map<String, String> errors;
}
