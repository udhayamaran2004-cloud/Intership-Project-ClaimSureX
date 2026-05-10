package com.claimsurex.policyservice.repository;



import com.claimsurex.policyservice.entities.Policy;
import com.claimsurex.policyservice.enums.PolicyStatus;
import com.claimsurex.policyservice.enums.ProductType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("PolicyRepository Tests")
class PolicyRepositoryTests {

    @Autowired
    private PolicyRepository policyRepository;

    private Policy samplePolicy;

    @BeforeEach
    void setUp() {
        policyRepository.deleteAll();

        samplePolicy = Policy.builder()
                .policyNumber("POL-1001")
                .customerId(1L)
                .productType(ProductType.AUTO)
                .effectiveDate(LocalDate.of(2026, 1, 1))
                .expiryDate(LocalDate.of(2027, 1, 1))
                .status(PolicyStatus.ACTIVE)
                .build();

        policyRepository.save(samplePolicy);
    }

    @Test
    @DisplayName("Should save and find policy by ID")
    void shouldSaveAndFindById() {
        Optional<Policy> found = policyRepository.findById(samplePolicy.getPolicyId());
        assertThat(found).isPresent();
        assertThat(found.get().getPolicyNumber()).isEqualTo("POL-1001");
    }

    @Test
    @DisplayName("Should find policy by policy number")
    void shouldFindByPolicyNumber() {
        Optional<Policy> found = policyRepository.findByPolicyNumber("POL-1001");
        assertThat(found).isPresent();
        assertThat(found.get().getCustomerId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should return empty when policy number does not exist")
    void shouldReturnEmptyForUnknownPolicyNumber() {
        Optional<Policy> found = policyRepository.findByPolicyNumber("POL-9999");
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("Should return true when policy number exists")
    void shouldReturnTrueForExistingPolicyNumber() {
        boolean exists = policyRepository.existsByPolicyNumber("POL-1001");
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Should return false when policy number does not exist")
    void shouldReturnFalseForNonExistingPolicyNumber() {
        boolean exists = policyRepository.existsByPolicyNumber("POL-9999");
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("Should find policies by customer ID")
    void shouldFindByCustomerId() {
        List<Policy> policies = policyRepository.findByCustomerId(1L);
        assertThat(policies).hasSize(1);
        assertThat(policies.get(0).getPolicyNumber()).isEqualTo("POL-1001");
    }

    @Test
    @DisplayName("Should find policies by status")
    void shouldFindByStatus() {
        List<Policy> active = policyRepository.findByStatus(PolicyStatus.ACTIVE);
        assertThat(active).hasSize(1);

        List<Policy> expired = policyRepository.findByStatus(PolicyStatus.EXPIRED);
        assertThat(expired).isEmpty();
    }

    @Test
    @DisplayName("Should find policies by product type")
    void shouldFindByProductType() {
        List<Policy> autoPolicies = policyRepository.findByProductType(ProductType.AUTO);
        assertThat(autoPolicies).hasSize(1);

        List<Policy> homePolicies = policyRepository.findByProductType(ProductType.HOME);
        assertThat(homePolicies).isEmpty();
    }

    @Test
    @DisplayName("Should find policies expiring before a given date")
    void shouldFindByExpiryDateBefore() {
        List<Policy> expiring = policyRepository.findByExpiryDateBefore(LocalDate.of(2028, 1, 1));
        assertThat(expiring).hasSize(1);

        List<Policy> notExpiring = policyRepository.findByExpiryDateBefore(LocalDate.of(2026, 6, 1));
        assertThat(notExpiring).isEmpty();
    }

    @Test
    @DisplayName("Should find policies by customer ID and status")
    void shouldFindByCustomerIdAndStatus() {
        List<Policy> results = policyRepository.findByCustomerIdAndStatus(1L, PolicyStatus.ACTIVE);
        assertThat(results).hasSize(1);

        List<Policy> empty = policyRepository.findByCustomerIdAndStatus(1L, PolicyStatus.CANCELLED);
        assertThat(empty).isEmpty();
    }

    @Test
    @DisplayName("Should delete policy by ID")
    void shouldDeletePolicy() {
        policyRepository.delete(samplePolicy);
        Optional<Policy> found = policyRepository.findById(samplePolicy.getPolicyId());
        assertThat(found).isEmpty();
    }
}
