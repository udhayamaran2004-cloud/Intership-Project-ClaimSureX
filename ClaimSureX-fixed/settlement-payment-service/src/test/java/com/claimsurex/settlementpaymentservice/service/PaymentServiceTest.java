package com.claimsurex.settlementpaymentservice.service;

import com.claimsurex.settlementpaymentservice.dto.PaymentRequestDTO;
import com.claimsurex.settlementpaymentservice.dto.PaymentResponseDTO;
import com.claimsurex.settlementpaymentservice.entity.Payment;
import com.claimsurex.settlementpaymentservice.exception.ResourceNotFoundException;
import com.claimsurex.settlementpaymentservice.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    private PaymentServiceImpl paymentService;

    private Payment payment;
    private PaymentRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        // Manually inject ModelMapper since PaymentServiceImpl now requires it
        paymentService = new PaymentServiceImpl(paymentRepository, new ModelMapper());

        payment = Payment.builder()
                .paymentId(1L)
                .settlementId(1L)
                .amount(new BigDecimal("50000.00"))
                .paymentMethod(Payment.PaymentMethod.BANK_TRANSFER)
                .paymentDate(LocalDate.now())
                .status(Payment.PaymentStatus.PENDING)
                .build();

        requestDTO = PaymentRequestDTO.builder()
                .settlementId(1L)
                .amount(new BigDecimal("50000.00"))
                .paymentMethod(Payment.PaymentMethod.BANK_TRANSFER)
                .paymentDate(LocalDate.now())
                .status(Payment.PaymentStatus.PENDING)
                .build();
    }

    @Test
    @DisplayName("Create Payment - Success")
    void testCreatePayment_Success() {
        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);

        PaymentResponseDTO response = paymentService.createPayment(requestDTO);

        assertNotNull(response);
        assertEquals(1L, response.getSettlementId());
        assertEquals(new BigDecimal("50000.00"), response.getAmount());
        assertEquals(Payment.PaymentMethod.BANK_TRANSFER, response.getPaymentMethod());
        verify(paymentRepository, times(1)).save(any(Payment.class));
    }

    @Test
    @DisplayName("Get Payment By ID - Success")
    void testGetPaymentById_Success() {
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(payment));

        PaymentResponseDTO response = paymentService.getPaymentById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getPaymentId());
        assertEquals(1L, response.getSettlementId());
    }

    @Test
    @DisplayName("Get Payment By ID - Not Found")
    void testGetPaymentById_NotFound() {
        when(paymentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> paymentService.getPaymentById(99L));
    }

    @Test
    @DisplayName("Get All Payments - Success")
    void testGetAllPayments_Success() {
        when(paymentRepository.findAll()).thenReturn(List.of(payment));

        List<PaymentResponseDTO> response = paymentService.getAllPayments();

        assertNotNull(response);
        assertEquals(1, response.size());
    }

    @Test
    @DisplayName("Get Payments By Settlement ID")
    void testGetPaymentsBySettlementId_Success() {
        when(paymentRepository.findBySettlementId(1L)).thenReturn(List.of(payment));

        List<PaymentResponseDTO> response = paymentService.getPaymentsBySettlementId(1L);

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(1L, response.get(0).getSettlementId());
    }

    @Test
    @DisplayName("Get Payments By Status")
    void testGetPaymentsByStatus_Success() {
        when(paymentRepository.findByStatus(Payment.PaymentStatus.PENDING)).thenReturn(List.of(payment));

        List<PaymentResponseDTO> response = paymentService.getPaymentsByStatus(Payment.PaymentStatus.PENDING);

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(Payment.PaymentStatus.PENDING, response.get(0).getStatus());
    }

    @Test
    @DisplayName("Get Payments By Method")
    void testGetPaymentsByMethod_Success() {
        when(paymentRepository.findByPaymentMethod(Payment.PaymentMethod.BANK_TRANSFER)).thenReturn(List.of(payment));

        List<PaymentResponseDTO> response = paymentService.getPaymentsByPaymentMethod(Payment.PaymentMethod.BANK_TRANSFER);

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(Payment.PaymentMethod.BANK_TRANSFER, response.get(0).getPaymentMethod());
    }

    @Test
    @DisplayName("Update Payment - Success")
    void testUpdatePayment_Success() {
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);

        PaymentResponseDTO response = paymentService.updatePayment(1L, requestDTO);

        assertNotNull(response);
        verify(paymentRepository, times(1)).save(any(Payment.class));
    }

    @Test
    @DisplayName("Update Payment - Not Found")
    void testUpdatePayment_NotFound() {
        when(paymentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> paymentService.updatePayment(99L, requestDTO));
    }

    @Test
    @DisplayName("Delete Payment - Success")
    void testDeletePayment_Success() {
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(payment));
        doNothing().when(paymentRepository).delete(payment);

        assertDoesNotThrow(() -> paymentService.deletePayment(1L));
        verify(paymentRepository, times(1)).delete(payment);
    }

    @Test
    @DisplayName("Delete Payment - Not Found")
    void testDeletePayment_NotFound() {
        when(paymentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> paymentService.deletePayment(99L));
    }
}
