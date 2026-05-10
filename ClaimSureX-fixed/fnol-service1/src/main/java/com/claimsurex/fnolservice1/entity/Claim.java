package com.claimsurex.fnolservice1.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "claims")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long claimId;

    private Long policyId;

    private Long reportedByUserId;

    private LocalDate lossDate;

    private String lossType;

    private String lossDescription;

    private LocalDateTime reportedDate;

    @Enumerated(EnumType.STRING)
    private ClaimStatus status;

    public enum ClaimStatus {
        FILED, UNDER_REVIEW, APPROVED, REJECTED, SETTLED
    }

    @PrePersist
    protected void onCreate() {
        this.reportedDate = LocalDateTime.now();
        if (this.status == null) {
            this.status = ClaimStatus.FILED;
        }
    }
}