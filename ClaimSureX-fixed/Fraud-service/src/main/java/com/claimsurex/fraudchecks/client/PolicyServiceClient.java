package com.claimsurex.fraudchecks.client;

import com.claimsurex.fraudchecks.dto.PolicySummaryDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "policyService")
public interface PolicyServiceClient {

    @GetMapping("/api/policies/{policyId}")
    PolicySummaryDTO getPolicyById(@PathVariable("policyId") Long policyId);
}

