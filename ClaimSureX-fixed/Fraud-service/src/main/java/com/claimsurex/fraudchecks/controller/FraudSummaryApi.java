package com.claimsurex.fraudchecks.controller;

import com.claimsurex.fraudchecks.dto.FraudSummaryResponse;
import org.springframework.http.ResponseEntity;

public interface FraudSummaryApi {

    ResponseEntity<FraudSummaryResponse>
    getFraudSummaryByClaimId(Long claimId);
}