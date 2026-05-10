package com.claimsurex.claimadjudicationservice.dto;

import com.claimsurex.claimadjudicationservice.enums.Decision;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdjudicationRequestDTO {

    @NotNull(message = "{com.claimsurex.claimadjudication.claimid.blank}")
    private Long claimId;

    @NotNull(message = "{com.claimsurex.claimadjudication.decision.blank}")
    private Decision decision;

    @NotNull(message = "{com.claimsurex.claimadjudication.decisiondate.blank}")
    @PastOrPresent(message="{com.claimsurex.claimadjudication.decisiondate.error}")
    private LocalDate decisionDate;

    @NotNull(message = "{com.claimsurex.claimadjudication.approve.blank}")
    private Long approverId;

    @NotBlank(message = "{com.claimsurex.claimadjudication.reason.blank}")
    private String reason;
}