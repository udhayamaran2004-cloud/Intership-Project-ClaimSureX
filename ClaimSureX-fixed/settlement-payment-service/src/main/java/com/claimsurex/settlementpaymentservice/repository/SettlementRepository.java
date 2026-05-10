package com.claimsurex.settlementpaymentservice.repository;

import com.claimsurex.settlementpaymentservice.entity.Settlement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SettlementRepository
        extends JpaRepository<Settlement, Long> {

    // Find all settlements by claim ID
    List<Settlement> findByClaimId(Long claimId);

    // Find all settlements by status
    List<Settlement> findByStatus(Settlement.SettlementStatus status);

    // Check if settlement exists for a claim
    boolean existsByClaimId(Long claimId);
}