package com.claimsurex.fraudchecks.controller;

import com.claimsurex.fraudchecks.dto.ClaimResponseDTO;
import com.claimsurex.fraudchecks.dto.FraudCheckRequest;
import com.claimsurex.fraudchecks.dto.FraudCheckResponse;
import com.claimsurex.fraudchecks.entity.FraudCheck;
import com.claimsurex.fraudchecks.enums.FraudSeverity;
import com.claimsurex.fraudchecks.enums.FraudStatus;
import com.claimsurex.fraudchecks.service.FraudCheckService;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/fraud-checks")
public class FraudCheckController
        implements FraudCheckApi {

    private final FraudCheckService fraudCheckService;
    private final ModelMapper modelMapper;

    @Autowired
    public FraudCheckController(
            FraudCheckService fraudCheckService,
            ModelMapper modelMapper) {
        this.fraudCheckService = fraudCheckService;
        this.modelMapper = modelMapper;
    }

    // ── Create FraudCheck ─────────────────────────────────
    // POST /api/fraud-checks
    @Override
    @PostMapping
    public ResponseEntity<FraudCheckResponse>
    createFraudCheck(
            @Valid @RequestBody
            FraudCheckRequest request) {

        FraudCheck fraudCheck = modelMapper.map(
                request, FraudCheck.class);
        FraudCheck saved =
                fraudCheckService
                        .createFraudCheck(fraudCheck);
        FraudCheckResponse response = modelMapper.map(
                saved, FraudCheckResponse.class);

        return new ResponseEntity<>(
                response, HttpStatus.CREATED);
    }

    // ── Get All FraudChecks ───────────────────────────────
    // GET /api/fraud-checks
    @Override
    @GetMapping
    public ResponseEntity<List<FraudCheckResponse>>
    getAllFraudChecks() {

        List<FraudCheck> fraudChecks =
                fraudCheckService.getAllFraudChecks();

        List<FraudCheckResponse> responseList =
                new ArrayList<>();
        for (FraudCheck fraudCheck : fraudChecks) {
            responseList.add(modelMapper.map(
                    fraudCheck,
                    FraudCheckResponse.class));
        }

        return new ResponseEntity<>(
                responseList, HttpStatus.OK);
    }

    // ── Get FraudCheck By ID ──────────────────────────────
    // GET /api/fraud-checks/{id}
    @Override
    @GetMapping("/{id}")
    public ResponseEntity<FraudCheckResponse>
    getFraudCheckById(@PathVariable Long id) {

        FraudCheck fraudCheck =
                fraudCheckService.getFraudCheckById(id);
        FraudCheckResponse response = modelMapper.map(
                fraudCheck, FraudCheckResponse.class);

        return new ResponseEntity<>(
                response, HttpStatus.OK);
    }

    // ── Get FraudChecks By Claim ID ───────────────────────
    // GET /api/fraud-checks/claim/{claimId}
    @Override
    @GetMapping("/claim/{claimId}")
    public ResponseEntity<List<FraudCheckResponse>>
    getFraudChecksByClaimId(
            @PathVariable Long claimId) {

        List<FraudCheck> fraudChecks =
                fraudCheckService
                        .getFraudChecksByClaimId(claimId);

        List<FraudCheckResponse> responseList =
                new ArrayList<>();
        for (FraudCheck fraudCheck : fraudChecks) {
            responseList.add(modelMapper.map(
                    fraudCheck,
                    FraudCheckResponse.class));
        }

        return new ResponseEntity<>(
                responseList, HttpStatus.OK);
    }

    // ── Get FraudChecks By Severity ───────────────────────
    // GET /api/fraud-checks/severity/{severity}
    @Override
    @GetMapping("/severity/{severity}")
    public ResponseEntity<List<FraudCheckResponse>>
    getFraudChecksBySeverity(
            @PathVariable FraudSeverity severity) {

        List<FraudCheck> fraudChecks =
                fraudCheckService
                        .getFraudChecksBySeverity(severity);

        List<FraudCheckResponse> responseList =
                new ArrayList<>();
        for (FraudCheck fraudCheck : fraudChecks) {
            responseList.add(modelMapper.map(
                    fraudCheck,
                    FraudCheckResponse.class));
        }

        return new ResponseEntity<>(
                responseList, HttpStatus.OK);
    }

    // ── Get FraudChecks By Status ─────────────────────────
    // GET /api/fraud-checks/status/{status}
    @Override
    @GetMapping("/status/{status}")
    public ResponseEntity<List<FraudCheckResponse>>
    getFraudChecksByStatus(
            @PathVariable FraudStatus status) {

        List<FraudCheck> fraudChecks =
                fraudCheckService
                        .getFraudChecksByStatus(status);

        List<FraudCheckResponse> responseList =
                new ArrayList<>();
        for (FraudCheck fraudCheck : fraudChecks) {
            responseList.add(modelMapper.map(
                    fraudCheck,
                    FraudCheckResponse.class));
        }

        return new ResponseEntity<>(
                responseList, HttpStatus.OK);
    }

    // ── Update FraudCheck ─────────────────────────────────
    // PUT /api/fraud-checks/{id}
    @Override
    @PutMapping("/{id}")
    public ResponseEntity<FraudCheckResponse>
    updateFraudCheck(
            @PathVariable Long id,
            @Valid @RequestBody
            FraudCheckRequest request) {

        FraudCheck fraudCheck = modelMapper.map(
                request, FraudCheck.class);
        FraudCheck updated =
                fraudCheckService
                        .updateFraudCheck(id, fraudCheck);
        FraudCheckResponse response = modelMapper.map(
                updated, FraudCheckResponse.class);

        return new ResponseEntity<>(
                response, HttpStatus.OK);
    }

    // ── Delete FraudCheck ─────────────────────────────────
    // DELETE /api/fraud-checks/{id}
    @Override
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFraudCheck(
            @PathVariable Long id) {

        fraudCheckService.deleteFraudCheck(id);
        return new ResponseEntity<>(
                "Fraud check deleted successfully",
                HttpStatus.OK);
    }

    // ── Get Open FraudChecks By Claim ID ──────────────────
    // GET /api/fraud-checks/claim/{claimId}/open
    @Override
    @GetMapping("/claim/{claimId}/open")
    public ResponseEntity<List<FraudCheckResponse>>
    getOpenFraudChecksByClaimId(
            @PathVariable Long claimId) {

        List<FraudCheck> fraudChecks =
                fraudCheckService
                        .getOpenFraudChecksByClaimId(
                                claimId);

        List<FraudCheckResponse> responseList =
                new ArrayList<>();
        for (FraudCheck fraudCheck : fraudChecks) {
            responseList.add(modelMapper.map(
                    fraudCheck,
                    FraudCheckResponse.class));
        }

        return new ResponseEntity<>(
                responseList, HttpStatus.OK);
    }

    // ── Get Critical FraudChecks By Claim ID ──────────────
    // GET /api/fraud-checks/claim/{claimId}/critical
    @Override
    @GetMapping("/claim/{claimId}/critical")
    public ResponseEntity<List<FraudCheckResponse>>
    getCriticalFraudChecksByClaimId(
            @PathVariable Long claimId) {

        List<FraudCheck> fraudChecks =
                fraudCheckService
                        .getCriticalFraudChecksByClaimId(
                                claimId);

        List<FraudCheckResponse> responseList =
                new ArrayList<>();
        for (FraudCheck fraudCheck : fraudChecks) {
            responseList.add(modelMapper.map(
                    fraudCheck,
                    FraudCheckResponse.class));
        }

        return new ResponseEntity<>(
                responseList, HttpStatus.OK);
    }

    // ────────────────────────────────────────────────────────
    // ── FEIGN CLIENT INTEGRATION - FNOL SERVICE ──────────
    // ────────────────────────────────────────────────────────

    // ── Verify Claim Exists in FNOL Service ──────────────
    // GET /api/fraud-checks/claim/{claimId}/verify-claim
    // This endpoint demonstrates Fraud Service calling FNOL Service
    @GetMapping("/claim/{claimId}/verify-claim")
    public ResponseEntity<ClaimResponseDTO> verifyClaimInFnol(
            @PathVariable Long claimId) {

        ClaimResponseDTO claimDetails =
                fraudCheckService.getClaimDetailsFromFnol(claimId);

        return new ResponseEntity<>(claimDetails, HttpStatus.OK);
    }
}