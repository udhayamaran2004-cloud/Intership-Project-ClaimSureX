package com.claimsurex.settlementpaymentservice.client;

import com.claimsurex.settlementpaymentservice.client.dto.FnolClaimResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "fnol-service1")
public interface FnolServiceClient {

    @GetMapping("/api/fnol/claims/{claimId}")
    FnolClaimResponse getClaimById(@PathVariable("claimId") Long claimId);
}

