package com.claimsurex.settlementpaymentservice.repository;

import com.claimsurex.settlementpaymentservice.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRepository
        extends JpaRepository<Payment, Long> {

    // Find all payments by settlement ID
    List<Payment> findBySettlementId(Long settlementId);

    // Find all payments by status
    List<Payment> findByStatus(Payment.PaymentStatus status);

    // Find all payments by payment method
    List<Payment> findByPaymentMethod(Payment.PaymentMethod paymentMethod);

    // Check if payment exists for a settlement
    boolean existsBySettlementId(Long settlementId);
}