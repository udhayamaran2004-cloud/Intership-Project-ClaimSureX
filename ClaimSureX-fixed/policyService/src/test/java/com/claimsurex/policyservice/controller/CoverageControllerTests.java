package com.claimsurex.policyservice.controller;

import com.claimsurex.policyservice.dto.CoverageRequest;
import com.claimsurex.policyservice.dto.CoverageResponse;
import com.claimsurex.policyservice.exception.ResourceNotFoundException;
import com.claimsurex.policyservice.service.CoverageService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CoverageController.class)
@DisplayName("CoverageController Tests")
class CoverageControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CoverageService coverageService;

    private ObjectMapper objectMapper;
    private CoverageResponse sampleResponse;
    private CoverageRequest sampleRequest;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();

        sampleResponse = CoverageResponse.builder()
                .coverageId(1L)
                .policyId(1L)
                .coverageType("Collision")
                .limitAmount(new BigDecimal("50000.00"))
                .deductible(new BigDecimal("500.00"))
                .exclusionsJson("[\"flood\"]")
                .build();

        sampleRequest = CoverageRequest.builder()
                .policyId(1L)
                .coverageType("Collision")
                .limitAmount(new BigDecimal("50000.00"))
                .deductible(new BigDecimal("500.00"))
                .exclusionsJson("[\"flood\"]")
                .build();
    }

    @Test
    @DisplayName("POST /api/coverages - Should return 201 Created")
    void shouldCreateCoverageAndReturn201() throws Exception {
        when(coverageService.createCoverage(any(CoverageRequest.class))).thenReturn(sampleResponse);

        mockMvc.perform(post("/api/coverages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.coverageType").value("Collision"))
                .andExpect(jsonPath("$.policyId").value(1));
    }

    @Test
    @DisplayName("POST /api/coverages - Should return 400 when body is invalid")
    void shouldReturn400WhenBodyIsInvalid() throws Exception {
        CoverageRequest invalidRequest = CoverageRequest.builder().build(); // all nulls

        mockMvc.perform(post("/api/coverages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/coverages - Should return 200 with list")
    void shouldReturnAllCoverages() throws Exception {
        when(coverageService.getAllCoverages()).thenReturn(List.of(sampleResponse));

        mockMvc.perform(get("/api/coverages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].coverageType").value("Collision"));
    }

    @Test
    @DisplayName("GET /api/coverages/{id} - Should return 200 with coverage")
    void shouldReturnCoverageById() throws Exception {
        when(coverageService.getCoverageById(1L)).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/coverages/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coverageId").value(1))
                .andExpect(jsonPath("$.coverageType").value("Collision"));
    }

    @Test
    @DisplayName("GET /api/coverages/{id} - Should return 404 when not found")
    void shouldReturn404WhenCoverageNotFound() throws Exception {
        when(coverageService.getCoverageById(99L))
                .thenThrow(new ResourceNotFoundException("Coverage", "coverageId", 99L));

        mockMvc.perform(get("/api/coverages/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Coverage not found with coverageId : 99"));
    }

    @Test
    @DisplayName("GET /api/coverages/policy/{policyId} - Should return coverages for policy")
    void shouldReturnCoveragesByPolicyId() throws Exception {
        when(coverageService.getCoveragesByPolicyId(1L)).thenReturn(List.of(sampleResponse));

        mockMvc.perform(get("/api/coverages/policy/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].policyId").value(1));
    }

    @Test
    @DisplayName("PUT /api/coverages/{id} - Should return 200 on update")
    void shouldUpdateCoverageAndReturn200() throws Exception {
        when(coverageService.updateCoverage(eq(1L), any(CoverageRequest.class)))
                .thenReturn(sampleResponse);

        mockMvc.perform(put("/api/coverages/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coverageType").value("Collision"));
    }

    @Test
    @DisplayName("DELETE /api/coverages/{id} - Should return 204 No Content")
    void shouldDeleteCoverageAndReturn204() throws Exception {
        doNothing().when(coverageService).deleteCoverage(1L);

        mockMvc.perform(delete("/api/coverages/1"))
                .andExpect(status().isNoContent());
    }
}
