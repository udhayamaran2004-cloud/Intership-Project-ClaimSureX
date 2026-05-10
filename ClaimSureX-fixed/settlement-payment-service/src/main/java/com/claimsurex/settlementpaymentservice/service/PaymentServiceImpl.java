package com.claimsurex.settlementpaymentservice.service;

import com.claimsurex.settlementpaymentservice.dto.PaymentRequestDTO;
import com.claimsurex.settlementpaymentservice.dto.PaymentResponseDTO;
import com.claimsurex.settlementpaymentservice.entity.Payment;
import com.claimsurex.settlementpaymentservice.exception.ResourceNotFoundException;
import com.claimsurex.settlementpaymentservice.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final ModelMapper modelMapper; // Injected from ModelMapperConfig

    // -------------------- CREATE --------------------
    @Override
    public PaymentResponseDTO createPayment(PaymentRequestDTO requestDTO) {
        log.info("Creating payment for settlementId: {}", requestDTO.getSettlementId());

        Payment payment = modelMapper.map(requestDTO, Payment.class);
        Payment saved = paymentRepository.save(payment);

        log.info("Payment created with ID: {}", saved.getPaymentId());
        return modelMapper.map(saved, PaymentResponseDTO.class);
    }

    // -------------------- GET BY ID --------------------
    @Override
    public PaymentResponseDTO getPaymentById(Long paymentId) {
        log.info("Fetching payment with ID: {}", paymentId);

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", paymentId));

        return modelMapper.map(payment, PaymentResponseDTO.class);
    }

    // -------------------- GET ALL --------------------
    @Override
    public List<PaymentResponseDTO> getAllPayments() {
        log.info("Fetching all payments");

        return paymentRepository.findAll()
                .stream()
                .map(p -> modelMapper.map(p, PaymentResponseDTO.class))
                .collect(Collectors.toList());
    }

    // -------------------- GET BY SETTLEMENT ID --------------------
    @Override
    public List<PaymentResponseDTO> getPaymentsBySettlementId(Long settlementId) {
        log.info("Fetching payments for settlementId: {}", settlementId);

        return paymentRepository.findBySettlementId(settlementId)
                .stream()
                .map(p -> modelMapper.map(p, PaymentResponseDTO.class))
                .collect(Collectors.toList());
    }

    // -------------------- GET BY STATUS --------------------
    @Override
    public List<PaymentResponseDTO> getPaymentsByStatus(Payment.PaymentStatus status) {
        log.info("Fetching payments with status: {}", status);

        return paymentRepository.findByStatus(status)
                .stream()
                .map(p -> modelMapper.map(p, PaymentResponseDTO.class))
                .collect(Collectors.toList());
    }

    // -------------------- GET BY PAYMENT METHOD --------------------
    @Override
    public List<PaymentResponseDTO> getPaymentsByPaymentMethod(Payment.PaymentMethod paymentMethod) {
        log.info("Fetching payments with method: {}", paymentMethod);

        return paymentRepository.findByPaymentMethod(paymentMethod)
                .stream()
                .map(p -> modelMapper.map(p, PaymentResponseDTO.class))
                .collect(Collectors.toList());
    }

    // -------------------- UPDATE --------------------
    @Override
    public PaymentResponseDTO updatePayment(Long paymentId, PaymentRequestDTO requestDTO) {
        log.info("Updating payment with ID: {}", paymentId);

        Payment existing = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", paymentId));

        // Update fields from DTO into existing entity
        modelMapper.map(requestDTO, existing);

        Payment updated = paymentRepository.save(existing);

        log.info("Payment updated with ID: {}", updated.getPaymentId());
        return modelMapper.map(updated, PaymentResponseDTO.class);
    }

    // -------------------- DELETE --------------------
    @Override
    public void deletePayment(Long paymentId) {
        log.info("Deleting payment with ID: {}", paymentId);

        Payment existing = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", paymentId));

        paymentRepository.delete(existing);
        log.info("Payment deleted with ID: {}", paymentId);
    }
}
