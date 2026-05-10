package com.claimsurex.analyticsservice.client;

import com.claimsurex.analyticsservice.client.dto.PolicyResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "policyService")
public interface PolicyServiceClient {

    @GetMapping("/api/policies")
    List<PolicyResponse> getAllPolicies();
}

