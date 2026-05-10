package com.claimsurex.fraudchecks.service;

import com.claimsurex.fraudchecks.client.FnolServiceClient;
import com.claimsurex.fraudchecks.client.NotificationServiceClient;
import com.claimsurex.fraudchecks.client.PolicyServiceClient;
import com.claimsurex.fraudchecks.client.dto.NotificationRequest;
import com.claimsurex.fraudchecks.dto.ClaimResponseDTO;
import com.claimsurex.fraudchecks.dto.PolicySummaryDTO;
import com.claimsurex.fraudchecks.entity.FraudCheck;
import com.claimsurex.fraudchecks.enums.FraudSeverity;
import com.claimsurex.fraudchecks.enums.FraudStatus;
import com.claimsurex.fraudchecks.exception.ResourceNotFoundException;
import com.claimsurex.fraudchecks.repository.FraudCheckRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import feign.FeignException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

@Service
public class FraudCheckServiceImpl
        implements FraudCheckService {

    private static final Logger logger = Logger.getLogger(FraudCheckServiceImpl.class.getName());

    private final FraudCheckRepository
            fraudCheckRepository;

    private final FnolServiceClient fnolServiceClient;
    private final PolicyServiceClient policyServiceClient;
    private final NotificationServiceClient notificationServiceClient;

    // ── Max fraud checks per claim ────────────────────────
    private static final int MAX_FRAUD_CHECKS_PER_CLAIM
            = 5;

    // ── Min rule triggered length ─────────────────────────
    private static final int MIN_RULE_LENGTH = 10;

    @Autowired
    public FraudCheckServiceImpl(
            FraudCheckRepository fraudCheckRepository,
            FnolServiceClient fnolServiceClient,
            PolicyServiceClient policyServiceClient,
            NotificationServiceClient notificationServiceClient) {
        this.fraudCheckRepository = fraudCheckRepository;
        this.fnolServiceClient = fnolServiceClient;
        this.policyServiceClient = policyServiceClient;
        this.notificationServiceClient = notificationServiceClient;
    }

    // ── Create ────────────────────────────────────────────
    @Override
    public FraudCheck createFraudCheck(
            FraudCheck fraudCheck) {

        ClaimResponseDTO claimResponse = getClaimDetailsFromFnol(fraudCheck.getClaimId());
        validatePolicyExists(claimResponse.getPolicyId());

        // Business Rule 1:
        // RuleTriggered must be at least 10 characters
        if (fraudCheck.getRuleTriggered() == null
                || fraudCheck.getRuleTriggered()
                .trim().length() < MIN_RULE_LENGTH) {
            throw new IllegalArgumentException(
                    "Rule triggered must be at least "
                            + MIN_RULE_LENGTH + " characters");
        }

        // Business Rule 2:
        // FlaggedDate cannot be in the future
        if (fraudCheck.getFlaggedDate()
                .isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Flagged date cannot be"
                            + " in the future");
        }

        // Business Rule 3:
        // Cannot create duplicate fraud check
        // for same claim + same rule triggered
        List<FraudCheck> existing =
                fraudCheckRepository.findByClaimId(
                        fraudCheck.getClaimId());

        for (FraudCheck existingCheck : existing) {
            if (existingCheck.getRuleTriggered()
                    .equalsIgnoreCase(
                            fraudCheck.getRuleTriggered())) {
                throw new IllegalArgumentException(
                        "A fraud check with rule: "
                                + fraudCheck.getRuleTriggered()
                                + " already exists for claim id: "
                                + fraudCheck.getClaimId());
            }
        }

        // Business Rule 4:
        // Cannot have more than 5 fraud checks
        // for same claim
        int count = fraudCheckRepository
                .countByClaimId(fraudCheck.getClaimId());

        if (count >= MAX_FRAUD_CHECKS_PER_CLAIM) {
            throw new IllegalArgumentException(
                    "Cannot create more than "
                            + MAX_FRAUD_CHECKS_PER_CLAIM
                            + " fraud checks for claim id: "
                            + fraudCheck.getClaimId());
        }

        // Business Rule 5:
        // New fraud check always starts as OPEN
        fraudCheck.setStatus(FraudStatus.OPEN);

        // Business Rule 6:
        // CRITICAL severity auto sets
        // status to ESCALATED
        if (fraudCheck.getSeverity()
                == FraudSeverity.CRITICAL) {
            fraudCheck.setStatus(FraudStatus.ESCALATED);
        }

        FraudCheck saved = fraudCheckRepository.save(fraudCheck);
        // Notify the customer who filed the claim — previously the claimId was being
        // passed as the userId, which targeted a non-existent user so no one ever saw
        // fraud alerts.
        Long notifyUserId = resolveClaimReporterId(saved.getClaimId());
        if (notifyUserId != null) {
            sendNotification(notifyUserId,
                    "A fraud alert has been raised for claim #" + saved.getClaimId()
                            + ". Rule triggered: " + saved.getRuleTriggered()
                            + ". Severity: " + saved.getSeverity() + ".",
                    "FRAUD");
        }
        return saved;
    }

    private Long resolveClaimReporterId(Long claimId) {
        try {
            ClaimResponseDTO claim = fnolServiceClient.getClaimById(claimId);
            return claim != null ? claim.getReportedByUserId() : null;
        } catch (Exception ex) {
            logger.warning("Could not resolve reporter for claim #" + claimId
                    + " when sending fraud notification: " + ex.getMessage());
            return null;
        }
    }

    // ── Get All ───────────────────────────────────────────
    @Override
    public List<FraudCheck> getAllFraudChecks() {
        List<FraudCheck> fraudChecks =
                fraudCheckRepository.findAll();

        if (fraudChecks.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No fraud checks found");
        }

        List<FraudCheck> fraudCheckList =
                new ArrayList<>();
        for (FraudCheck fraudCheck : fraudChecks) {
            fraudCheckList.add(fraudCheck);
        }
        return fraudCheckList;
    }

    // ── Get By ID ─────────────────────────────────────────
    @Override
    public FraudCheck getFraudCheckById(Long id) {
        Optional<FraudCheck> fraudCheck =
                fraudCheckRepository.findById(id);

        if (!fraudCheck.isPresent()) {
            throw new ResourceNotFoundException(
                    "Fraud check not found with id: "
                            + id);
        }

        return fraudCheck.get();
    }

    // ── Get By Claim ID ───────────────────────────────────
    @Override
    public List<FraudCheck> getFraudChecksByClaimId(
            Long claimId) {
        List<FraudCheck> fraudChecks =
                fraudCheckRepository
                        .findByClaimId(claimId);

        if (fraudChecks.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No fraud checks found"
                            + " for claim id: " + claimId);
        }

        List<FraudCheck> fraudCheckList =
                new ArrayList<>();
        for (FraudCheck fraudCheck : fraudChecks) {
            fraudCheckList.add(fraudCheck);
        }
        return fraudCheckList;
    }

    // ── Get By Severity ───────────────────────────────────
    @Override
    public List<FraudCheck> getFraudChecksBySeverity(
            FraudSeverity severity) {
        List<FraudCheck> fraudChecks =
                fraudCheckRepository
                        .findBySeverity(severity);

        if (fraudChecks.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No fraud checks found"
                            + " with severity: " + severity);
        }

        List<FraudCheck> fraudCheckList =
                new ArrayList<>();
        for (FraudCheck fraudCheck : fraudChecks) {
            fraudCheckList.add(fraudCheck);
        }
        return fraudCheckList;
    }

    // ── Get By Status ─────────────────────────────────────
    @Override
    public List<FraudCheck> getFraudChecksByStatus(
            FraudStatus status) {
        List<FraudCheck> fraudChecks =
                fraudCheckRepository
                        .findByStatus(status);

        if (fraudChecks.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No fraud checks found"
                            + " with status: " + status);
        }

        List<FraudCheck> fraudCheckList =
                new ArrayList<>();
        for (FraudCheck fraudCheck : fraudChecks) {
            fraudCheckList.add(fraudCheck);
        }
        return fraudCheckList;
    }

    // ── Update ────────────────────────────────────────────
    @Override
    public FraudCheck updateFraudCheck(
            Long id, FraudCheck fraudCheck) {
        Optional<FraudCheck> fraudCheckFound =
                fraudCheckRepository.findById(id);

        if (!fraudCheckFound.isPresent()) {
            throw new ResourceNotFoundException(
                    "Fraud check not found with id: "
                            + id);
        }

        FraudCheck existing = fraudCheckFound.get();

        // Business Rule 7:
        // Cannot update a RESOLVED fraud check
        if (existing.getStatus()
                == FraudStatus.RESOLVED) {
            throw new IllegalArgumentException(
                    "Cannot update a resolved"
                            + " fraud check with id: " + id);
        }

        // Business Rule 8:
        // Status cannot go backwards
        // OPEN → UNDER_REVIEW → RESOLVED
        //      → ESCALATED
        if (existing.getStatus()
                == FraudStatus.UNDER_REVIEW
                && fraudCheck.getStatus()
                == FraudStatus.OPEN) {
            throw new IllegalArgumentException(
                    "Cannot move status backwards"
                            + " from UNDER_REVIEW to OPEN");
        }

        // Business Rule 9:
        // Cannot RESOLVE without notes
        if (fraudCheck.getStatus()
                == FraudStatus.RESOLVED) {
            if (fraudCheck.getRuleTriggered() == null
                    || fraudCheck.getRuleTriggered()
                    .trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Cannot resolve fraud check"
                                + " without rule triggered"
                                + " information");
            }
        }

        existing.setClaimId(fraudCheck.getClaimId());
        existing.setRuleTriggered(
                fraudCheck.getRuleTriggered());
        existing.setSeverity(fraudCheck.getSeverity());
        existing.setFlaggedDate(
                fraudCheck.getFlaggedDate());
        existing.setStatus(fraudCheck.getStatus());

        return fraudCheckRepository.save(existing);
    }

    // ── Delete ────────────────────────────────────────────
    @Override
    public void deleteFraudCheck(Long id) {
        Optional<FraudCheck> fraudCheck =
                fraudCheckRepository.findById(id);

        if (fraudCheck.isPresent()) {

            // Business Rule 10:
            // Cannot delete RESOLVED or ESCALATED
            if (fraudCheck.get().getStatus()
                    == FraudStatus.RESOLVED
                    || fraudCheck.get().getStatus()
                    == FraudStatus.ESCALATED) {
                throw new IllegalArgumentException(
                        "Cannot delete a resolved"
                                + " or escalated fraud check"
                                + " with id: " + id);
            }

            fraudCheckRepository.deleteById(id);
        } else {
            throw new ResourceNotFoundException(
                    "Fraud check not found with id: "
                            + id);
        }
    }

    // ── Computation 1: Open Fraud Checks ─────────────────
    @Override
    public List<FraudCheck> getOpenFraudChecksByClaimId(
            Long claimId) {
        List<FraudCheck> allChecks =
                fraudCheckRepository
                        .findByClaimId(claimId);

        if (allChecks.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No fraud checks found"
                            + " for claim id: " + claimId);
        }

        List<FraudCheck> openChecks =
                fraudCheckRepository
                        .findByClaimIdAndStatus(
                                claimId,
                                FraudStatus.OPEN);

        if (openChecks.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No open fraud checks found"
                            + " for claim id: " + claimId);
        }

        List<FraudCheck> openList = new ArrayList<>();
        for (FraudCheck fraudCheck : openChecks) {
            openList.add(fraudCheck);
        }
        return openList;
    }

    // ── Computation 2: Critical Fraud Checks ─────────────
    @Override
    public List<FraudCheck> getCriticalFraudChecksByClaimId(
            Long claimId) {
        List<FraudCheck> allChecks =
                fraudCheckRepository
                        .findByClaimId(claimId);

        if (allChecks.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No fraud checks found"
                            + " for claim id: " + claimId);
        }

        List<FraudCheck> criticalChecks =
                fraudCheckRepository
                        .findByClaimIdAndSeverity(
                                claimId,
                                FraudSeverity.CRITICAL);

        if (criticalChecks.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No critical fraud checks found"
                            + " for claim id: " + claimId);
        }

         List<FraudCheck> criticalList =
                 new ArrayList<>();
         for (FraudCheck fraudCheck : criticalChecks) {
             criticalList.add(fraudCheck);
         }
         return criticalList;
    }

    /**
     * Helper method to get claim details from FNOL Service
     * This method calls the FNOL Service via Feign client
     * to retrieve claim information for validation and enrichment
     */
    public ClaimResponseDTO getClaimDetailsFromFnol(Long claimId) {
        try {
            ClaimResponseDTO response = fnolServiceClient.getClaimById(claimId);
            if (response != null && response.getClaimId() != null) {
                logger.info("Successfully retrieved claim details from FNOL Service for claim ID: " + claimId);
                return response;
            } else {
                logger.warning("FNOL Service returned unsuccessful status for claim ID: " + claimId);
                throw new ResourceNotFoundException(
                        "Claim not found in FNOL Service for ID: " + claimId);
            }
        } catch (FeignException.NotFound ex) {
            throw new ResourceNotFoundException(
                    "Claim not found in FNOL Service for ID: " + claimId);
        } catch (Exception e) {
            logger.severe("Error retrieving claim details from FNOL Service: " + e.getMessage());
            throw new ResourceNotFoundException(
                    "Error retrieving claim from FNOL Service: " + e.getMessage());
        }
    }

    private void validatePolicyExists(Long policyId) {
        try {
            PolicySummaryDTO policy = policyServiceClient.getPolicyById(policyId);
            if (policy == null || policy.getPolicyId() == null) {
                throw new ResourceNotFoundException("Policy not found with ID: " + policyId);
            }
        } catch (FeignException.NotFound ex) {
            throw new ResourceNotFoundException("Policy not found with ID: " + policyId);
        } catch (FeignException ex) {
            throw new ResourceNotFoundException("Policy service is currently unavailable");
        }
    }

    // ── Notification ──────────────────────────────────────
    private void sendNotification(Long userId, String message, String category) {
        try {
            NotificationRequest request = NotificationRequest.builder()
                    .userId(userId)
                    .message(message)
                    .category(category)
                    .status("UNREAD")
                    .build();
            notificationServiceClient.sendNotification(request);
            logger.info("Notification sent to userId: " + userId);
        } catch (Exception ex) {
            logger.warning("Failed to send notification to userId: " + userId + ". Cause: " + ex.getMessage());
        }
    }
}