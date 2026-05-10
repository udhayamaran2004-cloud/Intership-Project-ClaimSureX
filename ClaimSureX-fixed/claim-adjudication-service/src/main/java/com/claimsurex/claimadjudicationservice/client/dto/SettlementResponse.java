package com.claimsurex.claimadjudicationservice.client.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SettlementResponse {

    private Long settlementId;
    private Long claimId;
    private BigDecimal approvedAmount;
    private LocalDate settlementDate;
    private String status;
}

