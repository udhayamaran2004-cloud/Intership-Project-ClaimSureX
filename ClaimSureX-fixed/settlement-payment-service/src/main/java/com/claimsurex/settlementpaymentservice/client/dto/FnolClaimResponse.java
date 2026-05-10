package com.claimsurex.settlementpaymentservice.client.dto;

import lombok.Data;

@Data
public class FnolClaimResponse {
    private Long claimId;
    private Long policyId;
    private Long reportedByUserId;
    private String status;
}

