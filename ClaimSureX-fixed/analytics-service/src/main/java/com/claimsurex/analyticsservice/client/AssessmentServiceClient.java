package com.claimsurex.analyticsservice.client;

import com.claimsurex.analyticsservice.client.dto.AssessmentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "claim-assessment-service")
public interface AssessmentServiceClient {

    @GetMapping("/api/assessments")
    List<AssessmentResponse> getAllAssessments();
}

