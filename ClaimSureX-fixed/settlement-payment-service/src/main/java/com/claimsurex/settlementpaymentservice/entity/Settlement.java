package com.claimsurex.settlementpaymentservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "settlement")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Settlement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "settlement_id")
    private Long settlementId;

    @NotNull(message = "Claim ID is required")
    @Column(name = "claim_id", nullable = false)
    private Long claimId;

    @NotNull(message = "Approved amount is required")
    @Positive(message = "Approved amount must be positive")
    @Column(name = "approved_amount", nullable = false,
            precision = 15, scale = 2)
    private BigDecimal approvedAmount;

    @NotNull(message = "Settlement date is required")
    @Column(name = "settlement_date", nullable = false)
    private LocalDate settlementDate;

    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SettlementStatus status;

    public enum SettlementStatus {
        INITIATED,
        COMPLETED
    }
}