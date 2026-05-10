package com.claimsurex.fnolservice1.controller;

import com.claimsurex.fnolservice1.client.dto.AssessmentSummaryResponse;
import com.claimsurex.fnolservice1.client.dto.ClaimAssessmentResponse;
import com.claimsurex.fnolservice1.dto.ClaimRequest;
import com.claimsurex.fnolservice1.dto.ClaimResponse;
import com.claimsurex.fnolservice1.service.ClaimService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/fnol")
@RequiredArgsConstructor
@Tag(name = "Claim Management",
        description = "APIs for filing and managing insurance claims")
public class ClaimController {

    private final ClaimService claimService;

    // 1. File a new claim
    @PostMapping("/claims")
    public ResponseEntity<ClaimResponse> fileClaim(
            @Valid @RequestBody ClaimRequest request) {
        log.info("REST request to file new claim");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(claimService.fileClaim(request));
    }

    // 2. Get all claims
    @GetMapping("/claims")
    public ResponseEntity<List<ClaimResponse>> getAllClaims() {
        log.info("REST request to get all claims");
        return ResponseEntity.ok(claimService.getAllClaims());
    }

    // 3. Get claim by ID
    @GetMapping("/claims/{claimId}")
    public ResponseEntity<ClaimResponse> getClaimById(
            @PathVariable Long claimId) {
        log.info("REST request to get claim by ID: {}", claimId);
        return ResponseEntity.ok(claimService.getClaimById(claimId));
    }

    // 3a. Get claims reported by a specific user (customer self-service)
    @GetMapping("/claims/user/{userId}")
    public ResponseEntity<List<ClaimResponse>> getClaimsByUser(
            @PathVariable Long userId) {
        log.info("REST request to get claims by reportedByUserId: {}", userId);
        return ResponseEntity.ok(claimService.getClaimsByUser(userId));
    }

    // 4. Get claims by policy
    @GetMapping("/claims/policy/{policyId}")
    public ResponseEntity<List<ClaimResponse>> getByPolicy(
            @PathVariable Long policyId) {
        log.info("REST request to get claims by policyId: {}",
                policyId);
        return ResponseEntity.ok(
                claimService.getClaimsByPolicy(policyId));
    }

    // 5. Get claims by status
    @GetMapping("/claims/status/{status}")
    public ResponseEntity<List<ClaimResponse>> getByStatus(
            @PathVariable String status) {
        log.info("REST request to get claims by status: {}", status);
        return ResponseEntity.ok(
                claimService.getClaimsByStatus(status));
    }

    // 5a. Get assessment summary for claim
    @GetMapping("/claims/{claimId}/assessment-summary")
    public ResponseEntity<AssessmentSummaryResponse> getAssessmentSummaryByClaimId(
            @PathVariable Long claimId) {
        log.info("REST request to get assessment summary for claim ID: {}", claimId);
        return ResponseEntity.ok(claimService.getAssessmentSummaryByClaimId(claimId));
    }

    // 5b. Get assessments for claim
    @GetMapping("/claims/{claimId}/assessments")
    public ResponseEntity<List<ClaimAssessmentResponse>> getAssessmentsByClaimId(
            @PathVariable Long claimId) {
        log.info("REST request to get assessments for claim ID: {}", claimId);
        return ResponseEntity.ok(claimService.getAssessmentsByClaimId(claimId));
    }

    // 6. Update claim status
    @PatchMapping("/claims/{claimId}/status")
    public ResponseEntity<ClaimResponse> updateStatus(
            @PathVariable Long claimId,
            @RequestParam String status) {
        log.info("REST request to update claim ID: {} to status: {}",
                claimId, status);
        return ResponseEntity.ok(
                claimService.updateClaimStatus(claimId, status));
    }

    // 7. Delete claim
    @DeleteMapping("/claims/{claimId}")
    public ResponseEntity<Void> deleteClaim(
            @PathVariable Long claimId) {
        log.info("REST request to delete claim ID: {}", claimId);
        claimService.deleteClaim(claimId);
        return ResponseEntity.noContent().build();
    }
}