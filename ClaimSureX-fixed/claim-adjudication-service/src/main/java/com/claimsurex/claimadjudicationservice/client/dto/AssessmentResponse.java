package com.claimsurex.claimadjudicationservice.client.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class AssessmentResponse {
    private Long assessmentId;
    private Long claimId;
    private Long assessorId;
    private LocalDate assessmentDate;
    private BigDecimal estimatedLoss;
    private String notes;
    private String status;
}

