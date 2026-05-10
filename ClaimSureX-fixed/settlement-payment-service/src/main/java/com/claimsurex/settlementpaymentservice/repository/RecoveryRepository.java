package com.claimsurex.settlementpaymentservice.repository;

import com.claimsurex.settlementpaymentservice.entity.Recovery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecoveryRepository
        extends JpaRepository<Recovery, Long> {

    // Find all recoveries by claim ID
    List<Recovery> findByClaimId(Long claimId);

    // Find all recoveries by recovery type
    List<Recovery> findByRecoveryType(Recovery.RecoveryType recoveryType);

    // Find all recoveries by status
    List<Recovery> findByStatus(Recovery.RecoveryStatus status);

    // Check if recovery exists for a claim
    boolean existsByClaimId(Long claimId);
}