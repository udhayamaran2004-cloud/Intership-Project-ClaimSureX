package com.claimsurex.fraudchecks.repository;

import com.claimsurex.fraudchecks.entity.ComplianceRecord;
import com.claimsurex.fraudchecks.enums.CheckType;
import com.claimsurex.fraudchecks.enums.ComplianceResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplianceRecordRepository
        extends JpaRepository<ComplianceRecord, Long> {

    // Find all compliance records for a specific claim
    List<ComplianceRecord> findByClaimId(Long claimId);

    // Find all compliance records by check type
    List<ComplianceRecord> findByCheckType(
            CheckType checkType);

    // Find all compliance records by result
    List<ComplianceRecord> findByResult(
            ComplianceResult result);

    // Find all compliance records for a claim
    // by check type
    List<ComplianceRecord> findByClaimIdAndCheckType(
            Long claimId, CheckType checkType);

    // Find all compliance records for a claim
    // by result
    List<ComplianceRecord> findByClaimIdAndResult(
            Long claimId, ComplianceResult result);

    // Count compliance records for a claim
    int countByClaimId(Long claimId);

    // Count failed compliance records for a claim
    // Used in business rule — cannot approve claim
    // if any compliance check failed
    int countByClaimIdAndResult(
            Long claimId, ComplianceResult result);
}
