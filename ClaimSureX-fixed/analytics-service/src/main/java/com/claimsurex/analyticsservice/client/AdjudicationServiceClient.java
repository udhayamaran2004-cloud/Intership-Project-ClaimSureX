package com.claimsurex.analyticsservice.client;

import com.claimsurex.analyticsservice.client.dto.AdjudicationResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "claim-adjudication-service")
public interface AdjudicationServiceClient {

    @GetMapping("/api/adjudications")
    List<AdjudicationResponse> getAllAdjudications();
}

