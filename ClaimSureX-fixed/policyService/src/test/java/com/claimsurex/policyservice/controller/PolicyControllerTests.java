package com.claimsurex.policyservice.controller;

import com.claimsurex.policyservice.dto.PolicyRequest;
import com.claimsurex.policyservice.dto.PolicyResponse;
import com.claimsurex.policyservice.enums.PolicyStatus;
import com.claimsurex.policyservice.enums.ProductType;
import com.claimsurex.policyservice.exception.ResourceNotFoundException;
import com.claimsurex.policyservice.service.PolicyService;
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

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PolicyController.class)
@DisplayName("PolicyController Tests")
class PolicyControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PolicyService policyService;

    private ObjectMapper objectMapper;
    private PolicyResponse sampleResponse;
    private PolicyRequest sampleRequest;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        sampleResponse = PolicyResponse.builder()
                .policyId(1L)
                .policyNumber("POL-1001")
                .customerId(1L)
                .productType(ProductType.AUTO)
                .effectiveDate(LocalDate.of(2026, 1, 1))
                .expiryDate(LocalDate.of(2027, 1, 1))
                .status(PolicyStatus.ACTIVE)
                .coverages(List.of())
                .build();

        sampleRequest = PolicyRequest.builder()
                .policyNumber("POL-1001")
                .customerId(1L)
                .productType(ProductType.AUTO)
                .effectiveDate(LocalDate.of(2026, 1, 1))
                .expiryDate(LocalDate.of(2027, 1, 1))
                .status(PolicyStatus.ACTIVE)
                .build();
    }

    @Test
    @DisplayName("POST /api/policies - Should return 201 Created")
    void shouldCreatePolicyAndReturn201() throws Exception {
        when(policyService.createPolicy(any(PolicyRequest.class))).thenReturn(sampleResponse);

        mockMvc.perform(post("/api/policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.policyNumber").value("POL-1001"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @DisplayName("POST /api/policies - Should return 400 when body is invalid")
    void shouldReturn400WhenBodyIsInvalid() throws Exception {
        PolicyRequest invalidRequest = PolicyRequest.builder().build(); // all nulls

        mockMvc.perform(post("/api/policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/policies - Should return 200 with list")
    void shouldReturnAllPolicies() throws Exception {
        when(policyService.getAllPolicies()).thenReturn(List.of(sampleResponse));

        mockMvc.perform(get("/api/policies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].policyNumber").value("POL-1001"));
    }

    @Test
    @DisplayName("GET /api/policies/{id} - Should return 200 with policy")
    void shouldReturnPolicyById() throws Exception {
        when(policyService.getPolicyById(1L)).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/policies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.policyId").value(1))
                .andExpect(jsonPath("$.productType").value("AUTO"));
    }

    @Test
    @DisplayName("GET /api/policies/{id} - Should return 404 when not found")
    void shouldReturn404WhenPolicyNotFound() throws Exception {
        when(policyService.getPolicyById(99L))
                .thenThrow(new ResourceNotFoundException("Policy", "policyId", 99L));

        mockMvc.perform(get("/api/policies/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Policy not found with policyId : 99"));
    }

    @Test
    @DisplayName("PUT /api/policies/{id} - Should return 200 on update")
    void shouldUpdatePolicyAndReturn200() throws Exception {
        when(policyService.updatePolicy(eq(1L), any(PolicyRequest.class)))
                .thenReturn(sampleResponse);

        mockMvc.perform(put("/api/policies/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.policyNumber").value("POL-1001"));
    }

    @Test
    @DisplayName("DELETE /api/policies/{id} - Should return 204 No Content")
    void shouldDeletePolicyAndReturn204() throws Exception {
        doNothing().when(policyService).deletePolicy(1L);

        mockMvc.perform(delete("/api/policies/1"))
                .andExpect(status().isNoContent());
    }
}
