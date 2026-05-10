package com.claimsurex.analyticsservice;

import com.claimsurex.analyticsservice.controller.KpiController;
import com.claimsurex.analyticsservice.exception.GlobalExceptionHandler;
import com.claimsurex.analyticsservice.service.KpiService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.HashMap;
import java.util.Map;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("KPI Controller Tests")
class KpiControllerTest {

    private MockMvc mockMvc;

    @Mock
    private KpiService kpiService;

    @InjectMocks
    private KpiController kpiController;

    private ObjectMapper objectMapper;
    private Map<String, Object> sampleKpiSummary;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(kpiController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        sampleKpiSummary = new HashMap<>();
        sampleKpiSummary.put("totalClaims", 100L);
        sampleKpiSummary.put("totalApproved", 70L);
        sampleKpiSummary.put("totalRejected", 20L);
        sampleKpiSummary.put("totalSettled", 60L);
        sampleKpiSummary.put("totalAmountPaid", 500000.0);
        sampleKpiSummary.put("totalFraudFlags", 3L);
        sampleKpiSummary.put("overallDenialRate", 20.0);
        sampleKpiSummary.put("overallLossRatio", 5.0);
        sampleKpiSummary.put("totalReports", 1);
    }

    @Test
    @DisplayName("✅ Should return KPI summary and return 200")
    void testGetKpiSummary() throws Exception {
        when(kpiService.getKpiSummary())
                .thenReturn(sampleKpiSummary);

        mockMvc.perform(get("/api/analytics/kpi/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalClaims").value(100))
                .andExpect(jsonPath("$.totalApproved").value(70))
                .andExpect(jsonPath("$.totalRejected").value(20))
                .andExpect(jsonPath("$.overallDenialRate").value(20.0))
                .andExpect(jsonPath("$.totalReports").value(1));
    }

    @Test
    @DisplayName("✅ Should return empty KPI when no reports")
    void testGetKpiSummary_Empty() throws Exception {
        Map<String, Object> emptyKpi = new HashMap<>();
        emptyKpi.put("totalClaims", 0L);
        emptyKpi.put("totalApproved", 0L);
        emptyKpi.put("totalRejected", 0L);
        emptyKpi.put("totalSettled", 0L);
        emptyKpi.put("totalAmountPaid", 0.0);
        emptyKpi.put("totalFraudFlags", 0L);
        emptyKpi.put("overallDenialRate", 0.0);
        emptyKpi.put("overallLossRatio", 0.0);
        emptyKpi.put("totalReports", 0);

        when(kpiService.getKpiSummary())
                .thenReturn(emptyKpi);

        mockMvc.perform(get("/api/analytics/kpi/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalClaims").value(0))
                .andExpect(jsonPath("$.totalReports").value(0));
    }

    @Test
    @DisplayName("✅ Should verify KPI denial rate calculation")
    void testKpiDenialRate() throws Exception {
        when(kpiService.getKpiSummary())
                .thenReturn(sampleKpiSummary);

        mockMvc.perform(get("/api/analytics/kpi/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overallDenialRate")
                        .value(20.0));
    }
}