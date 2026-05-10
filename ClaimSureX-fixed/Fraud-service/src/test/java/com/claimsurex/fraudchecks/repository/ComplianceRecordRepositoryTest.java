package com.claimsurex.fraudchecks.repository;

import com.claimsurex.fraudchecks.entity.ComplianceRecord;
import com.claimsurex.fraudchecks.enums.CheckType;
import com.claimsurex.fraudchecks.enums.ComplianceResult;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
@ActiveProfiles("test")
public class ComplianceRecordRepositoryTest {

    @Autowired
    private ComplianceRecordRepository
            complianceRecordRepository;

    @BeforeEach
    public void setUp() {

        ComplianceRecord record1 = new ComplianceRecord();
        record1.setClaimId(1L);
        record1.setCheckType(CheckType.KYC);
        record1.setResult(ComplianceResult.PASS);
        record1.setCheckedDate(
                LocalDate.now().minusDays(5));
        record1.setNotes(
                "Identity verified successfully");
        complianceRecordRepository.save(record1);

        ComplianceRecord record2 = new ComplianceRecord();
        record2.setClaimId(1L);
        record2.setCheckType(CheckType.AML);
        record2.setResult(ComplianceResult.FAIL);
        record2.setCheckedDate(
                LocalDate.now().minusDays(3));
        record2.setNotes(
                "Suspicious transaction pattern"
                        + " detected in account history");
        complianceRecordRepository.save(record2);

        ComplianceRecord record3 = new ComplianceRecord();
        record3.setClaimId(2L);
        record3.setCheckType(CheckType.KYC);
        record3.setResult(ComplianceResult.PASS);
        record3.setCheckedDate(
                LocalDate.now().minusDays(2));
        record3.setNotes(
                "Identity verified successfully");
        complianceRecordRepository.save(record3);

        ComplianceRecord record4 = new ComplianceRecord();
        record4.setClaimId(2L);
        record4.setCheckType(CheckType.REGULATORY);
        record4.setResult(ComplianceResult.PASS);
        record4.setCheckedDate(
                LocalDate.now().minusDays(1));
        record4.setNotes(
                "All regulatory requirements met");
        complianceRecordRepository.save(record4);
    }

    @AfterEach
    public void tearDown() {
        complianceRecordRepository.deleteAll();
    }

    // ── Test 1: findByClaimId ─────────────────────────────
    @Test
    public void testFindByClaimId_ReturnsTwoRecords() {

        List<ComplianceRecord> result =
                complianceRecordRepository
                        .findByClaimId(1L);

        assertNotNull(result);
        assertEquals(2, result.size());
        for (ComplianceRecord record : result) {
            assertEquals(1L, record.getClaimId());
        }
    }

    // ── Test 2: findByCheckType KYC ───────────────────────
    @Test
    public void testFindByCheckType_ReturnsKycRecords() {

        List<ComplianceRecord> result =
                complianceRecordRepository
                        .findByCheckType(CheckType.KYC);

        assertNotNull(result);
        assertEquals(2, result.size());
        for (ComplianceRecord record : result) {
            assertEquals(CheckType.KYC,
                    record.getCheckType());
        }
    }

    // ── Test 3: findByResult FAIL ─────────────────────────
    @Test
    public void testFindByResult_ReturnsFailRecords() {

        List<ComplianceRecord> result =
                complianceRecordRepository
                        .findByResult(ComplianceResult.FAIL);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(ComplianceResult.FAIL,
                result.get(0).getResult());
    }

    // ── Test 4: findByClaimIdAndResult FAIL ───────────────
    @Test
    public void testFindByClaimIdAndResult_ReturnsFailForClaim() {

        List<ComplianceRecord> result =
                complianceRecordRepository
                        .findByClaimIdAndResult(
                                1L,
                                ComplianceResult.FAIL);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(ComplianceResult.FAIL,
                result.get(0).getResult());
        assertEquals(1L,
                result.get(0).getClaimId());
    }

    // ── Test 5: countByClaimIdAndResult FAIL ──────────────
    @Test
    public void testCountByClaimIdAndResult_ReturnsCorrectCount() {

        int count = complianceRecordRepository
                .countByClaimIdAndResult(
                        1L, ComplianceResult.FAIL);

        assertEquals(1, count);
    }

    // ── Test 6: findByClaimIdAndCheckType AML ─────────────
    @Test
    public void testFindByClaimIdAndCheckType_ReturnsAmlRecord() {

        List<ComplianceRecord> result =
                complianceRecordRepository
                        .findByClaimIdAndCheckType(
                                1L, CheckType.AML);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(CheckType.AML,
                result.get(0).getCheckType());
        assertEquals(1L,
                result.get(0).getClaimId());
    }
}