package com.claimsurex.claimassessment.service;

import com.claimsurex.claimassessment.client.FraudServiceClient;
import com.claimsurex.claimassessment.client.dto.FraudSummaryClientResponse;
import com.claimsurex.claimassessment.dto.ClaimSummaryResponse;
import com.claimsurex.claimassessment.entity.AdjusterTask;
import com.claimsurex.claimassessment.entity.Assessment;
import com.claimsurex.claimassessment.entity.Investigation;
import com.claimsurex.claimassessment.enums.AssessmentStatus;
import com.claimsurex.claimassessment.enums.InvestigationStatus;
import com.claimsurex.claimassessment.enums.TaskStatus;
import com.claimsurex.claimassessment.exception.FraudServiceUnavailableException;
import com.claimsurex.claimassessment.repository.AdjusterTaskRepository;
import com.claimsurex.claimassessment.repository.AssessmentRepository;
import com.claimsurex.claimassessment.repository.InvestigationRepository;
import feign.FeignException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClaimSummaryServiceTest {

    @Mock
    private AssessmentRepository assessmentRepository;

    @Mock
    private InvestigationRepository investigationRepository;

    @Mock
    private AdjusterTaskRepository adjusterTaskRepository;

    @Mock
    private FraudServiceClient fraudServiceClient;

    @InjectMocks
    private ClaimSummaryServiceImpl claimSummaryService;

    @Test
    void testGetClaimSummaryByClaimId_SuccessWithFraudData() {
        Long claimId = 10L;

        when(assessmentRepository.findByClaimId(claimId))
                .thenReturn(List.of(new Assessment(
                        1L, claimId, 101L, LocalDate.now(),
                        new BigDecimal("12000.00"), "done",
                        AssessmentStatus.COMPLETED)));
        when(investigationRepository.findByClaimId(claimId))
                .thenReturn(List.of(new Investigation(
                        1L, claimId, 201L, LocalDate.now(),
                        "review", 8, InvestigationStatus.OPEN)));
        when(adjusterTaskRepository.findByClaimId(claimId))
                .thenReturn(List.of(new AdjusterTask(
                        1L, claimId, 301L, "Collect docs",
                        LocalDate.now().plusDays(1), TaskStatus.PENDING)));
        when(adjusterTaskRepository
                .findByClaimIdAndStatusAndDueDateBefore(
                        claimId, TaskStatus.PENDING, LocalDate.now()))
                .thenReturn(List.of());
        when(assessmentRepository.getTotalEstimatedLossByClaimId(
                claimId, AssessmentStatus.COMPLETED))
                .thenReturn(new BigDecimal("12000.00"));

        FraudSummaryClientResponse fraudSummary =
                new FraudSummaryClientResponse();
        fraudSummary.setClaimId(claimId);
        fraudSummary.setTotalFraudChecks(2);
        fraudSummary.setFailedComplianceChecks(1);
        fraudSummary.setOverallRiskLevel("HIGH");
        fraudSummary.setFraudStatusMessage("Fraud review required");
        when(fraudServiceClient.getFraudSummaryByClaimId(claimId))
                .thenReturn(fraudSummary);

        ClaimSummaryResponse response =
                claimSummaryService.getClaimSummaryByClaimId(claimId);

        assertEquals(2, response.getTotalFraudChecks());
        assertEquals(1, response.getFailedComplianceChecks());
        assertEquals("HIGH", response.getOverallRiskLevel());
    }

    @Test
    void testGetClaimSummaryByClaimId_FallbackWhenFraudDataNotFound() {
        Long claimId = 11L;

        when(assessmentRepository.findByClaimId(claimId))
                .thenReturn(List.of(new Assessment(
                        1L, claimId, 101L, LocalDate.now(),
                        new BigDecimal("9000.00"), "done",
                        AssessmentStatus.COMPLETED)));
        when(investigationRepository.findByClaimId(claimId))
                .thenReturn(List.of());
        when(adjusterTaskRepository.findByClaimId(claimId))
                .thenReturn(List.of());
        when(adjusterTaskRepository
                .findByClaimIdAndStatusAndDueDateBefore(
                        claimId, TaskStatus.PENDING, LocalDate.now()))
                .thenReturn(List.of());
        when(assessmentRepository.getTotalEstimatedLossByClaimId(
                claimId, AssessmentStatus.COMPLETED))
                .thenReturn(new BigDecimal("9000.00"));

        when(fraudServiceClient.getFraudSummaryByClaimId(claimId))
                .thenThrow(mock(FeignException.NotFound.class));

        ClaimSummaryResponse response =
                claimSummaryService.getClaimSummaryByClaimId(claimId);

        assertEquals(0, response.getTotalFraudChecks());
        assertEquals("UNKNOWN", response.getOverallRiskLevel());
    }

    @Test
    void testGetClaimSummaryByClaimId_FraudServiceUnavailable() {
        Long claimId = 12L;

        when(assessmentRepository.findByClaimId(claimId))
                .thenReturn(List.of(new Assessment(
                        1L, claimId, 101L, LocalDate.now(),
                        new BigDecimal("9000.00"), "done",
                        AssessmentStatus.COMPLETED)));
        when(investigationRepository.findByClaimId(claimId))
                .thenReturn(List.of());
        when(adjusterTaskRepository.findByClaimId(claimId))
                .thenReturn(List.of());
        when(adjusterTaskRepository
                .findByClaimIdAndStatusAndDueDateBefore(
                        claimId, TaskStatus.PENDING, LocalDate.now()))
                .thenReturn(List.of());
        when(assessmentRepository.getTotalEstimatedLossByClaimId(
                claimId, AssessmentStatus.COMPLETED))
                .thenReturn(new BigDecimal("9000.00"));

        when(fraudServiceClient.getFraudSummaryByClaimId(claimId))
                .thenThrow(mock(FeignException.class));

        assertThrows(FraudServiceUnavailableException.class,
                () -> claimSummaryService.getClaimSummaryByClaimId(claimId));
    }
}

