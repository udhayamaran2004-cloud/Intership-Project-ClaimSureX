package com.claimsurex.claimassessment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO for creating/updating fraud checks
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FraudCheckRequestDTO {

    private Long claimId;
    private String ruleTriggered;
    private String severity;
    private LocalDate flaggedDate;
    private String status;
}

