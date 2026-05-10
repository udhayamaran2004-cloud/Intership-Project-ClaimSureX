package com.claimsurex.claimassessment.service;

import com.claimsurex.claimassessment.client.dto.FnolDocumentResponse;
import com.claimsurex.claimassessment.dto.ClaimSummaryResponse;

import java.util.List;

public interface ClaimSummaryService {

    ClaimSummaryResponse getClaimSummaryByClaimId(Long claimId);

    List<FnolDocumentResponse> getClaimDocumentsByClaimId(Long claimId);
}