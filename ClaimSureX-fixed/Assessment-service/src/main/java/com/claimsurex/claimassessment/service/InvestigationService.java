package com.claimsurex.claimassessment.service;

import com.claimsurex.claimassessment.entity.Investigation;
import com.claimsurex.claimassessment.enums.InvestigationStatus;

import java.util.List;

public interface InvestigationService {

    // ── CRUD ──────────────────────────────────────────────
    Investigation createInvestigation(Investigation investigation);

    List<Investigation> getAllInvestigations();

    Investigation getInvestigationById(Long id);

    List<Investigation> getInvestigationsByClaimId(Long claimId);

    List<Investigation> getInvestigationsByStatus(
            InvestigationStatus status);

    List<Investigation> getHighRiskInvestigations(Integer minRiskScore);

    Investigation updateInvestigation(Long id,
                                      Investigation investigation);

    void deleteInvestigation(Long id);
}