package com.claimsurex.claimassessment.controller;

import com.claimsurex.claimassessment.dto.AssessmentRequest;
import com.claimsurex.claimassessment.dto.AssessmentResponse;
import com.claimsurex.claimassessment.dto.FraudCheckRequestDTO;
import com.claimsurex.claimassessment.dto.FraudCheckResponseDTO;
import com.claimsurex.claimassessment.entity.Assessment;
import com.claimsurex.claimassessment.enums.AssessmentStatus;
import com.claimsurex.claimassessment.service.AssessmentService;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/assessments")
public class AssessmentController implements AssessmentApi {

    private final AssessmentService assessmentService;
    private final ModelMapper modelMapper;

    @Autowired
    public AssessmentController(AssessmentService assessmentService,
                                ModelMapper modelMapper) {
        this.assessmentService = assessmentService;
        this.modelMapper = modelMapper;
    }

    // ── Create Assessment ─────────────────────────────────
    // POST /api/assessments
    @Override
    @PostMapping
    public ResponseEntity<AssessmentResponse> createAssessment(
            @Valid @RequestBody AssessmentRequest request) {

        Assessment assessment = modelMapper.map(request, Assessment.class);
        Assessment saved = assessmentService.createAssessment(assessment);
        AssessmentResponse response = modelMapper.map(saved,
                AssessmentResponse.class);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // ── Get All Assessments ───────────────────────────────
    // GET /api/assessments
    @Override
    @GetMapping
    public ResponseEntity<List<AssessmentResponse>> getAllAssessments() {

        List<Assessment> assessments = assessmentService.getAllAssessments();

        List<AssessmentResponse> responseList = new ArrayList<>();
        for (Assessment assessment : assessments) {
            responseList.add(modelMapper.map(assessment,
                    AssessmentResponse.class));
        }

        return new ResponseEntity<>(responseList, HttpStatus.OK);
    }

    // ── Get Assessment By ID ──────────────────────────────
    // GET /api/assessments/{id}
    @Override
    @GetMapping("/{id}")
    public ResponseEntity<AssessmentResponse> getAssessmentById(
            @PathVariable Long id) {

        Assessment assessment = assessmentService.getAssessmentById(id);
        AssessmentResponse response = modelMapper.map(assessment,
                AssessmentResponse.class);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // ── Get Assessments By Claim ID ───────────────────────
    // GET /api/assessments/claim/{claimId}
    @Override
    @GetMapping("/claim/{claimId}")
    public ResponseEntity<List<AssessmentResponse>> getAssessmentsByClaimId(
            @PathVariable Long claimId) {

        List<Assessment> assessments =
                assessmentService.getAssessmentsByClaimId(claimId);

        List<AssessmentResponse> responseList = new ArrayList<>();
        for (Assessment assessment : assessments) {
            responseList.add(modelMapper.map(assessment,
                    AssessmentResponse.class));
        }

        return new ResponseEntity<>(responseList, HttpStatus.OK);
    }

    // ── Get Assessments By Status ─────────────────────────
    // GET /api/assessments/status/{status}
    @Override
    @GetMapping("/status/{status}")
    public ResponseEntity<List<AssessmentResponse>> getAssessmentsByStatus(
            @PathVariable AssessmentStatus status) {

        List<Assessment> assessments =
                assessmentService.getAssessmentsByStatus(status);

        List<AssessmentResponse> responseList = new ArrayList<>();
        for (Assessment assessment : assessments) {
            responseList.add(modelMapper.map(assessment,
                    AssessmentResponse.class));
        }

        return new ResponseEntity<>(responseList, HttpStatus.OK);
    }

    // ── Update Assessment ─────────────────────────────────
    // PUT /api/assessments/{id}
    @Override
    @PutMapping("/{id}")
    public ResponseEntity<AssessmentResponse> updateAssessment(
            @PathVariable Long id,
            @Valid @RequestBody AssessmentRequest request) {

        Assessment assessment = modelMapper.map(request, Assessment.class);
        Assessment updated = assessmentService.updateAssessment(id,
                assessment);
        AssessmentResponse response = modelMapper.map(updated,
                AssessmentResponse.class);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // ── Delete Assessment ─────────────────────────────────
    // DELETE /api/assessments/{id}
    @Override
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAssessment(
            @PathVariable Long id) {

        assessmentService.deleteAssessment(id);
        return new ResponseEntity<>(
                "Assessment deleted successfully", HttpStatus.OK);
    }

    // ── Get Total Estimated Loss By Claim ID ──────────────
    // GET /api/assessments/claim/{claimId}/total-loss
    @Override
    @GetMapping("/claim/{claimId}/total-loss")
    public ResponseEntity<BigDecimal> getTotalEstimatedLossByClaimId(
            @PathVariable Long claimId) {

        BigDecimal totalLoss =
                assessmentService.getTotalEstimatedLossByClaimId(claimId);

        return new ResponseEntity<>(totalLoss, HttpStatus.OK);
    }

    // ────────────────────────────────────────────────────────
    // ── FEIGN CLIENT INTEGRATION - FRAUD SERVICE ──────────
    // ────────────────────────────────────────────────────────

    // ── Get Fraud Checks for a Claim ──────────────────────
    // GET /api/assessments/claim/{claimId}/fraud-checks
    // This endpoint demonstrates Assessment Service calling Fraud Service
    @GetMapping("/claim/{claimId}/fraud-checks")
    public ResponseEntity<List<FraudCheckResponseDTO>> getFraudChecksByClaimId(
            @PathVariable Long claimId) {

        List<FraudCheckResponseDTO> fraudChecks =
                assessmentService.getFraudChecksByClaimIdFromFraudService(claimId);

        return new ResponseEntity<>(fraudChecks, HttpStatus.OK);
    }

    // ── Create Fraud Check via Assessment Service ─────────
    // POST /api/assessments/claim/{claimId}/fraud-checks
    // This endpoint demonstrates creating a fraud check through Assessment Service
    @PostMapping("/claim/{claimId}/fraud-checks")
    public ResponseEntity<FraudCheckResponseDTO> createFraudCheckForClaim(
            @PathVariable Long claimId,
            @Valid @RequestBody FraudCheckRequestDTO fraudCheckRequest) {

        fraudCheckRequest.setClaimId(claimId);
        FraudCheckResponseDTO response =
                assessmentService.createFraudCheckInFraudService(fraudCheckRequest);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}