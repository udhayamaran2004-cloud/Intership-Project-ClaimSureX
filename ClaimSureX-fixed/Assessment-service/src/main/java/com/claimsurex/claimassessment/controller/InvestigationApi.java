package com.claimsurex.claimassessment.controller;

import com.claimsurex.claimassessment.dto.InvestigationRequest;
import com.claimsurex.claimassessment.dto.InvestigationResponse;
import com.claimsurex.claimassessment.enums.InvestigationStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface InvestigationApi {

    // ── CRUD ──────────────────────────────────────────────
    ResponseEntity<InvestigationResponse> createInvestigation(
            InvestigationRequest request);

    ResponseEntity<List<InvestigationResponse>> getAllInvestigations();

    ResponseEntity<InvestigationResponse> getInvestigationById(Long id);

    ResponseEntity<List<InvestigationResponse>> getInvestigationsByClaimId(
            Long claimId);

    ResponseEntity<List<InvestigationResponse>> getInvestigationsByStatus(
            InvestigationStatus status);

    ResponseEntity<List<InvestigationResponse>> getHighRiskInvestigations(
            Integer minRiskScore);

    ResponseEntity<InvestigationResponse> updateInvestigation(
            Long id, InvestigationRequest request);

    ResponseEntity<String> deleteInvestigation(Long id);
}