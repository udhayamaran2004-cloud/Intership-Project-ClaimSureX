package com.claimsurex.claimassessment.controller;

import com.claimsurex.claimassessment.config.AppConfig;
import com.claimsurex.claimassessment.dto.InvestigationRequest;
import com.claimsurex.claimassessment.entity.Investigation;
import com.claimsurex.claimassessment.enums.InvestigationStatus;
import com.claimsurex.claimassessment.exception.GlobalExceptionHandler;
import com.claimsurex.claimassessment.exception.ResourceNotFoundException;
import com.claimsurex.claimassessment.service.InvestigationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InvestigationController.class)
@Import({AppConfig.class, GlobalExceptionHandler.class})
public class InvestigationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InvestigationService investigationService;

    private ObjectMapper objectMapper;
    private Investigation investigation;
    private InvestigationRequest investigationRequest;

    @BeforeEach
    public void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        investigation = new Investigation();
        investigation.setInvestigationId(1L);
        investigation.setClaimId(1L);
        investigation.setInvestigatorId(201L);
        investigation.setInvestigationDate(LocalDate.of(2025, 1, 16));
        investigation.setFindings("Suspicious activity found at the claim site");
        investigation.setRiskScore(8);
        investigation.setStatus(InvestigationStatus.IN_PROGRESS);

        investigationRequest = new InvestigationRequest();
        investigationRequest.setClaimId(1L);
        investigationRequest.setInvestigatorId(201L);
        investigationRequest.setInvestigationDate(LocalDate.of(2025, 1, 16));
        investigationRequest.setFindings("Suspicious activity found at the claim site");
        investigationRequest.setRiskScore(8);
        investigationRequest.setStatus(InvestigationStatus.OPEN);
    }

    @Test
    public void testCreateInvestigation_Success() throws Exception {
        when(investigationService.createInvestigation(any(Investigation.class)))
                .thenReturn(investigation);

        mockMvc.perform(post("/api/investigations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(investigationRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.investigationId").value(1))
                .andExpect(jsonPath("$.claimId").value(1))
                .andExpect(jsonPath("$.investigatorId").value(201))
                .andExpect(jsonPath("$.riskScore").value(8))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    public void testGetInvestigationById_Success() throws Exception {
        when(investigationService.getInvestigationById(1L))
                .thenReturn(investigation);

        mockMvc.perform(get("/api/investigations/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.investigationId").value(1))
                .andExpect(jsonPath("$.claimId").value(1))
                .andExpect(jsonPath("$.riskScore").value(8))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    public void testGetInvestigationById_NotFound() throws Exception {
        when(investigationService.getInvestigationById(999L))
                .thenThrow(new ResourceNotFoundException(
                        "Investigation not found with id: 999"));

        mockMvc.perform(get("/api/investigations/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Investigation not found with id: 999"));
    }

    @Test
    public void testGetHighRiskInvestigations_Success() throws Exception {
        List<Investigation> highRiskList = Arrays.asList(investigation);

        when(investigationService.getHighRiskInvestigations(7))
                .thenReturn(highRiskList);

        mockMvc.perform(get("/api/investigations/high-risk/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].riskScore").value(8))
                .andExpect(jsonPath("$[0].status").value("IN_PROGRESS"));
    }
}