package com.claimsurex.analyticsservice.dto;

import com.claimsurex.analyticsservice.entity.ClaimsReport.ReportScope;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ReportRequest {

    @NotNull(message = "Scope cannot be null")
    private ReportScope scope;

    @NotBlank(message = "Scope value cannot be blank")
    @Size(max = 100, message = "Scope value cannot exceed 100 characters")
    private String scopeValue;

    @NotNull(message = "Total claims cannot be null")
    @Positive(message = "Total claims must be a positive number")
    private Long totalClaims;

    @NotNull(message = "Approved claims cannot be null")
    @PositiveOrZero(message = "Approved claims must be zero or positive")
    private Long approvedClaims;

    @NotNull(message = "Rejected claims cannot be null")
    @PositiveOrZero(message = "Rejected claims must be zero or positive")
    private Long rejectedClaims;

    @NotNull(message = "Settled claims cannot be null")
    @PositiveOrZero(message = "Settled claims must be zero or positive")
    private Long settledClaims;

    @NotNull(message = "Total amount paid cannot be null")
    @PositiveOrZero(message = "Total amount paid must be zero or positive")
    private Double totalAmountPaid;

    @NotNull(message = "Average TAT cannot be null")
    @Positive(message = "Average TAT must be a positive number")
    private Double averageTAT;

    @NotNull(message = "Total fraud flags cannot be null")
    @PositiveOrZero(message = "Total fraud flags must be zero or positive")
    private Long totalFraudFlags;
}