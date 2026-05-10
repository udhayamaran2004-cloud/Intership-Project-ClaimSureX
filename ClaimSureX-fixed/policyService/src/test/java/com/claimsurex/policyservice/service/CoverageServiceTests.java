package com.claimsurex.policyservice.service;


import com.claimsurex.policyservice.dto.CoverageRequest;
import com.claimsurex.policyservice.dto.CoverageResponse;
import com.claimsurex.policyservice.entities.Coverage;
import com.claimsurex.policyservice.entities.Policy;
import com.claimsurex.policyservice.enums.PolicyStatus;
import com.claimsurex.policyservice.enums.ProductType;
import com.claimsurex.policyservice.exception.ResourceNotFoundException;
import com.claimsurex.policyservice.repository.CoverageRepository;
import com.claimsurex.policyservice.repository.PolicyRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CoverageService Tests")
class CoverageServiceTests {

    @Mock
    private CoverageRepository mockCoverageRepository;

    @Mock
    private PolicyRepository mockPolicyRepository;

    @Mock
    private ModelMapper mockModelMapper;

    @InjectMocks
    private CoverageServiceImpl coverageServiceImpl;

    private Policy samplePolicy;
    private Coverage sampleCoverage;
    private CoverageRequest sampleRequest;

    @BeforeEach
    void setUp() {
        samplePolicy = Policy.builder()
                .policyId(1L)
                .policyNumber("POL-1001")
                .customerId(1L)
                .productType(ProductType.AUTO)
                .effectiveDate(LocalDate.of(2026, 1, 1))
                .expiryDate(LocalDate.of(2027, 1, 1))
                .status(PolicyStatus.ACTIVE)
                .build();

        sampleCoverage = Coverage.builder()
                .coverageId(1L)
                .policy(samplePolicy)
                .coverageType("Collision")
                .limitAmount(new BigDecimal("50000.00"))
                .deductible(new BigDecimal("500.00"))
                .exclusionsJson("[\"flood\"]")
                .build();

        sampleRequest = CoverageRequest.builder()
                .policyId(1L)
                .coverageType("Collision")
                .limitAmount(new BigDecimal("50000.00"))
                .deductible(new BigDecimal("500.00"))
                .exclusionsJson("[\"flood\"]")
                .build();
    }

    @AfterEach
    void tearDown() {
        samplePolicy = null;
        sampleCoverage = null;
        sampleRequest = null;
    }

