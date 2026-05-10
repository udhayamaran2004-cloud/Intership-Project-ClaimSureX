package com.claimsurex.fraudchecks.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO for receiving claim details from FNOL Service
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClaimResponseDTO {

    private Long claimId;
    private Long policyId;
    private Long reportedByUserId;
    private LocalDate lossDate;
    private String lossType;
    private String lossDescription;
    private LocalDate reportedDate;
    private String status;
}

