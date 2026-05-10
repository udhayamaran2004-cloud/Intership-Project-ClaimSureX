package com.claimsurex.fraudchecks.repository;

import com.claimsurex.fraudchecks.entity.FraudCheck;
import com.claimsurex.fraudchecks.enums.FraudSeverity;
import com.claimsurex.fraudchecks.enums.FraudStatus;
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
public class FraudCheckRepositoryTest {

    @Autowired
    private FraudCheckRepository fraudCheckRepository;

    @BeforeEach
    public void setUp() {

        FraudCheck check1 = new FraudCheck();
        check1.setClaimId(1L);
        check1.setRuleTriggered(
                "Multiple claims same vehicle period");
        check1.setSeverity(FraudSeverity.HIGH);
        check1.setFlaggedDate(
                LocalDate.now().minusDays(5));
        check1.setStatus(FraudStatus.OPEN);
        fraudCheckRepository.save(check1);

        FraudCheck check2 = new FraudCheck();
        check2.setClaimId(1L);
        check2.setRuleTriggered(
                "Claim amount exceeds policy limit");
        check2.setSeverity(FraudSeverity.CRITICAL);
        check2.setFlaggedDate(
                LocalDate.now().minusDays(3));
        check2.setStatus(FraudStatus.ESCALATED);
        fraudCheckRepository.save(check2);

        FraudCheck check3 = new FraudCheck();
        check3.setClaimId(2L);
        check3.setRuleTriggered(
                "No police report for theft claim");
        check3.setSeverity(FraudSeverity.MEDIUM);
        check3.setFlaggedDate(
                LocalDate.now().minusDays(1));
        check3.setStatus(FraudStatus.OPEN);
        fraudCheckRepository.save(check3);

        FraudCheck check4 = new FraudCheck();
        check4.setClaimId(3L);
        check4.setRuleTriggered(
                "Minor inconsistency in claim form");
        check4.setSeverity(FraudSeverity.LOW);
        check4.setFlaggedDate(
                LocalDate.now().minusDays(2));
        check4.setStatus(FraudStatus.RESOLVED);
        fraudCheckRepository.save(check4);
    }

    @AfterEach
    public void tearDown() {
        fraudCheckRepository.deleteAll();
    }

    // ── Test 1: findByClaimId ─────────────────────────────
    @Test
    public void testFindByClaimId_ReturnsTwoChecks() {

        List<FraudCheck> result =
                fraudCheckRepository.findByClaimId(1L);

        assertNotNull(result);
        assertEquals(2, result.size());
        for (FraudCheck check : result) {
            assertEquals(1L, check.getClaimId());
        }
    }

    // ── Test 2: findBySeverity CRITICAL ───────────────────
    @Test
    public void testFindBySeverity_ReturnsCriticalChecks() {

        List<FraudCheck> result =
                fraudCheckRepository.findBySeverity(
                        FraudSeverity.CRITICAL);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(FraudSeverity.CRITICAL,
                result.get(0).getSeverity());
    }

    // ── Test 3: findByClaimIdAndStatus OPEN ───────────────
    @Test
    public void testFindByClaimIdAndStatus_ReturnsOpenChecks() {

        List<FraudCheck> result =
                fraudCheckRepository
                        .findByClaimIdAndStatus(
                                1L, FraudStatus.OPEN);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(FraudStatus.OPEN,
                result.get(0).getStatus());
        assertEquals(1L,
                result.get(0).getClaimId());
    }

    // ── Test 4: countByClaimId ────────────────────────────
    @Test
    public void testCountByClaimId_ReturnsCorrectCount() {

        int count =
                fraudCheckRepository.countByClaimId(1L);

        assertEquals(2, count);
    }

    // ── Test 5: countByClaimIdAndStatus OPEN ─────────────
    @Test
    public void testCountByClaimIdAndStatus_ReturnsOpenCount() {

        int count = fraudCheckRepository
                .countByClaimIdAndStatus(
                        1L, FraudStatus.OPEN);

        assertEquals(1, count);
    }

    // ── Test 6: findByStatus ESCALATED ───────────────────
    @Test
    public void testFindByStatus_ReturnsEscalatedChecks() {

        List<FraudCheck> result =
                fraudCheckRepository.findByStatus(
                        FraudStatus.ESCALATED);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(FraudStatus.ESCALATED,
                result.get(0).getStatus());
    }
}