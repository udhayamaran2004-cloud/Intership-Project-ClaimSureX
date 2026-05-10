package com.claimsurex.claimadjudicationservice.client.dto;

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
public class SettlementRequest {

    private Long claimId;
    private BigDecimal approvedAmount;
    private LocalDate settlementDate;
    private String status; // "INITIATED"
}

