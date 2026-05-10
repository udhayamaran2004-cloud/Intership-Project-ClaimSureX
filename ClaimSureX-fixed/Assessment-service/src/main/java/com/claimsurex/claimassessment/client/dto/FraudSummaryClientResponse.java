package com.claimsurex.claimassessment.client.dto;

import lombok.Data;

@Data
public class FraudSummaryClientResponse {
    private Long claimId;
    private int totalFraudChecks;
    private int failedComplianceChecks;
    private String overallRiskLevel;
    private String fraudStatusMessage;
}

