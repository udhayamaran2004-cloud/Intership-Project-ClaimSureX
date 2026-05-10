package com.claimsurex.fraudchecks.controller;

import com.claimsurex.fraudchecks.dto.FraudCheckRequest;
import com.claimsurex.fraudchecks.dto.FraudCheckResponse;
import com.claimsurex.fraudchecks.enums.FraudSeverity;
import com.claimsurex.fraudchecks.enums.FraudStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface FraudCheckApi {

    ResponseEntity<FraudCheckResponse> createFraudCheck(
            FraudCheckRequest request);

    ResponseEntity<List<FraudCheckResponse>> getAllFraudChecks();

    ResponseEntity<FraudCheckResponse> getFraudCheckById(
            Long id);

    ResponseEntity<List<FraudCheckResponse>> getFraudChecksByClaimId(
            Long claimId);

    ResponseEntity<List<FraudCheckResponse>> getFraudChecksBySeverity(
            FraudSeverity severity);

    ResponseEntity<List<FraudCheckResponse>> getFraudChecksByStatus(
            FraudStatus status);

    ResponseEntity<FraudCheckResponse> updateFraudCheck(
            Long id, FraudCheckRequest request);

    ResponseEntity<String> deleteFraudCheck(Long id);

    ResponseEntity<List<FraudCheckResponse>> getOpenFraudChecksByClaimId(
            Long claimId);

    ResponseEntity<List<FraudCheckResponse>> getCriticalFraudChecksByClaimId(
            Long claimId);
}