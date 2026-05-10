package com.claimsurex.fraudchecks.service;

import com.claimsurex.fraudchecks.entity.ComplianceRecord;
import com.claimsurex.fraudchecks.enums.CheckType;
import com.claimsurex.fraudchecks.enums.ComplianceResult;

import java.util.List;

public interface ComplianceRecordService {

    // ── CRUD ──────────────────────────────────────────────
    ComplianceRecord createComplianceRecord(
            ComplianceRecord complianceRecord);

    List<ComplianceRecord> getAllComplianceRecords();

    ComplianceRecord getComplianceRecordById(Long id);

    List<ComplianceRecord> getComplianceRecordsByClaimId(
            Long claimId);

    List<ComplianceRecord> getComplianceRecordsByCheckType(
            CheckType checkType);

    List<ComplianceRecord> getComplianceRecordsByResult(
            ComplianceResult result);

    ComplianceRecord updateComplianceRecord(
            Long id, ComplianceRecord complianceRecord);

    void deleteComplianceRecord(Long id);

    // ── Computations ──────────────────────────────────────
    List<ComplianceRecord> getFailedComplianceByClaimId(
            Long claimId);
}