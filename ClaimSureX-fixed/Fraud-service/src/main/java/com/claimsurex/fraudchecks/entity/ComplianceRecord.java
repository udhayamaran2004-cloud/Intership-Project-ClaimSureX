package com.claimsurex.fraudchecks.entity;

import com.claimsurex.fraudchecks.enums.CheckType;
import com.claimsurex.fraudchecks.enums.ComplianceResult;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "compliance_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComplianceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long complianceId;

    // claimId references a claim in claim-intake-service
    // We store just the ID here
    // no foreign key across microservices
    @Column(nullable = false)
    private Long claimId;

    // Type of compliance check performed
    // REGULATORY, KYC or AML
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private CheckType checkType;

    // Result of compliance check
    // PASS or FAIL
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ComplianceResult result;

    // Date when compliance check was performed
    @Column(nullable = false)
    private LocalDate checkedDate;

    // Additional notes about the compliance check
    @Column(length = 1000)
    private String notes;


    public Long getComplianceId() {
        return complianceId;
    }

    public void setComplianceId(Long complianceId) {
        this.complianceId = complianceId;
    }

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
