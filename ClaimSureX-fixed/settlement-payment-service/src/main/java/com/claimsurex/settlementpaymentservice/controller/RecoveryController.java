package com.claimsurex.settlementpaymentservice.controller;

import com.claimsurex.settlementpaymentservice.dto.RecoveryRequestDTO;
import com.claimsurex.settlementpaymentservice.dto.RecoveryResponseDTO;
import com.claimsurex.settlementpaymentservice.entity.Recovery;
import com.claimsurex.settlementpaymentservice.service.RecoveryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recoveries")
@RequiredArgsConstructor
@Slf4j
public class RecoveryController {

    private final RecoveryService recoveryService;

    // -------------------- CREATE --------------------
    @PostMapping
    public ResponseEntity<RecoveryResponseDTO> createRecovery(
            @Valid @RequestBody RecoveryRequestDTO requestDTO) {

        log.info("REST request to create recovery " +
                "for claimId: {}", requestDTO.getClaimId());

        RecoveryResponseDTO response =
                recoveryService.createRecovery(requestDTO);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // -------------------- GET BY ID --------------------
    @GetMapping("/{id}")
    public ResponseEntity<RecoveryResponseDTO> getRecoveryById(
            @PathVariable Long id) {

        log.info("REST request to get recovery " +
                "with ID: {}", id);

        RecoveryResponseDTO response =
                recoveryService.getRecoveryById(id);

        return ResponseEntity.ok(response);
    }

    // -------------------- GET ALL --------------------
    @GetMapping
    public ResponseEntity<List<RecoveryResponseDTO>>
    getAllRecoveries() {

        log.info("REST request to get all recoveries");

        List<RecoveryResponseDTO> response =
                recoveryService.getAllRecoveries();

        return ResponseEntity.ok(response);
    }

    // -------------------- GET BY CLAIM ID --------------------
    @GetMapping("/claim/{claimId}")
    public ResponseEntity<List<RecoveryResponseDTO>>
    getRecoveriesByClaimId(@PathVariable Long claimId) {

        log.info("REST request to get recoveries " +
                "for claimId: {}", claimId);

        List<RecoveryResponseDTO> response =
                recoveryService.getRecoveriesByClaimId(claimId);

        return ResponseEntity.ok(response);
    }

    // -------------------- GET BY TYPE --------------------
    @GetMapping("/type/{recoveryType}")
    public ResponseEntity<List<RecoveryResponseDTO>>
    getRecoveriesByType(
            @PathVariable Recovery.RecoveryType recoveryType) {

        log.info("REST request to get recoveries " +
                "with type: {}", recoveryType);

        List<RecoveryResponseDTO> response =
                recoveryService.getRecoveriesByType(recoveryType);

        return ResponseEntity.ok(response);
    }

    // -------------------- GET BY STATUS --------------------
    @GetMapping("/status/{status}")
    public ResponseEntity<List<RecoveryResponseDTO>>
    getRecoveriesByStatus(
            @PathVariable Recovery.RecoveryStatus status) {

        log.info("REST request to get recoveries " +
                "with status: {}", status);

        List<RecoveryResponseDTO> response =
                recoveryService.getRecoveriesByStatus(status);

        return ResponseEntity.ok(response);
    }

    // -------------------- UPDATE --------------------
    @PutMapping("/{id}")
    public ResponseEntity<RecoveryResponseDTO> updateRecovery(
            @PathVariable Long id,
            @Valid @RequestBody RecoveryRequestDTO requestDTO) {

        log.info("REST request to update recovery " +
                "with ID: {}", id);

        RecoveryResponseDTO response =
                recoveryService.updateRecovery(id, requestDTO);

        return ResponseEntity.ok(response);
    }

    // -------------------- DELETE --------------------
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteRecovery(
            @PathVariable Long id) {

        log.info("REST request to delete recovery " +
                "with ID: {}", id);

        recoveryService.deleteRecovery(id);

        return ResponseEntity.ok(
                "Recovery deleted successfully with ID: " + id);
    }
}