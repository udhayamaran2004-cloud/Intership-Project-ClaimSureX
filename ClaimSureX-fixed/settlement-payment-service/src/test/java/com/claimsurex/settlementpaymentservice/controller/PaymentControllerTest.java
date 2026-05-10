
package com.claimsurex.settlementpaymentservice.controller;

import com.claimsurex.settlementpaymentservice.dto.PaymentRequestDTO;
import com.claimsurex.settlementpaymentservice.dto.PaymentResponseDTO;
import com.claimsurex.settlementpaymentservice.entity.Payment;
import com.claimsurex.settlementpaymentservice.service.PaymentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PaymentController.class)
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PaymentService paymentService;

    private ObjectMapper objectMapper;
    private PaymentRequestDTO requestDTO;
    private PaymentResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(
                new JavaTimeModule());

        requestDTO = PaymentRequestDTO.builder()
                .settlementId(1L)
                .amount(new BigDecimal("50000.00"))
                .paymentMethod(
                        Payment.PaymentMethod
                                .BANK_TRANSFER)
                .paymentDate(LocalDate.now())
                .status(Payment.PaymentStatus.PENDING)
                .build();

        responseDTO = PaymentResponseDTO.builder()
                .paymentId(1L)
                .settlementId(1L)
                .amount(new BigDecimal("50000.00"))
                .paymentMethod(
                        Payment.PaymentMethod
                                .BANK_TRANSFER)
                .paymentDate(LocalDate.now())
                .status(Payment.PaymentStatus.PENDING)
                .build();
    }

    @Test
    @DisplayName("Create Payment - Success")
    void testCreatePayment_Success()
            throws Exception {
        when(paymentService.createPayment(
                any(PaymentRequestDTO.class)))
                .thenReturn(responseDTO);

        mockMvc.perform(post("/api/payments")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(objectMapper
                                .writeValueAsString(
                                        requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.paymentId")
                        .value(1L))
                .andExpect(jsonPath("$.settlementId")
                        .value(1L))
                .andExpect(jsonPath("$.paymentMethod")
                        .value("BANK_TRANSFER"));
    }

    @Test
    @DisplayName("Get Payment By ID - Success")
    void testGetPaymentById_Success()
            throws Exception {
        when(paymentService.getPaymentById(1L))
                .thenReturn(responseDTO);

        mockMvc.perform(get("/api/payments/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentId")
                        .value(1L))
                .andExpect(jsonPath("$.settlementId")
                        .value(1L));
    }

    @Test
    @DisplayName("Get All Payments - Success")
    void testGetAllPayments_Success()
            throws Exception {
        when(paymentService.getAllPayments())
                .thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/payments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()")
                        .value(1));
    }

    @Test
    @DisplayName("Get Payments By Settlement ID")
    void testGetPaymentsBySettlementId_Success()
            throws Exception {
        when(paymentService
                .getPaymentsBySettlementId(1L))
                .thenReturn(List.of(responseDTO));

        mockMvc.perform(
                        get("/api/payments/settlement/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()")
                        .value(1));
    }

    @Test
    @DisplayName("Get Payments By Status")
    void testGetPaymentsByStatus_Success()
            throws Exception {
        when(paymentService.getPaymentsByStatus(
                Payment.PaymentStatus.PENDING))
                .thenReturn(List.of(responseDTO));

        mockMvc.perform(
                        get("/api/payments/status/PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()")
                        .value(1));
    }

    @Test
    @DisplayName("Get Payments By Method")
    void testGetPaymentsByMethod_Success()
            throws Exception {
        when(paymentService.getPaymentsByPaymentMethod(
                Payment.PaymentMethod.BANK_TRANSFER))
                .thenReturn(List.of(responseDTO));

        mockMvc.perform(get(
                        "/api/payments/method/BANK_TRANSFER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()")
                        .value(1));
    }

    @Test
    @DisplayName("Update Payment - Success")
    void testUpdatePayment_Success()
            throws Exception {
        when(paymentService.updatePayment(
                eq(1L),
                any(PaymentRequestDTO.class)))
                .thenReturn(responseDTO);

        mockMvc.perform(put("/api/payments/1")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(objectMapper
                                .writeValueAsString(
                                        requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentId")
                        .value(1L));
    }

    @Test
    @DisplayName("Delete Payment - Success")
    void testDeletePayment_Success()
            throws Exception {
        doNothing().when(paymentService)
                .deletePayment(1L);

        mockMvc.perform(delete("/api/payments/1"))
                .andExpect(status().isOk());
    }
}