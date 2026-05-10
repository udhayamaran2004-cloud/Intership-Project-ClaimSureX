package com.claimsurex.claimassessment.client;

import com.claimsurex.claimassessment.client.dto.FnolClaimResponse;
import com.claimsurex.claimassessment.client.dto.FnolDocumentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "fnol-service1")
public interface FnolServiceClient {

    @GetMapping("/api/fnol/claims/{claimId}")
    FnolClaimResponse getClaimById(@PathVariable("claimId") Long claimId);

    @GetMapping("/api/fnol/documents/{claimId}")
    List<FnolDocumentResponse> getDocumentsByClaimId(
            @PathVariable("claimId") Long claimId);
}

