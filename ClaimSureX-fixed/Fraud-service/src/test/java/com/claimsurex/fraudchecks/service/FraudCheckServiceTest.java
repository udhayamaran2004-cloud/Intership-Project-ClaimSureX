package com.claimsurex.fraudchecks.service;

import com.claimsurex.fraudchecks.client.FnolServiceClient;
import com.claimsurex.fraudchecks.client.NotificationServiceClient;
import com.claimsurex.fraudchecks.client.PolicyServiceClient;
import com.claimsurex.fraudchecks.dto.ClaimResponseDTO;
import com.claimsurex.fraudchecks.dto.PolicySummaryDTO;
import com.claimsurex.fraudchecks.entity.FraudCheck;
import com.claimsurex.fraudchecks.enums.FraudSeverity;
import com.claimsurex.fraudchecks.enums.FraudStatus;
import com.claimsurex.fraudchecks.exception.ResourceNotFoundException;
import com.claimsurex.fraudchecks.repository.FraudCheckRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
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
public class FraudCheckServiceTest {

    @Mock
    private FraudCheckRepository fraudCheckRepository;

    @Mock
    private FnolServiceClient fnolServiceClient;

    @Mock
    private PolicyServiceClient policyServiceClient;

    @Mock
    private NotificationServiceClient notificationServiceClient;

    @InjectMocks
    private FraudCheckServiceImpl fraudCheckService;

    private FraudCheck fraudCheck;

    @BeforeEach
    public void setUp() {

        fraudCheck = new FraudCheck();
        fraudCheck.setFraudId(1L);
        fraudCheck.setClaimId(1L);
        fraudCheck.setRuleTriggered(
                "Multiple claims submitted for"
                        + " same vehicle in same period");
        fraudCheck.setSeverity(FraudSeverity.HIGH);
        fraudCheck.setFlaggedDate(
                LocalDate.now().minusDays(1));
        fraudCheck.setStatus(FraudStatus.OPEN);
    }

    // ── Test 1: Create — Success ──────────────────────────
    @Test
    public void testCreateFraudCheck_Success() {
        ClaimResponseDTO claimResponse = new ClaimResponseDTO();
        claimResponse.setClaimId(1L);
        claimResponse.setPolicyId(10L);
        when(fnolServiceClient.getClaimById(1L)).thenReturn(claimResponse);
        PolicySummaryDTO policy = new PolicySummaryDTO();
        policy.setPolicyId(10L);
        when(policyServiceClient.getPolicyById(10L)).thenReturn(policy);

        when(fraudCheckRepository.findByClaimId(1L))
                .thenReturn(Collections.emptyList());
        when(fraudCheckRepository.countByClaimId(1L))
                .thenReturn(0);
        when(fraudCheckRepository.save(
                any(FraudCheck.class)))
                .thenReturn(fraudCheck);

        FraudCheck result =
                fraudCheckService
                        .createFraudCheck(fraudCheck);

        assertNotNull(result);
        assertEquals(FraudStatus.OPEN,
                result.getStatus());
        verify(fraudCheckRepository, times(1))
                .save(any(FraudCheck.class));
    }

    // ── Test 2: CRITICAL Auto Sets ESCALATED ─────────────
    @Test
    public void testCreateFraudCheck_CriticalAutoSetsEscalated() {
        ClaimResponseDTO claimResponse = new ClaimResponseDTO();
        claimResponse.setClaimId(1L);
        claimResponse.setPolicyId(10L);
        when(fnolServiceClient.getClaimById(1L)).thenReturn(claimResponse);
        PolicySummaryDTO policy = new PolicySummaryDTO();
        policy.setPolicyId(10L);
        when(policyServiceClient.getPolicyById(10L)).thenReturn(policy);

        fraudCheck.setSeverity(FraudSeverity.CRITICAL);

        when(fraudCheckRepository.findByClaimId(1L))
                .thenReturn(Collections.emptyList());
        when(fraudCheckRepository.countByClaimId(1L))
                .thenReturn(0);

        FraudCheck savedCheck = new FraudCheck();
        savedCheck.setFraudId(1L);
        savedCheck.setClaimId(1L);
        savedCheck.setSeverity(FraudSeverity.CRITICAL);
        savedCheck.setStatus(FraudStatus.ESCALATED);
        savedCheck.setRuleTriggered(
                "Multiple claims submitted for"
                        + " same vehicle in same period");
        savedCheck.setFlaggedDate(
                LocalDate.now().minusDays(1));

        when(fraudCheckRepository.save(
                any(FraudCheck.class)))
                .thenReturn(savedCheck);

        FraudCheck result =
                fraudCheckService
                        .createFraudCheck(fraudCheck);

        assertNotNull(result);
        assertEquals(FraudStatus.ESCALATED,
                result.getStatus());
    }

