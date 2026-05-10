package com.claimsurex.policyservice.service;

import com.claimsurex.policyservice.dto.*;
import com.claimsurex.policyservice.enums.PolicyStatus;
import com.claimsurex.policyservice.enums.ProductType;

import java.util.List;

public interface PolicyService {

    PolicyResponse createPolicy(PolicyRequest request);

    PolicyResponse getPolicyById(Long policyId);

    PolicyResponse getPolicyByPolicyNumber(String policyNumber);

    List<PolicyResponse> getAllPolicies();

    List<PolicyResponse> getPoliciesByCustomerId(Long customerId);

    List<PolicyResponse> getPoliciesByStatus(PolicyStatus status);

    List<PolicyResponse> getPoliciesByProductType(ProductType productType);

    PolicyResponse updatePolicy(Long policyId, PolicyRequest request);

    PolicyResponse updatePolicyStatus(Long policyId, PolicyStatusUpdateRequest request);

    void deletePolicy(Long policyId);
}
