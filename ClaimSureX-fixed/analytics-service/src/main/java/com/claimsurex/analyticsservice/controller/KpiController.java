package com.claimsurex.analyticsservice.controller;

import com.claimsurex.analyticsservice.service.KpiService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Tag(name = "KPI Management",
        description = "APIs for claims KPI summary and calculations")
public class KpiController {

    private final KpiService kpiService;

    // KPI Summary — Best demo endpoint!
    @GetMapping("/kpi/summary")
    public ResponseEntity<Map<String, Object>> getKpiSummary() {
        log.info("REST request to get KPI summary");
        return ResponseEntity.ok(kpiService.getKpiSummary());
    }
}