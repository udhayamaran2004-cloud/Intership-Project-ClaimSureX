package com.claimsurex.settlementpaymentservice.dto;

import com.claimsurex.settlementpaymentservice.entity.Settlement;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SettlementResponseDTO {

    private Long settlementId;
    private Long claimId;
    private BigDecimal approvedAmount;
    private LocalDate settlementDate;
    private Settlement.SettlementStatus status;
}