package com.claimsurex.fraudchecks.service;

import com.claimsurex.fraudchecks.dto.ClaimResponseDTO;
import com.claimsurex.fraudchecks.entity.FraudCheck;
import com.claimsurex.fraudchecks.enums.FraudSeverity;
import com.claimsurex.fraudchecks.enums.FraudStatus;

import java.util.List;

public interface FraudCheckService {

    // ── CRUD ──────────────────────────────────────────────
    FraudCheck createFraudCheck(FraudCheck fraudCheck);

    List<FraudCheck> getAllFraudChecks();

    FraudCheck getFraudCheckById(Long id);

    List<FraudCheck> getFraudChecksByClaimId(Long claimId);

    List<FraudCheck> getFraudChecksBySeverity(
            FraudSeverity severity);

    List<FraudCheck> getFraudChecksByStatus(
            FraudStatus status);

    FraudCheck updateFraudCheck(Long id,
                                FraudCheck fraudCheck);

    void deleteFraudCheck(Long id);

    // ── Computations ──────────────────────────────────────
    List<FraudCheck> getOpenFraudChecksByClaimId(
            Long claimId);

    List<FraudCheck> getCriticalFraudChecksByClaimId(
            Long claimId);

    // ── Feign Client Integration - FNOL Service ──────────
    ClaimResponseDTO getClaimDetailsFromFnol(Long claimId);
}