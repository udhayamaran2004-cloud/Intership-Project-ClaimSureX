package com.claimsurex.settlementpaymentservice.repository;

import com.claimsurex.settlementpaymentservice.entity.Settlement;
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
class SettlementRepositoryTest {

    @Autowired
    private SettlementRepository settlementRepository;

    private Settlement settlement;

    @BeforeEach
    void setUp() {
        settlementRepository.deleteAll();

        settlement = Settlement.builder()
                .claimId(101L)
                .approvedAmount(
                        new BigDecimal("50000.00"))
                .settlementDate(LocalDate.now())
                .status(
                        Settlement.SettlementStatus
                                .INITIATED)
                .build();

        settlementRepository.save(settlement);
    }

    @Test
    @DisplayName("Save Settlement - Success")
    void testSaveSettlement_Success() {
        Settlement newSettlement =
                Settlement.builder()
                        .claimId(102L)
                        .approvedAmount(
                                new BigDecimal("75000.00"))
                        .settlementDate(LocalDate.now())
                        .status(
                                Settlement.SettlementStatus
                                        .COMPLETED)
                        .build();

        Settlement saved =
                settlementRepository.save(newSettlement);

        assertNotNull(saved.getSettlementId());
        assertEquals(102L, saved.getClaimId());
        assertEquals(
                new BigDecimal("75000.00"),
                saved.getApprovedAmount());
    }

    @Test
    @DisplayName("Find Settlement By ID - Success")
    void testFindById_Success() {
        Optional<Settlement> found =
                settlementRepository.findById(
                        settlement.getSettlementId());

        assertTrue(found.isPresent());
        assertEquals(101L,
                found.get().getClaimId());
    }

    @Test
    @DisplayName("Find Settlement By ID - Not Found")
    void testFindById_NotFound() {
        Optional<Settlement> found =
                settlementRepository.findById(999L);

        assertFalse(found.isPresent());
    }

    @Test
    @DisplayName("Find Settlement By Claim ID")
    void testFindByClaimId_Success() {
        List<Settlement> result =
                settlementRepository
                        .findByClaimId(101L);

        assertFalse(result.isEmpty());
        assertEquals(101L,
                result.get(0).getClaimId());
    }

    @Test
    @DisplayName("Find Settlement By Claim ID - Empty")
    void testFindByClaimId_Empty() {
        List<Settlement> result =
                settlementRepository
                        .findByClaimId(999L);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Find By Status INITIATED")
    void testFindByStatus_Initiated() {
        List<Settlement> result =
                settlementRepository.findByStatus(
                        Settlement.SettlementStatus
                                .INITIATED);

        assertFalse(result.isEmpty());
        assertEquals(
                Settlement.SettlementStatus.INITIATED,
                result.get(0).getStatus());
    }

    @Test
    @DisplayName("Find By Status COMPLETED - Empty")
    void testFindByStatus_Completed_Empty() {
        List<Settlement> result =
                settlementRepository.findByStatus(
                        Settlement.SettlementStatus
                                .COMPLETED);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Exists By Claim ID - True")
    void testExistsByClaimId_True() {
        boolean exists =
                settlementRepository
                        .existsByClaimId(101L);
        assertTrue(exists);
    }

    @Test
    @DisplayName("Exists By Claim ID - False")
    void testExistsByClaimId_False() {
        boolean exists =
                settlementRepository
                        .existsByClaimId(999L);
        assertFalse(exists);
    }

    @Test
    @DisplayName("Update Settlement - Success")
    void testUpdateSettlement_Success() {
        Optional<Settlement> found =
                settlementRepository.findById(
                        settlement.getSettlementId());

        assertTrue(found.isPresent());

        Settlement toUpdate = found.get();
        toUpdate.setStatus(
                Settlement.SettlementStatus.COMPLETED);
        toUpdate.setApprovedAmount(
                new BigDecimal("60000.00"));

        Settlement updated =
                settlementRepository.save(toUpdate);

        assertEquals(
                Settlement.SettlementStatus.COMPLETED,
                updated.getStatus());
        assertEquals(
                new BigDecimal("60000.00"),
                updated.getApprovedAmount());
    }

    @Test
    @DisplayName("Delete Settlement - Success")
    void testDeleteSettlement_Success() {
        settlementRepository.delete(settlement);

        Optional<Settlement> found =
                settlementRepository.findById(
                        settlement.getSettlementId());

        assertFalse(found.isPresent());
    }

    @Test
    @DisplayName("Find All Settlements - Success")
    void testFindAll_Success() {
        List<Settlement> result =
                settlementRepository.findAll();

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("Find All Settlements - Multiple")
    void testFindAll_Multiple() {
        Settlement second = Settlement.builder()
                .claimId(102L)
                .approvedAmount(
                        new BigDecimal("75000.00"))
                .settlementDate(LocalDate.now())
                .status(
                        Settlement.SettlementStatus
                                .COMPLETED)
                .build();
        settlementRepository.save(second);

        List<Settlement> result =
                settlementRepository.findAll();

        assertEquals(2, result.size());
    }
}