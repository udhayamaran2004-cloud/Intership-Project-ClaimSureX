package com.claimsurex.settlementpaymentservice.dto;

import com.claimsurex.settlementpaymentservice.entity.Recovery;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecoveryResponseDTO {

    private Long recoveryId;
    private Long claimId;
    private Recovery.RecoveryType recoveryType;
    private BigDecimal amountRecovered;
    private LocalDate recoveryDate;
    private Recovery.RecoveryStatus status;
}