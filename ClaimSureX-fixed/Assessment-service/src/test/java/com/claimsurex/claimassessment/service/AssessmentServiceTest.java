package com.claimsurex.claimassessment.service;

import com.claimsurex.claimassessment.client.FnolServiceClient;
import com.claimsurex.claimassessment.client.FraudCheckServiceClient;
import com.claimsurex.claimassessment.client.NotificationServiceClient;
import com.claimsurex.claimassessment.client.dto.FnolClaimResponse;
import com.claimsurex.claimassessment.entity.Assessment;
import com.claimsurex.claimassessment.enums.AssessmentStatus;
import com.claimsurex.claimassessment.repository.AssessmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AssessmentServiceTest {

    @Mock
    private AssessmentRepository assessmentRepository;

    @Mock
    private FnolServiceClient fnolServiceClient;

    @Mock
    private FraudCheckServiceClient fraudCheckServiceClient;

    @Mock
    private NotificationServiceClient notificationServiceClient;

    @InjectMocks
    private AssessmentServiceImpl assessmentService;

    private Assessment assessment;

    @BeforeEach
    public void setUp() {
        assessment = new Assessment();
        assessment.setAssessmentId(1L);
        assessment.setClaimId(1L);
        assessment.setAssessorId(101L);
        assessment.setAssessmentDate(LocalDate.now().minusDays(1));
        assessment.setEstimatedLoss(new BigDecimal("50000.00"));
        assessment.setNotes("Vehicle damage assessed at the site");
        assessment.setStatus(AssessmentStatus.PENDING);
    }

    @Test
    public void testCreateAssessment_Success() {
        FnolClaimResponse fnolClaimResponse = new FnolClaimResponse();
        fnolClaimResponse.setClaimId(1L);
        when(fnolServiceClient.getClaimById(1L)).thenReturn(fnolClaimResponse);

        when(assessmentRepository.findByClaimId(1L))
                .thenReturn(Collections.emptyList());
        when(assessmentRepository.countByAssessorIdAndStatus(
                101L, AssessmentStatus.PENDING)).thenReturn(0);
        when(assessmentRepository.countByAssessorIdAndStatus(
                101L, AssessmentStatus.IN_PROGRESS)).thenReturn(0);
        when(assessmentRepository.save(any(Assessment.class)))
                .thenReturn(assessment);

        Assessment result =
                assessmentService.createAssessment(assessment);

        assertNotNull(result);
        assertEquals(AssessmentStatus.PENDING, result.getStatus());
        verify(assessmentRepository, times(1))
                .save(any(Assessment.class));
    }

    @Test
    public void testCreateAssessment_DuplicateThrowsException() {
        FnolClaimResponse fnolClaimResponse = new FnolClaimResponse();
        fnolClaimResponse.setClaimId(1L);
        when(fnolServiceClient.getClaimById(1L)).thenReturn(fnolClaimResponse);

        Assessment existing = new Assessment();
        existing.setAssessmentId(2L);
        existing.setClaimId(1L);
        existing.setAssessorId(101L);
        existing.setAssessmentDate(LocalDate.now().minusDays(1));
        existing.setStatus(AssessmentStatus.PENDING);

        when(assessmentRepository.findByClaimId(1L))
                .thenReturn(Arrays.asList(existing));

        assertThrows(IllegalArgumentException.class, () ->
                assessmentService.createAssessment(assessment));

        verify(assessmentRepository, never())
                .save(any(Assessment.class));
    }

    @Test
    public void testGetAssessmentById_Found() {
        when(assessmentRepository.findById(1L))
                .thenReturn(Optional.of(assessment));

        Assessment result =
                assessmentService.getAssessmentById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getAssessmentId());
    }

    @Test
    public void testUpdateAssessment_CompletedThrowsException() {
        assessment.setStatus(AssessmentStatus.COMPLETED);

        when(assessmentRepository.findById(1L))
                .thenReturn(Optional.of(assessment));

        Assessment updateRequest = new Assessment();
        updateRequest.setClaimId(1L);
        updateRequest.setAssessorId(101L);
        updateRequest.setAssessmentDate(
                LocalDate.now().minusDays(1));
        updateRequest.setEstimatedLoss(
                new BigDecimal("60000.00"));
        updateRequest.setStatus(AssessmentStatus.COMPLETED);

        assertThrows(IllegalArgumentException.class, () ->
                assessmentService.updateAssessment(
                        1L, updateRequest));

        verify(assessmentRepository, never())
                .save(any(Assessment.class));
    }
}