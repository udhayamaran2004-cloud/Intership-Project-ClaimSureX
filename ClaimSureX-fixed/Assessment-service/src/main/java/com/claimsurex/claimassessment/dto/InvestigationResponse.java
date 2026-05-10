package com.claimsurex.claimassessment.dto;

import com.claimsurex.claimassessment.enums.InvestigationStatus;
import lombok.Data;

import java.time.LocalDate;

@Data
public class InvestigationResponse {

    private Long investigationId;
    private Long claimId;
    private Long investigatorId;
    private LocalDate investigationDate;
    private String findings;
    private Integer riskScore;
    private InvestigationStatus status;
}