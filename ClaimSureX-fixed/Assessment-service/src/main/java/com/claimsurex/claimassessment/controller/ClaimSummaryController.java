package com.claimsurex.claimassessment.controller;

import com.claimsurex.claimassessment.client.dto.FnolDocumentResponse;
import com.claimsurex.claimassessment.dto.ClaimSummaryResponse;
import com.claimsurex.claimassessment.service.ClaimSummaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/claims")
public class ClaimSummaryController implements ClaimSummaryApi {

    private final ClaimSummaryService claimSummaryService;

    @Autowired
    public ClaimSummaryController(
            ClaimSummaryService claimSummaryService) {
        this.claimSummaryService = claimSummaryService;
    }

    // ── Get Claim Summary ─────────────────────────────────
    // GET /api/claims/{claimId}/summary
    @Override
    @GetMapping("/{claimId}/summary")
    public ResponseEntity<ClaimSummaryResponse> getClaimSummaryByClaimId(
            @PathVariable Long claimId) {

        ClaimSummaryResponse response =
                claimSummaryService
                        .getClaimSummaryByClaimId(claimId);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    @GetMapping("/{claimId}/documents")
    public ResponseEntity<List<FnolDocumentResponse>> getClaimDocumentsByClaimId(
            @PathVariable Long claimId) {
        List<FnolDocumentResponse> response =
                claimSummaryService.getClaimDocumentsByClaimId(claimId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}