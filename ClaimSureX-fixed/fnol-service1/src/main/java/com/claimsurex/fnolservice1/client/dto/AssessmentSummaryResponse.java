package com.claimsurex.fnolservice1.client.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AssessmentSummaryResponse {
    private Long claimId;
    private String claimDescription;
    private BigDecimal totalEstimatedLoss;
    private int totalAssessmentCount;
    private int pendingAssessmentCount;
    private int totalInvestigationCount;
    private int highRiskInvestigationCount;
    private int totalTaskCount;
    private int pendingTaskCount;
    private int overdueTaskCount;
    private String claimStatusMessage;
}

