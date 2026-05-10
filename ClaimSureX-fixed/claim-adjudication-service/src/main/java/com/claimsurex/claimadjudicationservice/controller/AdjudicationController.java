package com.claimsurex.claimadjudicationservice.controller;

import com.claimsurex.claimadjudicationservice.enums.Decision;
import com.claimsurex.claimadjudicationservice.dto.AdjudicationRequestDTO;
import com.claimsurex.claimadjudicationservice.dto.AdjudicationResponseDTO;
import com.claimsurex.claimadjudicationservice.service.AdjudicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/adjudications")
@RequiredArgsConstructor
@Slf4j
public class AdjudicationController {

    private final AdjudicationService adjudicationService;

    // -------------------- CREATE --------------------
    @PostMapping
    public ResponseEntity<AdjudicationResponseDTO> createAdjudication(
            @Valid @RequestBody AdjudicationRequestDTO requestDTO) {
        log.info("Creating adjudication for claimId: {}", requestDTO.getClaimId());
        AdjudicationResponseDTO response = adjudicationService.createAdjudication(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // -------------------- GET BY ID --------------------
    @GetMapping("/{id}")
    public ResponseEntity<AdjudicationResponseDTO> getAdjudicationById(@PathVariable Long id) {
        log.info("Fetching adjudication with ID: {}", id);
        return ResponseEntity.ok(adjudicationService.getAdjudicationById(id));
    }

    // -------------------- GET ALL --------------------
    @GetMapping
    public ResponseEntity<List<AdjudicationResponseDTO>> getAllAdjudications() {
        log.info("Fetching all adjudications");
        return ResponseEntity.ok(adjudicationService.getAllAdjudications());
    }

    // -------------------- GET BY CLAIM ID --------------------
    @GetMapping("/claim/{claimId}")
    public ResponseEntity<List<AdjudicationResponseDTO>> getAdjudicationsByClaimId(@PathVariable Long claimId) {
        log.info("Fetching adjudications for claimId: {}", claimId);
        return ResponseEntity.ok(adjudicationService.getAdjudicationsByClaimId(claimId));
    }

    // -------------------- GET BY APPROVER ID --------------------
    @GetMapping("/approver/{approverId}")
    public ResponseEntity<List<AdjudicationResponseDTO>> getAdjudicationsByApproverId(@PathVariable Long approverId) {
        log.info("Fetching adjudications for approverId: {}", approverId);
        return ResponseEntity.ok(adjudicationService.getAdjudicationsByApproverId(approverId));
    }

    // -------------------- GET BY DECISION --------------------
    @GetMapping("/decision/{decision}")
    public ResponseEntity<List<AdjudicationResponseDTO>> getAdjudicationsByDecision(@PathVariable Decision decision) {
        log.info("Fetching adjudications with decision: {}", decision);
        return ResponseEntity.ok(adjudicationService.getAdjudicationsByDecision(decision));
    }

    // -------------------- UPDATE --------------------
    @PutMapping("/{id}")
    public ResponseEntity<AdjudicationResponseDTO> updateAdjudication(
            @PathVariable Long id,
            @Valid @RequestBody AdjudicationRequestDTO requestDTO) {
        log.info("Updating adjudication with ID: {}", id);
        return ResponseEntity.ok(adjudicationService.updateAdjudication(id, requestDTO));
    }

    // -------------------- DELETE --------------------
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAdjudication(@PathVariable Long id) {
        log.info("Deleting adjudication with ID: {}", id);
        adjudicationService.deleteAdjudication(id);
        return ResponseEntity.ok("Adjudication deleted successfully with ID: " + id);
    }
}