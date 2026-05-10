package com.claimsurex.claimadjudicationservice.client.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class FraudCheckResponse {
    private Long fraudId;
    private Long claimId;
    private String ruleTriggered;
    private String severity;
    private LocalDate flaggedDate;
    private String status;
}

