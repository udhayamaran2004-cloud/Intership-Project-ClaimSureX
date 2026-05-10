package com.claimsurex.claimadjudicationservice.dto;

import com.claimsurex.claimadjudicationservice.enums.Decision;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdjudicationResponseDTO {
    private Long adjudicationId;
    private Long claimId;
    private Decision decision;
    private LocalDate decisionDate;
    private Long approverId;
    private String reason;
}