package com.claimsurex.fraudchecks.controller;

import com.claimsurex.fraudchecks.config.AppConfig;
import com.claimsurex.fraudchecks.dto.FraudSummaryResponse;
import com.claimsurex.fraudchecks.exception.GlobalExceptionHandler;
import com.claimsurex.fraudchecks.exception.ResourceNotFoundException;
import com.claimsurex.fraudchecks.service.FraudSummaryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FraudSummaryController.class)
@Import({AppConfig.class, GlobalExceptionHandler.class})
public class FraudSummaryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FraudSummaryService fraudSummaryService;

    private FraudSummaryResponse criticalResponse;
    private FraudSummaryResponse lowResponse;

    @BeforeEach
    public void setUp() {

        // Critical fraud response
        criticalResponse = new FraudSummaryResponse();
        criticalResponse.setClaimId(1L);
        criticalResponse.setTotalFraudChecks(2);
        criticalResponse.setOpenFraudChecks(1);
        criticalResponse.setCriticalFraudChecks(1);
        criticalResponse.setEscalatedFraudChecks(1);
        criticalResponse.setTotalComplianceChecks(2);
        criticalResponse.setPassedComplianceChecks(1);
        criticalResponse.setFailedComplianceChecks(1);
        criticalResponse.setKycDone(true);
        criticalResponse.setAmlDone(true);
        criticalResponse.setRegulatoryDone(false);
        criticalResponse.setOverallRiskLevel("CRITICAL");
        criticalResponse.setFraudStatusMessage(
                "CRITICAL FRAUD DETECTED — 1 critical"
                        + " fraud check(s) found."
                        + " Immediate action required."
                        + " Do NOT proceed to adjudication.");

        // Low risk — all clear response
        lowResponse = new FraudSummaryResponse();
        lowResponse.setClaimId(4L);
        lowResponse.setTotalFraudChecks(1);
        lowResponse.setOpenFraudChecks(0);
        lowResponse.setCriticalFraudChecks(0);
        lowResponse.setEscalatedFraudChecks(0);
        lowResponse.setTotalComplianceChecks(3);
        lowResponse.setPassedComplianceChecks(3);
        lowResponse.setFailedComplianceChecks(0);
        lowResponse.setKycDone(true);
        lowResponse.setAmlDone(true);
        lowResponse.setRegulatoryDone(true);
        lowResponse.setOverallRiskLevel("LOW");
        lowResponse.setFraudStatusMessage(
                "CLEARED FOR ADJUDICATION — "
                        + "No fraud detected."
                        + " All compliance checks passed."
                        + " Refer to Module 2.5.");
    }

    // ── Test 1: Get Summary — Success ─────────────────────
    @Test
    public void testGetFraudSummary_Success()
            throws Exception {

        when(fraudSummaryService
                .getFraudSummaryByClaimId(1L))
                .thenReturn(criticalResponse);

        mockMvc.perform(get("/api/fraud/1/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.claimId").value(1))
                .andExpect(jsonPath("$.totalFraudChecks")
                        .value(2))
                .andExpect(jsonPath("$.totalComplianceChecks")
                        .value(2));
    }

    // ── Test 2: Get Summary — Not Found ───────────────────
    @Test
    public void testGetFraudSummary_NotFound()
            throws Exception {

        when(fraudSummaryService
                .getFraudSummaryByClaimId(999L))
                .thenThrow(new ResourceNotFoundException(
                        "No fraud data found"
                                + " for claim id: 999"));

        mockMvc.perform(get("/api/fraud/999/summary"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("No fraud data found"
                                + " for claim id: 999"));
    }

    // ── Test 3: Verify CRITICAL Risk Level ────────────────
    @Test
    public void testGetFraudSummary_VerifyCriticalRiskLevel()
            throws Exception {

        when(fraudSummaryService
                .getFraudSummaryByClaimId(1L))
                .thenReturn(criticalResponse);

        mockMvc.perform(get("/api/fraud/1/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overallRiskLevel")
                        .value("CRITICAL"))
                .andExpect(jsonPath("$.criticalFraudChecks")
                        .value(1))
                .andExpect(jsonPath("$.escalatedFraudChecks")
                        .value(1));
    }

    // ── Test 4: Verify LOW Risk Level ─────────────────────
    @Test
    public void testGetFraudSummary_VerifyLowRiskLevel()
            throws Exception {

        when(fraudSummaryService
                .getFraudSummaryByClaimId(4L))
                .thenReturn(lowResponse);

        mockMvc.perform(get("/api/fraud/4/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overallRiskLevel")
                        .value("LOW"))
                .andExpect(jsonPath("$.openFraudChecks")
                        .value(0))
                .andExpect(jsonPath("$.failedComplianceChecks")
                        .value(0));
    }

    // ── Test 5: Verify CRITICAL Status Message ────────────
    @Test
    public void testGetFraudSummary_VerifyCriticalMessage()
            throws Exception {

        when(fraudSummaryService
                .getFraudSummaryByClaimId(1L))
                .thenReturn(criticalResponse);

        mockMvc.perform(get("/api/fraud/1/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fraudStatusMessage")
                        .value("CRITICAL FRAUD DETECTED"
                                + " — 1 critical"
                                + " fraud check(s) found."
                                + " Immediate action required."
                                + " Do NOT proceed"
                                + " to adjudication."));
    }

    // ── Test 6: Verify CLEARED Status Message ─────────────
    @Test
    public void testGetFraudSummary_VerifyClearedMessage()
            throws Exception {

        when(fraudSummaryService
                .getFraudSummaryByClaimId(4L))
                .thenReturn(lowResponse);

        mockMvc.perform(get("/api/fraud/4/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fraudStatusMessage")
                        .value("CLEARED FOR ADJUDICATION"
                                + " — No fraud detected."
                                + " All compliance checks"
                                + " passed."
                                + " Refer to Module 2.5."))
                .andExpect(jsonPath("$.kycDone")
                        .value(true))
                .andExpect(jsonPath("$.amlDone")
                        .value(true))
                .andExpect(jsonPath("$.regulatoryDone")
                        .value(true));
    }
}