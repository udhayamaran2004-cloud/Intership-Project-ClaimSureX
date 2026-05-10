package com.claimsurex.claimadjudicationservice.service;

import com.claimsurex.claimadjudicationservice.client.FnolServiceClient;
import com.claimsurex.claimadjudicationservice.client.AssessmentServiceClient;
import com.claimsurex.claimadjudicationservice.client.FraudServiceClient;
import com.claimsurex.claimadjudicationservice.client.NotificationServiceClient;
import com.claimsurex.claimadjudicationservice.client.SettlementServiceClient;
import com.claimsurex.claimadjudicationservice.client.dto.AssessmentResponse;
import com.claimsurex.claimadjudicationservice.client.dto.FraudCheckResponse;
import com.claimsurex.claimadjudicationservice.client.dto.FnolClaimResponse;
import com.claimsurex.claimadjudicationservice.client.dto.NotificationRequest;
import com.claimsurex.claimadjudicationservice.client.dto.SettlementRequest;
import com.claimsurex.claimadjudicationservice.dto.AdjudicationRequestDTO;
import com.claimsurex.claimadjudicationservice.dto.AdjudicationResponseDTO;
import com.claimsurex.claimadjudicationservice.entity.Adjudication;
import com.claimsurex.claimadjudicationservice.enums.Decision;
import com.claimsurex.claimadjudicationservice.exception.FnolServiceUnavailableException;
import com.claimsurex.claimadjudicationservice.exception.AssessmentServiceUnavailableException;
import com.claimsurex.claimadjudicationservice.exception.FraudServiceUnavailableException;
import com.claimsurex.claimadjudicationservice.exception.ResourceNotFoundException;
import com.claimsurex.claimadjudicationservice.exception.SettlementServiceUnavailableException;
import feign.FeignException;
import com.claimsurex.claimadjudicationservice.repository.AdjudicationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdjudicationServiceImpl implements AdjudicationService {

    private final AdjudicationRepository adjudicationRepository;
    private final FnolServiceClient fnolServiceClient;
    private final AssessmentServiceClient assessmentServiceClient;
    private final FraudServiceClient fraudServiceClient;
    private final SettlementServiceClient settlementServiceClient;
    private final NotificationServiceClient notificationServiceClient;


    // -------------------- CREATE --------------------
    @Override
    public AdjudicationResponseDTO createAdjudication(AdjudicationRequestDTO requestDTO) {
        log.info("Creating new adjudication for claimId: {}", requestDTO.getClaimId());
        validateClaimExists(requestDTO.getClaimId());
        validateAssessmentExists(requestDTO.getClaimId());
        validateFraudServiceReachable(requestDTO.getClaimId());

        Adjudication adjudication = mapToEntity(requestDTO);
        Adjudication saved = adjudicationRepository.save(adjudication);

        log.info("Adjudication created successfully with ID: {}", saved.getAdjudicationId());

        // Auto-notify approver of the decision
        sendNotification(saved.getApproverId(),
                "Adjudication #" + saved.getAdjudicationId() + " for claim #" + saved.getClaimId()
                        + " has been recorded with decision: " + saved.getDecisionType() + ".",
                "CLAIM");

        // ---- Auto-initiate settlement when decision is Approve ----
        if (Decision.Approve.equals(saved.getDecisionType())) {
            initiateSettlement(saved);
        }

        return mapToResponseDTO(saved);
    }

    // -------------------- GET BY ID --------------------
    @Override
    public AdjudicationResponseDTO getAdjudicationById(Long adjudicationId) {
        log.info("Fetching adjudication with ID: {}", adjudicationId);

        Adjudication adjudication = adjudicationRepository.findById(adjudicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Adjudication", adjudicationId));

        return mapToResponseDTO(adjudication);
    }

    // -------------------- GET ALL --------------------
    @Override
    public List<AdjudicationResponseDTO> getAllAdjudications() {
        log.info("Fetching all adjudications");

        return adjudicationRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // -------------------- GET BY CLAIM ID --------------------
    @Override
    public List<AdjudicationResponseDTO> getAdjudicationsByClaimId(Long claimId) {
        log.info("Fetching adjudications for claimId: {}", claimId);

        return adjudicationRepository.findByClaimId(claimId)
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // -------------------- GET BY APPROVER ID --------------------
    @Override
    public List<AdjudicationResponseDTO> getAdjudicationsByApproverId(Long approverId) {
        log.info("Fetching adjudications for approverId: {}", approverId);

        return adjudicationRepository.findByApproverId(approverId)
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // -------------------- GET BY DECISION --------------------
    @Override
    public List<AdjudicationResponseDTO> getAdjudicationsByDecision(Decision decision) {
        return adjudicationRepository.findByDecisionType(decision)
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // -------------------- UPDATE --------------------
    @Override
    public AdjudicationResponseDTO updateAdjudication(Long adjudicationId,
                                                      AdjudicationRequestDTO requestDTO) {
        log.info("Updating adjudication with ID: {}", adjudicationId);
        validateClaimExists(requestDTO.getClaimId());
        validateAssessmentExists(requestDTO.getClaimId());
        validateFraudServiceReachable(requestDTO.getClaimId());

        Adjudication existing = adjudicationRepository.findById(adjudicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Adjudication", adjudicationId));

        existing.setClaimId(requestDTO.getClaimId());
        existing.setDecisionType(requestDTO.getDecision()); // ✅ use decisionType
        existing.setDecisionDate(requestDTO.getDecisionDate());
        existing.setApproverId(requestDTO.getApproverId());
        existing.setReason(requestDTO.getReason());

        Adjudication updated = adjudicationRepository.save(existing);

        log.info("Adjudication updated successfully with ID: {}", updated.getAdjudicationId());
        sendNotification(updated.getApproverId(),
                "Adjudication #" + updated.getAdjudicationId() + " for claim #" + updated.getClaimId()
                        + " has been updated. Decision: " + updated.getDecisionType() + ".",
                "CLAIM");
        return mapToResponseDTO(updated);
    }

    // -------------------- DELETE --------------------
    @Override
    public void deleteAdjudication(Long adjudicationId) {
        log.info("Deleting adjudication with ID: {}", adjudicationId);

        Adjudication existing = adjudicationRepository.findById(adjudicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Adjudication", adjudicationId));

        adjudicationRepository.delete(existing);
        log.info("Adjudication deleted successfully with ID: {}", adjudicationId);
    }

    // -------------------- MAPPER METHODS --------------------
    private Adjudication mapToEntity(AdjudicationRequestDTO dto) {
        return Adjudication.builder()
                .claimId(dto.getClaimId())
                .decisionType(dto.getDecision())
                .decisionDate(dto.getDecisionDate())
                .approverId(dto.getApproverId())
                .reason(dto.getReason())
                .build();
    }

    private AdjudicationResponseDTO mapToResponseDTO(Adjudication adjudication) {
        return AdjudicationResponseDTO.builder()
                .adjudicationId(adjudication.getAdjudicationId())
                .claimId(adjudication.getClaimId())
                .decision(adjudication.getDecisionType())
                .decisionDate(adjudication.getDecisionDate())
                .approverId(adjudication.getApproverId())
                .reason(adjudication.getReason())
                .build();
    }

    // -------------------- NOTIFICATION --------------------
    private void sendNotification(Long userId, String message, String category) {
        try {
            NotificationRequest request = NotificationRequest.builder()
                    .userId(userId)
                    .message(message)
                    .category(category)
                    .status("UNREAD")
                    .build();
            notificationServiceClient.sendNotification(request);
            log.info("Notification sent to userId: {}", userId);
        } catch (Exception ex) {
            log.warn("Failed to send notification to userId: {}. Cause: {}", userId, ex.getMessage());
        }
    }

    private void validateClaimExists(Long claimId) {
        try {
            FnolClaimResponse claim = fnolServiceClient.getClaimById(claimId);
            if (claim == null || claim.getClaimId() == null) {
                throw new ResourceNotFoundException("Claim not found with ID: " + claimId);
            }
        } catch (FeignException.NotFound ex) {
            throw new ResourceNotFoundException("Claim not found with ID: " + claimId);
        } catch (FeignException ex) {
            throw new FnolServiceUnavailableException("FNOL service is currently unavailable");
        }
    }

    private void validateAssessmentExists(Long claimId) {
        try {
            List<AssessmentResponse> assessments =
                    assessmentServiceClient.getAssessmentsByClaimId(claimId);
            if (assessments == null || assessments.isEmpty()) {
                throw new ResourceNotFoundException("No assessment found for claim ID: " + claimId);
            }
        } catch (FeignException.NotFound ex) {
            throw new ResourceNotFoundException("No assessment found for claim ID: " + claimId);
        } catch (FeignException ex) {
            throw new AssessmentServiceUnavailableException("Assessment service is currently unavailable");
        }
    }

    private void validateFraudServiceReachable(Long claimId) {
        try {
            List<FraudCheckResponse> fraudChecks = fraudServiceClient.getFraudChecksByClaimId(claimId);
            if (fraudChecks != null) {
                log.debug("Fraud checks count for claimId {}: {}", claimId, fraudChecks.size());
            }
        } catch (FeignException.NotFound ex) {
            log.debug("No fraud checks found for claimId {}. Continuing adjudication.", claimId);
        } catch (FeignException ex) {
            throw new FraudServiceUnavailableException("Fraud service is currently unavailable");
        }
    }

    // -------------------- INITIATE SETTLEMENT --------------------
    private void initiateSettlement(Adjudication adjudication) {
        log.info("Initiating settlement for approved claimId: {}", adjudication.getClaimId());
        try {
            SettlementRequest settlementRequest = SettlementRequest.builder()
                    .claimId(adjudication.getClaimId())
                    .approvedAmount(java.math.BigDecimal.ONE)
                    .settlementDate(adjudication.getDecisionDate())
                    .status("INITIATED")
                    .build();

            settlementServiceClient.createSettlement(settlementRequest);
            log.info("Settlement initiated successfully for claimId: {}", adjudication.getClaimId());
        } catch (FeignException ex) {
            log.warn("Settlement service unavailable for claimId: {}. Settlement not initiated. Cause: {}",
                    adjudication.getClaimId(), ex.getMessage());
            throw new SettlementServiceUnavailableException(
                    "Settlement service is currently unavailable. Adjudication saved but settlement not initiated.");
        }
    }
}