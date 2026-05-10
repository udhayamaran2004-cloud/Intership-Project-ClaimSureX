package com.claimsurex.fnolservice1.client;

import com.claimsurex.fnolservice1.client.dto.AssessmentSummaryResponse;
import com.claimsurex.fnolservice1.client.dto.ClaimAssessmentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "claim-assessment-service")
public interface AssessmentServiceClient {

    @GetMapping("/api/claims/{claimId}/summary")
    AssessmentSummaryResponse getClaimSummaryByClaimId(@PathVariable("claimId") Long claimId);

    @GetMapping("/api/assessments/claim/{claimId}")
    List<ClaimAssessmentResponse> getAssessmentsByClaimId(@PathVariable("claimId") Long claimId);
}

