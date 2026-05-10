package com.claimsurex.analyticsservice;

import com.claimsurex.analyticsservice.controller.AnalyticsController;
import com.claimsurex.analyticsservice.dto.ReportRequest;
import com.claimsurex.analyticsservice.dto.ReportResponse;
import com.claimsurex.analyticsservice.entity.ClaimsReport.ReportScope;
import com.claimsurex.analyticsservice.entity.ClaimsReport.ReportStatus;
import com.claimsurex.analyticsservice.exception.GlobalExceptionHandler;
import com.claimsurex.analyticsservice.exception.ResourceNotFoundException;
import com.claimsurex.analyticsservice.service.AnalyticsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.time.LocalDateTime;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Analytics Controller Tests")
class AnalyticsControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AnalyticsService analyticsService;

    @InjectMocks
    private AnalyticsController analyticsController;

    private ObjectMapper objectMapper;
    private ReportResponse sampleResponse;
    private ReportRequest sampleRequest;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(analyticsController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        sampleResponse = new ReportResponse();
        sampleResponse.setReportId(1L);
        sampleResponse.setScope(ReportScope.PRODUCT);
        sampleResponse.setScopeValue("Auto");
        sampleResponse.setTotalClaims(100L);
        sampleResponse.setApprovedClaims(70L);
        sampleResponse.setRejectedClaims(20L);
        sampleResponse.setSettledClaims(60L);
        sampleResponse.setTotalAmountPaid(500000.0);
        sampleResponse.setAverageTAT(5.5);
        sampleResponse.setDenialRate(20.0);
        sampleResponse.setLossRatio(5.0);
        sampleResponse.setTotalFraudFlags(3L);
        sampleResponse.setGeneratedDate(LocalDateTime.now());
        sampleResponse.setStatus(ReportStatus.GENERATED);

        sampleRequest = new ReportRequest();
        sampleRequest.setScope(ReportScope.PRODUCT);
        sampleRequest.setScopeValue("Auto");
        sampleRequest.setTotalClaims(100L);
        sampleRequest.setApprovedClaims(70L);
        sampleRequest.setRejectedClaims(20L);
        sampleRequest.setSettledClaims(60L);
        sampleRequest.setTotalAmountPaid(500000.0);
        sampleRequest.setAverageTAT(5.5);
        sampleRequest.setTotalFraudFlags(3L);
    }

    @Test
    @DisplayName("✅ Should create report and return 201")
    void testCreateReport() throws Exception {
        when(analyticsService.createReport(any(ReportRequest.class)))
                .thenReturn(sampleResponse);

        mockMvc.perform(post("/api/analytics/reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper
                                .writeValueAsString(sampleRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reportId").value(1))
                .andExpect(jsonPath("$.scopeValue").value("Auto"))
                .andExpect(jsonPath("$.status").value("GENERATED"));
    }

    @Test
    @DisplayName("✅ Should get all reports and return 200")
    void testGetAllReports() throws Exception {
        when(analyticsService.getAllReports())
                .thenReturn(List.of(sampleResponse));

        mockMvc.perform(get("/api/analytics/reports"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].scopeValue").value("Auto"));
    }

    @Test
    @DisplayName("✅ Should get report by ID and return 200")
    void testGetReportById() throws Exception {
        when(analyticsService.getReportById(1L))
                .thenReturn(sampleResponse);

        mockMvc.perform(get("/api/analytics/reports/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reportId").value(1))
                .andExpect(jsonPath("$.totalClaims").value(100));
    }

    @Test
    @DisplayName("❌ Should return 404 when report not found")
    void testGetReportById_NotFound() throws Exception {
        when(analyticsService.getReportById(999L))
                .thenThrow(new ResourceNotFoundException(
                        "Report not found with ID: 999"));

        mockMvc.perform(get("/api/analytics/reports/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error")
                        .value("Report not found with ID: 999"));
    }

    @Test
    @DisplayName("✅ Should update report status and return 200")
    void testUpdateReportStatus() throws Exception {
        sampleResponse.setStatus(ReportStatus.PUBLISHED);
        when(analyticsService.updateReportStatus(1L, "PUBLISHED"))
                .thenReturn(sampleResponse);

        mockMvc.perform(patch("/api/analytics/reports/1/status")
                        .param("status", "PUBLISHED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status")
                        .value("PUBLISHED"));
    }

    @Test
    @DisplayName("✅ Should delete report and return 204")
    void testDeleteReport() throws Exception {
        doNothing().when(analyticsService).deleteReport(1L);

        mockMvc.perform(delete("/api/analytics/reports/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("❌ Should return 400 when request is invalid")
    void testCreateReport_ValidationFailed() throws Exception {
        ReportRequest invalidRequest = new ReportRequest();
        invalidRequest.setScope(null);
        invalidRequest.setScopeValue("");
        invalidRequest.setTotalClaims(null);

        mockMvc.perform(post("/api/analytics/reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper
                                .writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }
}