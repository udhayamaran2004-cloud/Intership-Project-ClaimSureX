package com.claimsurex.notificationservice.client.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class AnalyticsEventRequest {
    private Long claimId;
    private String eventType;
    private BigDecimal amount;
    private LocalDate date;
    private String status;
}

