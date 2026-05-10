package com.claimsurex.fraudchecks.entity;

import com.claimsurex.fraudchecks.enums.FraudSeverity;
import com.claimsurex.fraudchecks.enums.FraudStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "fraud_checks")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FraudCheck {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long fraudId;

    // claimId references a claim in claim-intake-service
    // We store just the ID here
    // no foreign key across microservices
    @Column(nullable = false)
    private Long claimId;

    // The fraud rule that was triggered
    // Example: "Multiple claims same period"
    //          "High value claim no police report"
    @Column(nullable = false, length = 500)
    private String ruleTriggered;

    // How severe is this fraud flag
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private FraudSeverity severity;

    // Date when this fraud flag was raised
    @Column(nullable = false)
    private LocalDate flaggedDate;

    // Current status of this fraud check
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private FraudStatus status;


    public Long getFraudId() {
        return fraudId;
    }

    public void setFraudId(Long fraudId) {
        this.fraudId = fraudId;
    }

    public Long getClaimId() {
        return claimId;
    }

    public void setClaimId(Long claimId) {
        this.claimId = claimId;
    }

    public String getRuleTriggered() {
        return ruleTriggered;
    }

    public void setRuleTriggered(String ruleTriggered) {
        this.ruleTriggered = ruleTriggered;
    }

    public FraudSeverity getSeverity() {
        return severity;
    }

    public void setSeverity(FraudSeverity severity) {
        this.severity = severity;
    }

    public LocalDate getFlaggedDate() {
        return flaggedDate;
    }

    public void setFlaggedDate(LocalDate flaggedDate) {
        this.flaggedDate = flaggedDate;
    }

    public FraudStatus getStatus() {
        return status;
    }

    public void setStatus(FraudStatus status) {
        this.status = status;
    }
}