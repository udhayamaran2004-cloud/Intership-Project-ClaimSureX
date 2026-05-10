package com.claimsurex.fnolservice1.client.dto;

import lombok.Data;

@Data
public class PolicySummaryResponse {
    private Long policyId;
    private String policyNumber;
    private String status;
}

