package com.claimsurex.settlementpaymentservice.dto;

import com.claimsurex.settlementpaymentservice.entity.Settlement;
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
public class SettlementRequestDTO {

    @NotNull(message = "Claim ID is required")
    private Long claimId;

    @NotNull(message = "Approved amount is required")
    @Positive(message = "Approved amount must be positive")
    private BigDecimal approvedAmount;

    @NotNull(message = "Settlement date is required")
    private LocalDate settlementDate;

    @NotNull(message = "Status is required")
    private Settlement.SettlementStatus status;
}