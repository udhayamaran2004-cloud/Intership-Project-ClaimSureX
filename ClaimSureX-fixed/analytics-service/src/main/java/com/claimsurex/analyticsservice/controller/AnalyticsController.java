package com.claimsurex.analyticsservice.controller;

import com.claimsurex.analyticsservice.dto.ReportRequest;
import com.claimsurex.analyticsservice.dto.ReportResponse;
import com.claimsurex.analyticsservice.dto.AnalyticsEventRequest;
import com.claimsurex.analyticsservice.dto.NetworkSummaryResponse;
import com.claimsurex.analyticsservice.service.AnalyticsService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics Management",
        description = "APIs for managing claims analytics reports")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    // 1. Create report
    @PostMapping("/reports")
    public ResponseEntity<ReportResponse> createReport(
            @Valid @RequestBody ReportRequest request) {
        log.info("REST request to create new report");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(analyticsService.createReport(request));
    }

    // 2. Get all reports
    @GetMapping("/reports")
    public ResponseEntity<List<ReportResponse>> getAllReports() {
        log.info("REST request to get all reports");
        return ResponseEntity.ok(analyticsService.getAllReports());
    }

    // 3. Get report by ID
    @GetMapping("/reports/{reportId}")
    public ResponseEntity<ReportResponse> getReportById(
            @PathVariable Long reportId) {
        log.info("REST request to get report by ID: {}", reportId);
        return ResponseEntity.ok(
                analyticsService.getReportById(reportId));
    }

    // 4. Get reports by scope
    @GetMapping("/reports/scope/{scope}")
    public ResponseEntity<List<ReportResponse>> getByScope(
            @PathVariable String scope) {
        log.info("REST request to get reports by scope: {}", scope);
        return ResponseEntity.ok(
                analyticsService.getReportsByScope(scope));
    }

    // 5. Get reports by scope value
    @GetMapping("/reports/scope-value/{scopeValue}")
    public ResponseEntity<List<ReportResponse>> getByScopeValue(
            @PathVariable String scopeValue) {
        log.info("REST request to get reports by scopeValue: {}",
                scopeValue);
        return ResponseEntity.ok(
                analyticsService.getReportsByScopeValue(scopeValue));
    }

    // 6. Get reports by status
    @GetMapping("/reports/status/{status}")
    public ResponseEntity<List<ReportResponse>> getByStatus(
            @PathVariable String status) {
        log.info("REST request to get reports by status: {}", status);
        return ResponseEntity.ok(
                analyticsService.getReportsByStatus(status));
    }

    // 7. Update report status
    @PatchMapping("/reports/{reportId}/status")
    public ResponseEntity<ReportResponse> updateStatus(
            @PathVariable Long reportId,
            @RequestParam String status) {
        log.info("REST request to update report ID: {} to status: {}",
                reportId, status);
        return ResponseEntity.ok(
                analyticsService.updateReportStatus(reportId, status));
    }

    // 8. Delete report
    @DeleteMapping("/reports/{reportId}")
    public ResponseEntity<Void> deleteReport(
            @PathVariable Long reportId) {
        log.info("REST request to delete report ID: {}", reportId);
        analyticsService.deleteReport(reportId);
        return ResponseEntity.noContent().build();
    }

    // 9. Log analytics event from other services
    @PostMapping("/events")
    public ResponseEntity<Void> logAnalyticsEvent(
            @Valid @RequestBody AnalyticsEventRequest request) {
        log.info("REST request to log analytics event for claimId: {}", request.getClaimId());
        analyticsService.logAnalyticsEvent(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // 10. Cross-microservice connectivity summary
    @GetMapping("/network/summary")
    public ResponseEntity<NetworkSummaryResponse> getNetworkSummary() {
        log.info("REST request to fetch cross-microservice analytics summary");
        return ResponseEntity.ok(analyticsService.getNetworkSummary());
    }
}