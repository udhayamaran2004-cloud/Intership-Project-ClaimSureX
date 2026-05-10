package com.claimsurex.fraudchecks.service;

import com.claimsurex.fraudchecks.entity.ComplianceRecord;
import com.claimsurex.fraudchecks.enums.CheckType;
import com.claimsurex.fraudchecks.enums.ComplianceResult;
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
public class ComplianceRecordServiceTest {

    @Mock
    private ComplianceRecordRepository
            complianceRecordRepository;

    @Mock
    private FraudCheckRepository fraudCheckRepository;

    @InjectMocks
    private ComplianceRecordServiceImpl
            complianceRecordService;

    private ComplianceRecord complianceRecord;

    @BeforeEach
    public void setUp() {

        complianceRecord = new ComplianceRecord();
        complianceRecord.setComplianceId(1L);
        complianceRecord.setClaimId(1L);
        complianceRecord.setCheckType(CheckType.KYC);
        complianceRecord.setResult(ComplianceResult.PASS);
        complianceRecord.setCheckedDate(
                LocalDate.now().minusDays(1));
        complianceRecord.setNotes(
                "Identity verified successfully");
    }

    // ── Test 1: Create — Success ──────────────────────────
    @Test
    public void testCreateComplianceRecord_Success() {

        when(complianceRecordRepository
                .findByClaimId(1L))
                .thenReturn(Collections.emptyList());
        when(fraudCheckRepository
                .countByClaimIdAndStatus(
                        1L, FraudStatus.OPEN))
                .thenReturn(0);
        when(complianceRecordRepository.save(
                any(ComplianceRecord.class)))
                .thenReturn(complianceRecord);

        ComplianceRecord result =
                complianceRecordService
                        .createComplianceRecord(
                                complianceRecord);

        assertNotNull(result);
        assertEquals(CheckType.KYC,
                result.getCheckType());
        verify(complianceRecordRepository, times(1))
                .save(any(ComplianceRecord.class));
    }

    // ── Test 2: FAIL Without Notes Throws Exception ───────
    @Test
    public void testCreateComplianceRecord_FailWithoutNotesThrowsException() {

        complianceRecord.setResult(ComplianceResult.FAIL);
        complianceRecord.setNotes(null);

        when(complianceRecordRepository
                .findByClaimId(1L))
                .thenReturn(Collections.emptyList());
        when(fraudCheckRepository
                .countByClaimIdAndStatus(
                        1L, FraudStatus.OPEN))
                .thenReturn(0);

        assertThrows(IllegalArgumentException.class,
                () -> complianceRecordService
                        .createComplianceRecord(
                                complianceRecord));

        verify(complianceRecordRepository, never())
                .save(any(ComplianceRecord.class));
    }

    // ── Test 3: Open Fraud Checks Throws Exception ────────
    @Test
    public void testCreateComplianceRecord_OpenFraudChecksThrowsException() {

        when(complianceRecordRepository
                .findByClaimId(1L))
                .thenReturn(Collections.emptyList());
        when(fraudCheckRepository
                .countByClaimIdAndStatus(
                        1L, FraudStatus.OPEN))
                .thenReturn(2);

        assertThrows(IllegalArgumentException.class,
                () -> complianceRecordService
                        .createComplianceRecord(
                                complianceRecord));

        verify(complianceRecordRepository, never())
                .save(any(ComplianceRecord.class));
    }

    // ── Test 4: Update PASS Record Throws Exception ───────
    @Test
    public void testUpdateComplianceRecord_PassThrowsException() {

        when(complianceRecordRepository.findById(1L))
                .thenReturn(Optional.of(complianceRecord));

        ComplianceRecord updateRequest =
                new ComplianceRecord();
        updateRequest.setClaimId(1L);
        updateRequest.setCheckType(CheckType.KYC);
        updateRequest.setResult(ComplianceResult.FAIL);
        updateRequest.setCheckedDate(
                LocalDate.now().minusDays(1));
        updateRequest.setNotes(
                "Updated notes for compliance check");

        assertThrows(IllegalArgumentException.class,
                () -> complianceRecordService
                        .updateComplianceRecord(
                                1L, updateRequest));

        verify(complianceRecordRepository, never())
                .save(any(ComplianceRecord.class));
    }

    // ── Test 5: Delete Always Throws Exception ────────────
    @Test
    public void testDeleteComplianceRecord_AlwaysThrowsException() {

        when(complianceRecordRepository.findById(1L))
                .thenReturn(Optional.of(complianceRecord));

        assertThrows(IllegalArgumentException.class,
                () -> complianceRecordService
                        .deleteComplianceRecord(1L));
    }

    // ── Test 6: Get Failed Compliance By Claim ID ─────────
    @Test
    public void testGetFailedComplianceByClaimId_Success() {

        ComplianceRecord failedRecord =
                new ComplianceRecord();
        failedRecord.setComplianceId(2L);
        failedRecord.setClaimId(1L);
        failedRecord.setCheckType(CheckType.AML);
        failedRecord.setResult(ComplianceResult.FAIL);
        failedRecord.setCheckedDate(
                LocalDate.now().minusDays(1));
        failedRecord.setNotes(
                "Suspicious transaction pattern"
                        + " detected in account");

        when(complianceRecordRepository
                .findByClaimId(1L))
                .thenReturn(Arrays.asList(failedRecord));
        when(complianceRecordRepository
                .findByClaimIdAndResult(
                        1L, ComplianceResult.FAIL))
                .thenReturn(Arrays.asList(failedRecord));

        List<ComplianceRecord> result =
                complianceRecordService
                        .getFailedComplianceByClaimId(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(ComplianceResult.FAIL,
                result.get(0).getResult());
    }
}