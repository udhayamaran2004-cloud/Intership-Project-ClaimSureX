
package com.claimsurex.settlementpaymentservice.controller;

import com.claimsurex.settlementpaymentservice.dto.RecoveryRequestDTO;
import com.claimsurex.settlementpaymentservice.dto.RecoveryResponseDTO;
import com.claimsurex.settlementpaymentservice.entity.Recovery;
import com.claimsurex.settlementpaymentservice.service.RecoveryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RecoveryController.class)
class RecoveryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RecoveryService recoveryService;

    private ObjectMapper objectMapper;
    private RecoveryRequestDTO requestDTO;
    private RecoveryResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(
                new JavaTimeModule());

        requestDTO = RecoveryRequestDTO.builder()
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

        responseDTO = RecoveryResponseDTO.builder()
                .recoveryId(1L)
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
    }

    @Test
    @DisplayName("Create Recovery - Success")
    void testCreateRecovery_Success()
            throws Exception {
        when(recoveryService.createRecovery(
                any(RecoveryRequestDTO.class)))
                .thenReturn(responseDTO);

        mockMvc.perform(post("/api/recoveries")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(objectMapper
                                .writeValueAsString(
                                        requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.recoveryId")
                        .value(1L))
                .andExpect(jsonPath("$.claimId")
                        .value(101L))
                .andExpect(jsonPath("$.recoveryType")
                        .value("SUBROGATION"));
    }

    @Test
    @DisplayName("Get Recovery By ID - Success")
    void testGetRecoveryById_Success()
            throws Exception {
        when(recoveryService.getRecoveryById(1L))
                .thenReturn(responseDTO);

        mockMvc.perform(get("/api/recoveries/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recoveryId")
                        .value(1L))
                .andExpect(jsonPath("$.claimId")
                        .value(101L));
    }

    @Test
    @DisplayName("Get All Recoveries - Success")
    void testGetAllRecoveries_Success()
            throws Exception {
        when(recoveryService.getAllRecoveries())
                .thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/recoveries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()")
                        .value(1));
    }

    @Test
    @DisplayName("Get Recoveries By Claim ID")
    void testGetRecoveriesByClaimId_Success()
            throws Exception {
        when(recoveryService
                .getRecoveriesByClaimId(101L))
                .thenReturn(List.of(responseDTO));

        mockMvc.perform(
                        get("/api/recoveries/claim/101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()")
                        .value(1));
    }

    @Test
    @DisplayName("Get Recoveries By Type")
    void testGetRecoveriesByType_Success()
            throws Exception {
        when(recoveryService.getRecoveriesByType(
                Recovery.RecoveryType.SUBROGATION))
                .thenReturn(List.of(responseDTO));

        mockMvc.perform(get(
                        "/api/recoveries/type/SUBROGATION"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()")
                        .value(1));
    }

    @Test
    @DisplayName("Get Recoveries By Status")
    void testGetRecoveriesByStatus_Success()
            throws Exception {
        when(recoveryService.getRecoveriesByStatus(
                Recovery.RecoveryStatus.PENDING))
                .thenReturn(List.of(responseDTO));

        mockMvc.perform(get(
                        "/api/recoveries/status/PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()")
                        .value(1));
    }

    @Test
    @DisplayName("Update Recovery - Success")
    void testUpdateRecovery_Success()
            throws Exception {
        when(recoveryService.updateRecovery(
                eq(1L),
                any(RecoveryRequestDTO.class)))
                .thenReturn(responseDTO);

        mockMvc.perform(put("/api/recoveries/1")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(objectMapper
                                .writeValueAsString(
                                        requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recoveryId")
                        .value(1L));
    }

    @Test
    @DisplayName("Delete Recovery - Success")
    void testDeleteRecovery_Success()
            throws Exception {
        doNothing().when(recoveryService)
                .deleteRecovery(1L);

        mockMvc.perform(delete("/api/recoveries/1"))
                .andExpect(status().isOk());
    }
}