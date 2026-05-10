package com.claimsurex.fnolservice1.service;

import com.claimsurex.fnolservice1.client.AssessmentServiceClient;
import com.claimsurex.fnolservice1.client.NotificationServiceClient;
import com.claimsurex.fnolservice1.client.PolicyServiceClient;
import com.claimsurex.fnolservice1.client.dto.AssessmentSummaryResponse;
import com.claimsurex.fnolservice1.client.dto.NotificationRequest;
import com.claimsurex.fnolservice1.client.dto.ClaimAssessmentResponse;
import com.claimsurex.fnolservice1.client.dto.PolicySummaryResponse;
import com.claimsurex.fnolservice1.dto.ClaimRequest;
import com.claimsurex.fnolservice1.dto.ClaimResponse;
import com.claimsurex.fnolservice1.entity.Claim;
import com.claimsurex.fnolservice1.entity.Claim.ClaimStatus;
import com.claimsurex.fnolservice1.exception.AssessmentServiceUnavailableException;
import com.claimsurex.fnolservice1.exception.PolicyServiceUnavailableException;
import com.claimsurex.fnolservice1.exception.ResourceNotFoundException;
import feign.FeignException;
import com.claimsurex.fnolservice1.repository.ClaimRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final PolicyServiceClient policyServiceClient;
    private final AssessmentServiceClient assessmentServiceClient;
    private final NotificationServiceClient notificationServiceClient;

    // Seeded staff user IDs that should be alerted on every new claim.
    // Matches gateway_users seed: 2=manager, 3=agent, 4=adjuster, 5=investigator.
    // (Hardcoded for the demo; in production this would be a role-lookup
    // against the gateway's user store.)
    private static final long[] STAFF_TO_NOTIFY_ON_NEW_CLAIM = { 2L, 4L, 5L };

    // File a new claim
    public ClaimResponse fileClaim(ClaimRequest request) {
        log.info("Filing new claim for policyId: {}",
                request.getPolicyId());
        validatePolicyExists(request.getPolicyId());
        Claim claim = new Claim();
        claim.setPolicyId(request.getPolicyId());
        claim.setReportedByUserId(request.getReportedByUserId());
        claim.setLossDate(request.getLossDate());
        claim.setLossType(request.getLossType());
        claim.setLossDescription(request.getLossDescription());
        ClaimResponse response =
                mapToClaimResponse(claimRepository.save(claim));
        log.info("Claim filed successfully with ID: {}",
                response.getClaimId());

        // 1) Confirmation to the customer / submitter
        sendNotification(response.getReportedByUserId(),
                "Your claim #" + response.getClaimId() + " has been filed successfully and is under review.",
                "CLAIM");

        // 2) Fan-out alert to staff so the new claim is visible immediately.
        // Each notification is best-effort: if NotificationService is down or
        // a single user fails, the others still get sent.
        String staffMsg = "New claim #" + response.getClaimId()
                + " filed by user " + response.getReportedByUserId()
                + " on policy " + response.getPolicyId()
                + " (" + response.getLossType() + "). Awaiting assessment.";
        for (long staffId : STAFF_TO_NOTIFY_ON_NEW_CLAIM) {
            sendNotification(staffId, staffMsg, "CLAIM");
        }

        return response;
    }

    private void validatePolicyExists(Long policyId) {
        try {
            PolicySummaryResponse policy = policyServiceClient.getPolicyById(policyId);
            if (policy == null || policy.getPolicyId() == null) {
                throw new ResourceNotFoundException("Policy not found with ID: " + policyId);
            }
        } catch (FeignException.NotFound ex) {
            throw new ResourceNotFoundException("Policy not found with ID: " + policyId);
        } catch (FeignException ex) {
            throw new PolicyServiceUnavailableException("Policy service is currently unavailable");
        }
    }

    public AssessmentSummaryResponse getAssessmentSummaryByClaimId(Long claimId) {
        ensureClaimExists(claimId);
        try {
            return assessmentServiceClient.getClaimSummaryByClaimId(claimId);
        } catch (FeignException.NotFound ex) {
            throw new ResourceNotFoundException("Assessment summary not found for claim ID: " + claimId);
        } catch (FeignException ex) {
            throw new AssessmentServiceUnavailableException("Assessment service is currently unavailable");
        }
    }

    public List<ClaimAssessmentResponse> getAssessmentsByClaimId(Long claimId) {
        ensureClaimExists(claimId);
        try {
            return assessmentServiceClient.getAssessmentsByClaimId(claimId);
        } catch (FeignException.NotFound ex) {
            throw new ResourceNotFoundException("No assessments found for claim ID: " + claimId);
        } catch (FeignException ex) {
            throw new AssessmentServiceUnavailableException("Assessment service is currently unavailable");
        }
    }

    private void ensureClaimExists(Long claimId) {
        if (!claimRepository.existsById(claimId)) {
            throw new ResourceNotFoundException("Claim not found with ID: " + claimId);
        }
    }

    // Get claim by ID
    public ClaimResponse getClaimById(Long claimId) {
        log.info("Fetching claim with ID: {}", claimId);
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> {
                    log.error("Claim not found with ID: {}", claimId);
                    return new ResourceNotFoundException(
                            "Claim not found with ID: " + claimId);
                });
        return mapToClaimResponse(claim);
    }

    // Get all claims
    public List<ClaimResponse> getAllClaims() {
        log.info("Fetching all claims");
        List<ClaimResponse> claims = claimRepository.findAll()
                .stream()
                .map(this::mapToClaimResponse)
                .collect(Collectors.toList());
        log.info("Total claims found: {}", claims.size());
        return claims;
    }

    // Get claims reported by a specific user (for customer self-service views)
    public List<ClaimResponse> getClaimsByUser(Long userId) {
        log.info("Fetching claims for reportedByUserId: {}", userId);
        List<ClaimResponse> claims = claimRepository.findByReportedByUserId(userId)
                .stream()
                .map(this::mapToClaimResponse)
                .collect(Collectors.toList());
        log.info("Found {} claims for reportedByUserId: {}", claims.size(), userId);
        return claims;
    }

    // Get claims by policy ID
    public List<ClaimResponse> getClaimsByPolicy(Long policyId) {
        log.info("Fetching claims for policyId: {}", policyId);
        List<ClaimResponse> claims =
                claimRepository.findByPolicyId(policyId)
                        .stream()
                        .map(this::mapToClaimResponse)
                        .collect(Collectors.toList());
        log.info("Found {} claims for policyId: {}",
                claims.size(), policyId);
        return claims;
    }

    // Get claims by status
    public List<ClaimResponse> getClaimsByStatus(String status) {
        log.info("Fetching claims with status: {}", status);
        List<ClaimResponse> claims = claimRepository
                .findByStatus(ClaimStatus.valueOf(status.toUpperCase()))
                .stream()
                .map(this::mapToClaimResponse)
                .collect(Collectors.toList());
        log.info("Found {} claims with status: {}",
                claims.size(), status);
        return claims;
    }

    // Update claim status
    public ClaimResponse updateClaimStatus(
            Long claimId, String status) {
        log.info("Updating claim ID: {} to status: {}",
                claimId, status);
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> {
                    log.error("Claim not found with ID: {}", claimId);
                    return new ResourceNotFoundException(
                            "Claim not found with ID: " + claimId);
                });
        claim.setStatus(ClaimStatus.valueOf(status.toUpperCase()));
        ClaimResponse response =
                mapToClaimResponse(claimRepository.save(claim));
        log.info("Claim ID: {} updated to status: {}",
                claimId, status);
        sendNotification(response.getReportedByUserId(),
                "Your claim #" + claimId + " status has been updated to: " + status + ".",
                "CLAIM");
        return response;
    }

    // Delete claim
    public void deleteClaim(Long claimId) {
        log.info("Deleting claim with ID: {}", claimId);
        if (!claimRepository.existsById(claimId)) {
            log.error("Claim not found with ID: {}", claimId);
            throw new ResourceNotFoundException(
                    "Claim not found with ID: " + claimId);
        }
        claimRepository.deleteById(claimId);
        log.info("Claim deleted successfully with ID: {}", claimId);
    }

    // ── Notification ─────────────────────────────────────────────────

    private void sendNotification(Long userId, String message, String category) {
        try {
            NotificationRequest request = NotificationRequest.builder()
                    .userId(userId)
                    .message(message)
                    .category(category)
                    .status("UNREAD")
                    .build();
            notificationServiceClient.sendNotification(request);
            log.info("Notification sent to userId: {}", userId);
        } catch (Exception ex) {
            log.warn("Failed to send notification to userId: {}. Cause: {}", userId, ex.getMessage());
        }
    }

    // ── Mapper ───────────────────────────────────────────────────────

    private ClaimResponse mapToClaimResponse(Claim claim) {
        ClaimResponse response = new ClaimResponse();
        response.setClaimId(claim.getClaimId());
        response.setPolicyId(claim.getPolicyId());
        response.setReportedByUserId(claim.getReportedByUserId());
        response.setLossDate(claim.getLossDate());
        response.setLossType(claim.getLossType());
        response.setLossDescription(claim.getLossDescription());
        response.setReportedDate(claim.getReportedDate());
        response.setStatus(claim.getStatus());
        return response;
    }
}