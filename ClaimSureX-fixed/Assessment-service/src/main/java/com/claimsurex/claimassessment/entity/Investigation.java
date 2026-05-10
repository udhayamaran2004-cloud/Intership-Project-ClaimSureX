package com.claimsurex.claimassessment.entity;

import com.claimsurex.claimassessment.enums.InvestigationStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "investigations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Investigation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long investigationId;

    @Column(nullable = false)
    private Long claimId;

    @Column(nullable = false)
    private Long investigatorId;

    @Column(nullable = false)
    private LocalDate investigationDate;

    @Column(length = 2000)
    private String findings;

    @Column(nullable = false)
    private Integer riskScore;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private InvestigationStatus status;
}