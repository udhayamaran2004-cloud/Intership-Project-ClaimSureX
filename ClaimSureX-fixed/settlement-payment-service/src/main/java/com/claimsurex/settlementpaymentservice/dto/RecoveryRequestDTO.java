package com.claimsurex.settlementpaymentservice.dto;

import com.claimsurex.settlementpaymentservice.entity.Recovery;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecoveryRequestDTO {

    @NotNull(message = "Claim ID is required")
    private Long claimId;

    @NotNull(message = "Recovery type is required")
    private Recovery.RecoveryType recoveryType;

    @NotNull(message = "Amount recovered is required")
    @Positive(message = "Amount recovered must be positive")
    private BigDecimal amountRecovered;

    @NotNull(message = "Recovery date is required")
    private LocalDate recoveryDate;

    @NotNull(message = "Status is required")
    private Recovery.RecoveryStatus status;
}