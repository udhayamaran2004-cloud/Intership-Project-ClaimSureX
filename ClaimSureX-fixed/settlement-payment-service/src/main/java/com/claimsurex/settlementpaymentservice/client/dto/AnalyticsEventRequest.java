package com.claimsurex.settlementpaymentservice.client.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyticsEventRequest {
    private Long claimId;
    private String eventType;
    private BigDecimal amount;
    private LocalDate date;
    private String status;
}

