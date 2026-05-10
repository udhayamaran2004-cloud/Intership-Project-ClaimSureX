package com.claimsurex.claimassessment.client.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class FnolClaimResponse {
    private Long claimId;
    private Long policyId;
    private Long reportedByUserId;
    private LocalDate lossDate;
    private String lossType;
    private String lossDescription;
    private LocalDate reportedDate;
    private String status;
}

