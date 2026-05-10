package com.claimsurex.claimassessment.repository;

import com.claimsurex.claimassessment.entity.Assessment;
import com.claimsurex.claimassessment.enums.AssessmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface AssessmentRepository extends JpaRepository<Assessment, Long> {

    // Find all assessments for a specific claim
    List<Assessment> findByClaimId(Long claimId);

    // Find all assessments done by a specific assessor
    List<Assessment> findByAssessorId(Long assessorId);

    // Find all assessments by status
    List<Assessment> findByStatus(AssessmentStatus status);

    // Count how many assessments exist for a claim
    // Used in business rule — assessor workload check
    int countByAssessorIdAndStatus(Long assessorId, AssessmentStatus status);

    // Computation 1:
    // Get total estimated loss for a claim
    // Only adds up COMPLETED assessments
    // Returns BigDecimal — the sum of all estimatedLoss values
    // If no assessments found returns 0 using COALESCE
    @Query("SELECT COALESCE(SUM(a.estimatedLoss), 0) " +
            "FROM Assessment a " +
            "WHERE a.claimId = :claimId " +
            "AND a.status = :status")
    BigDecimal getTotalEstimatedLossByClaimId(
            @Param("claimId") Long claimId,
            @Param("status") AssessmentStatus status);
}