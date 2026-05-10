package com.claimsurex.claimassessment.service;

import com.claimsurex.claimassessment.entity.Investigation;
import com.claimsurex.claimassessment.enums.InvestigationStatus;
import com.claimsurex.claimassessment.exception.ResourceNotFoundException;
import com.claimsurex.claimassessment.repository.InvestigationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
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
public class InvestigationServiceTest {

    @Mock
    private InvestigationRepository investigationRepository;

    @InjectMocks
    private InvestigationServiceImpl investigationService;

    private Investigation investigation;

    @BeforeEach
    public void setUp() {
        investigation = new Investigation();
        investigation.setInvestigationId(1L);
        investigation.setClaimId(1L);
        investigation.setInvestigatorId(201L);
        investigation.setInvestigationDate(
                LocalDate.now().minusDays(1));
        investigation.setFindings(
                "Suspicious activity found at the"
                        + " claim site needs further review");
        investigation.setRiskScore(5);
        investigation.setStatus(InvestigationStatus.OPEN);
    }

    @Test
    public void testCreateInvestigation_Success() {
        when(investigationRepository.findByClaimId(1L))
                .thenReturn(Collections.emptyList());
        when(investigationRepository
                .findByInvestigatorId(201L))
                .thenReturn(Collections.emptyList());
        when(investigationRepository.save(
                any(Investigation.class)))
                .thenReturn(investigation);

        Investigation result =
                investigationService
                        .createInvestigation(investigation);

        assertNotNull(result);
        assertEquals(InvestigationStatus.OPEN,
                result.getStatus());
        verify(investigationRepository, times(1))
                .save(any(Investigation.class));
    }

    @Test
    public void testCreateInvestigation_HighRiskAutoSetsInProgress() {
        investigation.setRiskScore(8);

        when(investigationRepository.findByClaimId(1L))
                .thenReturn(Collections.emptyList());
        when(investigationRepository
                .findByInvestigatorId(201L))
                .thenReturn(Collections.emptyList());

        Investigation savedInvestigation = new Investigation();
        savedInvestigation.setInvestigationId(1L);
        savedInvestigation.setRiskScore(8);
        savedInvestigation.setStatus(
                InvestigationStatus.IN_PROGRESS);

        when(investigationRepository.save(
                any(Investigation.class)))
                .thenReturn(savedInvestigation);

        Investigation result =
                investigationService
                        .createInvestigation(investigation);

        assertNotNull(result);
        assertEquals(InvestigationStatus.IN_PROGRESS,
                result.getStatus());
    }

    @Test
    public void testGetInvestigationById_NotFound() {
        when(investigationRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                investigationService
                        .getInvestigationById(999L));
    }

    @Test
    public void testUpdateInvestigation_CloseWithoutFindings() {
        when(investigationRepository.findById(1L))
                .thenReturn(Optional.of(investigation));

        Investigation updateRequest = new Investigation();
        updateRequest.setClaimId(1L);
        updateRequest.setInvestigatorId(201L);
        updateRequest.setInvestigationDate(
                LocalDate.now().minusDays(1));
        updateRequest.setRiskScore(5);
        updateRequest.setFindings("");
        updateRequest.setStatus(InvestigationStatus.CLOSED);

        assertThrows(IllegalArgumentException.class, () ->
                investigationService.updateInvestigation(
                        1L, updateRequest));

        verify(investigationRepository, never())
                .save(any(Investigation.class));
    }
}