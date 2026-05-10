package com.claimsurex.analyticsservice.client;

import com.claimsurex.analyticsservice.client.dto.FnolClaimResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "fnol-service1")
public interface FnolServiceClient {

    @GetMapping("/api/fnol/claims")
    List<FnolClaimResponse> getAllClaims();
}

