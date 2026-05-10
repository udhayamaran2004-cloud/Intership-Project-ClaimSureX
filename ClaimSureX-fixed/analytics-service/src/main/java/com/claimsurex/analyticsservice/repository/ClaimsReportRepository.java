package com.claimsurex.analyticsservice.repository;

import com.claimsurex.analyticsservice.entity.ClaimsReport;
import com.claimsurex.analyticsservice.entity.ClaimsReport.ReportScope;
import com.claimsurex.analyticsservice.entity.ClaimsReport.ReportStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClaimsReportRepository
        extends JpaRepository<ClaimsReport, Long> {

    List<ClaimsReport> findByScope(ReportScope scope);

    List<ClaimsReport> findByScopeValue(String scopeValue);

    List<ClaimsReport> findByStatus(ReportStatus status);
}
