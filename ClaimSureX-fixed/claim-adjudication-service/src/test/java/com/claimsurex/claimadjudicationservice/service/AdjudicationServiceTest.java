package com.claimsurex.claimadjudicationservice.service;

import com.claimsurex.claimadjudicationservice.client.FnolServiceClient;
import com.claimsurex.claimadjudicationservice.client.AssessmentServiceClient;
import com.claimsurex.claimadjudicationservice.client.FraudServiceClient;
import com.claimsurex.claimadjudicationservice.client.NotificationServiceClient;
import com.claimsurex.claimadjudicationservice.client.SettlementServiceClient;
import com.claimsurex.claimadjudicationservice.client.dto.AssessmentResponse;
import com.claimsurex.claimadjudicationservice.client.dto.FraudCheckResponse;
import com.claimsurex.claimadjudicationservice.client.dto.FnolClaimResponse;
import com.claimsurex.claimadjudicationservice.client.dto.SettlementResponse;
import com.claimsurex.claimadjudicationservice.dto.AdjudicationRequestDTO;
import com.claimsurex.claimadjudicationservice.dto.AdjudicationResponseDTO;
import com.claimsurex.claimadjudicationservice.entity.Adjudication;
import com.claimsurex.claimadjudicationservice.enums.Decision;
import com.claimsurex.claimadjudicationservice.exception.FnolServiceUnavailableException;
import com.claimsurex.claimadjudicationservice.exception.ResourceNotFoundException;
import com.claimsurex.claimadjudicationservice.repository.AdjudicationRepository;
import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdjudicationServiceTest {

    @Mock
    private AdjudicationRepository adjudicationRepository;

    @Mock
    private FnolServiceClient fnolServiceClient;

    @Mock
    private AssessmentServiceClient assessmentServiceClient;

    @Mock
    private FraudServiceClient fraudServiceClient;

    @Mock
    private SettlementServiceClient settlementServiceClient;

    @Mock
    private NotificationServiceClient notificationServiceClient;

    @InjectMocks
    private AdjudicationServiceImpl adjudicationService;

    private Adjudication adjudication;
    private AdjudicationRequestDTO requestDTO;
    private FnolClaimResponse fnolClaimResponse;
    private SettlementResponse settlementResponse;
    private AssessmentResponse assessmentResponse;
    private FraudCheckResponse fraudCheckResponse;

    @BeforeEach
    void setUp() {
        adjudication = Adjudication.builder()
                .adjudicationId(1L)
                .claimId(101L)
                .decisionType(Decision.Approve)   // ✅ matches enum
                .decisionDate(LocalDate.now())
                .approverId(201L)
                .reason("All documents verified")
                .build();

        requestDTO = AdjudicationRequestDTO.builder()
                .claimId(101L)
                .decision(Decision.Approve)       // ✅ matches enum
                .decisionDate(LocalDate.now())
                .approverId(201L)
                .reason("All documents verified")
                .build();

        fnolClaimResponse = new FnolClaimResponse();
        fnolClaimResponse.setClaimId(101L);
        fnolClaimResponse.setPolicyId(501L);
        fnolClaimResponse.setStatus("FILED");

        settlementResponse = new SettlementResponse();
        settlementResponse.setSettlementId(1L);
        settlementResponse.setClaimId(101L);
        settlementResponse.setStatus("INITIATED");

        assessmentResponse = new AssessmentResponse();
        assessmentResponse.setAssessmentId(1L);
        assessmentResponse.setClaimId(101L);

        fraudCheckResponse = new FraudCheckResponse();
        fraudCheckResponse.setFraudId(1L);
        fraudCheckResponse.setClaimId(101L);

        lenient().when(assessmentServiceClient.getAssessmentsByClaimId(101L))
                .thenReturn(List.of(assessmentResponse));
        lenient().when(fraudServiceClient.getFraudChecksByClaimId(101L))
                .thenReturn(List.of(fraudCheckResponse));
    }

    // -------------------- CREATE --------------------
    @Test
    void testCreateAdjudication_Success() {
        when(fnolServiceClient.getClaimById(101L)).thenReturn(fnolClaimResponse);
        when(adjudicationRepository.save(any(Adjudication.class)))
                .thenReturn(adjudication);
        when(settlementServiceClient.createSettlement(any()))
                .thenReturn(settlementResponse);

        AdjudicationResponseDTO response =
                adjudicationService.createAdjudication(requestDTO);

        assertNotNull(response);
        assertEquals(101L, response.getClaimId());
        assertEquals(Decision.Approve, response.getDecision()); // ✅
        verify(adjudicationRepository, times(1)).save(any(Adjudication.class));
        verify(settlementServiceClient, times(1)).createSettlement(any());
    }

    // -------------------- GET BY ID --------------------
    @Test
    void testGetAdjudicationById_Success() {
        when(adjudicationRepository.findById(1L))
                .thenReturn(Optional.of(adjudication));

        AdjudicationResponseDTO response =
                adjudicationService.getAdjudicationById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getAdjudicationId());
        assertEquals(101L, response.getClaimId());
    }

    @Test
    void testGetAdjudicationById_NotFound() {
        when(adjudicationRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> adjudicationService.getAdjudicationById(99L));
    }

    // -------------------- GET ALL --------------------
    @Test
    void testGetAllAdjudications_Success() {
        when(adjudicationRepository.findAll())
                .thenReturn(List.of(adjudication));

        List<AdjudicationResponseDTO> response =
                adjudicationService.getAllAdjudications();

        assertNotNull(response);
        assertEquals(1, response.size());
    }

    // -------------------- GET BY CLAIM ID --------------------
    @Test
    void testGetAdjudicationsByClaimId_Success() {
        when(adjudicationRepository.findByClaimId(101L))
                .thenReturn(List.of(adjudication));

        List<AdjudicationResponseDTO> response =
                adjudicationService.getAdjudicationsByClaimId(101L);

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(101L, response.get(0).getClaimId());
    }

    // -------------------- UPDATE --------------------
    @Test
    void testUpdateAdjudication_Success() {
        when(fnolServiceClient.getClaimById(101L)).thenReturn(fnolClaimResponse);
        when(adjudicationRepository.findById(1L))
                .thenReturn(Optional.of(adjudication));
        when(adjudicationRepository.save(any(Adjudication.class)))
                .thenReturn(adjudication);

        AdjudicationResponseDTO response =
                adjudicationService.updateAdjudication(1L, requestDTO);

        assertNotNull(response);
        assertEquals(Decision.Approve, response.getDecision()); // ✅
        verify(adjudicationRepository, times(1)).save(any(Adjudication.class));
    }

    @Test
    void testUpdateAdjudication_NotFound() {
        when(fnolServiceClient.getClaimById(101L)).thenReturn(fnolClaimResponse);
        when(adjudicationRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> adjudicationService.updateAdjudication(99L, requestDTO));
    }

    // -------------------- DELETE --------------------
    @Test
    void testDeleteAdjudication_Success() {
        when(adjudicationRepository.findById(1L))
                .thenReturn(Optional.of(adjudication));
        doNothing().when(adjudicationRepository).delete(adjudication);

        assertDoesNotThrow(() -> adjudicationService.deleteAdjudication(1L));
        verify(adjudicationRepository, times(1)).delete(adjudication);
    }

    @Test
    void testDeleteAdjudication_NotFound() {
        when(adjudicationRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> adjudicationService.deleteAdjudication(99L));
    }

    // -------------------- FNOL SERVICE UNAVAILABLE --------------------

    /**
     * When the FNOL service is down (any FeignException that is NOT 404),
     * createAdjudication must propagate FnolServiceUnavailableException.
     */
    @Test
    void testCreateAdjudication_FnolServiceUnavailable_ThrowsFnolServiceUnavailableException() {
        // Build a minimal FeignException that is NOT a 404 (e.g. 503 Service Unavailable)
        Request dummyRequest = Request.create(
                Request.HttpMethod.GET,
                "/fnol/claims/101",
                Collections.emptyMap(),
                null,
                StandardCharsets.UTF_8,
                new RequestTemplate()
        );
        FeignException serviceUnavailable = FeignException.errorStatus(
                "getClaimById",
                feign.Response.builder()
                        .status(503)
                        .reason("Service Unavailable")
                        .request(dummyRequest)
                        .headers(Collections.emptyMap())
                        .build()
        );

        when(fnolServiceClient.getClaimById(101L)).thenThrow(serviceUnavailable);

        FnolServiceUnavailableException ex = assertThrows(
                FnolServiceUnavailableException.class,
                () -> adjudicationService.createAdjudication(requestDTO)
        );

        assertEquals("FNOL service is currently unavailable", ex.getMessage());
        verify(adjudicationRepository, never()).save(any(Adjudication.class));
    }

    /**
     * When the FNOL service is down during an update,
     * updateAdjudication must also propagate FnolServiceUnavailableException.
     */
    @Test
    void testUpdateAdjudication_FnolServiceUnavailable_ThrowsFnolServiceUnavailableException() {
        Request dummyRequest = Request.create(
                Request.HttpMethod.GET,
                "/fnol/claims/101",
                Collections.emptyMap(),
                null,
                StandardCharsets.UTF_8,
                new RequestTemplate()
        );
        FeignException serviceUnavailable = FeignException.errorStatus(
                "getClaimById",
                feign.Response.builder()
                        .status(503)
                        .reason("Service Unavailable")
                        .request(dummyRequest)
                        .headers(Collections.emptyMap())
                        .build()
        );

        when(fnolServiceClient.getClaimById(101L)).thenThrow(serviceUnavailable);

        FnolServiceUnavailableException ex = assertThrows(
                FnolServiceUnavailableException.class,
                () -> adjudicationService.updateAdjudication(1L, requestDTO)
        );

        assertEquals("FNOL service is currently unavailable", ex.getMessage());
        verify(adjudicationRepository, never()).save(any(Adjudication.class));
    }
}