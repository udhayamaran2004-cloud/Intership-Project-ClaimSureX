package com.claimsurex.claimadjudicationservice.entity;

import com.claimsurex.claimadjudicationservice.enums.Decision;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "adjudication")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Adjudication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "adjudication_id")
    private Long adjudicationId;

    @Column(name = "claim_id", nullable = false)
    private Long claimId;

    @Enumerated(EnumType.STRING)
    @Column(name = "decision_type", nullable = false)
    private Decision decisionType;

    @Column(name = "decision_date", nullable = false)
    private LocalDate decisionDate;

    @Column(name = "approver_id", nullable = false)
    private Long approverId;

    @Column(name = "reason", nullable = false, length = 500)
    private String reason;
}