package com.claimsurex.settlementpaymentservice.service;

import com.claimsurex.settlementpaymentservice.dto.RecoveryRequestDTO;
import com.claimsurex.settlementpaymentservice.dto.RecoveryResponseDTO;
import com.claimsurex.settlementpaymentservice.entity.Recovery;
import com.claimsurex.settlementpaymentservice.exception.ResourceNotFoundException;
import com.claimsurex.settlementpaymentservice.repository.RecoveryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecoveryServiceTest {

    @Mock
    private RecoveryRepository recoveryRepository;

    private RecoveryServiceImpl recoveryService;

    private Recovery recovery;
    private RecoveryRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        // Manually inject ModelMapper since RecoveryServiceImpl now requires it
        recoveryService = new RecoveryServiceImpl(recoveryRepository, new ModelMapper());

        recovery = Recovery.builder()
                .recoveryId(1L)
                .claimId(101L)
                .recoveryType(Recovery.RecoveryType.SUBROGATION)
                .amountRecovered(new BigDecimal("10000.00"))
                .recoveryDate(LocalDate.now())
                .status(Recovery.RecoveryStatus.PENDING)
                .build();

        requestDTO = RecoveryRequestDTO.builder()
                .claimId(101L)
                .recoveryType(Recovery.RecoveryType.SUBROGATION)
                .amountRecovered(new BigDecimal("10000.00"))
                .recoveryDate(LocalDate.now())
                .status(Recovery.RecoveryStatus.PENDING)
                .build();
    }

    @Test
    @DisplayName("Create Recovery - Success")
    void testCreateRecovery_Success() {
        when(recoveryRepository.save(any(Recovery.class))).thenReturn(recovery);

        RecoveryResponseDTO response = recoveryService.createRecovery(requestDTO);

        assertNotNull(response);
        assertEquals(101L, response.getClaimId());
        assertEquals(Recovery.RecoveryType.SUBROGATION, response.getRecoveryType());
        assertEquals(new BigDecimal("10000.00"), response.getAmountRecovered());
        verify(recoveryRepository, times(1)).save(any(Recovery.class));
    }

    @Test
    @DisplayName("Get Recovery By ID - Success")
    void testGetRecoveryById_Success() {
        when(recoveryRepository.findById(1L)).thenReturn(Optional.of(recovery));

        RecoveryResponseDTO response = recoveryService.getRecoveryById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getRecoveryId());
        assertEquals(101L, response.getClaimId());
    }

    @Test
    @DisplayName("Get Recovery By ID - Not Found")
    void testGetRecoveryById_NotFound() {
        when(recoveryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> recoveryService.getRecoveryById(99L));
    }

    @Test
    @DisplayName("Get All Recoveries - Success")
    void testGetAllRecoveries_Success() {
        when(recoveryRepository.findAll()).thenReturn(List.of(recovery));

        List<RecoveryResponseDTO> response = recoveryService.getAllRecoveries();

        assertNotNull(response);
        assertEquals(1, response.size());
    }

    @Test
    @DisplayName("Get Recoveries By Claim ID")
    void testGetRecoveriesByClaimId_Success() {
        when(recoveryRepository.findByClaimId(101L)).thenReturn(List.of(recovery));

        List<RecoveryResponseDTO> response = recoveryService.getRecoveriesByClaimId(101L);

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(101L, response.get(0).getClaimId());
    }

    @Test
    @DisplayName("Get Recoveries By Type")
    void testGetRecoveriesByType_Success() {
        when(recoveryRepository.findByRecoveryType(Recovery.RecoveryType.SUBROGATION))
                .thenReturn(List.of(recovery));

        List<RecoveryResponseDTO> response = recoveryService.getRecoveriesByType(Recovery.RecoveryType.SUBROGATION);

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(Recovery.RecoveryType.SUBROGATION, response.get(0).getRecoveryType());
    }

    @Test
    @DisplayName("Get Recoveries By Status")
    void testGetRecoveriesByStatus_Success() {
        when(recoveryRepository.findByStatus(Recovery.RecoveryStatus.PENDING))
                .thenReturn(List.of(recovery));

        List<RecoveryResponseDTO> response = recoveryService.getRecoveriesByStatus(Recovery.RecoveryStatus.PENDING);

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(Recovery.RecoveryStatus.PENDING, response.get(0).getStatus());
    }

    @Test
    @DisplayName("Update Recovery - Success")
    void testUpdateRecovery_Success() {
        when(recoveryRepository.findById(1L)).thenReturn(Optional.of(recovery));
        when(recoveryRepository.save(any(Recovery.class))).thenReturn(recovery);

        RecoveryResponseDTO response = recoveryService.updateRecovery(1L, requestDTO);

        assertNotNull(response);
        verify(recoveryRepository, times(1)).save(any(Recovery.class));
    }

    @Test
    @DisplayName("Update Recovery - Not Found")
    void testUpdateRecovery_NotFound() {
        when(recoveryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> recoveryService.updateRecovery(99L, requestDTO));
    }

    @Test
    @DisplayName("Delete Recovery - Success")
    void testDeleteRecovery_Success() {
        when(recoveryRepository.findById(1L)).thenReturn(Optional.of(recovery));
        doNothing().when(recoveryRepository).delete(recovery);

        assertDoesNotThrow(() -> recoveryService.deleteRecovery(1L));
        verify(recoveryRepository, times(1)).delete(recovery);
    }

    @Test
    @DisplayName("Delete Recovery - Not Found")
    void testDeleteRecovery_NotFound() {
        when(recoveryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> recoveryService.deleteRecovery(99L));
    }
}
