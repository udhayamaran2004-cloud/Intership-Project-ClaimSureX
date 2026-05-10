package com.claimsurex.settlementpaymentservice.client;

import com.claimsurex.settlementpaymentservice.client.dto.AdjudicationResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "claim-adjudication-service")
public interface AdjudicationServiceClient {

    /**
     * Fetch all adjudications for a given claimId.
     * Used by settlement-service to verify an approved adjudication exists
     * before creating a settlement.
     */
    @GetMapping("/api/adjudications/claim/{claimId}")
    List<AdjudicationResponse> getAdjudicationsByClaimId(
            @PathVariable("claimId") Long claimId);
}

