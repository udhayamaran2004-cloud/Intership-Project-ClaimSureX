package com.claimsurex.claimassessment.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ClaimSummaryResponse {

    // ── Claim Info ────────────────────────────────────────
    private Long claimId;

    private String claimDescription;

    // ── Assessment Summary ────────────────────────────────
    // Total verified loss amount
    // Only COMPLETED assessments are counted
    private BigDecimal totalEstimatedLoss;

    // Total number of assessments for this claim
    private int totalAssessmentCount;

    // Number of assessments still unverified
    private int pendingAssessmentCount;

    // ── Investigation Summary ─────────────────────────────
    // Total number of investigations for this claim
    private int totalInvestigationCount;

    // Number of investigations with riskScore >= 7
    // High count means claim is suspicious
    private int highRiskInvestigationCount;

    // ── AdjusterTask Summary ──────────────────────────────
    // Total number of tasks for this claim
    private int totalTaskCount;

    // Number of tasks still pending
    private int pendingTaskCount;

    // Number of tasks where dueDate has passed
    // but status is still PENDING
    // Critical for manager to act on
    private int overdueTaskCount;

    // ── Fraud Summary (from Fraud service) ─────────────────
    private int totalFraudChecks;
    private int failedComplianceChecks;
    private String overallRiskLevel;
    private String fraudStatusMessage;

    private String claimStatusMessage;

}