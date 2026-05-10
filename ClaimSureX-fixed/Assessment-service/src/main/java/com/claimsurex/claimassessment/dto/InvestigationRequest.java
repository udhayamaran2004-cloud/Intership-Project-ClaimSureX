package com.claimsurex.claimassessment.dto;

import com.claimsurex.claimassessment.enums.InvestigationStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class InvestigationRequest {

    // claimId must be provided
    @NotNull(message = "Claim ID is required")
    private Long claimId;

    // investigatorId must be provided
    @NotNull(message = "Investigator ID is required")
    private Long investigatorId;

    // investigationDate must be provided
    // and cannot be in future
    @NotNull(message = "Investigation date is required")
    @PastOrPresent(
            message = "Investigation date cannot be"
                    + " in the future")
    private LocalDate investigationDate;

    // findings is optional
    // but if provided must be at least 20 characters
    @Size(
            min = 20,
            max = 2000,
            message = "Findings must be between"
                    + " 20 and 2000 characters")
    private String findings;

    // riskScore must be provided
    // must be between 1 and 10
    @NotNull(message = "Risk score is required")
    @Min(
            value = 1,
            message = "Risk score must be"
                    + " at least 1")
    @Max(
            value = 10,
            message = "Risk score must be"
                    + " at most 10")
    private Integer riskScore;

    // status must be provided
    @NotNull(message = "Status is required")
    private InvestigationStatus status;
}