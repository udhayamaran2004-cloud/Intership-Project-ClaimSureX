package com.claimsurex.fnolservice1.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
public class ClaimRequest {

    @NotNull(message = "Policy ID cannot be null")
    @Positive(message = "Policy ID must be a positive number")
    private Long policyId;

    @NotNull(message = "Reported by user ID cannot be null")
    @Positive(message = "User ID must be a positive number")
    private Long reportedByUserId;

    @NotNull(message = "Loss date cannot be null")
    @PastOrPresent(message = "Loss date cannot be a future date")
    private LocalDate lossDate;

    @NotBlank(message = "Loss type cannot be blank")
    @Size(max = 50, message = "Loss type cannot exceed 50 characters")
    private String lossType;

    @NotBlank(message = "Loss description cannot be blank")
    @Size(max = 500, message = "Loss description cannot exceed 500 characters")
    private String lossDescription;
}