package com.claimsurex.settlementpaymentservice.service;

import com.claimsurex.settlementpaymentservice.client.AdjudicationServiceClient;
import com.claimsurex.settlementpaymentservice.client.AnalyticsServiceClient;
import com.claimsurex.settlementpaymentservice.client.FnolServiceClient;
import com.claimsurex.settlementpaymentservice.client.NotificationServiceClient;
import com.claimsurex.settlementpaymentservice.client.dto.AdjudicationResponse;
import com.claimsurex.settlementpaymentservice.client.dto.AnalyticsEventRequest;
import com.claimsurex.settlementpaymentservice.client.dto.FnolClaimResponse;
import com.claimsurex.settlementpaymentservice.client.dto.NotificationRequest;
import com.claimsurex.settlementpaymentservice.dto.SettlementRequestDTO;
import com.claimsurex.settlementpaymentservice.dto.SettlementResponseDTO;
import com.claimsurex.settlementpaymentservice.entity.Settlement;
import com.claimsurex.settlementpaymentservice.exception.AdjudicationServiceUnavailableException;
import com.claimsurex.settlementpaymentservice.exception.AnalyticsServiceUnavailableException;
import com.claimsurex.settlementpaymentservice.exception.FnolServiceUnavailableException;
import com.claimsurex.settlementpaymentservice.exception.NotificationServiceUnavailableException;
import com.claimsurex.settlementpaymentservice.exception.ResourceNotFoundException;
import com.claimsurex.settlementpaymentservice.repository.SettlementRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SettlementServiceImpl implements SettlementService {

    private final SettlementRepository settlementRepository;
    private final ModelMapper modelMapper;
    private final AdjudicationServiceClient adjudicationServiceClient;
    private final FnolServiceClient fnolServiceClient;
    private final NotificationServiceClient notificationServiceClient;
    private final AnalyticsServiceClient analyticsServiceClient;

    // -------------------- CREATE --------------------
    @Override
    public SettlementResponseDTO createSettlement(SettlementRequestDTO requestDTO) {
        log.info("Creating settlement for claimId: {}", requestDTO.getClaimId());

        validateClaimExists(requestDTO.getClaimId());
        validateApprovedAdjudicationExists(requestDTO.getClaimId());

        Settlement settlement = modelMapper.map(requestDTO, Settlement.class);
        Settlement saved = settlementRepository.save(settlement);

        log.info("Settlement created with ID: {}", saved.getSettlementId());

        // Send notification to user
        sendSettlementNotification(saved, "Settlement initiated for your claim");

        // Log analytics event
        logSettlementAnalytics(saved, "SETTLEMENT_CREATED");

        return modelMapper.map(saved, SettlementResponseDTO.class);
    }

    // -------------------- GET BY ID --------------------
    @Override
    public SettlementResponseDTO getSettlementById(Long settlementId) {
        log.info("Fetching settlement with ID: {}", settlementId);

        Settlement settlement = settlementRepository.findById(settlementId)
                .orElseThrow(() -> new ResourceNotFoundException("Settlement", settlementId));

        return modelMapper.map(settlement, SettlementResponseDTO.class);
    }

    // -------------------- GET ALL --------------------
    @Override
    public List<SettlementResponseDTO> getAllSettlements() {
        log.info("Fetching all settlements");

        return settlementRepository.findAll()
                .stream()
                .map(s -> modelMapper.map(s, SettlementResponseDTO.class))
                .collect(Collectors.toList());
    }

    // -------------------- GET BY CLAIM ID --------------------
    @Override
    public List<SettlementResponseDTO> getSettlementsByClaimId(Long claimId) {
        log.info("Fetching settlements for claimId: {}", claimId);

        return settlementRepository.findByClaimId(claimId)
                .stream()
                .map(s -> modelMapper.map(s, SettlementResponseDTO.class))
                .collect(Collectors.toList());
    }

    // -------------------- GET BY STATUS --------------------
    @Override
    public List<SettlementResponseDTO> getSettlementsByStatus(Settlement.SettlementStatus status) {
        log.info("Fetching settlements with status: {}", status);

        return settlementRepository.findByStatus(status)
                .stream()
                .map(s -> modelMapper.map(s, SettlementResponseDTO.class))
                .collect(Collectors.toList());
    }

    // -------------------- UPDATE --------------------
    @Override
    public SettlementResponseDTO updateSettlement(Long settlementId, SettlementRequestDTO requestDTO) {
        log.info("Updating settlement with ID: {}", settlementId);

        Settlement existing = settlementRepository.findById(settlementId)
                .orElseThrow(() -> new ResourceNotFoundException("Settlement", settlementId));

        modelMapper.map(requestDTO, existing);

        Settlement updated = settlementRepository.save(existing);

        log.info("Settlement updated with ID: {}", updated.getSettlementId());

        // Send notification on status update
        if (requestDTO.getStatus() != null) {
            sendSettlementNotification(updated, "Settlement status updated to: " + requestDTO.getStatus());
        }

        // Log analytics event
        logSettlementAnalytics(updated, "SETTLEMENT_UPDATED");

        return modelMapper.map(updated, SettlementResponseDTO.class);
    }

    // -------------------- DELETE --------------------
    @Override
    public void deleteSettlement(Long settlementId) {
        log.info("Deleting settlement with ID: {}", settlementId);

        Settlement existing = settlementRepository.findById(settlementId)
                .orElseThrow(() -> new ResourceNotFoundException("Settlement", settlementId));

        settlementRepository.delete(existing);
        log.info("Settlement deleted with ID: {}", settlementId);
    }

    // -------------------- VALIDATE ADJUDICATION --------------------

    /**
     * Verifies that at least one APPROVED adjudication exists for the given claimId
     * before allowing a settlement to be created manually.
     */
    private void validateApprovedAdjudicationExists(Long claimId) {
        try {
            List<AdjudicationResponse> adjudications =
                    adjudicationServiceClient.getAdjudicationsByClaimId(claimId);

            boolean hasApproved = adjudications != null && adjudications.stream()
                    .anyMatch(a -> "Approve".equalsIgnoreCase(a.getDecision()));

            if (!hasApproved) {
                throw new ResourceNotFoundException(
                        "No approved adjudication found for claimId: " + claimId
                                + ". Settlement can only be created for approved claims.");
            }
        } catch (FeignException.NotFound ex) {
            throw new ResourceNotFoundException(
                    "No adjudication found for claimId: " + claimId);
        } catch (FeignException ex) {
            log.warn("Adjudication service unavailable while validating claimId: {}", claimId);
            throw new AdjudicationServiceUnavailableException(
                    "Adjudication service is currently unavailable");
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

    // -------------------- NOTIFICATION INTEGRATION --------------------

    /**
     * Sends a notification to the user about settlement status.
     * Failures in notification service are logged but not fatal.
     */
    private void sendSettlementNotification(Settlement settlement, String message) {
        try {
            NotificationRequest notification = NotificationRequest.builder()
                    .userId(settlement.getClaimId())  // Using claimId as userId proxy
                    .message(message)
                    .category("PAYMENT")
                    .status("UNREAD")
                    .build();
            notificationServiceClient.sendNotification(notification);
            log.info("Notification sent for settlement ID: {}", settlement.getSettlementId());
        } catch (FeignException ex) {
            log.warn("Failed to send notification for settlement ID: {}. Error: {}",
                    settlement.getSettlementId(), ex.getMessage());
            throw new NotificationServiceUnavailableException(
                    "Notification service is currently unavailable");
        }
    }

    // -------------------- ANALYTICS INTEGRATION --------------------

    /**
     * Logs settlement analytics event for reporting purposes.
     * Failures in analytics service are logged but not fatal.
     */
    private void logSettlementAnalytics(Settlement settlement, String eventType) {
        try {
            AnalyticsEventRequest event = AnalyticsEventRequest.builder()
                    .claimId(settlement.getClaimId())
                    .eventType(eventType)
                    .amount(settlement.getApprovedAmount())
                    .date(settlement.getSettlementDate())
                    .status(settlement.getStatus().toString())
                    .build();
            analyticsServiceClient.logAnalyticsEvent(event);
            log.info("Analytics event logged for settlement ID: {}", settlement.getSettlementId());
        } catch (FeignException ex) {
            log.warn("Failed to log analytics for settlement ID: {}. Error: {}",
                    settlement.getSettlementId(), ex.getMessage());
            throw new AnalyticsServiceUnavailableException(
                    "Analytics service is currently unavailable");
        }
    }
}
