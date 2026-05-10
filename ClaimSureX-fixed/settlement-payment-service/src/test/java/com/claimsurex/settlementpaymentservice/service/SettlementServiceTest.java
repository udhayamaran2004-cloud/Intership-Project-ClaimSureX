package com.claimsurex.settlementpaymentservice.service;

import com.claimsurex.settlementpaymentservice.client.AdjudicationServiceClient;
import com.claimsurex.settlementpaymentservice.client.AnalyticsServiceClient;
import com.claimsurex.settlementpaymentservice.client.FnolServiceClient;
import com.claimsurex.settlementpaymentservice.client.NotificationServiceClient;
import com.claimsurex.settlementpaymentservice.client.dto.AdjudicationResponse;
import com.claimsurex.settlementpaymentservice.client.dto.FnolClaimResponse;
import com.claimsurex.settlementpaymentservice.dto.SettlementRequestDTO;
import com.claimsurex.settlementpaymentservice.dto.SettlementResponseDTO;
import com.claimsurex.settlementpaymentservice.entity.Settlement;
import com.claimsurex.settlementpaymentservice.exception.AnalyticsServiceUnavailableException;
import com.claimsurex.settlementpaymentservice.exception.NotificationServiceUnavailableException;
import com.claimsurex.settlementpaymentservice.exception.ResourceNotFoundException;
import com.claimsurex.settlementpaymentservice.repository.SettlementRepository;
import feign.FeignException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.InjectMocks;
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
class SettlementServiceTest {

    @Mock
    private SettlementRepository settlementRepository;

    @Mock
    private AdjudicationServiceClient adjudicationServiceClient;

    @Mock
    private NotificationServiceClient notificationServiceClient;

    @Mock
    private FnolServiceClient fnolServiceClient;

    @Mock
    private AnalyticsServiceClient analyticsServiceClient;

    @InjectMocks
    private SettlementServiceImpl settlementService;

    private Settlement settlement;
    private SettlementRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        settlementService = new SettlementServiceImpl(
                settlementRepository,
                new ModelMapper(),
                adjudicationServiceClient,
                fnolServiceClient,
                notificationServiceClient,
                analyticsServiceClient
        );

        settlement = Settlement.builder()
                .settlementId(1L)
                .claimId(101L)
                .approvedAmount(new BigDecimal("50000.00"))
                .settlementDate(LocalDate.now())
                .status(Settlement.SettlementStatus.INITIATED)
                .build();

        requestDTO = SettlementRequestDTO.builder()
                .claimId(101L)
                .approvedAmount(new BigDecimal("50000.00"))
                .settlementDate(LocalDate.now())
                .status(Settlement.SettlementStatus.INITIATED)
                .build();

        AdjudicationResponse approvedAdjudication = new AdjudicationResponse();
        approvedAdjudication.setClaimId(101L);
        approvedAdjudication.setDecision("Approve");
        lenient().when(adjudicationServiceClient.getAdjudicationsByClaimId(101L))
                .thenReturn(List.of(approvedAdjudication));

        FnolClaimResponse fnolClaimResponse = new FnolClaimResponse();
        fnolClaimResponse.setClaimId(101L);
        fnolClaimResponse.setPolicyId(501L);
        fnolClaimResponse.setReportedByUserId(7001L);
        fnolClaimResponse.setStatus("FILED");
        lenient().when(fnolServiceClient.getClaimById(101L)).thenReturn(fnolClaimResponse);

