package com.claimsurex.claimassessment.controller;

import com.claimsurex.claimassessment.dto.InvestigationRequest;
import com.claimsurex.claimassessment.dto.InvestigationResponse;
import com.claimsurex.claimassessment.entity.Investigation;
import com.claimsurex.claimassessment.enums.InvestigationStatus;
import com.claimsurex.claimassessment.service.InvestigationService;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/investigations")
public class InvestigationController implements InvestigationApi {

    private final InvestigationService investigationService;
    private final ModelMapper modelMapper;

    @Autowired
    public InvestigationController(
            InvestigationService investigationService,
            ModelMapper modelMapper) {
        this.investigationService = investigationService;
        this.modelMapper = modelMapper;
    }

    // ── Create Investigation ──────────────────────────────
    // POST /api/investigations
    @Override
    @PostMapping
    public ResponseEntity<InvestigationResponse> createInvestigation(
            @Valid @RequestBody InvestigationRequest request) {

        Investigation investigation = modelMapper.map(
                request, Investigation.class);
        Investigation saved = investigationService
                .createInvestigation(investigation);
        InvestigationResponse response = modelMapper.map(
                saved, InvestigationResponse.class);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // ── Get All Investigations ────────────────────────────
    // GET /api/investigations
    @Override
    @GetMapping
    public ResponseEntity<List<InvestigationResponse>> getAllInvestigations() {

        List<Investigation> investigations =
                investigationService.getAllInvestigations();

        List<InvestigationResponse> responseList = new ArrayList<>();
        for (Investigation investigation : investigations) {
            responseList.add(modelMapper.map(
                    investigation, InvestigationResponse.class));
        }

        return new ResponseEntity<>(responseList, HttpStatus.OK);
    }

    // ── Get Investigation By ID ───────────────────────────
    // GET /api/investigations/{id}
    @Override
    @GetMapping("/{id}")
    public ResponseEntity<InvestigationResponse> getInvestigationById(
            @PathVariable Long id) {

        Investigation investigation =
                investigationService.getInvestigationById(id);
        InvestigationResponse response = modelMapper.map(
                investigation, InvestigationResponse.class);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // ── Get Investigations By Claim ID ────────────────────
    // GET /api/investigations/claim/{claimId}
    @Override
    @GetMapping("/claim/{claimId}")
    public ResponseEntity<List<InvestigationResponse>> getInvestigationsByClaimId(
            @PathVariable Long claimId) {

        List<Investigation> investigations =
                investigationService.getInvestigationsByClaimId(claimId);

        List<InvestigationResponse> responseList = new ArrayList<>();
        for (Investigation investigation : investigations) {
            responseList.add(modelMapper.map(
                    investigation, InvestigationResponse.class));
        }

        return new ResponseEntity<>(responseList, HttpStatus.OK);
    }

    // ── Get Investigations By Status ──────────────────────
    // GET /api/investigations/status/{status}
    @Override
    @GetMapping("/status/{status}")
    public ResponseEntity<List<InvestigationResponse>> getInvestigationsByStatus(
            @PathVariable InvestigationStatus status) {

        List<Investigation> investigations =
                investigationService.getInvestigationsByStatus(status);

        List<InvestigationResponse> responseList = new ArrayList<>();
        for (Investigation investigation : investigations) {
            responseList.add(modelMapper.map(
                    investigation, InvestigationResponse.class));
        }

        return new ResponseEntity<>(responseList, HttpStatus.OK);
    }

    // ── Get High Risk Investigations ──────────────────────
    // GET /api/investigations/high-risk/{minRiskScore}
    @Override
    @GetMapping("/high-risk/{minRiskScore}")
    public ResponseEntity<List<InvestigationResponse>> getHighRiskInvestigations(
            @PathVariable Integer minRiskScore) {

        List<Investigation> investigations =
                investigationService
                        .getHighRiskInvestigations(minRiskScore);

        List<InvestigationResponse> responseList = new ArrayList<>();
        for (Investigation investigation : investigations) {
            responseList.add(modelMapper.map(
                    investigation, InvestigationResponse.class));
        }

        return new ResponseEntity<>(responseList, HttpStatus.OK);
    }

    // ── Update Investigation ──────────────────────────────
    // PUT /api/investigations/{id}
    @Override
    @PutMapping("/{id}")
    public ResponseEntity<InvestigationResponse> updateInvestigation(
            @PathVariable Long id,
            @Valid @RequestBody InvestigationRequest request) {

        Investigation investigation = modelMapper.map(
                request, Investigation.class);
        Investigation updated = investigationService
                .updateInvestigation(id, investigation);
        InvestigationResponse response = modelMapper.map(
                updated, InvestigationResponse.class);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // ── Delete Investigation ──────────────────────────────
    // DELETE /api/investigations/{id}
    @Override
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteInvestigation(
            @PathVariable Long id) {

        investigationService.deleteInvestigation(id);
        return new ResponseEntity<>(
                "Investigation deleted successfully",
                HttpStatus.OK);
    }
}