package com.claimsurex.claimadjudicationservice.client;

import com.claimsurex.claimadjudicationservice.client.dto.AssessmentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "claim-assessment-service")
public interface AssessmentServiceClient {

    @GetMapping("/api/assessments/claim/{claimId}")
    List<AssessmentResponse> getAssessmentsByClaimId(@PathVariable("claimId") Long claimId);
}

