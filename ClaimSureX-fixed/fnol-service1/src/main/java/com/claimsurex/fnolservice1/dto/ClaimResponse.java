package com.claimsurex.fnolservice1.dto;

import com.claimsurex.fnolservice1.entity.Claim.ClaimStatus;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ClaimResponse {

    private Long claimId;

    private Long policyId;

    private Long reportedByUserId;

    private LocalDate lossDate;

    private String lossType;

    private String lossDescription;

    private LocalDateTime reportedDate;

    private ClaimStatus status;
}