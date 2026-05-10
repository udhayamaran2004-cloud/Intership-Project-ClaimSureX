package com.claimsurex.policyservice.repository;



import com.claimsurex.policyservice.entities.Coverage;
import com.claimsurex.policyservice.entities.Policy;
import com.claimsurex.policyservice.enums.PolicyStatus;
import com.claimsurex.policyservice.enums.ProductType;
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

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("CoverageRepository Tests")
class CoverageRepositoryTests {

    @Autowired
    private CoverageRepository coverageRepository;

    @Autowired
    private PolicyRepository policyRepository;

    private Policy savedPolicy;
    private Coverage savedCoverage;

    @BeforeEach
    void setUp() {
        coverageRepository.deleteAll();
        policyRepository.deleteAll();

        savedPolicy = policyRepository.save(Policy.builder()
                .policyNumber("POL-2001")
                .customerId(2L)
                .productType(ProductType.HOME)
                .effectiveDate(LocalDate.of(2026, 1, 1))
                .expiryDate(LocalDate.of(2027, 1, 1))
                .status(PolicyStatus.ACTIVE)
                .build());

        savedCoverage = coverageRepository.save(Coverage.builder()
                .policy(savedPolicy)
                .coverageType("Fire")
                .limitAmount(new BigDecimal("100000.00"))
                .deductible(new BigDecimal("1000.00"))
                .exclusionsJson("[\"flood\"]")
                .build());
    }

    @Test
    @DisplayName("Should save and find coverage by ID")
    void shouldSaveAndFindById() {
        Optional<Coverage> found = coverageRepository.findById(savedCoverage.getCoverageId());
        assertThat(found).isPresent();
        assertThat(found.get().getCoverageType()).isEqualTo("Fire");
    }

    @Test
    @DisplayName("Should find coverages by policy ID")
    void shouldFindByPolicyId() {
        List<Coverage> coverages = coverageRepository.findByPolicy_PolicyId(savedPolicy.getPolicyId());
        assertThat(coverages).hasSize(1);
        assertThat(coverages.get(0).getCoverageType()).isEqualTo("Fire");
    }

    @Test
    @DisplayName("Should return empty list for unknown policy ID")
    void shouldReturnEmptyForUnknownPolicyId() {
        List<Coverage> coverages = coverageRepository.findByPolicy_PolicyId(9999L);
        assertThat(coverages).isEmpty();
    }

    @Test
    @DisplayName("Should return true when coverage exists for policy")
    void shouldReturnTrueWhenCoverageExistsForPolicy() {
        boolean exists = coverageRepository.existsByPolicy_PolicyId(savedPolicy.getPolicyId());
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Should return false when no coverage exists for policy")
    void shouldReturnFalseWhenNoCoverageForPolicy() {
        boolean exists = coverageRepository.existsByPolicy_PolicyId(9999L);
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("Should find coverages by coverage type")
    void shouldFindByCoverageType() {
        List<Coverage> results = coverageRepository.findByCoverageType("Fire");
        assertThat(results).hasSize(1);

        List<Coverage> empty = coverageRepository.findByCoverageType("Collision");
        assertThat(empty).isEmpty();
    }

    @Test
    @DisplayName("Should find coverages with limit amount greater than or equal to value")
    void shouldFindByLimitAmountGreaterThanEqual() {
        List<Coverage> results = coverageRepository
                .findByLimitAmountGreaterThanEqual(new BigDecimal("50000.00"));
        assertThat(results).hasSize(1);

        List<Coverage> empty = coverageRepository
                .findByLimitAmountGreaterThanEqual(new BigDecimal("200000.00"));
        assertThat(empty).isEmpty();
    }

    @Test
    @DisplayName("Should delete coverage by policy ID")
    void shouldDeleteByPolicyId() {
        coverageRepository.deleteByPolicy_PolicyId(savedPolicy.getPolicyId());
        List<Coverage> remaining = coverageRepository.findByPolicy_PolicyId(savedPolicy.getPolicyId());
        assertThat(remaining).isEmpty();
    }
}
