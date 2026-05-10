package com.claimsurex.fraudchecks.service;

import com.claimsurex.fraudchecks.dto.FraudSummaryResponse;

public interface FraudSummaryService {

    FraudSummaryResponse getFraudSummaryByClaimId(
            Long claimId);
}