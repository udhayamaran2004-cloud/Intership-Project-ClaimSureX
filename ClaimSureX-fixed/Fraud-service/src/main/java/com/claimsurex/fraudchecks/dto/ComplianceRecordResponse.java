package com.claimsurex.fraudchecks.dto;

import com.claimsurex.fraudchecks.enums.CheckType;
import com.claimsurex.fraudchecks.enums.ComplianceResult;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ComplianceRecordResponse {

    private Long complianceId;
    private Long claimId;
    private CheckType checkType;
    private ComplianceResult result;
    private LocalDate checkedDate;
    private String notes;
}