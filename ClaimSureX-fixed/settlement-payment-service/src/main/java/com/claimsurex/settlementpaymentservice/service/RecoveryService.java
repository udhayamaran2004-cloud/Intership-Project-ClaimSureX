package com.claimsurex.settlementpaymentservice.service;

import com.claimsurex.settlementpaymentservice.dto.RecoveryRequestDTO;
import com.claimsurex.settlementpaymentservice.dto.RecoveryResponseDTO;
import com.claimsurex.settlementpaymentservice.entity.Recovery;

import java.util.List;

public interface RecoveryService {

    RecoveryResponseDTO createRecovery(
            RecoveryRequestDTO requestDTO);

    RecoveryResponseDTO getRecoveryById(Long recoveryId);

    List<RecoveryResponseDTO> getAllRecoveries();

    List<RecoveryResponseDTO> getRecoveriesByClaimId(
            Long claimId);

    List<RecoveryResponseDTO> getRecoveriesByType(
            Recovery.RecoveryType recoveryType);

    List<RecoveryResponseDTO> getRecoveriesByStatus(
            Recovery.RecoveryStatus status);

    RecoveryResponseDTO updateRecovery(Long recoveryId,
                                       RecoveryRequestDTO requestDTO);

    void deleteRecovery(Long recoveryId);
}