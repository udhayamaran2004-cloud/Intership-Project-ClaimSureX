package com.claimsurex.claimadjudicationservice.service;

import com.claimsurex.claimadjudicationservice.dto.AdjudicationRequestDTO;
import com.claimsurex.claimadjudicationservice.dto.AdjudicationResponseDTO;
import com.claimsurex.claimadjudicationservice.enums.Decision;

import java.util.List;

public interface AdjudicationService {

    // Create new adjudication
    AdjudicationResponseDTO createAdjudication(AdjudicationRequestDTO requestDTO);

    // Get adjudication by ID
    AdjudicationResponseDTO getAdjudicationById(Long adjudicationId);

    // Get all adjudications
    List<AdjudicationResponseDTO> getAllAdjudications();

    // Get adjudications by claim ID
    List<AdjudicationResponseDTO> getAdjudicationsByClaimId(Long claimId);

    // Get adjudications by approver ID
    List<AdjudicationResponseDTO> getAdjudicationsByApproverId(Long approverId);

    // Get adjudications by decision
    List<AdjudicationResponseDTO> getAdjudicationsByDecision(Decision decision);

    // Update adjudication
    AdjudicationResponseDTO updateAdjudication(Long adjudicationId,
                                               AdjudicationRequestDTO requestDTO);

    // Delete adjudication
    void deleteAdjudication(Long adjudicationId);
}