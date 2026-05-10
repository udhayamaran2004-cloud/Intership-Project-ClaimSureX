package com.claimsurex.settlementpaymentservice.controller;

import com.claimsurex.settlementpaymentservice.dto.SettlementRequestDTO;
import com.claimsurex.settlementpaymentservice.dto.SettlementResponseDTO;
import com.claimsurex.settlementpaymentservice.entity.Settlement;
import com.claimsurex.settlementpaymentservice.service.SettlementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/settlements")
@RequiredArgsConstructor
@Slf4j
public class SettlementController {

    private final SettlementService settlementService;

    // -------------------- CREATE --------------------
    @PostMapping
    public ResponseEntity<SettlementResponseDTO> createSettlement(
            @Valid @RequestBody SettlementRequestDTO requestDTO) {

        log.info("REST request to create settlement " +
                "for claimId: {}", requestDTO.getClaimId());

        SettlementResponseDTO response =
                settlementService.createSettlement(requestDTO);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // -------------------- GET BY ID --------------------
    @GetMapping("/{id}")
    public ResponseEntity<SettlementResponseDTO> getSettlementById(
            @PathVariable Long id) {

        log.info("REST request to get settlement " +
                "with ID: {}", id);

        SettlementResponseDTO response =
                settlementService.getSettlementById(id);

        return ResponseEntity.ok(response);
    }

    // -------------------- GET ALL --------------------
    @GetMapping
    public ResponseEntity<List<SettlementResponseDTO>>
    getAllSettlements() {

        log.info("REST request to get all settlements");

        List<SettlementResponseDTO> response =
                settlementService.getAllSettlements();

        return ResponseEntity.ok(response);
    }

    // -------------------- GET BY CLAIM ID --------------------
    @GetMapping("/claim/{claimId}")
    public ResponseEntity<List<SettlementResponseDTO>>
    getSettlementsByClaimId(@PathVariable Long claimId) {

        log.info("REST request to get settlements " +
                "for claimId: {}", claimId);

        List<SettlementResponseDTO> response =
                settlementService.getSettlementsByClaimId(claimId);

        return ResponseEntity.ok(response);
    }

    // -------------------- GET BY STATUS --------------------
    @GetMapping("/status/{status}")
    public ResponseEntity<List<SettlementResponseDTO>>
    getSettlementsByStatus(
            @PathVariable Settlement.SettlementStatus status) {

        log.info("REST request to get settlements " +
                "with status: {}", status);

        List<SettlementResponseDTO> response =
                settlementService.getSettlementsByStatus(status);

        return ResponseEntity.ok(response);
    }

    // -------------------- UPDATE --------------------
    @PutMapping("/{id}")
    public ResponseEntity<SettlementResponseDTO> updateSettlement(
            @PathVariable Long id,
            @Valid @RequestBody SettlementRequestDTO requestDTO) {

        log.info("REST request to update settlement " +
                "with ID: {}", id);

        SettlementResponseDTO response =
                settlementService.updateSettlement(id, requestDTO);

        return ResponseEntity.ok(response);
    }

    // -------------------- DELETE --------------------
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteSettlement(
            @PathVariable Long id) {

        log.info("REST request to delete settlement " +
                "with ID: {}", id);

        settlementService.deleteSettlement(id);

        return ResponseEntity.ok(
                "Settlement deleted successfully with ID: " + id);
    }
}