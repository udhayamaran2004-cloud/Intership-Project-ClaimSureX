package com.claimsurex.analyticsservice.dto;

import com.claimsurex.analyticsservice.entity.ClaimsReport.ReportScope;
import com.claimsurex.analyticsservice.entity.ClaimsReport.ReportStatus;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ReportResponse {

    private Long reportId;

    private ReportScope scope;

    private String scopeValue;

    private Long totalClaims;

    private Long approvedClaims;

    private Long rejectedClaims;

    private Long settledClaims;

    private Double totalAmountPaid;

    private Double averageTAT;

    private Double lossRatio;

    private Double denialRate;

    private Long totalFraudFlags;

    private LocalDateTime generatedDate;

    private ReportStatus status;
}