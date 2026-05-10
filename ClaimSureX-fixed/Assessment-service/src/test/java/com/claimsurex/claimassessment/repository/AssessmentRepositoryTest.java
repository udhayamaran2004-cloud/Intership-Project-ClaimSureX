package com.claimsurex.claimassessment.repository;

import com.claimsurex.claimassessment.entity.Assessment;
import com.claimsurex.claimassessment.enums.AssessmentStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
@ActiveProfiles("test")
public class AssessmentRepositoryTest {

    @Autowired
    private AssessmentRepository assessmentRepository;

    @BeforeEach
    public void setUp() {
        Assessment assessment1 = new Assessment();
        assessment1.setClaimId(1L);
        assessment1.setAssessorId(101L);
        assessment1.setAssessmentDate(
                LocalDate.now().minusDays(5));
        assessment1.setEstimatedLoss(
                new BigDecimal("50000.00"));
        assessment1.setNotes("First assessment completed");
        assessment1.setStatus(AssessmentStatus.COMPLETED);
        assessmentRepository.save(assessment1);

        Assessment assessment2 = new Assessment();
        assessment2.setClaimId(1L);
        assessment2.setAssessorId(102L);
        assessment2.setAssessmentDate(
                LocalDate.now().minusDays(3));
        assessment2.setEstimatedLoss(
                new BigDecimal("30000.00"));
        assessment2.setNotes("Second assessment completed");
        assessment2.setStatus(AssessmentStatus.COMPLETED);
        assessmentRepository.save(assessment2);

        Assessment assessment3 = new Assessment();
        assessment3.setClaimId(2L);
        assessment3.setAssessorId(101L);
        assessment3.setAssessmentDate(
                LocalDate.now().minusDays(1));
        assessment3.setEstimatedLoss(
                new BigDecimal("20000.00"));
        assessment3.setNotes("Third assessment pending");
        assessment3.setStatus(AssessmentStatus.PENDING);
        assessmentRepository.save(assessment3);
    }

    @AfterEach
    public void tearDown() {
        assessmentRepository.deleteAll();
    }

    @Test
    public void testFindByClaimId_ReturnsTwoAssessments() {
        List<Assessment> result =
                assessmentRepository.findByClaimId(1L);

        assertNotNull(result);
        assertEquals(2, result.size());
        for (Assessment assessment : result) {
            assertEquals(1L, assessment.getClaimId());
        }
    }

    @Test
    public void testFindByStatus_ReturnsCompletedAssessments() {
        List<Assessment> result =
                assessmentRepository.findByStatus(
                        AssessmentStatus.COMPLETED);

        assertNotNull(result);
        assertEquals(2, result.size());
        for (Assessment assessment : result) {
            assertEquals(AssessmentStatus.COMPLETED,
                    assessment.getStatus());
        }
    }

    @Test
    public void testCountByAssessorIdAndStatus_ReturnsCorrectCount() {
        int count = assessmentRepository
                .countByAssessorIdAndStatus(
                        101L, AssessmentStatus.PENDING);

        assertEquals(1, count);
    }

    @Test
    public void testGetTotalEstimatedLoss_ReturnsCorrectSum() {
        BigDecimal totalLoss =
                assessmentRepository
                        .getTotalEstimatedLossByClaimId(
                                1L, AssessmentStatus.COMPLETED);

        assertNotNull(totalLoss);
        assertEquals(new BigDecimal("80000.00"), totalLoss);
    }
}