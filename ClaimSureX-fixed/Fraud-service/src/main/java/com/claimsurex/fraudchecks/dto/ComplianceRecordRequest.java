package com.claimsurex.fraudchecks.dto;

import com.claimsurex.fraudchecks.enums.CheckType;
import com.claimsurex.fraudchecks.enums.ComplianceResult;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ComplianceRecordRequest {

    @NotNull(message = "Claim ID is required")
    private Long claimId;

    @NotNull(message = "Check type is required")
    private CheckType checkType;

    @NotNull(message = "Result is required")
    private ComplianceResult result;

    @NotNull(message = "Checked date is required")
    @PastOrPresent(
            message = "Checked date cannot be"
                    + " in the future")
    private LocalDate checkedDate;

    @Size(
            min = 10,
            max = 1000,
            message = "Notes must be between"
                    + " 10 and 1000 characters")
    private String notes;

    public Long getClaimId() {
        return claimId;
    }

    public void setClaimId(Long claimId) {
        this.claimId = claimId;
    }

    public CheckType getCheckType() {
        return checkType;
    }

    public void setCheckType(CheckType checkType) {
        this.checkType = checkType;
    }

    public ComplianceResult getResult() {
        return result;
    }

    public void setResult(ComplianceResult result) {
        this.result = result;
    }

    public LocalDate getCheckedDate() {
        return checkedDate;
    }

    public void setCheckedDate(LocalDate checkedDate) {
        this.checkedDate = checkedDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}