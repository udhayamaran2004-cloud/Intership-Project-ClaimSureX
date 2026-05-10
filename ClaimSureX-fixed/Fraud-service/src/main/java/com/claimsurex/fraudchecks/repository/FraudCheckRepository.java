package com.claimsurex.fraudchecks.repository;

import com.claimsurex.fraudchecks.entity.FraudCheck;
import com.claimsurex.fraudchecks.enums.FraudSeverity;
import com.claimsurex.fraudchecks.enums.FraudStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FraudCheckRepository
        extends JpaRepository<FraudCheck, Long> {

    // Find all fraud checks for a specific claim
    List<FraudCheck> findByClaimId(Long claimId);

    // Find all fraud checks by severity
    List<FraudCheck> findBySeverity(FraudSeverity severity);

    // Find all fraud checks by status
    List<FraudCheck> findByStatus(FraudStatus status);

    // Find all fraud checks for a claim by status
    List<FraudCheck> findByClaimIdAndStatus(
            Long claimId, FraudStatus status);

    // Find all fraud checks for a claim by severity
    List<FraudCheck> findByClaimIdAndSeverity(
            Long claimId, FraudSeverity severity);

    // Count fraud checks for a claim
    // Used in business rule — max fraud checks per claim
    int countByClaimId(Long claimId);

    // Count open fraud checks for a claim
    // Used in business rule — cannot close
    // compliance if open fraud checks exist
    int countByClaimIdAndStatus(
            Long claimId, FraudStatus status);
}