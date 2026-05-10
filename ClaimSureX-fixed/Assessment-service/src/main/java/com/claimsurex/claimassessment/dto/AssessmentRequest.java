package com.claimsurex.claimassessment.dto;

import com.claimsurex.claimassessment.enums.AssessmentStatus;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class AssessmentRequest {

    // claimId must be provided
    @NotNull(message = "Claim ID is required")
    private Long claimId;

    // assessorId must be provided
    @NotNull(message = "Assessor ID is required")
    private Long assessorId;

    // assessmentDate must be provided
    // and cannot be in the future
    @NotNull(message = "Assessment date is required")
    @PastOrPresent(message = "Assessment date cannot be"
                    + " in the future")
    private LocalDate assessmentDate;

    // estimatedLoss must be provided
    // must be greater than 0
    // cannot exceed 10,000,000
    @NotNull(message = "Estimated loss is required")
    @DecimalMin(value = "0.01",
            message = "Estimated loss must be"
                    + " greater than 0")
    @DecimalMax(value = "10000000.00",
            message = "Estimated loss cannot"
                    + " exceed 10,000,000")
    private BigDecimal estimatedLoss;

    // notes is optional
    // but if provided must be between 5 and 1000 chars
    @Size(
            min = 5,
            max = 1000,
            message = "Notes must be between"
                    + " 5 and 1000 characters")
    private String notes;

    // status must be provided
    @NotNull(message = "Status is required")
    private AssessmentStatus status;
}