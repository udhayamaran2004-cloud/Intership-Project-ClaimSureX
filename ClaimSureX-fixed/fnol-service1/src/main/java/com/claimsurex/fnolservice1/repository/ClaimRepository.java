package com.claimsurex.fnolservice1.repository;

import com.claimsurex.fnolservice1.entity.Claim;
import com.claimsurex.fnolservice1.entity.Claim.ClaimStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClaimRepository extends JpaRepository<Claim, Long> {
    List<Claim> findByPolicyId(Long policyId);
    List<Claim> findByStatus(ClaimStatus status);
    List<Claim> findByReportedByUserId(Long reportedByUserId);
}