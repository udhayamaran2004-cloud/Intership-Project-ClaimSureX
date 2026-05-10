package com.claimsurex.analyticsservice;

import com.claimsurex.analyticsservice.entity.ClaimsReport;
import com.claimsurex.analyticsservice.entity.ClaimsReport.ReportScope;
import com.claimsurex.analyticsservice.entity.ClaimsReport.ReportStatus;
import com.claimsurex.analyticsservice.repository.ClaimsReportRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import java.util.List;
import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@DisplayName("Repository - Database Tests")
class ReportRepositoryTest {

    @Autowired
    private ClaimsReportRepository reportRepository;

    private ClaimsReport sampleReport;

    @BeforeEach
    void setUp() {
        reportRepository.deleteAll();

        sampleReport = new ClaimsReport();
        sampleReport.setScope(ReportScope.PRODUCT);
        sampleReport.setScopeValue("Auto");
        sampleReport.setTotalClaims(100L);
        sampleReport.setApprovedClaims(70L);
        sampleReport.setRejectedClaims(20L);
        sampleReport.setSettledClaims(60L);
        sampleReport.setTotalAmountPaid(500000.0);
        sampleReport.setAverageTAT(5.5);
        sampleReport.setTotalFraudFlags(3L);
        sampleReport = reportRepository.save(sampleReport);
    }

    @Test
    @DisplayName("✅ Should save report to database")
    void testSaveReport() {
        assertThat(sampleReport.getReportId()).isNotNull();
        assertThat(sampleReport.getScopeValue()).isEqualTo("Auto");
        assertThat(sampleReport.getStatus())
                .isEqualTo(ReportStatus.GENERATED);
    }

    @Test
    @DisplayName("✅ Should auto calculate denial rate")
    void testAutoCalculateDenialRate() {
        assertThat(sampleReport.getDenialRate()).isEqualTo(20.0);
    }

    @Test
    @DisplayName("✅ Should find report by ID")
    void testFindById() {
        ClaimsReport found = reportRepository
                .findById(sampleReport.getReportId())
                .orElse(null);

        assertThat(found).isNotNull();
        assertThat(found.getTotalClaims()).isEqualTo(100L);
    }

    @Test
    @DisplayName("✅ Should find reports by scope")
    void testFindByScope() {
        List<ClaimsReport> reports =
                reportRepository.findByScope(ReportScope.PRODUCT);

        assertThat(reports).hasSize(1);
        assertThat(reports.get(0).getScope())
                .isEqualTo(ReportScope.PRODUCT);
    }

    @Test
    @DisplayName("✅ Should find reports by scope value")
    void testFindByScopeValue() {
        List<ClaimsReport> reports =
                reportRepository.findByScopeValue("Auto");

        assertThat(reports).hasSize(1);
        assertThat(reports.get(0).getScopeValue()).isEqualTo("Auto");
    }

    @Test
    @DisplayName("✅ Should find reports by status")
    void testFindByStatus() {
        List<ClaimsReport> reports =
                reportRepository.findByStatus(ReportStatus.GENERATED);

        assertThat(reports).hasSize(1);
        assertThat(reports.get(0).getStatus())
                .isEqualTo(ReportStatus.GENERATED);
    }

    @Test
    @DisplayName("✅ Should return all reports")
    void testFindAllReports() {
        List<ClaimsReport> reports = reportRepository.findAll();
        assertThat(reports).hasSize(1);
    }

    @Test
    @DisplayName("✅ Should delete report from database")
    void testDeleteReport() {
        reportRepository.deleteById(sampleReport.getReportId());
        assertThat(reportRepository
                .findById(sampleReport.getReportId())).isEmpty();
    }
}