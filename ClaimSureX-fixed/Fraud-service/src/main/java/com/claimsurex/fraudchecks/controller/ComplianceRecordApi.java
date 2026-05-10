package com.claimsurex.fraudchecks.controller;

import com.claimsurex.fraudchecks.dto.ComplianceRecordRequest;
import com.claimsurex.fraudchecks.dto.ComplianceRecordResponse;
import com.claimsurex.fraudchecks.enums.CheckType;
import com.claimsurex.fraudchecks.enums.ComplianceResult;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface ComplianceRecordApi {

    ResponseEntity<ComplianceRecordResponse> createComplianceRecord(
            ComplianceRecordRequest request);

    ResponseEntity<List<ComplianceRecordResponse>> getAllComplianceRecords();

    ResponseEntity<ComplianceRecordResponse> getComplianceRecordById(
            Long id);

    ResponseEntity<List<ComplianceRecordResponse>> getComplianceRecordsByClaimId(
            Long claimId);

    ResponseEntity<List<ComplianceRecordResponse>> getComplianceRecordsByCheckType(
            CheckType checkType);

    ResponseEntity<List<ComplianceRecordResponse>> getComplianceRecordsByResult(
            ComplianceResult result);

    ResponseEntity<ComplianceRecordResponse> updateComplianceRecord(
            Long id, ComplianceRecordRequest request);

    ResponseEntity<String> deleteComplianceRecord(
            Long id);

    ResponseEntity<List<ComplianceRecordResponse>> getFailedComplianceByClaimId(
            Long claimId);
}