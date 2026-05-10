package com.claimsurex.policyservice.service;



import com.claimsurex.policyservice.dto.PolicyResponse;
import com.claimsurex.policyservice.dto.PolicyStatusUpdateRequest;
import com.claimsurex.policyservice.entities.Policy;
import com.claimsurex.policyservice.enums.PolicyStatus;
import com.claimsurex.policyservice.enums.ProductType;
import com.claimsurex.policyservice.exception.ResourceNotFoundException;
import com.claimsurex.policyservice.repository.PolicyRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Policy Status Update Tests")
class PolicyStatusUpdateTests {

    @Mock
    private PolicyRepository mockPolicyRepository;

    @Mock
    private ModelMapper mockModelMapper;

    @InjectMocks
    private PolicyServiceImpl policyServiceImpl;

    private Policy activePolicy;
    private Policy cancelledPolicy;

    @BeforeEach
    void setUp() {
        activePolicy = Policy.builder()
                .policyId(1L)
                .policyNumber("POL-1001")
                .customerId(1L)
                .productType(ProductType.AUTO)
                .effectiveDate(LocalDate.of(2026, 1, 1))
                .expiryDate(LocalDate.of(2027, 1, 1))
                .status(PolicyStatus.ACTIVE)
                .coverages(List.of())
                .build();

        cancelledPolicy = Policy.builder()
                .policyId(2L)
                .policyNumber("POL-1002")
                .customerId(2L)
                .productType(ProductType.HOME)
                .effectiveDate(LocalDate.of(2026, 1, 1))
                .expiryDate(LocalDate.of(2027, 1, 1))
                .status(PolicyStatus.CANCELLED)
                .coverages(List.of())
                .build();
    }

    @AfterEach
    void tearDown() {
        activePolicy = null;
        cancelledPolicy = null;
    }

    // ── STATUS UPDATES ───────────────────────────────────────────────────────

    @Test
    @DisplayName("Should update status from ACTIVE to EXPIRED")
    void test_updatePolicyStatus_activeToExpired() {
        PolicyStatusUpdateRequest request =
                new PolicyStatusUpdateRequest(PolicyStatus.EXPIRED);

        when(mockPolicyRepository.findById(1L)).thenReturn(Optional.of(activePolicy));
        when(mockPolicyRepository.save(any())).thenReturn(activePolicy);
        when(mockModelMapper.map(any(), eq(PolicyResponse.class))).thenReturn(new PolicyResponse());

        PolicyResponse response = policyServiceImpl.updatePolicyStatus(1L, request);

        assertNotNull(response);
        verify(mockPolicyRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Should update status from ACTIVE to CANCELLED")
    void test_updatePolicyStatus_activeToCancelled() {
        PolicyStatusUpdateRequest request =
                new PolicyStatusUpdateRequest(PolicyStatus.CANCELLED);

        when(mockPolicyRepository.findById(1L)).thenReturn(Optional.of(activePolicy));
        when(mockPolicyRepository.save(any())).thenReturn(activePolicy);
        when(mockModelMapper.map(any(), eq(PolicyResponse.class))).thenReturn(new PolicyResponse());

        PolicyResponse response = policyServiceImpl.updatePolicyStatus(1L, request);

        assertNotNull(response);
        verify(mockPolicyRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Should update status from ACTIVE to INACTIVE")
    void test_updatePolicyStatus_activeToInactive() {
        PolicyStatusUpdateRequest request =
                new PolicyStatusUpdateRequest(PolicyStatus.INACTIVE);

        when(mockPolicyRepository.findById(1L)).thenReturn(Optional.of(activePolicy));
        when(mockPolicyRepository.save(any())).thenReturn(activePolicy);
        when(mockModelMapper.map(any(), eq(PolicyResponse.class))).thenReturn(new PolicyResponse());

        PolicyResponse response = policyServiceImpl.updatePolicyStatus(1L, request);

        assertNotNull(response);
        verify(mockPolicyRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Should allow keeping status as CANCELLED")
    void test_updatePolicyStatus_keepCancelled() {
        PolicyStatusUpdateRequest request =
                new PolicyStatusUpdateRequest(PolicyStatus.CANCELLED);

        when(mockPolicyRepository.findById(2L)).thenReturn(Optional.of(cancelledPolicy));
        when(mockPolicyRepository.save(any())).thenReturn(cancelledPolicy);
        when(mockModelMapper.map(any(), eq(PolicyResponse.class))).thenReturn(new PolicyResponse());

        PolicyResponse response = policyServiceImpl.updatePolicyStatus(2L, request);

        assertNotNull(response);
        verify(mockPolicyRepository, times(1)).save(any());
    }

    // ── NEGATIVE TESTS ───────────────────────────────────────────────────────

    @Test
    @DisplayName("Should throw IllegalArgumentException when reactivating a cancelled policy")
    void test_updatePolicyStatus_reactivateCancelled() {
        PolicyStatusUpdateRequest request =
                new PolicyStatusUpdateRequest(PolicyStatus.ACTIVE);

        when(mockPolicyRepository.findById(2L)).thenReturn(Optional.of(cancelledPolicy));

        try {
            policyServiceImpl.updatePolicyStatus(2L, request);
            assertTrue(false);
        } catch (IllegalArgumentException e) {
            assertTrue(true);
            assertTrue(e.getMessage().contains("cancelled policy cannot be reactivated"));
        }

        verify(mockPolicyRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when changing cancelled to INACTIVE")
    void test_updatePolicyStatus_cancelledToInactive() {
        PolicyStatusUpdateRequest request =
                new PolicyStatusUpdateRequest(PolicyStatus.INACTIVE);

        when(mockPolicyRepository.findById(2L)).thenReturn(Optional.of(cancelledPolicy));

        try {
            policyServiceImpl.updatePolicyStatus(2L, request);
            assertTrue(false);
        } catch (IllegalArgumentException e) {
            assertTrue(true);
            assertTrue(e.getMessage().contains("cancelled policy cannot be reactivated"));
        }

        verify(mockPolicyRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when changing cancelled to EXPIRED")
    void test_updatePolicyStatus_cancelledToExpired() {
        PolicyStatusUpdateRequest request =
                new PolicyStatusUpdateRequest(PolicyStatus.EXPIRED);

        when(mockPolicyRepository.findById(2L)).thenReturn(Optional.of(cancelledPolicy));

        try {
            policyServiceImpl.updatePolicyStatus(2L, request);
            assertTrue(false);
        } catch (IllegalArgumentException e) {
            assertTrue(true);
            assertTrue(e.getMessage().contains("cancelled policy cannot be reactivated"));
        }

        verify(mockPolicyRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when policy not found")
    void test_updatePolicyStatus_notFound() {
        PolicyStatusUpdateRequest request =
                new PolicyStatusUpdateRequest(PolicyStatus.EXPIRED);

        when(mockPolicyRepository.findById(99L)).thenReturn(Optional.empty());

        try {
            policyServiceImpl.updatePolicyStatus(99L, request);
            assertTrue(false);
        } catch (ResourceNotFoundException e) {
            assertTrue(true);
            assertTrue(e.getMessage().contains("99"));
        }
    }
}
