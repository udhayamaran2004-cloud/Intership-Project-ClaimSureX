package com.claimsurex.analyticsservice.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "claims_reports")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClaimsReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reportId;

    @Enumerated(EnumType.STRING)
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

    @Enumerated(EnumType.STRING)
    private ReportStatus status;

    public enum ReportScope {
        PRODUCT, REGION, PERIOD
    }

    public enum ReportStatus {
        GENERATED, PUBLISHED, ARCHIVED
    }

    @PrePersist
    protected void onCreate() {
        this.generatedDate = LocalDateTime.now();
        if (this.status == null) {
            this.status = ReportStatus.GENERATED;
        }
        calculateKPIs();
    }

    @PreUpdate
    protected void onUpdate() {
        calculateKPIs();
    }

    private void calculateKPIs() {
        // Calculate denial rate
        if (totalClaims != null && totalClaims > 0
                && rejectedClaims != null) {
            this.denialRate = (rejectedClaims * 100.0) / totalClaims;
        }

        // Calculate loss ratio
        if (totalAmountPaid != null && totalAmountPaid > 0
                && totalClaims != null && totalClaims > 0) {
            this.lossRatio = totalAmountPaid / (totalClaims * 1000.0);
        }
    }
}