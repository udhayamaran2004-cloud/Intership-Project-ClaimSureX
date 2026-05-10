package com.claimsurex.analyticsservice;

import com.claimsurex.analyticsservice.dto.ReportRequest;
import com.claimsurex.analyticsservice.dto.ReportResponse;
import com.claimsurex.analyticsservice.entity.ClaimsReport;
import com.claimsurex.analyticsservice.entity.ClaimsReport.ReportScope;
import com.claimsurex.analyticsservice.entity.ClaimsReport.ReportStatus;
import com.claimsurex.analyticsservice.exception.ResourceNotFoundException;
import com.claimsurex.analyticsservice.repository.ClaimsReportRepository;
import com.claimsurex.analyticsservice.service.AnalyticsService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Report - Create and Get Tests")
class ReportCreateAndGetTest {

    @Mock
    private ClaimsReportRepository reportRepository;

    @InjectMocks
    private AnalyticsService analyticsService;

    private ClaimsReport sampleReport;
    private ReportRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleReport = ClaimsReport.builder()
                .reportId(1L)
                .scope(ReportScope.PRODUCT)
                .scopeValue("Auto")
                .totalClaims(100L)
                .approvedClaims(70L)
                .rejectedClaims(20L)
                .settledClaims(60L)
                .totalAmountPaid(500000.0)
                .averageTAT(5.5)
                .totalFraudFlags(3L)
                .denialRate(20.0)
                .lossRatio(5.0)
                .generatedDate(LocalDateTime.now())
                .status(ReportStatus.GENERATED)
                .build();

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
    @DisplayName("✅ Should create report successfully")
    void testCreateReport() {
        when(reportRepository.save(any(ClaimsReport.class)))
                .thenReturn(sampleReport);

        ReportResponse result =
                analyticsService.createReport(sampleRequest);

        assertThat(result.getReportId()).isEqualTo(1L);
        assertThat(result.getScope()).isEqualTo(ReportScope.PRODUCT);
        assertThat(result.getScopeValue()).isEqualTo("Auto");
        assertThat(result.getStatus())
                .isEqualTo(ReportStatus.GENERATED);
        verify(reportRepository, times(1))
                .save(any(ClaimsReport.class));
    }

    @Test
    @DisplayName("✅ Should return report for valid ID")
    void testGetReportById_Found() {
        when(reportRepository.findById(1L))
                .thenReturn(Optional.of(sampleReport));

        ReportResponse result =
                analyticsService.getReportById(1L);

        assertThat(result.getReportId()).isEqualTo(1L);
        assertThat(result.getTotalClaims()).isEqualTo(100L);
    }

    @Test
    @DisplayName("❌ Should throw exception for invalid report ID")
    void testGetReportById_NotFound() {
        when(reportRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                analyticsService.getReportById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    @DisplayName("✅ Should return all reports")
    void testGetAllReports() {
        when(reportRepository.findAll())
                .thenReturn(List.of(sampleReport));

        List<ReportResponse> result =
                analyticsService.getAllReports();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getScopeValue()).isEqualTo("Auto");
    }
}