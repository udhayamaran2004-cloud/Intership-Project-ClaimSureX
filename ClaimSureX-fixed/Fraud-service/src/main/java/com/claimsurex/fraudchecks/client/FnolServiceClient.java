package com.claimsurex.fraudchecks.client;

import com.claimsurex.fraudchecks.dto.ClaimResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign client for communicating with FNOL Service.
 * This allows Fraud Check Service to retrieve claim details from FNOL Service via service discovery.
 */
@FeignClient(name = "fnol-service1")
public interface FnolServiceClient {

    /**
     * Get claim details by claim ID
     */
    @GetMapping("/api/fnol/claims/{claimId}")
    ClaimResponseDTO getClaimById(
            @PathVariable("claimId") Long claimId);
}