    // ── Test 3: Duplicate Rule Throws Exception ───────────
    @Test
    public void testCreateFraudCheck_DuplicateThrowsException() {
        ClaimResponseDTO claimResponse = new ClaimResponseDTO();
        claimResponse.setClaimId(1L);
        claimResponse.setPolicyId(10L);
        when(fnolServiceClient.getClaimById(1L)).thenReturn(claimResponse);
        PolicySummaryDTO policy = new PolicySummaryDTO();
        policy.setPolicyId(10L);
        when(policyServiceClient.getPolicyById(10L)).thenReturn(policy);

        FraudCheck existing = new FraudCheck();
        existing.setFraudId(2L);
        existing.setClaimId(1L);
        existing.setRuleTriggered(
                "Multiple claims submitted for"
                        + " same vehicle in same period");
        existing.setSeverity(FraudSeverity.MEDIUM);
        existing.setStatus(FraudStatus.OPEN);

        when(fraudCheckRepository.findByClaimId(1L))
                .thenReturn(Arrays.asList(existing));

        assertThrows(IllegalArgumentException.class,
                () -> fraudCheckService
                        .createFraudCheck(fraudCheck));

        verify(fraudCheckRepository, never())
                .save(any(FraudCheck.class));
    }

    // ── Test 4: Max 5 Checks Per Claim ───────────────────
    @Test
    public void testCreateFraudCheck_MaxChecksThrowsException() {
        ClaimResponseDTO claimResponse = new ClaimResponseDTO();
        claimResponse.setClaimId(1L);
        claimResponse.setPolicyId(10L);
        when(fnolServiceClient.getClaimById(1L)).thenReturn(claimResponse);
        PolicySummaryDTO policy = new PolicySummaryDTO();
        policy.setPolicyId(10L);
        when(policyServiceClient.getPolicyById(10L)).thenReturn(policy);

        when(fraudCheckRepository.findByClaimId(1L))
                .thenReturn(Collections.emptyList());
        when(fraudCheckRepository.countByClaimId(1L))
                .thenReturn(5);

        assertThrows(IllegalArgumentException.class,
                () -> fraudCheckService
                        .createFraudCheck(fraudCheck));

        verify(fraudCheckRepository, never())
                .save(any(FraudCheck.class));
    }

    // ── Test 5: Get Open FraudChecks By Claim ID ─────────
    @Test
    public void testGetOpenFraudChecksByClaimId_Success() {

        when(fraudCheckRepository.findByClaimId(1L))
                .thenReturn(Arrays.asList(fraudCheck));
        when(fraudCheckRepository
                .findByClaimIdAndStatus(
                        1L, FraudStatus.OPEN))
                .thenReturn(Arrays.asList(fraudCheck));

        List<FraudCheck> result =
                fraudCheckService
                        .getOpenFraudChecksByClaimId(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(FraudStatus.OPEN,
                result.get(0).getStatus());
    }

    // ── Test 6: Get Critical FraudChecks By Claim ID ─────
    @Test
    public void testGetCriticalFraudChecksByClaimId_Success() {

        FraudCheck criticalCheck = new FraudCheck();
        criticalCheck.setFraudId(2L);
        criticalCheck.setClaimId(1L);
        criticalCheck.setRuleTriggered(
                "Claim amount exceeds policy"
                        + " limit by 40 percent");
        criticalCheck.setSeverity(FraudSeverity.CRITICAL);
        criticalCheck.setFlaggedDate(
                LocalDate.now().minusDays(1));
        criticalCheck.setStatus(FraudStatus.ESCALATED);

        when(fraudCheckRepository.findByClaimId(1L))
                .thenReturn(Arrays.asList(criticalCheck));
        when(fraudCheckRepository
                .findByClaimIdAndSeverity(
                        1L, FraudSeverity.CRITICAL))
                .thenReturn(Arrays.asList(criticalCheck));

        List<FraudCheck> result =
                fraudCheckService
                        .getCriticalFraudChecksByClaimId(
                                1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(FraudSeverity.CRITICAL,
                result.get(0).getSeverity());
    }
}