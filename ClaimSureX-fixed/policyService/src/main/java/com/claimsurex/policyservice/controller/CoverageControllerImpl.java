package com.claimsurex.policyservice.controller;



import com.claimsurex.policyservice.dto.CoverageRequest;
import com.claimsurex.policyservice.dto.CoverageResponse;
import com.claimsurex.policyservice.service.CoverageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller implementation for Coverage operations.
 *
 * <p>Implements {@link CoverageController} interface.
 * All Swagger annotations live on the interface.
 * All Spring MVC annotations live here.</p>
 */
@RestController
@RequestMapping("/api/coverages")
@RequiredArgsConstructor
@EnableAspectJAutoProxy
public class CoverageControllerImpl implements CoverageController {

    private final CoverageService coverageService;

    // ── CREATE ───────────────────────────────────────────────────────────────

    @PostMapping
    @Override
    public ResponseEntity<CoverageResponse> createCoverage(
            @Valid @RequestBody CoverageRequest request) {

        CoverageResponse response = coverageService.createCoverage(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // ── READ ─────────────────────────────────────────────────────────────────

    @GetMapping
    @Override
    public ResponseEntity<List<CoverageResponse>> getAllCoverages() {
        return new ResponseEntity<>(coverageService.getAllCoverages(), HttpStatus.OK);
    }

    @GetMapping("/{coverageId}")
    @Override
    public ResponseEntity<CoverageResponse> getCoverageById(
            @PathVariable Long coverageId) {

        return new ResponseEntity<>(coverageService.getCoverageById(coverageId), HttpStatus.OK);
    }

    @GetMapping("/policy/{policyId}")
    @Override
    public ResponseEntity<List<CoverageResponse>> getCoveragesByPolicyId(
            @PathVariable Long policyId) {

        return new ResponseEntity<>(coverageService.getCoveragesByPolicyId(policyId), HttpStatus.OK);
    }

    // ── UPDATE ───────────────────────────────────────────────────────────────

    @PutMapping("/{coverageId}")
    @Override
    public ResponseEntity<CoverageResponse> updateCoverage(
            @PathVariable Long coverageId,
            @Valid @RequestBody CoverageRequest request) {

        return new ResponseEntity<>(coverageService.updateCoverage(coverageId, request), HttpStatus.OK);
    }

    // ── DELETE ───────────────────────────────────────────────────────────────

    @DeleteMapping("/{coverageId}")
    @Override
    public ResponseEntity<Void> deleteCoverage(
            @PathVariable Long coverageId) {

        coverageService.deleteCoverage(coverageId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
