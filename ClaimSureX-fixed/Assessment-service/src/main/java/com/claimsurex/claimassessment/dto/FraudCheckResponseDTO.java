package com.claimsurex.claimassessment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO for fraud check responses
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FraudCheckResponseDTO {

    private Long fraudId;
    private Long claimId;
    private String ruleTriggered;
    private String severity;
    private LocalDate flaggedDate;
    private String status;
}

