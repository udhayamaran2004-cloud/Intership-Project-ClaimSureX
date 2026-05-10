package com.claimsurex.settlementpaymentservice.client.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdjudicationResponse {

    private Long adjudicationId;
    private Long claimId;
    private String decision; // "Approve", "Reject", "Partial"
    private LocalDate decisionDate;
    private Long approverId;
    private String reason;
}

