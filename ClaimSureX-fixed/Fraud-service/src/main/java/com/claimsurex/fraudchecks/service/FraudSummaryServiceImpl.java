package com.claimsurex.fraudchecks.service;

import com.claimsurex.fraudchecks.dto.FraudSummaryResponse;
import com.claimsurex.fraudchecks.entity.ComplianceRecord;
import com.claimsurex.fraudchecks.entity.FraudCheck;
import com.claimsurex.fraudchecks.enums.CheckType;
import com.claimsurex.fraudchecks.enums.ComplianceResult;
import com.claimsurex.fraudchecks.enums.FraudSeverity;
import com.claimsurex.fraudchecks.enums.FraudStatus;
import com.claimsurex.fraudchecks.exception.ResourceNotFoundException;
import com.claimsurex.fraudchecks.repository.ComplianceRecordRepository;
import com.claimsurex.fraudchecks.repository.FraudCheckRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FraudSummaryServiceImpl
        implements FraudSummaryService {

    private final FraudCheckRepository
            fraudCheckRepository;
    private final ComplianceRecordRepository
            complianceRecordRepository;

    @Autowired
    public FraudSummaryServiceImpl(
            FraudCheckRepository fraudCheckRepository,
            ComplianceRecordRepository
                    complianceRecordRepository) {
        this.fraudCheckRepository = fraudCheckRepository;
        this.complianceRecordRepository =
                complianceRecordRepository;
    }

    @Override
    public FraudSummaryResponse getFraudSummaryByClaimId(
            Long claimId) {

        // ── Step 1: Fetch all data ────────────────────────
        List<FraudCheck> fraudChecks =
                fraudCheckRepository
                        .findByClaimId(claimId);

        List<ComplianceRecord> complianceRecords =
                complianceRecordRepository
                        .findByClaimId(claimId);

        // If no data found in either table
        if (fraudChecks.isEmpty()
                && complianceRecords.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No fraud data found"
                            + " for claim id: " + claimId);
        }

        // ── Step 2: Build FraudCheck Summary ──────────────
        int totalFraudChecks = fraudChecks.size();

        int openFraudChecks = 0;
        int criticalFraudChecks = 0;
        int escalatedFraudChecks = 0;

        for (FraudCheck fraudCheck : fraudChecks) {
            if (fraudCheck.getStatus()
                    == FraudStatus.OPEN) {
                openFraudChecks++;
            }
            if (fraudCheck.getSeverity()
                    == FraudSeverity.CRITICAL) {
                criticalFraudChecks++;
            }
            if (fraudCheck.getStatus()
                    == FraudStatus.ESCALATED) {
                escalatedFraudChecks++;
            }
        }

        // ── Step 3: Build Compliance Summary ──────────────
        int totalComplianceChecks =
                complianceRecords.size();

        int passedComplianceChecks = 0;
        int failedComplianceChecks = 0;
        boolean isKycDone = false;
        boolean isAmlDone = false;
        boolean isRegulatoryDone = false;

        for (ComplianceRecord record : complianceRecords) {
            if (record.getResult()
                    == ComplianceResult.PASS) {
                passedComplianceChecks++;
            }
            if (record.getResult()
                    == ComplianceResult.FAIL) {
                failedComplianceChecks++;
            }
            if (record.getCheckType()
                    == CheckType.KYC) {
                isKycDone = true;
            }
            if (record.getCheckType()
                    == CheckType.AML) {
                isAmlDone = true;
            }
            if (record.getCheckType()
                    == CheckType.REGULATORY) {
                isRegulatoryDone = true;
            }
        }

        // ── Step 4: Compute Overall Risk Level ────────────
        String overallRiskLevel =
                computeOverallRiskLevel(
                        criticalFraudChecks,
                        openFraudChecks,
                        escalatedFraudChecks,
                        failedComplianceChecks);

        // ── Step 5: Build Status Message ──────────────────
        String fraudStatusMessage =
                buildFraudStatusMessage(
                        openFraudChecks,
                        criticalFraudChecks,
                        escalatedFraudChecks,
                        failedComplianceChecks,
                        isKycDone,
                        isAmlDone,
                        isRegulatoryDone);

        // ── Step 6: Build Response ─────────────────────────
        FraudSummaryResponse response =
                new FraudSummaryResponse();

        response.setClaimId(claimId);
        response.setTotalFraudChecks(totalFraudChecks);
        response.setOpenFraudChecks(openFraudChecks);
        response.setCriticalFraudChecks(
                criticalFraudChecks);
        response.setEscalatedFraudChecks(
                escalatedFraudChecks);
        response.setTotalComplianceChecks(
                totalComplianceChecks);
        response.setPassedComplianceChecks(
                passedComplianceChecks);
        response.setFailedComplianceChecks(
                failedComplianceChecks);
        response.setKycDone(isKycDone);
        response.setAmlDone(isAmlDone);
        response.setRegulatoryDone(isRegulatoryDone);
        response.setOverallRiskLevel(overallRiskLevel);
        response.setFraudStatusMessage(
                fraudStatusMessage);

        return response;
    }

    // ── Private Method 1: Compute Overall Risk Level ──────
    private String computeOverallRiskLevel(
            int criticalFraudChecks,
            int openFraudChecks,
            int escalatedFraudChecks,
            int failedComplianceChecks) {

        // CRITICAL — if any critical fraud check exists
        if (criticalFraudChecks > 0) {
            return "CRITICAL";
        }

        // HIGH — if escalated fraud checks exist
        // or compliance checks failed
        if (escalatedFraudChecks > 0
                || failedComplianceChecks > 0) {
            return "HIGH";
        }

        // MEDIUM — if open fraud checks exist
        if (openFraudChecks > 0) {
            return "MEDIUM";
        }

        // LOW — no fraud checks and all passed
        return "LOW";
    }

    // ── Private Method 2: Build Status Message ────────────
    private String buildFraudStatusMessage(
            int openFraudChecks,
            int criticalFraudChecks,
            int escalatedFraudChecks,
            int failedComplianceChecks,
            boolean isKycDone,
            boolean isAmlDone,
            boolean isRegulatoryDone) {

        // Priority 1 — Critical fraud
        if (criticalFraudChecks > 0) {
            return "CRITICAL FRAUD DETECTED — "
                    + criticalFraudChecks
                    + " critical fraud check(s) found."
                    + " Immediate action required."
                    + " Do NOT proceed to adjudication.";
        }

        // Priority 2 — Escalated fraud
        if (escalatedFraudChecks > 0) {
            return "ESCALATED — "
                    + escalatedFraudChecks
                    + " fraud check(s) escalated."
                    + " Senior review required.";
        }

        // Priority 3 — Failed compliance
        if (failedComplianceChecks > 0) {
            return "COMPLIANCE FAILED — "
                    + failedComplianceChecks
                    + " compliance check(s) failed."
                    + " Cannot proceed to adjudication.";
        }

        // Priority 4 — Open fraud checks
        if (openFraudChecks > 0) {
            return "UNDER REVIEW — "
                    + openFraudChecks
                    + " fraud check(s) still open."
                    + " Resolve before adjudication.";
        }

        // Priority 5 — Missing compliance checks
        if (!isKycDone || !isAmlDone
                || !isRegulatoryDone) {
            return "INCOMPLETE — "
                    + "Not all compliance checks done."
                    + " KYC: " + (isKycDone ? "✓" : "✗")
                    + " AML: " + (isAmlDone ? "✓" : "✗")
                    + " Regulatory: "
                    + (isRegulatoryDone ? "✓" : "✗");
        }

        // All clear
        return "CLEARED FOR ADJUDICATION — "
                + "No fraud detected."
                + " All compliance checks passed."
                + " Refer to Module 2.5.";
    }
}