    // ── CREATE ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Should create coverage successfully")
    void test_createCoverage_positive() {
        when(mockPolicyRepository.findById(1L)).thenReturn(Optional.of(samplePolicy));
        when(mockModelMapper.map(any(), eq(Coverage.class))).thenReturn(sampleCoverage);
        when(mockCoverageRepository.save(any())).thenReturn(sampleCoverage);
        when(mockModelMapper.map(any(), eq(CoverageResponse.class))).thenReturn(new CoverageResponse());

        CoverageResponse response = coverageServiceImpl.createCoverage(sampleRequest);

        assertNotNull(response);
        verify(mockCoverageRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when policy not found on create")
    void test_createCoverage_policyNotFound() {
        when(mockPolicyRepository.findById(1L)).thenReturn(Optional.empty());

        try {
            coverageServiceImpl.createCoverage(sampleRequest);
            assertTrue(false);
        } catch (ResourceNotFoundException e) {
            assertTrue(true);
            assertTrue(e.getMessage().contains("Policy"));
        }

        verify(mockCoverageRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when deductible exceeds limit amount")
    void test_createCoverage_deductibleExceedsLimit() {
        sampleRequest.setDeductible(new BigDecimal("60000.00"));
        when(mockPolicyRepository.findById(1L)).thenReturn(Optional.of(samplePolicy));

        try {
            coverageServiceImpl.createCoverage(sampleRequest);
            assertTrue(false);
        } catch (IllegalArgumentException e) {
            assertTrue(true);
            assertTrue(e.getMessage().contains("Deductible cannot be greater than the limit amount"));
        }

        verify(mockCoverageRepository, never()).save(any());
    }

    // ── READ ─────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Should get coverage by ID successfully")
    void test_getCoverageById_positive() {
        when(mockCoverageRepository.findById(1L)).thenReturn(Optional.of(sampleCoverage));
        when(mockModelMapper.map(any(), eq(CoverageResponse.class))).thenReturn(new CoverageResponse());

        CoverageResponse response = coverageServiceImpl.getCoverageById(1L);

        assertNotNull(response);
        verify(mockCoverageRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException for unknown coverage ID")
    void test_getCoverageById_negative() {
        when(mockCoverageRepository.findById(99L)).thenReturn(Optional.empty());

        try {
            coverageServiceImpl.getCoverageById(99L);
            assertTrue(false);
        } catch (ResourceNotFoundException e) {
            assertTrue(true);
            assertTrue(e.getMessage().contains("99"));
        }
    }

    @Test
    @DisplayName("Should return all coverages")
    void test_getAllCoverages_positive() {
        List<Coverage> coverages = Arrays.asList(sampleCoverage);
        when(mockCoverageRepository.findAll()).thenReturn(coverages);
        when(mockModelMapper.map(any(), eq(CoverageResponse.class))).thenReturn(new CoverageResponse());

        List<CoverageResponse> responses = coverageServiceImpl.getAllCoverages();

        assertNotNull(responses);
        assertTrue(responses.size() > 0);
        assertEquals(1, responses.size());
        verify(mockCoverageRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return coverages by policy ID successfully")
    void test_getCoveragesByPolicyId_positive() {
        when(mockPolicyRepository.existsById(1L)).thenReturn(true);
        when(mockCoverageRepository.findByPolicy_PolicyId(1L))
                .thenReturn(List.of(sampleCoverage));
        when(mockModelMapper.map(any(), eq(CoverageResponse.class))).thenReturn(new CoverageResponse());

        List<CoverageResponse> responses = coverageServiceImpl.getCoveragesByPolicyId(1L);

        assertNotNull(responses);
        assertEquals(1, responses.size());
        verify(mockCoverageRepository, times(1)).findByPolicy_PolicyId(1L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when policy not found on getCoveragesByPolicyId")
    void test_getCoveragesByPolicyId_policyNotFound() {
        when(mockPolicyRepository.existsById(99L)).thenReturn(false);

        try {
            coverageServiceImpl.getCoveragesByPolicyId(99L);
            assertTrue(false);
        } catch (ResourceNotFoundException e) {
            assertTrue(true);
            assertTrue(e.getMessage().contains("99"));
        }
    }

    // ── UPDATE ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Should update coverage successfully")
    void test_updateCoverage_positive() {
        when(mockCoverageRepository.findById(1L)).thenReturn(Optional.of(sampleCoverage));
        when(mockPolicyRepository.findById(1L)).thenReturn(Optional.of(samplePolicy));
        doNothing().when(mockModelMapper).map(any(), any(Coverage.class));
        when(mockCoverageRepository.save(any())).thenReturn(sampleCoverage);
        when(mockModelMapper.map(any(), eq(CoverageResponse.class))).thenReturn(new CoverageResponse());

        CoverageResponse response = coverageServiceImpl.updateCoverage(1L, sampleRequest);

        assertNotNull(response);
        verify(mockCoverageRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when coverage not found on update")
    void test_updateCoverage_notFound() {
        when(mockCoverageRepository.findById(99L)).thenReturn(Optional.empty());

        try {
            coverageServiceImpl.updateCoverage(99L, sampleRequest);
            assertTrue(false);
        } catch (ResourceNotFoundException e) {
            assertTrue(true);
            assertTrue(e.getMessage().contains("99"));
        }
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when deductible exceeds limit on update")
    void test_updateCoverage_deductibleExceedsLimit() {
        sampleRequest.setDeductible(new BigDecimal("60000.00"));

        when(mockCoverageRepository.findById(1L)).thenReturn(Optional.of(sampleCoverage));
        when(mockPolicyRepository.findById(1L)).thenReturn(Optional.of(samplePolicy));

        try {
            coverageServiceImpl.updateCoverage(1L, sampleRequest);
            assertTrue(false);
        } catch (IllegalArgumentException e) {
            assertTrue(true);
            assertTrue(e.getMessage().contains("Deductible cannot be greater than the limit amount"));
        }

        verify(mockCoverageRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when policy not found on update")
    void test_updateCoverage_policyNotFound() {
        when(mockCoverageRepository.findById(1L)).thenReturn(Optional.of(sampleCoverage));
        when(mockPolicyRepository.findById(1L)).thenReturn(Optional.empty());

        try {
            coverageServiceImpl.updateCoverage(1L, sampleRequest);
            assertTrue(false);
        } catch (ResourceNotFoundException e) {
            assertTrue(true);
            assertTrue(e.getMessage().contains("Policy"));
        }
    }

    // ── DELETE ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Should delete coverage successfully")
    void test_deleteCoverage_positive() {
        when(mockCoverageRepository.findById(1L)).thenReturn(Optional.of(sampleCoverage));
        doNothing().when(mockCoverageRepository).delete(sampleCoverage);

        coverageServiceImpl.deleteCoverage(1L);

        verify(mockCoverageRepository, times(1)).delete(sampleCoverage);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting non-existent coverage")
    void test_deleteCoverage_negative() {
        when(mockCoverageRepository.findById(99L)).thenReturn(Optional.empty());

        try {
            coverageServiceImpl.deleteCoverage(99L);
            assertTrue(false);
        } catch (ResourceNotFoundException e) {
            assertTrue(true);
            assertTrue(e.getMessage().contains("99"));
        }
    }
}