        // Mock notification and analytics clients - lenient to avoid unused stub warnings
        lenient().doNothing().when(notificationServiceClient).sendNotification(any());
        lenient().doNothing().when(analyticsServiceClient).logAnalyticsEvent(any());
    }

    @Test
    @DisplayName("Create Settlement - Success")
    void testCreateSettlement_Success() {
        when(settlementRepository.save(any(Settlement.class))).thenReturn(settlement);

        SettlementResponseDTO response = settlementService.createSettlement(requestDTO);

        assertNotNull(response);
        assertEquals(101L, response.getClaimId());
        assertEquals(new BigDecimal("50000.00"), response.getApprovedAmount());
        verify(settlementRepository, times(1)).save(any(Settlement.class));
        verify(notificationServiceClient, times(1)).sendNotification(any());
        verify(analyticsServiceClient, times(1)).logAnalyticsEvent(any());
    }

    @Test
    @DisplayName("Create Settlement - Notification Service Unavailable")
    void testCreateSettlement_NotificationServiceUnavailable() {
        when(settlementRepository.save(any(Settlement.class))).thenReturn(settlement);
        doThrow(mock(FeignException.class))
                .when(notificationServiceClient).sendNotification(any());

        assertThrows(NotificationServiceUnavailableException.class,
                () -> settlementService.createSettlement(requestDTO));
    }

    @Test
    @DisplayName("Create Settlement - Analytics Service Unavailable")
    void testCreateSettlement_AnalyticsServiceUnavailable() {
        when(settlementRepository.save(any(Settlement.class))).thenReturn(settlement);
        doThrow(mock(FeignException.class))
                .when(analyticsServiceClient).logAnalyticsEvent(any());

        assertThrows(AnalyticsServiceUnavailableException.class,
                () -> settlementService.createSettlement(requestDTO));
    }

    @Test
    @DisplayName("Get Settlement By ID - Success")
    void testGetSettlementById_Success() {
        when(settlementRepository.findById(1L)).thenReturn(Optional.of(settlement));

        SettlementResponseDTO response = settlementService.getSettlementById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getSettlementId());
        assertEquals(101L, response.getClaimId());
    }

    @Test
    @DisplayName("Get Settlement By ID - Not Found")
    void testGetSettlementById_NotFound() {
        when(settlementRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> settlementService.getSettlementById(99L));
    }

    @Test
    @DisplayName("Get All Settlements - Success")
    void testGetAllSettlements_Success() {
        when(settlementRepository.findAll()).thenReturn(List.of(settlement));

        List<SettlementResponseDTO> response = settlementService.getAllSettlements();

        assertNotNull(response);
        assertEquals(1, response.size());
    }

    @Test
    @DisplayName("Get Settlements By Claim ID")
    void testGetSettlementsByClaimId_Success() {
        when(settlementRepository.findByClaimId(101L)).thenReturn(List.of(settlement));

        List<SettlementResponseDTO> response = settlementService.getSettlementsByClaimId(101L);

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(101L, response.get(0).getClaimId());
    }

    @Test
    @DisplayName("Get Settlements By Status")
    void testGetSettlementsByStatus_Success() {
        when(settlementRepository.findByStatus(Settlement.SettlementStatus.INITIATED))
                .thenReturn(List.of(settlement));

        List<SettlementResponseDTO> response = settlementService.getSettlementsByStatus(Settlement.SettlementStatus.INITIATED);

        assertNotNull(response);
        assertEquals(1, response.size());
    }

    @Test
    @DisplayName("Update Settlement - Success")
    void testUpdateSettlement_Success() {
        when(settlementRepository.findById(1L)).thenReturn(Optional.of(settlement));
        when(settlementRepository.save(any(Settlement.class))).thenReturn(settlement);

        SettlementResponseDTO response = settlementService.updateSettlement(1L, requestDTO);

        assertNotNull(response);
        verify(settlementRepository, times(1)).save(any(Settlement.class));
    }

    @Test
    @DisplayName("Update Settlement - Not Found")
    void testUpdateSettlement_NotFound() {
        when(settlementRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> settlementService.updateSettlement(99L, requestDTO));
    }

    @Test
    @DisplayName("Delete Settlement - Success")
    void testDeleteSettlement_Success() {
        when(settlementRepository.findById(1L)).thenReturn(Optional.of(settlement));
        doNothing().when(settlementRepository).delete(settlement);

        assertDoesNotThrow(() -> settlementService.deleteSettlement(1L));
        verify(settlementRepository, times(1)).delete(settlement);
    }

    @Test
    @DisplayName("Delete Settlement - Not Found")
    void testDeleteSettlement_NotFound() {
        when(settlementRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> settlementService.deleteSettlement(99L));
    }
}
