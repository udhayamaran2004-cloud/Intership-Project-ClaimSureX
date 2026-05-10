package com.claimsurex.policyservice.repository;

import com.claimsurex.policyservice.entities.Coverage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface CoverageRepository extends JpaRepository<Coverage, Long> {

    // Get all coverages that belong to a specific policy
    List<Coverage> findByPolicy_PolicyId(Long policyId);

    // Check if any coverage exists under a given policy (used before deletion)
    boolean existsByPolicy_PolicyId(Long policyId);

    // Find coverages by type (e.g. all "Collision" coverages)
    List<Coverage> findByCoverageType(String coverageType);

    // Find coverages where limit amount is greater than or equal to a given value
    List<Coverage> findByLimitAmountGreaterThanEqual(BigDecimal amount);

    // Delete all coverages under a specific policy (used when a policy is deleted)
    void deleteByPolicy_PolicyId(Long policyId);
}
