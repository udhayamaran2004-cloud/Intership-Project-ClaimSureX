package com.claimsurex.settlementpaymentservice.dto;

import com.claimsurex.settlementpaymentservice.entity.Payment;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResponseDTO {

    private Long paymentId;
    private Long settlementId;
    private BigDecimal amount;
    private Payment.PaymentMethod paymentMethod;
    private LocalDate paymentDate;
    private Payment.PaymentStatus status;
}