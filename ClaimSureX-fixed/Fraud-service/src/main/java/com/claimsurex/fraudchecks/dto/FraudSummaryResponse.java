package com.claimsurex.fraudchecks.dto;

import lombok.Data;

@Data
public class FraudSummaryResponse {

    // ── Claim Info ────────────────────────────────────────
    private Long claimId;

    // ── FraudCheck Summary ────────────────────────────────
    private int totalFraudChecks;
    private int openFraudChecks;
    private int criticalFraudChecks;
    private int escalatedFraudChecks;

    // ── Compliance Summary ────────────────────────────────
    private int totalComplianceChecks;
    private int passedComplianceChecks;
    private int failedComplianceChecks;

    // ── Compliance Check Types Done ───────────────────────
    private boolean isKycDone;
    private boolean isAmlDone;
    private boolean isRegulatoryDone;

    // ── Overall Risk Level ────────────────────────────────
    // CRITICAL / HIGH / MEDIUM / LOW
    private String overallRiskLevel;

    // ── Status Message ────────────────────────────────────
    private String fraudStatusMessage;
}