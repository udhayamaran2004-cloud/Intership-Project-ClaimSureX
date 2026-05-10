package com.claimsurex.analyticsservice;

import com.claimsurex.analyticsservice.entity.ClaimsReport;
import com.claimsurex.analyticsservice.entity.ClaimsReport.ReportScope;
import com.claimsurex.analyticsservice.entity.ClaimsReport.ReportStatus;
import com.claimsurex.analyticsservice.repository.ClaimsReportRepository;
import com.claimsurex.analyticsservice.service.KpiService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("KPI Service Tests")
class ReportKpiTest {

    @Mock
    private ClaimsReportRepository reportRepository;

    @InjectMocks
    private KpiService kpiService;

    private ClaimsReport sampleReport;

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
    }

    @Test
    @DisplayName("✅ Should return KPI summary")
    void testGetKpiSummary() {
        when(reportRepository.findAll())
                .thenReturn(List.of(sampleReport));

        Map<String, Object> summary =
                kpiService.getKpiSummary();

        assertThat(summary).isNotNull();
        assertThat(summary.get("totalClaims")).isEqualTo(100L);
        assertThat(summary.get("totalApproved")).isEqualTo(70L);
        assertThat(summary.get("totalRejected")).isEqualTo(20L);
        assertThat(summary.get("totalReports")).isEqualTo(1);
    }

    @Test
    @DisplayName("✅ Should calculate overall denial rate correctly")
    void testDenialRateCalculation() {
        when(reportRepository.findAll())
                .thenReturn(List.of(sampleReport));

        Map<String, Object> summary =
                kpiService.getKpiSummary();

        double denialRate =
                (double) summary.get("overallDenialRate");
        assertThat(denialRate).isEqualTo(20.0);
    }

    @Test
    @DisplayName("✅ Should return empty KPI when no reports")
    void testKpiSummary_Empty() {
        when(reportRepository.findAll())
                .thenReturn(List.of());

        Map<String, Object> summary =
                kpiService.getKpiSummary();

        assertThat(summary.get("totalClaims")).isEqualTo(0L);
        assertThat(summary.get("totalReports")).isEqualTo(0);
    }
}