package com.claimsurex.claimassessment.service;

import com.claimsurex.claimassessment.client.FraudServiceClient;
import com.claimsurex.claimassessment.client.FnolServiceClient;
import com.claimsurex.claimassessment.client.dto.FnolDocumentResponse;
import com.claimsurex.claimassessment.client.dto.FraudSummaryClientResponse;
import com.claimsurex.claimassessment.dto.ClaimSummaryResponse;
import com.claimsurex.claimassessment.entity.Assessment;
import com.claimsurex.claimassessment.entity.AdjusterTask;
import com.claimsurex.claimassessment.entity.Investigation;
import com.claimsurex.claimassessment.enums.AssessmentStatus;
import com.claimsurex.claimassessment.enums.TaskStatus;
import com.claimsurex.claimassessment.exception.FraudServiceUnavailableException;
import com.claimsurex.claimassessment.exception.ResourceNotFoundException;
import com.claimsurex.claimassessment.repository.AdjusterTaskRepository;
import com.claimsurex.claimassessment.repository.AssessmentRepository;
import com.claimsurex.claimassessment.repository.InvestigationRepository;
import feign.FeignException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Service
public class ClaimSummaryServiceImpl implements ClaimSummaryService {

    private final AssessmentRepository assessmentRepository;
    private final InvestigationRepository investigationRepository;
    private final AdjusterTaskRepository adjusterTaskRepository;
    private final FraudServiceClient fraudServiceClient;
    private final FnolServiceClient fnolServiceClient;

    // ── High risk threshold ───────────────────────────────
    private static final int HIGH_RISK_THRESHOLD = 7;

    @Autowired
    public ClaimSummaryServiceImpl(
            AssessmentRepository assessmentRepository,
            InvestigationRepository investigationRepository,
            AdjusterTaskRepository adjusterTaskRepository,
            FraudServiceClient fraudServiceClient,
            FnolServiceClient fnolServiceClient) {
        this.assessmentRepository = assessmentRepository;
        this.investigationRepository = investigationRepository;
        this.adjusterTaskRepository = adjusterTaskRepository;
        this.fraudServiceClient = fraudServiceClient;
        this.fnolServiceClient = fnolServiceClient;
    }

    @Override
    public List<FnolDocumentResponse> getClaimDocumentsByClaimId(Long claimId) {
        try {
            List<FnolDocumentResponse> documents = fnolServiceClient.getDocumentsByClaimId(claimId);
            return documents != null ? documents : Collections.emptyList();
        } catch (FeignException.NotFound ex) {
            throw new ResourceNotFoundException("Claim not found with id: " + claimId);
        } catch (FeignException ex) {
            throw new IllegalArgumentException("FNOL service is currently unavailable");
        }
    }

    // ── Get Claim Summary ─────────────────────────────────
    @Override
    public ClaimSummaryResponse getClaimSummaryByClaimId(
            Long claimId) {

        // ── Step 1: Check if claim has any data ───────────
        List<Assessment> assessments =
                assessmentRepository.findByClaimId(claimId);

        List<Investigation> investigations =
                investigationRepository.findByClaimId(claimId);

        List<AdjusterTask> tasks =
                adjusterTaskRepository.findByClaimId(claimId);

        // If claim has no data in any of the 3 tables
        // then this claimId does not exist in our system
        if (assessments.isEmpty()
                && investigations.isEmpty()
                && tasks.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No data found for claim id: " + claimId);
        }

        // ── Step 2: Build Assessment Summary ──────────────

        // Total number of assessments for this claim
        int totalAssessmentCount = assessments.size();

        // Count how many are still PENDING
        int pendingAssessmentCount = 0;
        for (Assessment assessment : assessments) {
            if (assessment.getStatus()
                    == AssessmentStatus.PENDING) {
                pendingAssessmentCount++;
            }
        }

        // Get total estimated loss
        // Only COMPLETED assessments are counted
        BigDecimal totalEstimatedLoss =
                assessmentRepository
                        .getTotalEstimatedLossByClaimId(
                                claimId,
                                AssessmentStatus.COMPLETED);

        // ── Step 3: Build Investigation Summary ───────────

        // Total number of investigations for this claim
        int totalInvestigationCount = investigations.size();

        // Count how many have riskScore >= 7
        int highRiskInvestigationCount = 0;
        for (Investigation investigation : investigations) {
            if (investigation.getRiskScore()
                    >= HIGH_RISK_THRESHOLD) {
                highRiskInvestigationCount++;
            }
        }

        // ── Step 4: Build AdjusterTask Summary ────────────

        // Total number of tasks for this claim
        int totalTaskCount = tasks.size();

        // Count how many are still PENDING
        int pendingTaskCount = 0;
        for (AdjusterTask task : tasks) {
            if (task.getStatus() == TaskStatus.PENDING) {
                pendingTaskCount++;
            }
        }

        // Count overdue tasks
        // Overdue = status is PENDING
        // AND dueDate is before today
        List<AdjusterTask> overdueTasks =
                adjusterTaskRepository
                        .findByClaimIdAndStatusAndDueDateBefore(
                                claimId,
                                TaskStatus.PENDING,
                                LocalDate.now());

        int overdueTaskCount = overdueTasks.size();

        // ── Step 5: Build Claim Status Message ────────────
        String claimStatusMessage =
                buildClaimStatusMessage(
                        pendingAssessmentCount,
                        highRiskInvestigationCount,
                        pendingTaskCount,
                        overdueTaskCount);

        FraudSummaryClientResponse fraudSummary =
                fetchFraudSummary(claimId);

        // ── Step 6: Build and return response ─────────────
        ClaimSummaryResponse response =
                new ClaimSummaryResponse();

        response.setClaimId(claimId);
        response.setClaimDescription(
                getClaimDescription(claimId));
        response.setTotalEstimatedLoss(totalEstimatedLoss);
        response.setTotalAssessmentCount(totalAssessmentCount);
        response.setPendingAssessmentCount(
                pendingAssessmentCount);
        response.setTotalInvestigationCount(
                totalInvestigationCount);
        response.setHighRiskInvestigationCount(
                highRiskInvestigationCount);
        response.setTotalTaskCount(totalTaskCount);
        response.setPendingTaskCount(pendingTaskCount);
        response.setOverdueTaskCount(overdueTaskCount);
        response.setTotalFraudChecks(fraudSummary.getTotalFraudChecks());
        response.setFailedComplianceChecks(
                fraudSummary.getFailedComplianceChecks());
        response.setOverallRiskLevel(
                fraudSummary.getOverallRiskLevel());
        response.setFraudStatusMessage(
                fraudSummary.getFraudStatusMessage());
        response.setClaimStatusMessage(claimStatusMessage);

        return response;
    }

