package com.claimsurex.fraudchecks.dto;

import com.claimsurex.fraudchecks.enums.FraudSeverity;
import com.claimsurex.fraudchecks.enums.FraudStatus;
import lombok.Data;

import java.time.LocalDate;

@Data
public class FraudCheckResponse {

    private Long fraudId;
    private Long claimId;
    private String ruleTriggered;
    private FraudSeverity severity;
    private LocalDate flaggedDate;
    private FraudStatus status;
}