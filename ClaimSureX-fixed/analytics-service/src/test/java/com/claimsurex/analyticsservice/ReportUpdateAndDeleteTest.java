package com.claimsurex.analyticsservice;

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
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Report - Update and Delete Tests")
class ReportUpdateAndDeleteTest {

    @Mock
    private ClaimsReportRepository reportRepository;

    @InjectMocks
    private AnalyticsService analyticsService;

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
                .generatedDate(LocalDateTime.now())
                .status(ReportStatus.GENERATED)
                .build();
    }

    @Test
    @DisplayName("✅ Should update report status to PUBLISHED")
    void testUpdateReportStatus() {
        sampleReport.setStatus(ReportStatus.PUBLISHED);
        when(reportRepository.findById(1L))
                .thenReturn(Optional.of(sampleReport));
        when(reportRepository.save(any(ClaimsReport.class)))
                .thenReturn(sampleReport);

        ReportResponse result =
                analyticsService.updateReportStatus(1L, "PUBLISHED");

        assertThat(result.getStatus())
                .isEqualTo(ReportStatus.PUBLISHED);
    }

    @Test
    @DisplayName("✅ Should delete report successfully")
    void testDeleteReport() {
        when(reportRepository.existsById(1L)).thenReturn(true);
        doNothing().when(reportRepository).deleteById(1L);

        assertThatCode(() -> analyticsService.deleteReport(1L))
                .doesNotThrowAnyException();
        verify(reportRepository).deleteById(1L);
    }

    @Test
    @DisplayName("❌ Should throw exception when deleting non existent report")
    void testDeleteReport_NotFound() {
        when(reportRepository.existsById(999L)).thenReturn(false);

        assertThatThrownBy(() ->
                analyticsService.deleteReport(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }
}