    private FraudSummaryClientResponse fetchFraudSummary(Long claimId) {
        try {
            FraudSummaryClientResponse fraudSummary =
                    fraudServiceClient.getFraudSummaryByClaimId(claimId);
            return fraudSummary != null ? fraudSummary : defaultFraudSummary(claimId);
        } catch (FeignException.NotFound ex) {
            return defaultFraudSummary(claimId);
        } catch (FeignException ex) {
            throw new FraudServiceUnavailableException(
                    "Fraud service is currently unavailable");
        }
    }

    private FraudSummaryClientResponse defaultFraudSummary(Long claimId) {
        FraudSummaryClientResponse defaultSummary =
                new FraudSummaryClientResponse();
        defaultSummary.setClaimId(claimId);
        defaultSummary.setTotalFraudChecks(0);
        defaultSummary.setFailedComplianceChecks(0);
        defaultSummary.setOverallRiskLevel("UNKNOWN");
        defaultSummary.setFraudStatusMessage(
                "Fraud summary is not available for this claim yet.");
        return defaultSummary;
    }

    // ── Get  Claim Description ───────────────────────

    private String getClaimDescription(Long claimId) {

        if (claimId == 1L) {
            return "Auto Insurance Claim — "
                    + "Vehicle rear end collision "
                    + "on 10-Jan-2025";
        } else if (claimId == 2L) {
            return "Home Insurance Claim — "
                    + "Storm roof damage "
                    + "on 15-Jan-2025";
        } else if (claimId == 3L) {
            return "Health Insurance Claim — "
                    + "Medical equipment flood damage "
                    + "on 18-Jan-2025";
        } else if (claimId == 4L) {
            return "Commercial Vehicle Claim — "
                    + "Total loss after accident "
                    + "on 20-Jan-2025";
        } else {
            return "Claim id: " + claimId
                    + " — details available "
                    + "in FNOL module 2.3";
        }
    }

    // ── Build Claim Status Message ─────────────────────────
    // Tells manager what action needs to be taken
    private String buildClaimStatusMessage(
            int pendingAssessmentCount,
            int highRiskInvestigationCount,
            int pendingTaskCount,
            int overdueTaskCount) {

        // Priority 1 — Overdue tasks
        if (overdueTaskCount > 0) {
            return "ACTION REQUIRED — "
                    + overdueTaskCount
                    + " task(s) are overdue."
                    + " Please follow up immediately.";
        }

        // Priority 2 — High risk fraud review
        if (highRiskInvestigationCount > 0) {
            return "FRAUD REVIEW REQUIRED — "
                    + highRiskInvestigationCount
                    + " high risk investigation(s) found."
                    + " Refer to Module 2.7 Fraud Checks.";
        }

        // Priority 3 — Pending assessments
        if (pendingAssessmentCount > 0) {
            return "IN PROGRESS — "
                    + pendingAssessmentCount
                    + " assessment(s) still pending."
                    + " Awaiting completion.";
        }

        // Priority 4 — Pending tasks
        if (pendingTaskCount > 0) {
            return "IN PROGRESS — "
                    + pendingTaskCount
                    + " task(s) still pending."
                    + " Complete before adjudication.";
        }

        // All clear — ready for adjudication
        return "READY FOR ADJUDICATION — "
                + "All assessments completed."
                + " No fraud risk detected."
                + " All tasks completed."
                + " Refer to Module 2.5.";
    }
}