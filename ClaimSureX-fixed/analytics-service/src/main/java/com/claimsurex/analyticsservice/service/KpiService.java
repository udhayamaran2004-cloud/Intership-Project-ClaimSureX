package com.claimsurex.analyticsservice.service;

import com.claimsurex.analyticsservice.entity.ClaimsReport;
import com.claimsurex.analyticsservice.repository.ClaimsReportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class KpiService {

    private final ClaimsReportRepository reportRepository;

    // Get KPI Summary
    public Map<String, Object> getKpiSummary() {
        log.info("Calculating KPI summary for all reports");

        List<ClaimsReport> all = reportRepository.findAll();

        long totalClaims = all.stream()
                .mapToLong(r -> r.getTotalClaims() != null
                        ? r.getTotalClaims() : 0)
                .sum();

        long totalApproved = all.stream()
                .mapToLong(r -> r.getApprovedClaims() != null
                        ? r.getApprovedClaims() : 0)
                .sum();

        long totalRejected = all.stream()
                .mapToLong(r -> r.getRejectedClaims() != null
                        ? r.getRejectedClaims() : 0)
                .sum();

        long totalSettled = all.stream()
                .mapToLong(r -> r.getSettledClaims() != null
                        ? r.getSettledClaims() : 0)
                .sum();

        double totalAmountPaid = all.stream()
                .mapToDouble(r -> r.getTotalAmountPaid() != null
                        ? r.getTotalAmountPaid() : 0)
                .sum();

        long totalFraudFlags = all.stream()
                .mapToLong(r -> r.getTotalFraudFlags() != null
                        ? r.getTotalFraudFlags() : 0)
                .sum();

        double overallDenialRate = totalClaims > 0
                ? (totalRejected * 100.0) / totalClaims : 0;

        double overallLossRatio = totalClaims > 0
                ? totalAmountPaid / (totalClaims * 1000.0) : 0;

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalClaims", totalClaims);
        summary.put("totalApproved", totalApproved);
        summary.put("totalRejected", totalRejected);
        summary.put("totalSettled", totalSettled);
        summary.put("totalAmountPaid", totalAmountPaid);
        summary.put("totalFraudFlags", totalFraudFlags);
        summary.put("overallDenialRate", overallDenialRate);
        summary.put("overallLossRatio", overallLossRatio);
        summary.put("totalReports", all.size());

        log.info("KPI summary calculated successfully" +
                        " — totalClaims: {} totalReports: {}",
                totalClaims, all.size());
        return summary;
    }
}
