
package com.claimsurex.settlementpaymentservice.controller;

import com.claimsurex.settlementpaymentservice.dto.SettlementRequestDTO;
import com.claimsurex.settlementpaymentservice.dto.SettlementResponseDTO;
import com.claimsurex.settlementpaymentservice.entity.Settlement;
import com.claimsurex.settlementpaymentservice.service.SettlementService;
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

@WebMvcTest(SettlementController.class)
class SettlementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SettlementService settlementService;

    private ObjectMapper objectMapper;
    private SettlementRequestDTO requestDTO;
    private SettlementResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(
                new JavaTimeModule());

        requestDTO = SettlementRequestDTO.builder()
                .claimId(101L)
                .approvedAmount(
                        new BigDecimal("50000.00"))
                .settlementDate(LocalDate.now())
                .status(
                        Settlement.SettlementStatus
                                .INITIATED)
                .build();

        responseDTO = SettlementResponseDTO.builder()
                .settlementId(1L)
                .claimId(101L)
                .approvedAmount(
                        new BigDecimal("50000.00"))
                .settlementDate(LocalDate.now())
                .status(
                        Settlement.SettlementStatus
                                .INITIATED)
                .build();
    }

    @Test
    @DisplayName("Create Settlement - Success")
    void testCreateSettlement_Success()
            throws Exception {
        when(settlementService.createSettlement(
                any(SettlementRequestDTO.class)))
                .thenReturn(responseDTO);

        mockMvc.perform(post("/api/settlements")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(objectMapper
                                .writeValueAsString(
                                        requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.settlementId")
                        .value(1L))
                .andExpect(jsonPath("$.claimId")
                        .value(101L))
                .andExpect(jsonPath("$.status")
                        .value("INITIATED"));
    }

    @Test
    @DisplayName("Get Settlement By ID - Success")
    void testGetSettlementById_Success()
            throws Exception {
        when(settlementService.getSettlementById(1L))
                .thenReturn(responseDTO);

        mockMvc.perform(get("/api/settlements/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.settlementId")
                        .value(1L))
                .andExpect(jsonPath("$.claimId")
                        .value(101L));
    }

    @Test
    @DisplayName("Get All Settlements - Success")
    void testGetAllSettlements_Success()
            throws Exception {
        when(settlementService.getAllSettlements())
                .thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/settlements"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()")
                        .value(1));
    }

    @Test
    @DisplayName("Get Settlements By Claim ID")
    void testGetSettlementsByClaimId_Success()
            throws Exception {
        when(settlementService
                .getSettlementsByClaimId(101L))
                .thenReturn(List.of(responseDTO));

        mockMvc.perform(
                        get("/api/settlements/claim/101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()")
                        .value(1));
    }

    @Test
    @DisplayName("Get Settlements By Status")
    void testGetSettlementsByStatus_Success()
            throws Exception {
        when(settlementService.getSettlementsByStatus(
                Settlement.SettlementStatus.INITIATED))
                .thenReturn(List.of(responseDTO));

        mockMvc.perform(get(
                        "/api/settlements/status/INITIATED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()")
                        .value(1));
    }

    @Test
    @DisplayName("Update Settlement - Success")
    void testUpdateSettlement_Success()
            throws Exception {
        when(settlementService.updateSettlement(
                eq(1L),
                any(SettlementRequestDTO.class)))
                .thenReturn(responseDTO);

        mockMvc.perform(put("/api/settlements/1")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(objectMapper
                                .writeValueAsString(
                                        requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.settlementId")
                        .value(1L));
    }

    @Test
    @DisplayName("Delete Settlement - Success")
    void testDeleteSettlement_Success()
            throws Exception {
        doNothing().when(settlementService)
                .deleteSettlement(1L);

        mockMvc.perform(delete("/api/settlements/1"))
                .andExpect(status().isOk());
    }
}