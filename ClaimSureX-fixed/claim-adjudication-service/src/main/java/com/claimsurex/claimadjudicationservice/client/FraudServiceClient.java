package com.claimsurex.claimadjudicationservice.client;

import com.claimsurex.claimadjudicationservice.client.dto.FraudCheckResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "fraud-checks-service")
public interface FraudServiceClient {

    @GetMapping("/api/fraud-checks/claim/{claimId}")
    List<FraudCheckResponse> getFraudChecksByClaimId(@PathVariable("claimId") Long claimId);
}

