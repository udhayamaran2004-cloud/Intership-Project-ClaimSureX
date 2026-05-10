package com.claimsurex.policyservice.repository;

import com.claimsurex.policyservice.entities.Policy;
import com.claimsurex.policyservice.enums.PolicyStatus;
import com.claimsurex.policyservice.enums.ProductType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PolicyRepository extends JpaRepository<Policy, Long> {
    // Check if a policy number already exists (used during creation to prevent duplicates)
    boolean existsByPolicyNumber(String policyNumber);

    // Find a policy by its unique policy number
    Optional<Policy> findByPolicyNumber(String policyNumber);

    // Get all policies belonging to a specific customer
    List<Policy> findByCustomerId(Long customerId);

    // Get all policies with a specific status (e.g. all ACTIVE policies)
    List<Policy> findByStatus(PolicyStatus status);

    // Get all policies of a specific product type (e.g. all AUTO policies)
    List<Policy> findByProductType(ProductType productType);

    // Get all policies expiring before a given date (useful for expiry alerts)
    List<Policy> findByExpiryDateBefore(LocalDate date);

    // Get all policies for a customer filtered by status
    List<Policy> findByCustomerIdAndStatus(Long customerId, PolicyStatus status);
}
