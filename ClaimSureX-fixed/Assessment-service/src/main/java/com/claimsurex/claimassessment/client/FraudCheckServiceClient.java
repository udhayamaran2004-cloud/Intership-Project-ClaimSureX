package com.claimsurex.claimassessment.client;

import com.claimsurex.claimassessment.dto.FraudCheckRequestDTO;
import com.claimsurex.claimassessment.dto.FraudCheckResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Feign client for communicating with Fraud Check Service.
 * This allows Assessment Service to call Fraud Check Service endpoints via service discovery.
 */
@FeignClient(name = "fraud-checks-service", contextId = "fraudCheckServiceClient", path = "/api/fraud-checks")
public interface FraudCheckServiceClient {

    /**
     * Create a new fraud check
     */
    @PostMapping
    ResponseEntity<FraudCheckResponseDTO> createFraudCheck(
            @RequestBody FraudCheckRequestDTO request);

    /**
     * Get all fraud checks
     */
    @GetMapping
    ResponseEntity<List<FraudCheckResponseDTO>> getAllFraudChecks();

    /**
     * Get fraud check by ID
     */
    @GetMapping("/{id}")
    ResponseEntity<FraudCheckResponseDTO> getFraudCheckById(@PathVariable("id") Long id);

    /**
     * Get fraud checks by claim ID
     */
    @GetMapping("/claim/{claimId}")
    ResponseEntity<List<FraudCheckResponseDTO>> getFraudChecksByClaimId(
            @PathVariable("claimId") Long claimId);

    /**
     * Get open fraud checks by claim ID
     */
    @GetMapping("/claim/{claimId}/open")
    ResponseEntity<List<FraudCheckResponseDTO>> getOpenFraudChecksByClaimId(
            @PathVariable("claimId") Long claimId);

    /**
     * Get critical fraud checks by claim ID
     */
    @GetMapping("/claim/{claimId}/critical")
    ResponseEntity<List<FraudCheckResponseDTO>> getCriticalFraudChecksByClaimId(
            @PathVariable("claimId") Long claimId);

    /**
     * Update fraud check
     */
    @PutMapping("/{id}")
    ResponseEntity<FraudCheckResponseDTO> updateFraudCheck(
            @PathVariable("id") Long id,
            @RequestBody FraudCheckRequestDTO request);

    /**
     * Delete fraud check
     */
    @DeleteMapping("/{id}")
    ResponseEntity<String> deleteFraudCheck(@PathVariable("id") Long id);
}

