
package com.claimsurex.settlementpaymentservice.repository;

import com.claimsurex.settlementpaymentservice.entity.Recovery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class RecoveryRepositoryTest {

    @Autowired
    private RecoveryRepository recoveryRepository;

    private Recovery recovery;

    @BeforeEach
    void setUp() {
        recoveryRepository.deleteAll();

        recovery = Recovery.builder()
                .claimId(101L)
                .recoveryType(
                        Recovery.RecoveryType
                                .SUBROGATION)
                .amountRecovered(
                        new BigDecimal("10000.00"))
                .recoveryDate(LocalDate.now())
                .status(
                        Recovery.RecoveryStatus
                                .PENDING)
                .build();

        recoveryRepository.save(recovery);
    }

    @Test
    @DisplayName("Save Recovery - Success")
    void testSaveRecovery_Success() {
        Recovery newRecovery = Recovery.builder()
                .claimId(102L)
                .recoveryType(
                        Recovery.RecoveryType.SALVAGE)
                .amountRecovered(
                        new BigDecimal("5000.00"))
                .recoveryDate(LocalDate.now())
                .status(
                        Recovery.RecoveryStatus
                                .COMPLETED)
                .build();

        Recovery saved =
                recoveryRepository.save(newRecovery);

        assertNotNull(saved.getRecoveryId());
        assertEquals(102L, saved.getClaimId());
        assertEquals(
                Recovery.RecoveryType.SALVAGE,
                saved.getRecoveryType());
    }

    @Test
    @DisplayName("Find Recovery By ID - Success")
    void testFindById_Success() {
        Optional<Recovery> found =
                recoveryRepository.findById(
                        recovery.getRecoveryId());

        assertTrue(found.isPresent());
        assertEquals(101L,
                found.get().getClaimId());
    }

    @Test
    @DisplayName("Find Recovery By ID - Not Found")
    void testFindById_NotFound() {
        Optional<Recovery> found =
                recoveryRepository.findById(999L);

        assertFalse(found.isPresent());
    }

    @Test
    @DisplayName("Find Recovery By Claim ID")
    void testFindByClaimId_Success() {
        List<Recovery> result =
                recoveryRepository
                        .findByClaimId(101L);

        assertFalse(result.isEmpty());
        assertEquals(101L,
                result.get(0).getClaimId());
    }

    @Test
    @DisplayName("Find By Claim ID - Empty")
    void testFindByClaimId_Empty() {
        List<Recovery> result =
                recoveryRepository
                        .findByClaimId(999L);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Find By Type SUBROGATION")
    void testFindByType_Subrogation() {
        List<Recovery> result =
                recoveryRepository.findByRecoveryType(
                        Recovery.RecoveryType
                                .SUBROGATION);

        assertFalse(result.isEmpty());
        assertEquals(
                Recovery.RecoveryType.SUBROGATION,
                result.get(0).getRecoveryType());
    }

    @Test
    @DisplayName("Find By Type SALVAGE - Empty")
    void testFindByType_Salvage_Empty() {
        List<Recovery> result =
                recoveryRepository.findByRecoveryType(
                        Recovery.RecoveryType.SALVAGE);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Find By Status PENDING")
    void testFindByStatus_Pending() {
        List<Recovery> result =
                recoveryRepository.findByStatus(
                        Recovery.RecoveryStatus
                                .PENDING);

        assertFalse(result.isEmpty());
        assertEquals(
                Recovery.RecoveryStatus.PENDING,
                result.get(0).getStatus());
    }

    @Test
    @DisplayName("Find By Status COMPLETED - Empty")
    void testFindByStatus_Completed_Empty() {
        List<Recovery> result =
                recoveryRepository.findByStatus(
                        Recovery.RecoveryStatus
                                .COMPLETED);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Find By Status FAILED - Empty")
    void testFindByStatus_Failed_Empty() {
        List<Recovery> result =
                recoveryRepository.findByStatus(
                        Recovery.RecoveryStatus
                                .FAILED);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Exists By Claim ID - True")
    void testExistsByClaimId_True() {
        boolean exists =
                recoveryRepository
                        .existsByClaimId(101L);
        assertTrue(exists);
    }

    @Test
    @DisplayName("Exists By Claim ID - False")
    void testExistsByClaimId_False() {
        boolean exists =
                recoveryRepository
                        .existsByClaimId(999L);
        assertFalse(exists);
    }

    @Test
    @DisplayName("Update Recovery - Success")
    void testUpdateRecovery_Success() {
        Optional<Recovery> found =
                recoveryRepository.findById(
                        recovery.getRecoveryId());

        assertTrue(found.isPresent());

        Recovery toUpdate = found.get();
        toUpdate.setStatus(
                Recovery.RecoveryStatus.COMPLETED);
        toUpdate.setAmountRecovered(
                new BigDecimal("15000.00"));

        Recovery updated =
                recoveryRepository.save(toUpdate);

        assertEquals(
                Recovery.RecoveryStatus.COMPLETED,
                updated.getStatus());
        assertEquals(
                new BigDecimal("15000.00"),
                updated.getAmountRecovered());
    }

    @Test
    @DisplayName("Delete Recovery - Success")
    void testDeleteRecovery_Success() {
        recoveryRepository.delete(recovery);

        Optional<Recovery> found =
                recoveryRepository.findById(
                        recovery.getRecoveryId());

        assertFalse(found.isPresent());
    }

    @Test
    @DisplayName("Find All Recoveries - Success")
    void testFindAll_Success() {
        List<Recovery> result =
                recoveryRepository.findAll();

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("Find All Recoveries - Multiple")
    void testFindAll_Multiple() {
        Recovery second = Recovery.builder()
                .claimId(102L)
                .recoveryType(
                        Recovery.RecoveryType.SALVAGE)
                .amountRecovered(
                        new BigDecimal("5000.00"))
                .recoveryDate(LocalDate.now())
                .status(
                        Recovery.RecoveryStatus
                                .COMPLETED)
                .build();
        recoveryRepository.save(second);

        List<Recovery> result =
                recoveryRepository.findAll();

        assertEquals(2, result.size());
    }
}