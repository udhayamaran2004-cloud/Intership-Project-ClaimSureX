package com.claimsurex.analyticsservice.client;

import com.claimsurex.analyticsservice.client.dto.FraudCheckResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "fraud-checks-service")
public interface FraudServiceClient {

    @GetMapping("/api/fraud-checks")
    List<FraudCheckResponse> getAllFraudChecks();
}

