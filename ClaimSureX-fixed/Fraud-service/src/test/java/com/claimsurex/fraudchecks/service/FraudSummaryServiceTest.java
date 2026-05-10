package com.claimsurex.fraudchecks.service;

import com.claimsurex.fraudchecks.dto.FraudSummaryResponse;
import com.claimsurex.fraudchecks.entity.ComplianceRecord;
import com.claimsurex.fraudchecks.entity.FraudCheck;
import com.claimsurex.fraudchecks.enums.CheckType;
import com.claimsurex.fraudchecks.enums.ComplianceResult;
import com.claimsurex.fraudchecks.enums.FraudSeverity;
import com.claimsurex.fraudchecks.enums.FraudStatus;
import com.claimsurex.fraudchecks.exception.ResourceNotFoundException;
import com.claimsurex.fraudchecks.repository.ComplianceRecordRepository;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class FraudSummaryServiceTest {

    @Mock
    private FraudCheckRepository fraudCheckRepository;

    @Mock
    private ComplianceRecordRepository
            complianceRecordRepository;

    @InjectMocks
    private FraudSummaryServiceImpl fraudSummaryService;

    private FraudCheck criticalFraudCheck;
    private FraudCheck openFraudCheck;
    private ComplianceRecord passedRecord;
    private ComplianceRecord failedRecord;
    private ComplianceRecord kycRecord;
    private ComplianceRecord amlRecord;
    private ComplianceRecord regulatoryRecord;

    @BeforeEach
    public void setUp() {

        criticalFraudCheck = new FraudCheck();
        criticalFraudCheck.setFraudId(1L);
        criticalFraudCheck.setClaimId(1L);
        criticalFraudCheck.setRuleTriggered(
                "Claim amount exceeds policy limit");
        criticalFraudCheck.setSeverity(
                FraudSeverity.CRITICAL);
        criticalFraudCheck.setFlaggedDate(
                LocalDate.now().minusDays(1));
        criticalFraudCheck.setStatus(
                FraudStatus.ESCALATED);

        openFraudCheck = new FraudCheck();
        openFraudCheck.setFraudId(2L);
        openFraudCheck.setClaimId(1L);
        openFraudCheck.setRuleTriggered(
                "Multiple claims same period");
        openFraudCheck.setSeverity(FraudSeverity.MEDIUM);
        openFraudCheck.setFlaggedDate(
                LocalDate.now().minusDays(1));
        openFraudCheck.setStatus(FraudStatus.OPEN);

        passedRecord = new ComplianceRecord();
        passedRecord.setComplianceId(1L);
        passedRecord.setClaimId(1L);
        passedRecord.setCheckType(CheckType.KYC);
        passedRecord.setResult(ComplianceResult.PASS);
        passedRecord.setCheckedDate(
                LocalDate.now().minusDays(1));

        failedRecord = new ComplianceRecord();
        failedRecord.setComplianceId(2L);
        failedRecord.setClaimId(1L);
        failedRecord.setCheckType(CheckType.AML);
        failedRecord.setResult(ComplianceResult.FAIL);
        failedRecord.setCheckedDate(
                LocalDate.now().minusDays(1));
        failedRecord.setNotes(
                "Suspicious transaction detected");

        kycRecord = new ComplianceRecord();
        kycRecord.setClaimId(4L);
        kycRecord.setCheckType(CheckType.KYC);
        kycRecord.setResult(ComplianceResult.PASS);
        kycRecord.setCheckedDate(
                LocalDate.now().minusDays(1));

        amlRecord = new ComplianceRecord();
        amlRecord.setClaimId(4L);
        amlRecord.setCheckType(CheckType.AML);
        amlRecord.setResult(ComplianceResult.PASS);
        amlRecord.setCheckedDate(
                LocalDate.now().minusDays(1));

        regulatoryRecord = new ComplianceRecord();
        regulatoryRecord.setClaimId(4L);
        regulatoryRecord.setCheckType(
                CheckType.REGULATORY);
        regulatoryRecord.setResult(ComplianceResult.PASS);
        regulatoryRecord.setCheckedDate(
                LocalDate.now().minusDays(1));
    }

    // ── Test 1: No Data Throws Exception ──────────────────
    @Test
    public void testGetFraudSummary_NoDataThrowsException() {

        when(fraudCheckRepository.findByClaimId(999L))
                .thenReturn(Collections.emptyList());
        when(complianceRecordRepository
                .findByClaimId(999L))
                .thenReturn(Collections.emptyList());

        assertThrows(ResourceNotFoundException.class,
                () -> fraudSummaryService
                        .getFraudSummaryByClaimId(999L));
    }

    // ── Test 2: CRITICAL Fraud — Risk Level CRITICAL ──────
    @Test
    public void testGetFraudSummary_CriticalRiskLevel() {

        when(fraudCheckRepository.findByClaimId(1L))
                .thenReturn(
                        Arrays.asList(criticalFraudCheck));
        when(complianceRecordRepository
                .findByClaimId(1L))
                .thenReturn(
                        Arrays.asList(passedRecord));

        FraudSummaryResponse result =
                fraudSummaryService
                        .getFraudSummaryByClaimId(1L);

        assertNotNull(result);
        assertEquals("CRITICAL",
                result.getOverallRiskLevel());
        assertEquals(1,
                result.getCriticalFraudChecks());
    }

    // ── Test 3: Failed Compliance — Risk Level HIGH ───────
    @Test
    public void testGetFraudSummary_HighRiskLevel() {

        when(fraudCheckRepository.findByClaimId(1L))
                .thenReturn(
                        Arrays.asList(openFraudCheck));
        when(complianceRecordRepository
                .findByClaimId(1L))
                .thenReturn(
                        Arrays.asList(failedRecord));

        FraudSummaryResponse result =
                fraudSummaryService
                        .getFraudSummaryByClaimId(1L);

        assertNotNull(result);
        assertEquals("HIGH",
                result.getOverallRiskLevel());
        assertEquals(1,
                result.getFailedComplianceChecks());
    }

    // ── Test 4: Open Fraud — Risk Level MEDIUM ────────────
    @Test
    public void testGetFraudSummary_MediumRiskLevel() {

        when(fraudCheckRepository.findByClaimId(1L))
                .thenReturn(
                        Arrays.asList(openFraudCheck));
        when(complianceRecordRepository
                .findByClaimId(1L))
                .thenReturn(
                        Arrays.asList(passedRecord));

        FraudSummaryResponse result =
                fraudSummaryService
                        .getFraudSummaryByClaimId(1L);

        assertNotNull(result);
        assertEquals("MEDIUM",
                result.getOverallRiskLevel());
        assertEquals(1,
                result.getOpenFraudChecks());
    }

    // ── Test 5: All Clear — Risk Level LOW ────────────────
    @Test
    public void testGetFraudSummary_LowRiskLevel() {

        FraudCheck resolvedCheck = new FraudCheck();
        resolvedCheck.setFraudId(1L);
        resolvedCheck.setClaimId(4L);
        resolvedCheck.setRuleTriggered(
                "Minor inconsistency in claim");
        resolvedCheck.setSeverity(FraudSeverity.LOW);
        resolvedCheck.setFlaggedDate(
                LocalDate.now().minusDays(5));
        resolvedCheck.setStatus(FraudStatus.RESOLVED);

        when(fraudCheckRepository.findByClaimId(4L))
                .thenReturn(
                        Arrays.asList(resolvedCheck));
        when(complianceRecordRepository
                .findByClaimId(4L))
                .thenReturn(Arrays.asList(
                        kycRecord,
                        amlRecord,
                        regulatoryRecord));

        FraudSummaryResponse result =
                fraudSummaryService
                        .getFraudSummaryByClaimId(4L);

        assertNotNull(result);
        assertEquals("LOW",
                result.getOverallRiskLevel());
        assertEquals(0,
                result.getOpenFraudChecks());
        assertEquals(0,
                result.getCriticalFraudChecks());
    }

    // ── Test 6: All 3 Compliance Types Done ───────────────
    @Test
    public void testGetFraudSummary_AllComplianceTypesDone() {

        when(fraudCheckRepository.findByClaimId(4L))
                .thenReturn(Collections.emptyList());
        when(complianceRecordRepository
                .findByClaimId(4L))
                .thenReturn(Arrays.asList(
                        kycRecord,
                        amlRecord,
                        regulatoryRecord));

        FraudSummaryResponse result =
                fraudSummaryService
                        .getFraudSummaryByClaimId(4L);

        assertNotNull(result);
        assertTrue(result.isKycDone());
        assertTrue(result.isAmlDone());
        assertTrue(result.isRegulatoryDone());
        assertEquals(3,
                result.getPassedComplianceChecks());
        assertEquals(0,
                result.getFailedComplianceChecks());
    }
}