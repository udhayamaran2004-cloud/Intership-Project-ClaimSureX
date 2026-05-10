package com.claimsurex.claimassessment.controller;

import com.claimsurex.claimassessment.client.dto.FnolDocumentResponse;
import com.claimsurex.claimassessment.dto.ClaimSummaryResponse;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface ClaimSummaryApi {

    ResponseEntity<ClaimSummaryResponse> getClaimSummaryByClaimId(
            Long claimId);

    ResponseEntity<List<FnolDocumentResponse>> getClaimDocumentsByClaimId(
            Long claimId);
}