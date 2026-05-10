package com.claimsurex.claimassessment.repository;

import com.claimsurex.claimassessment.entity.Investigation;
import com.claimsurex.claimassessment.enums.InvestigationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvestigationRepository extends JpaRepository<Investigation, Long> {

    // Find all investigations for a specific claim
    List<Investigation> findByClaimId(Long claimId);

    // Find all investigations assigned to a specific investigator
    List<Investigation> findByInvestigatorId(Long investigatorId);

    // Find all investigations by status e.g. OPEN, CLOSED
    List<Investigation> findByStatus(InvestigationStatus status);

    // Find all investigations where risk score is greater than or equal to a value
    List<Investigation> findByRiskScoreGreaterThanEqual(Integer riskScore);
}