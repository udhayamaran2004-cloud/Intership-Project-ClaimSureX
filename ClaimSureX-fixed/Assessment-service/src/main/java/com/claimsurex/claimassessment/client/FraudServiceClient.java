package com.claimsurex.claimassessment.client;

import com.claimsurex.claimassessment.client.dto.FraudSummaryClientResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "fraud-checks-service", contextId = "fraudServiceClient")
public interface FraudServiceClient {

    @GetMapping("/api/fraud/{claimId}/summary")
    FraudSummaryClientResponse getFraudSummaryByClaimId(
            @PathVariable("claimId") Long claimId);
}

