package com.claimsurex.fraudchecks.controller;

import com.claimsurex.fraudchecks.dto.ComplianceRecordRequest;
import com.claimsurex.fraudchecks.dto.ComplianceRecordResponse;
import com.claimsurex.fraudchecks.entity.ComplianceRecord;
import com.claimsurex.fraudchecks.enums.CheckType;
import com.claimsurex.fraudchecks.enums.ComplianceResult;
import com.claimsurex.fraudchecks.service.ComplianceRecordService;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/compliance-records")
public class ComplianceRecordController
        implements ComplianceRecordApi {

    private final ComplianceRecordService
            complianceRecordService;
    private final ModelMapper modelMapper;

    @Autowired
    public ComplianceRecordController(
            ComplianceRecordService complianceRecordService,
            ModelMapper modelMapper) {
        this.complianceRecordService =
                complianceRecordService;
        this.modelMapper = modelMapper;
    }

    // ── Create ComplianceRecord ───────────────────────────
    // POST /api/compliance-records
    @Override
    @PostMapping
    public ResponseEntity<ComplianceRecordResponse>
    createComplianceRecord(
            @Valid @RequestBody
            ComplianceRecordRequest request) {

        ComplianceRecord complianceRecord =
                modelMapper.map(
                        request, ComplianceRecord.class);
        ComplianceRecord saved =
                complianceRecordService
                        .createComplianceRecord(
                                complianceRecord);
        ComplianceRecordResponse response =
                modelMapper.map(
                        saved,
                        ComplianceRecordResponse.class);

        return new ResponseEntity<>(
                response, HttpStatus.CREATED);
    }

    // ── Get All ComplianceRecords ─────────────────────────
    // GET /api/compliance-records
    @Override
    @GetMapping
    public ResponseEntity<List<ComplianceRecordResponse>>
    getAllComplianceRecords() {

        List<ComplianceRecord> records =
                complianceRecordService
                        .getAllComplianceRecords();

        List<ComplianceRecordResponse> responseList =
                new ArrayList<>();
        for (ComplianceRecord record : records) {
            responseList.add(modelMapper.map(
                    record,
                    ComplianceRecordResponse.class));
        }

        return new ResponseEntity<>(
                responseList, HttpStatus.OK);
    }

    // ── Get ComplianceRecord By ID ────────────────────────
    // GET /api/compliance-records/{id}
    @Override
    @GetMapping("/{id}")
    public ResponseEntity<ComplianceRecordResponse>
    getComplianceRecordById(
            @PathVariable Long id) {

        ComplianceRecord record =
                complianceRecordService
                        .getComplianceRecordById(id);
        ComplianceRecordResponse response =
                modelMapper.map(
                        record,
                        ComplianceRecordResponse.class);

        return new ResponseEntity<>(
                response, HttpStatus.OK);
    }

    // ── Get ComplianceRecords By Claim ID ─────────────────
    // GET /api/compliance-records/claim/{claimId}
    @Override
    @GetMapping("/claim/{claimId}")
    public ResponseEntity<List<ComplianceRecordResponse>>
    getComplianceRecordsByClaimId(
            @PathVariable Long claimId) {

        List<ComplianceRecord> records =
                complianceRecordService
                        .getComplianceRecordsByClaimId(
                                claimId);

        List<ComplianceRecordResponse> responseList =
                new ArrayList<>();
        for (ComplianceRecord record : records) {
            responseList.add(modelMapper.map(
                    record,
                    ComplianceRecordResponse.class));
        }

        return new ResponseEntity<>(
                responseList, HttpStatus.OK);
    }

    // ── Get ComplianceRecords By CheckType ────────────────
    // GET /api/compliance-records/check-type/{checkType}
    @Override
    @GetMapping("/check-type/{checkType}")
    public ResponseEntity<List<ComplianceRecordResponse>>
    getComplianceRecordsByCheckType(
            @PathVariable CheckType checkType) {

        List<ComplianceRecord> records =
                complianceRecordService
                        .getComplianceRecordsByCheckType(
                                checkType);

        List<ComplianceRecordResponse> responseList =
                new ArrayList<>();
        for (ComplianceRecord record : records) {
            responseList.add(modelMapper.map(
                    record,
                    ComplianceRecordResponse.class));
        }

        return new ResponseEntity<>(
                responseList, HttpStatus.OK);
    }

    // ── Get ComplianceRecords By Result ───────────────────
    // GET /api/compliance-records/result/{result}
    @Override
    @GetMapping("/result/{result}")
    public ResponseEntity<List<ComplianceRecordResponse>>
    getComplianceRecordsByResult(
            @PathVariable ComplianceResult result) {

        List<ComplianceRecord> records =
                complianceRecordService
                        .getComplianceRecordsByResult(
                                result);

        List<ComplianceRecordResponse> responseList =
                new ArrayList<>();
        for (ComplianceRecord record : records) {
            responseList.add(modelMapper.map(
                    record,
                    ComplianceRecordResponse.class));
        }

        return new ResponseEntity<>(
                responseList, HttpStatus.OK);
    }

    // ── Update ComplianceRecord ───────────────────────────
    // PUT /api/compliance-records/{id}
    @Override
    @PutMapping("/{id}")
    public ResponseEntity<ComplianceRecordResponse>
    updateComplianceRecord(
            @PathVariable Long id,
            @Valid @RequestBody
            ComplianceRecordRequest request) {

        ComplianceRecord complianceRecord =
                modelMapper.map(
                        request, ComplianceRecord.class);
        ComplianceRecord updated =
                complianceRecordService
                        .updateComplianceRecord(
                                id, complianceRecord);
        ComplianceRecordResponse response =
                modelMapper.map(
                        updated,
                        ComplianceRecordResponse.class);

        return new ResponseEntity<>(
                response, HttpStatus.OK);
    }

    // ── Delete ComplianceRecord ───────────────────────────
    // DELETE /api/compliance-records/{id}
    @Override
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteComplianceRecord(
            @PathVariable Long id) {

        complianceRecordService
                .deleteComplianceRecord(id);
        return new ResponseEntity<>(
                "Compliance record deleted successfully",
                HttpStatus.OK);
    }

    // ── Get Failed Compliance By Claim ID ─────────────────
    // GET /api/compliance-records/claim/{claimId}/failed
    @Override
    @GetMapping("/claim/{claimId}/failed")
    public ResponseEntity<List<ComplianceRecordResponse>>
    getFailedComplianceByClaimId(
            @PathVariable Long claimId) {

        List<ComplianceRecord> records =
                complianceRecordService
                        .getFailedComplianceByClaimId(
                                claimId);

        List<ComplianceRecordResponse> responseList =
                new ArrayList<>();
        for (ComplianceRecord record : records) {
            responseList.add(modelMapper.map(
                    record,
                    ComplianceRecordResponse.class));
        }

        return new ResponseEntity<>(
                responseList, HttpStatus.OK);
    }
}