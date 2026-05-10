package com.claimsurex.settlementpaymentservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "recovery")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Recovery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "recovery_id")
    private Long recoveryId;

    @NotNull(message = "Claim ID is required")
    @Column(name = "claim_id", nullable = false)
    private Long claimId;

    @NotNull(message = "Recovery type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "recovery_type", nullable = false, length = 20)
    private RecoveryType recoveryType;

    @NotNull(message = "Amount recovered is required")
    @Positive(message = "Amount recovered must be positive")
    @Column(name = "amount_recovered", nullable = false,
            precision = 15, scale = 2)
    private BigDecimal amountRecovered;

    @NotNull(message = "Recovery date is required")
    @Column(name = "recovery_date", nullable = false)
    private LocalDate recoveryDate;

    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RecoveryStatus status;

    public enum RecoveryType {
        SUBROGATION,
        SALVAGE
    }

    public enum RecoveryStatus {
        PENDING,
        COMPLETED,
        FAILED
    }
}