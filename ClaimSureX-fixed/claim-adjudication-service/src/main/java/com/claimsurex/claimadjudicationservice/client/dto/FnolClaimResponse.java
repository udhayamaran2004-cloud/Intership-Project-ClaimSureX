package com.claimsurex.claimadjudicationservice.client.dto;

import lombok.Data;

@Data
public class FnolClaimResponse {
    private Long claimId;
    private Long policyId;
    private String status;
}

