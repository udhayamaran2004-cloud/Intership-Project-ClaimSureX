package com.claimsurex.claimadjudicationservice.repository;

import com.claimsurex.claimadjudicationservice.entity.Adjudication;
import com.claimsurex.claimadjudicationservice.enums.Decision;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdjudicationRepository extends JpaRepository<Adjudication, Long> {

    // Find all adjudications by claim ID
    List<Adjudication> findByClaimId(Long claimId);

    // Find all adjudications by approver ID
    List<Adjudication> findByApproverId(Long approverId);

    // Find all adjudications by decision type
    List<Adjudication> findByDecisionType(Decision decision);

    // Check if adjudication exists for a claim
    boolean existsByClaimId(Long claimId);
}