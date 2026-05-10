package com.claimsurex.fraudchecks.controller;

import com.claimsurex.fraudchecks.config.AppConfig;
import com.claimsurex.fraudchecks.dto.FraudCheckRequest;
import com.claimsurex.fraudchecks.entity.FraudCheck;
import com.claimsurex.fraudchecks.enums.FraudSeverity;
import com.claimsurex.fraudchecks.enums.FraudStatus;
import com.claimsurex.fraudchecks.exception.GlobalExceptionHandler;
import com.claimsurex.fraudchecks.exception.ResourceNotFoundException;
import com.claimsurex.fraudchecks.service.FraudCheckService;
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
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FraudCheckController.class)
@Import({AppConfig.class, GlobalExceptionHandler.class})
public class FraudCheckControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FraudCheckService fraudCheckService;

    private ObjectMapper objectMapper;
    private FraudCheck fraudCheck;
    private FraudCheckRequest fraudCheckRequest;

    @BeforeEach
    public void setUp() {

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        fraudCheck = new FraudCheck();
        fraudCheck.setFraudId(1L);
        fraudCheck.setClaimId(1L);
        fraudCheck.setRuleTriggered(
                "Multiple claims submitted for"
                        + " same vehicle in same period");
        fraudCheck.setSeverity(FraudSeverity.HIGH);
        fraudCheck.setFlaggedDate(
                LocalDate.of(2025, 1, 11));
        fraudCheck.setStatus(FraudStatus.OPEN);

        fraudCheckRequest = new FraudCheckRequest();
        fraudCheckRequest.setClaimId(1L);
        fraudCheckRequest.setRuleTriggered(
                "Multiple claims submitted for"
                        + " same vehicle in same period");
        fraudCheckRequest.setSeverity(FraudSeverity.HIGH);
        fraudCheckRequest.setFlaggedDate(
                LocalDate.of(2025, 1, 11));
        fraudCheckRequest.setStatus(FraudStatus.OPEN);
    }

    // ── Test 1: Create FraudCheck — Success ───────────────
    @Test
    public void testCreateFraudCheck_Success()
            throws Exception {

        when(fraudCheckService.createFraudCheck(
                any(FraudCheck.class)))
                .thenReturn(fraudCheck);

        mockMvc.perform(post("/api/fraud-checks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper
                                .writeValueAsString(
                                        fraudCheckRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fraudId").value(1))
                .andExpect(jsonPath("$.claimId").value(1))
                .andExpect(jsonPath("$.severity")
                        .value("HIGH"))
                .andExpect(jsonPath("$.status")
                        .value("OPEN"));
    }

    // ── Test 2: Get FraudCheck By ID — Not Found ──────────
    @Test
    public void testGetFraudCheckById_NotFound()
            throws Exception {

        when(fraudCheckService.getFraudCheckById(999L))
                .thenThrow(new ResourceNotFoundException(
                        "Fraud check not found"
                                + " with id: 999"));

        mockMvc.perform(get("/api/fraud-checks/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Fraud check not found"
                                + " with id: 999"));
    }

    // ── Test 3: Delete FraudCheck — Success ───────────────
    @Test
    public void testDeleteFraudCheck_Success()
            throws Exception {

        doNothing().when(fraudCheckService)
                .deleteFraudCheck(1L);

        mockMvc.perform(delete("/api/fraud-checks/1"))
                .andExpect(status().isOk());

        verify(fraudCheckService).deleteFraudCheck(1L);
    }

    // ── Test 4: Delete RESOLVED — Business Rule ───────────
    @Test
    public void testDeleteFraudCheck_ResolvedThrowsException()
            throws Exception {

        doThrow(new IllegalArgumentException(
                "Cannot delete a resolved or escalated"
                        + " fraud check with id: 1"))
                .when(fraudCheckService)
                .deleteFraudCheck(1L);

        mockMvc.perform(delete("/api/fraud-checks/1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Cannot delete a resolved"
                                + " or escalated"
                                + " fraud check with id: 1"));
    }

    // ── Test 5: Get Open FraudChecks By Claim ID ──────────
    @Test
    public void testGetOpenFraudChecksByClaimId_Success()
            throws Exception {

        List<FraudCheck> openList =
                Arrays.asList(fraudCheck);

        when(fraudCheckService
                .getOpenFraudChecksByClaimId(1L))
                .thenReturn(openList);

        mockMvc.perform(get(
                        "/api/fraud-checks/claim/1/open"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()")
                        .value(1))
                .andExpect(jsonPath("$[0].status")
                        .value("OPEN"))
                .andExpect(jsonPath("$[0].claimId")
                        .value(1));
    }

    // ── Test 6: Get Critical FraudChecks By Claim ID ──────
    @Test
    public void testGetCriticalFraudChecksByClaimId_Success()
            throws Exception {

        FraudCheck criticalCheck = new FraudCheck();
        criticalCheck.setFraudId(2L);
        criticalCheck.setClaimId(1L);
        criticalCheck.setRuleTriggered(
                "Claim amount exceeds policy"
                        + " limit by 40 percent");
        criticalCheck.setSeverity(FraudSeverity.CRITICAL);
        criticalCheck.setFlaggedDate(
                LocalDate.of(2025, 1, 12));
        criticalCheck.setStatus(FraudStatus.ESCALATED);

        List<FraudCheck> criticalList =
                Arrays.asList(criticalCheck);

        when(fraudCheckService
                .getCriticalFraudChecksByClaimId(1L))
                .thenReturn(criticalList);

        mockMvc.perform(get(
                        "/api/fraud-checks/claim/1/critical"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()")
                        .value(1))
                .andExpect(jsonPath("$[0].severity")
                        .value("CRITICAL"))
                .andExpect(jsonPath("$[0].status")
                        .value("ESCALATED"));
    }
}