package com.claimsurex.fnolservice1.client;

import com.claimsurex.fnolservice1.client.dto.PolicySummaryResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "policyService")
public interface PolicyServiceClient {

    @GetMapping("/api/policies/{policyId}")
    PolicySummaryResponse getPolicyById(@PathVariable("policyId") Long policyId);
}

