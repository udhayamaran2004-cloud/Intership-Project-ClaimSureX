package com.claimsurex.fraudchecks.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class PolicySummaryDTO {
    private Long policyId;
    private String policyNumber;
    private Long customerId;
    private String productType;
    private LocalDate effectiveDate;
    private LocalDate expiryDate;
    private String status;
}

