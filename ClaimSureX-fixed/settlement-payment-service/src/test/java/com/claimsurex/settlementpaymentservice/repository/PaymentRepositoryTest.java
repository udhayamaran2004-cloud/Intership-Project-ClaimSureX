package com.claimsurex.settlementpaymentservice.repository;

import com.claimsurex.settlementpaymentservice.entity.Payment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class PaymentRepositoryTest {

    @Autowired
    private PaymentRepository paymentRepository;

    private Payment payment;

    @BeforeEach
    void setUp() {
        paymentRepository.deleteAll();

        payment = Payment.builder()
                .settlementId(1L)
                .amount(new BigDecimal("50000.00"))
                .paymentMethod(
                        Payment.PaymentMethod
                                .BANK_TRANSFER)
                .paymentDate(LocalDate.now())
                .status(Payment.PaymentStatus.PENDING)
                .build();

        paymentRepository.save(payment);
    }

    @Test
    @DisplayName("Save Payment - Success")
    void testSavePayment_Success() {
        Payment newPayment = Payment.builder()
                .settlementId(2L)
                .amount(new BigDecimal("25000.00"))
                .paymentMethod(
                        Payment.PaymentMethod.CHEQUE)
                .paymentDate(LocalDate.now())
                .status(
                        Payment.PaymentStatus.COMPLETED)
                .build();

        Payment saved =
                paymentRepository.save(newPayment);

        assertNotNull(saved.getPaymentId());
        assertEquals(2L, saved.getSettlementId());
        assertEquals(
                Payment.PaymentMethod.CHEQUE,
                saved.getPaymentMethod());
    }

    @Test
    @DisplayName("Find Payment By ID - Success")
    void testFindById_Success() {
        Optional<Payment> found =
                paymentRepository.findById(
                        payment.getPaymentId());

        assertTrue(found.isPresent());
        assertEquals(1L,
                found.get().getSettlementId());
    }

    @Test
    @DisplayName("Find Payment By ID - Not Found")
    void testFindById_NotFound() {
        Optional<Payment> found =
                paymentRepository.findById(999L);

        assertFalse(found.isPresent());
    }

    @Test
    @DisplayName("Find Payment By Settlement ID")
    void testFindBySettlementId_Success() {
        List<Payment> result =
                paymentRepository
                        .findBySettlementId(1L);

        assertFalse(result.isEmpty());
        assertEquals(1L,
                result.get(0).getSettlementId());
    }

    @Test
    @DisplayName("Find By Settlement ID - Empty")
    void testFindBySettlementId_Empty() {
        List<Payment> result =
                paymentRepository
                        .findBySettlementId(999L);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Find By Status PENDING")
    void testFindByStatus_Pending() {
        List<Payment> result =
                paymentRepository.findByStatus(
                        Payment.PaymentStatus.PENDING);

        assertFalse(result.isEmpty());
        assertEquals(
                Payment.PaymentStatus.PENDING,
                result.get(0).getStatus());
    }

    @Test
    @DisplayName("Find By Status COMPLETED - Empty")
    void testFindByStatus_Completed_Empty() {
        List<Payment> result =
                paymentRepository.findByStatus(
                        Payment.PaymentStatus.COMPLETED);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Find By Status FAILED - Empty")
    void testFindByStatus_Failed_Empty() {
        List<Payment> result =
                paymentRepository.findByStatus(
                        Payment.PaymentStatus.FAILED);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Find By Method BANK_TRANSFER")
    void testFindByMethod_BankTransfer() {
        List<Payment> result =
                paymentRepository.findByPaymentMethod(
                        Payment.PaymentMethod
                                .BANK_TRANSFER);

        assertFalse(result.isEmpty());
        assertEquals(
                Payment.PaymentMethod.BANK_TRANSFER,
                result.get(0).getPaymentMethod());
    }

    @Test
    @DisplayName("Find By Method CHEQUE - Empty")
    void testFindByMethod_Cheque_Empty() {
        List<Payment> result =
                paymentRepository.findByPaymentMethod(
                        Payment.PaymentMethod.CHEQUE);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Exists By Settlement ID - True")
    void testExistsBySettlementId_True() {
        boolean exists =
                paymentRepository
                        .existsBySettlementId(1L);
        assertTrue(exists);
    }

    @Test
    @DisplayName("Exists By Settlement ID - False")
    void testExistsBySettlementId_False() {
        boolean exists =
                paymentRepository
                        .existsBySettlementId(999L);
        assertFalse(exists);
    }

    @Test
    @DisplayName("Update Payment - Success")
    void testUpdatePayment_Success() {
        Optional<Payment> found =
                paymentRepository.findById(
                        payment.getPaymentId());

        assertTrue(found.isPresent());

        Payment toUpdate = found.get();
        toUpdate.setStatus(
                Payment.PaymentStatus.COMPLETED);
        toUpdate.setPaymentMethod(
                Payment.PaymentMethod.CHEQUE);

        Payment updated =
                paymentRepository.save(toUpdate);

        assertEquals(
                Payment.PaymentStatus.COMPLETED,
                updated.getStatus());
        assertEquals(
                Payment.PaymentMethod.CHEQUE,
                updated.getPaymentMethod());
    }

    @Test
    @DisplayName("Delete Payment - Success")
    void testDeletePayment_Success() {
        paymentRepository.delete(payment);

        Optional<Payment> found =
                paymentRepository.findById(
                        payment.getPaymentId());

        assertFalse(found.isPresent());
    }

    @Test
    @DisplayName("Find All Payments - Success")
    void testFindAll_Success() {
        List<Payment> result =
                paymentRepository.findAll();

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("Find All Payments - Multiple")
    void testFindAll_Multiple() {
        Payment second = Payment.builder()
                .settlementId(2L)
                .amount(new BigDecimal("25000.00"))
                .paymentMethod(
                        Payment.PaymentMethod.CHEQUE)
                .paymentDate(LocalDate.now())
                .status(
                        Payment.PaymentStatus.COMPLETED)
                .build();
        paymentRepository.save(second);

        List<Payment> result =
                paymentRepository.findAll();

        assertEquals(2, result.size());
    }
}