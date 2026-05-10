package com.claimsurex.settlementpaymentservice.controller;

import com.claimsurex.settlementpaymentservice.dto.PaymentRequestDTO;
import com.claimsurex.settlementpaymentservice.dto.PaymentResponseDTO;
import com.claimsurex.settlementpaymentservice.entity.Payment;
import com.claimsurex.settlementpaymentservice.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final PaymentService paymentService;

    // -------------------- CREATE --------------------
    @PostMapping
    public ResponseEntity<PaymentResponseDTO> createPayment(
            @Valid @RequestBody PaymentRequestDTO requestDTO) {

        log.info("REST request to create payment " +
                        "for settlementId: {}",
                requestDTO.getSettlementId());

        PaymentResponseDTO response =
                paymentService.createPayment(requestDTO);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // -------------------- GET BY ID --------------------
    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponseDTO> getPaymentById(
            @PathVariable Long id) {

        log.info("REST request to get payment " +
                "with ID: {}", id);

        PaymentResponseDTO response =
                paymentService.getPaymentById(id);

        return ResponseEntity.ok(response);
    }

    // -------------------- GET ALL --------------------
    @GetMapping
    public ResponseEntity<List<PaymentResponseDTO>>
    getAllPayments() {

        log.info("REST request to get all payments");

        List<PaymentResponseDTO> response =
                paymentService.getAllPayments();

        return ResponseEntity.ok(response);
    }

    // -------------------- GET BY SETTLEMENT ID --------------------
    @GetMapping("/settlement/{settlementId}")
    public ResponseEntity<List<PaymentResponseDTO>>
    getPaymentsBySettlementId(
            @PathVariable Long settlementId) {

        log.info("REST request to get payments " +
                "for settlementId: {}", settlementId);

        List<PaymentResponseDTO> response =
                paymentService.getPaymentsBySettlementId(
                        settlementId);

        return ResponseEntity.ok(response);
    }

    // -------------------- GET BY STATUS --------------------
    @GetMapping("/status/{status}")
    public ResponseEntity<List<PaymentResponseDTO>>
    getPaymentsByStatus(
            @PathVariable Payment.PaymentStatus status) {

        log.info("REST request to get payments " +
                "with status: {}", status);

        List<PaymentResponseDTO> response =
                paymentService.getPaymentsByStatus(status);

        return ResponseEntity.ok(response);
    }

    // -------------------- GET BY PAYMENT METHOD --------------------
    @GetMapping("/method/{paymentMethod}")
    public ResponseEntity<List<PaymentResponseDTO>>
    getPaymentsByPaymentMethod(
            @PathVariable Payment.PaymentMethod paymentMethod) {

        log.info("REST request to get payments " +
                "with method: {}", paymentMethod);

        List<PaymentResponseDTO> response =
                paymentService.getPaymentsByPaymentMethod(
                        paymentMethod);

        return ResponseEntity.ok(response);
    }

    // -------------------- UPDATE --------------------
    @PutMapping("/{id}")
    public ResponseEntity<PaymentResponseDTO> updatePayment(
            @PathVariable Long id,
            @Valid @RequestBody PaymentRequestDTO requestDTO) {

        log.info("REST request to update payment " +
                "with ID: {}", id);

        PaymentResponseDTO response =
                paymentService.updatePayment(id, requestDTO);

        return ResponseEntity.ok(response);
    }

    // -------------------- DELETE --------------------
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePayment(
            @PathVariable Long id) {

        log.info("REST request to delete payment " +
                "with ID: {}", id);

        paymentService.deletePayment(id);

        return ResponseEntity.ok(
                "Payment deleted successfully with ID: " + id);
    }
}