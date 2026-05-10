package com.claimsurex.claimassessment.service;

import com.claimsurex.claimassessment.dto.FraudCheckRequestDTO;
import com.claimsurex.claimassessment.dto.FraudCheckResponseDTO;
import com.claimsurex.claimassessment.entity.Assessment;
import com.claimsurex.claimassessment.enums.AssessmentStatus;

import java.math.BigDecimal;
import java.util.List;

public interface AssessmentService {

    // ── CRUD ──────────────────────────────────────────────
    Assessment createAssessment(Assessment assessment);

    List<Assessment> getAllAssessments();

    Assessment getAssessmentById(Long id);

    List<Assessment> getAssessmentsByClaimId(Long claimId);

    List<Assessment> getAssessmentsByStatus(AssessmentStatus status);

    Assessment updateAssessment(Long id, Assessment assessment);

    void deleteAssessment(Long id);

    // ── Computation ───────────────────────────────────────
    BigDecimal getTotalEstimatedLossByClaimId(Long claimId);

    // ── Feign Client Integration - Fraud Service ─────────
    List<FraudCheckResponseDTO> getFraudChecksByClaimIdFromFraudService(Long claimId);

    FraudCheckResponseDTO createFraudCheckInFraudService(FraudCheckRequestDTO fraudCheckRequest);
}