package com.claimsurex.fraudchecks.controller;

import com.claimsurex.fraudchecks.dto.FraudSummaryResponse;
import com.claimsurex.fraudchecks.service.FraudSummaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/fraud")
public class FraudSummaryController
        implements FraudSummaryApi {

    private final FraudSummaryService
            fraudSummaryService;

    @Autowired
    public FraudSummaryController(
            FraudSummaryService fraudSummaryService) {
        this.fraudSummaryService = fraudSummaryService;
    }

    // ── Get Fraud Summary By Claim ID ─────────────────────
    // GET /api/fraud/{claimId}/summary
    @Override
    @GetMapping("/{claimId}/summary")
    public ResponseEntity<FraudSummaryResponse>
    getFraudSummaryByClaimId(
            @PathVariable Long claimId) {

        FraudSummaryResponse response =
                fraudSummaryService
                        .getFraudSummaryByClaimId(
                                claimId);

        return new ResponseEntity<>(
                response, HttpStatus.OK);
    }
}
