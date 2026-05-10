package com.claimsurex.fraudchecks.dto;

import com.claimsurex.fraudchecks.enums.FraudSeverity;
import com.claimsurex.fraudchecks.enums.FraudStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class FraudCheckRequest {

    @NotNull(message = "Claim ID is required")
    private Long claimId;

    @NotBlank(message = "Rule triggered is required")
    @Size(
            min = 10,
            max = 500,
            message = "Rule triggered must be"
                    + " between 10 and 500 characters")
    private String ruleTriggered;

    @NotNull(message = "Severity is required")
    private FraudSeverity severity;

    @NotNull(message = "Flagged date is required")
    @PastOrPresent(
            message = "Flagged date cannot be"
                    + " in the future")
    private LocalDate flaggedDate;

    @NotNull(message = "Status is required")
    private FraudStatus status;
}