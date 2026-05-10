package com.claimsurex.claimadjudicationservice.controller;

import com.claimsurex.claimadjudicationservice.dto.AdjudicationRequestDTO;
import com.claimsurex.claimadjudicationservice.dto.AdjudicationResponseDTO;
import com.claimsurex.claimadjudicationservice.enums.Decision;
import com.claimsurex.claimadjudicationservice.service.AdjudicationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdjudicationController.class)
class AdjudicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AdjudicationService adjudicationService;

    private ObjectMapper objectMapper;
    private AdjudicationRequestDTO requestDTO;
    private AdjudicationResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        requestDTO = AdjudicationRequestDTO.builder()
                .claimId(101L)
                .decision(Decision.Approve)   // ✅ matches enum
                .decisionDate(LocalDate.now())
                .approverId(201L)
                .reason("All documents verified")
                .build();

        responseDTO = AdjudicationResponseDTO.builder()
                .adjudicationId(1L)
                .claimId(101L)
                .decision(Decision.Approve)   // ✅ matches enum
                .decisionDate(LocalDate.now())
                .approverId(201L)
                .reason("All documents verified")
                .build();
    }

    @Test
    void testCreateAdjudication_Success() throws Exception {
        when(adjudicationService.createAdjudication(any(AdjudicationRequestDTO.class)))
                .thenReturn(responseDTO);

        mockMvc.perform(post("/api/adjudications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.adjudicationId").value(1L))
                .andExpect(jsonPath("$.claimId").value(101L))
                .andExpect(jsonPath("$.decision").value("Approve")); // ✅ matches enum string
    }

    @Test
    void testGetAdjudicationById_Success() throws Exception {
        when(adjudicationService.getAdjudicationById(1L)).thenReturn(responseDTO);

        mockMvc.perform(get("/api/adjudications/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.adjudicationId").value(1L))
                .andExpect(jsonPath("$.claimId").value(101L))
                .andExpect(jsonPath("$.decision").value("Approve")); // ✅
    }

    @Test
    void testGetAllAdjudications_Success() throws Exception {
        when(adjudicationService.getAllAdjudications()).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/adjudications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1));
    }

    @Test
    void testGetAdjudicationsByClaimId_Success() throws Exception {
        when(adjudicationService.getAdjudicationsByClaimId(101L)).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/adjudications/claim/101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1));
    }

    @Test
    void testGetAdjudicationsByApproverId_Success() throws Exception {
        when(adjudicationService.getAdjudicationsByApproverId(201L)).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/adjudications/approver/201"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1));
    }

    @Test
    void testGetAdjudicationsByDecision_Success() throws Exception {
        when(adjudicationService.getAdjudicationsByDecision(Decision.Approve)).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/adjudications/decision/Approve")) // ✅ matches enum string
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1));
    }

    @Test
    void testUpdateAdjudication_Success() throws Exception {
        when(adjudicationService.updateAdjudication(eq(1L), any(AdjudicationRequestDTO.class)))
                .thenReturn(responseDTO);

        mockMvc.perform(put("/api/adjudications/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.adjudicationId").value(1L));
    }

    @Test
    void testDeleteAdjudication_Success() throws Exception {
        doNothing().when(adjudicationService).deleteAdjudication(1L);

        mockMvc.perform(delete("/api/adjudications/1"))
                .andExpect(status().isOk());
    }
}