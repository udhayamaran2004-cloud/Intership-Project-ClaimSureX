package com.claimsurex.analyticsservice.service;

import com.claimsurex.analyticsservice.client.AdjudicationServiceClient;
import com.claimsurex.analyticsservice.client.AssessmentServiceClient;
import com.claimsurex.analyticsservice.client.FnolServiceClient;
import com.claimsurex.analyticsservice.client.FraudServiceClient;
import com.claimsurex.analyticsservice.client.PolicyServiceClient;
import com.claimsurex.analyticsservice.client.SettlementServiceClient;
import com.claimsurex.analyticsservice.dto.ReportRequest;
import com.claimsurex.analyticsservice.dto.ReportResponse;
import com.claimsurex.analyticsservice.dto.AnalyticsEventRequest;
import com.claimsurex.analyticsservice.dto.NetworkSummaryResponse;
import com.claimsurex.analyticsservice.entity.ClaimsReport;
import com.claimsurex.analyticsservice.entity.AnalyticsEvent;
import com.claimsurex.analyticsservice.entity.ClaimsReport.ReportScope;
import com.claimsurex.analyticsservice.entity.ClaimsReport.ReportStatus;
import com.claimsurex.analyticsservice.exception.ResourceNotFoundException;
import com.claimsurex.analyticsservice.repository.ClaimsReportRepository;
import com.claimsurex.analyticsservice.repository.AnalyticsEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final ClaimsReportRepository reportRepository;
    private final AnalyticsEventRepository analyticsEventRepository;
    private final PolicyServiceClient policyServiceClient;
    private final FnolServiceClient fnolServiceClient;
    private final AssessmentServiceClient assessmentServiceClient;
    private final FraudServiceClient fraudServiceClient;
    private final AdjudicationServiceClient adjudicationServiceClient;
    private final SettlementServiceClient settlementServiceClient;

    // Create report
    public ReportResponse createReport(ReportRequest request) {
        log.info("Creating new report for scope: {} scopeValue: {}",
                request.getScope(), request.getScopeValue());
        ClaimsReport report = new ClaimsReport();
        report.setScope(request.getScope());
        report.setScopeValue(request.getScopeValue());
        report.setTotalClaims(request.getTotalClaims());
        report.setApprovedClaims(request.getApprovedClaims());
        report.setRejectedClaims(request.getRejectedClaims());
        report.setSettledClaims(request.getSettledClaims());
        report.setTotalAmountPaid(request.getTotalAmountPaid());
        report.setAverageTAT(request.getAverageTAT());
        report.setTotalFraudFlags(request.getTotalFraudFlags());
        ReportResponse response =
                mapToResponse(reportRepository.save(report));
        log.info("Report created successfully with ID: {}",
                response.getReportId());
        return response;
    }

    // Get report by ID
    public ReportResponse getReportById(Long reportId) {
        log.info("Fetching report with ID: {}", reportId);
        ClaimsReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> {
                    log.error("Report not found with ID: {}",
                            reportId);
                    return new ResourceNotFoundException(
                            "Report not found with ID: " + reportId);
                });
        return mapToResponse(report);
    }

    // Get all reports
    public List<ReportResponse> getAllReports() {
        log.info("Fetching all reports");
        List<ReportResponse> reports = reportRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        log.info("Total reports found: {}", reports.size());
        return reports;
    }

    // Get reports by scope
    public List<ReportResponse> getReportsByScope(String scope) {
        log.info("Fetching reports by scope: {}", scope);
        List<ReportResponse> reports = reportRepository
                .findByScope(ReportScope.valueOf(scope.toUpperCase()))
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        log.info("Found {} reports for scope: {}",
                reports.size(), scope);
        return reports;
    }

    // Get reports by scope value
    public List<ReportResponse> getReportsByScopeValue(
            String scopeValue) {
        log.info("Fetching reports by scopeValue: {}", scopeValue);
        List<ReportResponse> reports = reportRepository
                .findByScopeValue(scopeValue)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        log.info("Found {} reports for scopeValue: {}",
                reports.size(), scopeValue);
        return reports;
    }

    // Get reports by status
    public List<ReportResponse> getReportsByStatus(String status) {
        log.info("Fetching reports by status: {}", status);
        List<ReportResponse> reports = reportRepository
                .findByStatus(
                        ReportStatus.valueOf(status.toUpperCase()))
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        log.info("Found {} reports with status: {}",
                reports.size(), status);
        return reports;
    }

    // Update report status
    public ReportResponse updateReportStatus(
            Long reportId, String status) {
        log.info("Updating report ID: {} to status: {}",
                reportId, status);
        ClaimsReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> {
                    log.error("Report not found with ID: {}",
                            reportId);
                    return new ResourceNotFoundException(
                            "Report not found with ID: " + reportId);
                });
        report.setStatus(ReportStatus.valueOf(status.toUpperCase()));
        ReportResponse response =
                mapToResponse(reportRepository.save(report));
        log.info("Report ID: {} updated to status: {}",
                reportId, status);
        return response;
    }

    // Delete report
    public void deleteReport(Long reportId) {
        log.info("Deleting report with ID: {}", reportId);
        if (!reportRepository.existsById(reportId)) {
            log.error("Report not found with ID: {}", reportId);
            throw new ResourceNotFoundException(
                    "Report not found with ID: " + reportId);
        }
        reportRepository.deleteById(reportId);
        log.info("Report deleted successfully with ID: {}", reportId);
    }

    // ── Mapper ───────────────────────────────────────────────────────

    public ReportResponse mapToResponse(ClaimsReport report) {
        ReportResponse response = new ReportResponse();
        response.setReportId(report.getReportId());
        response.setScope(report.getScope());
        response.setScopeValue(report.getScopeValue());
        response.setTotalClaims(report.getTotalClaims());
        response.setApprovedClaims(report.getApprovedClaims());
        response.setRejectedClaims(report.getRejectedClaims());
        response.setSettledClaims(report.getSettledClaims());
        response.setTotalAmountPaid(report.getTotalAmountPaid());
        response.setAverageTAT(report.getAverageTAT());
        response.setLossRatio(report.getLossRatio());
        response.setDenialRate(report.getDenialRate());
        response.setTotalFraudFlags(report.getTotalFraudFlags());
        response.setGeneratedDate(report.getGeneratedDate());
        response.setStatus(report.getStatus());
        return response;
    }

    // -------------------- ANALYTICS EVENT LOGGING --------------------

    /**
     * Logs an analytics event from other microservices.
     * Used to track settlement, claim adjudication, and other business events
     * for reporting and analytics purposes.
     */
    public void logAnalyticsEvent(AnalyticsEventRequest request) {
        log.info("Logging analytics event for claimId: {} with type: {}",
                request.getClaimId(), request.getEventType());

        AnalyticsEvent event = AnalyticsEvent.builder()
                .claimId(request.getClaimId())
                .eventType(request.getEventType())
                .amount(request.getAmount())
                .eventDate(request.getDate())
                .status(request.getStatus())
                .build();

        analyticsEventRepository.save(event);
        log.info("Analytics event logged successfully for claimId: {}", request.getClaimId());
    }

    public NetworkSummaryResponse getNetworkSummary() {
        // Run all 6 downstream calls in parallel so total latency ≈ slowest call,
        // not the sum. Sequential calls were exceeding the gateway circuit-breaker
        // timeout and tripping the fallback, which made every stat read as 0.
        CompletableFuture<Integer> policies      = CompletableFuture.supplyAsync(this::safeCountPolicies);
        CompletableFuture<Integer> claims        = CompletableFuture.supplyAsync(this::safeCountClaims);
        CompletableFuture<Integer> assessments   = CompletableFuture.supplyAsync(this::safeCountAssessments);
        CompletableFuture<Integer> fraudChecks   = CompletableFuture.supplyAsync(this::safeCountFraudChecks);
        CompletableFuture<Integer> adjudications = CompletableFuture.supplyAsync(this::safeCountAdjudications);
        CompletableFuture<Integer> settlements   = CompletableFuture.supplyAsync(this::safeCountSettlements);

        CompletableFuture.allOf(policies, claims, assessments, fraudChecks, adjudications, settlements).join();

        return NetworkSummaryResponse.builder()
                .totalPolicies(policies.join())
                .totalClaims(claims.join())
                .totalAssessments(assessments.join())
                .totalFraudChecks(fraudChecks.join())
                .totalAdjudications(adjudications.join())
                .totalSettlements(settlements.join())
                .build();
    }

    private int safeCountPolicies() {
        try {
            return policyServiceClient.getAllPolicies().size();
        } catch (Exception ex) {
            log.error("Policy service call failed while collecting analytics summary: {}", ex.getMessage(), ex);
            return 0;
        }
    }

    private int safeCountClaims() {
        try {
            return fnolServiceClient.getAllClaims().size();
        } catch (Exception ex) {
            log.error("FNOL service call failed while collecting analytics summary: {}", ex.getMessage(), ex);
            return 0;
        }
    }

    private int safeCountAssessments() {
        try {
            return assessmentServiceClient.getAllAssessments().size();
        } catch (Exception ex) {
            log.error("Assessment service call failed while collecting analytics summary: {}", ex.getMessage(), ex);
            return 0;
        }
    }

    private int safeCountFraudChecks() {
        try {
            return fraudServiceClient.getAllFraudChecks().size();
        } catch (Exception ex) {
            log.error("Fraud service call failed while collecting analytics summary: {}", ex.getMessage(), ex);
            return 0;
        }
    }

    private int safeCountAdjudications() {
        try {
            return adjudicationServiceClient.getAllAdjudications().size();
        } catch (Exception ex) {
            log.error("Adjudication service call failed while collecting analytics summary: {}", ex.getMessage(), ex);
            return 0;
        }
    }

    private int safeCountSettlements() {
        try {
            return settlementServiceClient.getAllSettlements().size();
        } catch (Exception ex) {
            log.error("Settlement service call failed while collecting analytics summary: {}", ex.getMessage(), ex);
            return 0;
        }
    }
}