package com.claimsurex.claimassessment.controller;

import com.claimsurex.claimassessment.dto.AssessmentRequest;
import com.claimsurex.claimassessment.dto.AssessmentResponse;
import com.claimsurex.claimassessment.enums.AssessmentStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;

public interface AssessmentApi {

    // ── CRUD ──────────────────────────────────────────────
    ResponseEntity<AssessmentResponse> createAssessment(
            AssessmentRequest request);

    ResponseEntity<List<AssessmentResponse>> getAllAssessments();

    ResponseEntity<AssessmentResponse> getAssessmentById(Long id);

    ResponseEntity<List<AssessmentResponse>> getAssessmentsByClaimId(
            Long claimId);

    ResponseEntity<List<AssessmentResponse>> getAssessmentsByStatus(
            AssessmentStatus status);

    ResponseEntity<AssessmentResponse> updateAssessment(
            Long id, AssessmentRequest request);

    ResponseEntity<String> deleteAssessment(Long id);

    // ── Computation ───────────────────────────────────────
    ResponseEntity<BigDecimal> getTotalEstimatedLossByClaimId(Long claimId);
}