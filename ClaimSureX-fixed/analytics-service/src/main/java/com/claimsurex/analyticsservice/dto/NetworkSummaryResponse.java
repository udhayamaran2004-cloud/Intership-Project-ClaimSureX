package com.claimsurex.analyticsservice.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class NetworkSummaryResponse {
    private int totalPolicies;
    private int totalClaims;
    private int totalAssessments;
    private int totalFraudChecks;
    private int totalAdjudications;
    private int totalSettlements;
}

