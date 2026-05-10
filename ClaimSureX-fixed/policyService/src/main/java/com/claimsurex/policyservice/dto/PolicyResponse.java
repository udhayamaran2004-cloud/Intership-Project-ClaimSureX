package com.claimsurex.policyservice.dto;


import com.claimsurex.policyservice.enums.PolicyStatus;
import com.claimsurex.policyservice.enums.ProductType;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicyResponse {

    private Long policyId;
    private String policyNumber;
    private Long customerId;
    private ProductType productType;
    private LocalDate effectiveDate;
    private LocalDate expiryDate;
    private PolicyStatus status;

    // Includes a summary list of coverages attached to this policy
    private List<CoverageResponse> coverages;
}