package com.claimsurex.settlementpaymentservice.service;

import com.claimsurex.settlementpaymentservice.dto.PaymentRequestDTO;
import com.claimsurex.settlementpaymentservice.dto.PaymentResponseDTO;
import com.claimsurex.settlementpaymentservice.entity.Payment;

import java.util.List;

public interface PaymentService {

    PaymentResponseDTO createPayment(
            PaymentRequestDTO requestDTO);

    PaymentResponseDTO getPaymentById(Long paymentId);

    List<PaymentResponseDTO> getAllPayments();

    List<PaymentResponseDTO> getPaymentsBySettlementId(
            Long settlementId);

    List<PaymentResponseDTO> getPaymentsByStatus(
            Payment.PaymentStatus status);

    List<PaymentResponseDTO> getPaymentsByPaymentMethod(
            Payment.PaymentMethod paymentMethod);

    PaymentResponseDTO updatePayment(Long paymentId,
                                     PaymentRequestDTO requestDTO);

    void deletePayment(Long paymentId);
}