package com.claimsurex.policyservice.service;




import com.claimsurex.policyservice.dto.PolicyRequest;
import com.claimsurex.policyservice.dto.PolicyResponse;
import com.claimsurex.policyservice.dto.PolicyStatusUpdateRequest;
import com.claimsurex.policyservice.client.NotificationServiceClient;
import com.claimsurex.policyservice.entities.Policy;
import com.claimsurex.policyservice.enums.PolicyStatus;
import com.claimsurex.policyservice.enums.ProductType;
import com.claimsurex.policyservice.exception.DuplicateResourceException;
import com.claimsurex.policyservice.exception.ResourceNotFoundException;
import com.claimsurex.policyservice.repository.PolicyRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PolicyService Tests")
class PolicyServiceTests {

    @Mock
    private PolicyRepository mockPolicyRepository;

    @Mock
    private ModelMapper mockModelMapper;

    @Mock
    private NotificationServiceClient mockNotificationServiceClient;

    @InjectMocks
    private PolicyServiceImpl policyServiceImpl;

    private Policy activePolicy;
    private Policy cancelledPolicy;
    private PolicyRequest policyRequest;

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

        policyRequest = PolicyRequest.builder()
                .policyNumber("POL-1001")
                .customerId(1L)
                .productType(ProductType.AUTO)
                .effectiveDate(LocalDate.of(2026, 1, 1))
                .expiryDate(LocalDate.of(2027, 1, 1))
                .status(PolicyStatus.ACTIVE)
                .build();
    }

    @AfterEach
    void tearDown() {
        activePolicy = null;
        cancelledPolicy = null;
        policyRequest = null;
    }

    // ── CREATE ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Should create policy successfully")
    void test_createPolicy_positive() {
        when(mockPolicyRepository.existsByPolicyNumber("POL-1001")).thenReturn(false);
        when(mockModelMapper.map(any(), eq(Policy.class))).thenReturn(activePolicy);
        when(mockPolicyRepository.save(any())).thenReturn(activePolicy);
        when(mockModelMapper.map(any(), eq(PolicyResponse.class))).thenReturn(new PolicyResponse());

        PolicyResponse response = policyServiceImpl.createPolicy(policyRequest);

        assertNotNull(response);
        verify(mockPolicyRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when policy number already exists")
    void test_createPolicy_duplicatePolicyNumber() {
        when(mockPolicyRepository.existsByPolicyNumber("POL-1001")).thenReturn(true);

        try {
            policyServiceImpl.createPolicy(policyRequest);
            assertTrue(false); // should not reach here
        } catch (DuplicateResourceException e) {
            assertTrue(true);
            assertTrue(e.getMessage().contains("POL-1001"));
        }

        verify(mockPolicyRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when effective date is after expiry date")
    void test_createPolicy_invalidDates() {
        policyRequest.setEffectiveDate(LocalDate.of(2027, 6, 1));
        policyRequest.setExpiryDate(LocalDate.of(2026, 1, 1));

        when(mockPolicyRepository.existsByPolicyNumber("POL-1001")).thenReturn(false);

        try {
            policyServiceImpl.createPolicy(policyRequest);
            assertTrue(false);
        } catch (IllegalArgumentException e) {
            assertTrue(true);
            assertTrue(e.getMessage().contains("Effective date must be before expiry date"));
        }
    }

    // ── READ ─────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Should get policy by ID successfully")
    void test_getPolicyById_positive() {
        when(mockPolicyRepository.findById(1L)).thenReturn(Optional.of(activePolicy));
        when(mockModelMapper.map(any(), eq(PolicyResponse.class))).thenReturn(new PolicyResponse());

        PolicyResponse response = policyServiceImpl.getPolicyById(1L);

        assertNotNull(response);
        verify(mockPolicyRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when policy ID does not exist")
    void test_getPolicyById_negative() {
        when(mockPolicyRepository.findById(99L)).thenReturn(Optional.empty());

        try {
            policyServiceImpl.getPolicyById(99L);
            assertTrue(false);
        } catch (ResourceNotFoundException e) {
            assertTrue(true);
            assertTrue(e.getMessage().contains("99"));
        }
    }

    @Test
    @DisplayName("Should get policy by policy number successfully")
    void test_getPolicyByPolicyNumber_positive() {
        when(mockPolicyRepository.findByPolicyNumber("POL-1001"))
                .thenReturn(Optional.of(activePolicy));
        when(mockModelMapper.map(any(), eq(PolicyResponse.class))).thenReturn(new PolicyResponse());

        PolicyResponse response = policyServiceImpl.getPolicyByPolicyNumber("POL-1001");

        assertNotNull(response);
        verify(mockPolicyRepository, times(1)).findByPolicyNumber("POL-1001");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when policy number does not exist")
    void test_getPolicyByPolicyNumber_negative() {
        when(mockPolicyRepository.findByPolicyNumber("POL-9999"))
                .thenReturn(Optional.empty());

        try {
            policyServiceImpl.getPolicyByPolicyNumber("POL-9999");
            assertTrue(false);
        } catch (ResourceNotFoundException e) {
            assertTrue(true);
            assertTrue(e.getMessage().contains("POL-9999"));
        }
    }

    @Test
    @DisplayName("Should return all policies")
    void test_getAllPolicies_positive() {
        List<Policy> policies = Arrays.asList(activePolicy, cancelledPolicy);
        when(mockPolicyRepository.findAll()).thenReturn(policies);
        when(mockModelMapper.map(any(), eq(PolicyResponse.class))).thenReturn(new PolicyResponse());

        List<PolicyResponse> responses = policyServiceImpl.getAllPolicies();

        assertNotNull(responses);
        assertTrue(responses.size() > 0);
        assertEquals(2, responses.size());
        verify(mockPolicyRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return policies by customer ID")
    void test_getPoliciesByCustomerId_positive() {
        when(mockPolicyRepository.findByCustomerId(1L)).thenReturn(List.of(activePolicy));
        when(mockModelMapper.map(any(), eq(PolicyResponse.class))).thenReturn(new PolicyResponse());

        List<PolicyResponse> responses = policyServiceImpl.getPoliciesByCustomerId(1L);

        assertNotNull(responses);
        assertEquals(1, responses.size());
        verify(mockPolicyRepository, times(1)).findByCustomerId(1L);
    }

    @Test
    @DisplayName("Should return policies by status")
    void test_getPoliciesByStatus_positive() {
        when(mockPolicyRepository.findByStatus(PolicyStatus.ACTIVE))
                .thenReturn(List.of(activePolicy));
        when(mockModelMapper.map(any(), eq(PolicyResponse.class))).thenReturn(new PolicyResponse());

        List<PolicyResponse> responses = policyServiceImpl.getPoliciesByStatus(PolicyStatus.ACTIVE);

        assertNotNull(responses);
        assertEquals(1, responses.size());
        verify(mockPolicyRepository, times(1)).findByStatus(PolicyStatus.ACTIVE);
    }

    @Test
    @DisplayName("Should return policies by product type")
    void test_getPoliciesByProductType_positive() {
        when(mockPolicyRepository.findByProductType(ProductType.AUTO))
                .thenReturn(List.of(activePolicy));
        when(mockModelMapper.map(any(), eq(PolicyResponse.class))).thenReturn(new PolicyResponse());

        List<PolicyResponse> responses = policyServiceImpl.getPoliciesByProductType(ProductType.AUTO);

        assertNotNull(responses);
        assertEquals(1, responses.size());
        verify(mockPolicyRepository, times(1)).findByProductType(ProductType.AUTO);
    }

    // ── UPDATE ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Should update policy successfully when policy number is unchanged")
    void test_updatePolicy_positive_sameNumber() {
        when(mockPolicyRepository.findById(1L)).thenReturn(Optional.of(activePolicy));
        doNothing().when(mockModelMapper).map(any(),any(Policy.class));
        when(mockPolicyRepository.save(any())).thenReturn(activePolicy);
        when(mockModelMapper.map(any(), eq(PolicyResponse.class))).thenReturn(new PolicyResponse());

        PolicyResponse response = policyServiceImpl.updatePolicy(1L, policyRequest);

        assertNotNull(response);
        verify(mockPolicyRepository, times(1)).save(any());
        verify(mockPolicyRepository, never()).existsByPolicyNumber(any());
    }

    @Test
    @DisplayName("Should update policy successfully when policy number changes to unique one")
    void test_updatePolicy_positive_newNumber() {
        PolicyRequest changedRequest = PolicyRequest.builder()
                .policyNumber("POL-9999")
                .customerId(1L)
                .productType(ProductType.AUTO)
                .effectiveDate(LocalDate.of(2026, 1, 1))
                .expiryDate(LocalDate.of(2027, 1, 1))
                .status(PolicyStatus.ACTIVE)
                .build();

        when(mockPolicyRepository.findById(1L)).thenReturn(Optional.of(activePolicy));
        when(mockPolicyRepository.existsByPolicyNumber("POL-9999")).thenReturn(false);
        doNothing().when(mockModelMapper).map(any(),any(Policy.class));
        when(mockPolicyRepository.save(any())).thenReturn(activePolicy);
        when(mockModelMapper.map(any(), eq(PolicyResponse.class))).thenReturn(new PolicyResponse());

        PolicyResponse response = policyServiceImpl.updatePolicy(1L, changedRequest);

        assertNotNull(response);
        verify(mockPolicyRepository, times(1)).existsByPolicyNumber("POL-9999");
        verify(mockPolicyRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when updating to already taken number")
    void test_updatePolicy_duplicateNumber() {
        PolicyRequest changedRequest = PolicyRequest.builder()
                .policyNumber("POL-9999")
                .customerId(1L)
                .productType(ProductType.AUTO)
                .effectiveDate(LocalDate.of(2026, 1, 1))
                .expiryDate(LocalDate.of(2027, 1, 1))
                .status(PolicyStatus.ACTIVE)
                .build();

        when(mockPolicyRepository.findById(1L)).thenReturn(Optional.of(activePolicy));
        when(mockPolicyRepository.existsByPolicyNumber("POL-9999")).thenReturn(true);

        try {
            policyServiceImpl.updatePolicy(1L, changedRequest);
            assertTrue(false);
        } catch (DuplicateResourceException e) {
            assertTrue(true);
            assertTrue(e.getMessage().contains("POL-9999"));
        }

        verify(mockPolicyRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating non-existent policy")
    void test_updatePolicy_notFound() {
        when(mockPolicyRepository.findById(99L)).thenReturn(Optional.empty());

        try {
            policyServiceImpl.updatePolicy(99L, policyRequest);
            assertTrue(false);
        } catch (ResourceNotFoundException e) {
            assertTrue(true);
            assertTrue(e.getMessage().contains("99"));
        }
    }

    // ── STATUS UPDATE ────────────────────────────────────────────────────────

    @Test
    @DisplayName("Should update policy status successfully")
    void test_updatePolicyStatus_positive() {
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

    // ── DELETE ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Should delete policy successfully")
    void test_deletePolicy_positive() {
        when(mockPolicyRepository.findById(1L)).thenReturn(Optional.of(activePolicy));
        doNothing().when(mockPolicyRepository).delete(activePolicy);

        policyServiceImpl.deletePolicy(1L);

        verify(mockPolicyRepository, times(1)).delete(activePolicy);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting non-existent policy")
    void test_deletePolicy_negative() {
        when(mockPolicyRepository.findById(99L)).thenReturn(Optional.empty());

        try {
            policyServiceImpl.deletePolicy(99L);
            assertTrue(false);
        } catch (ResourceNotFoundException e) {
            assertTrue(true);
            assertTrue(e.getMessage().contains("99"));
        }
    }
}