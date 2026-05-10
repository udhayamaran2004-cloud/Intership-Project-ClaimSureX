package com.claimsurex.settlementpaymentservice.service;

import com.claimsurex.settlementpaymentservice.dto.SettlementRequestDTO;
import com.claimsurex.settlementpaymentservice.dto.SettlementResponseDTO;
import com.claimsurex.settlementpaymentservice.entity.Settlement;

import java.util.List;

public interface SettlementService {

    SettlementResponseDTO createSettlement(
            SettlementRequestDTO requestDTO);

    SettlementResponseDTO getSettlementById(Long settlementId);

    List<SettlementResponseDTO> getAllSettlements();

    List<SettlementResponseDTO> getSettlementsByClaimId(
            Long claimId);

    List<SettlementResponseDTO> getSettlementsByStatus(
            Settlement.SettlementStatus status);

    SettlementResponseDTO updateSettlement(Long settlementId,
                                           SettlementRequestDTO requestDTO);

    void deleteSettlement(Long settlementId);
}