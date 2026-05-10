package com.claimsurex.claimassessment.entity;

import com.claimsurex.claimassessment.enums.AssessmentStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "assessments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Assessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long assessmentId;

    @Column(nullable = false)
    private Long claimId;

    @Column(nullable = false)
    private Long assessorId;

    @Column(nullable = false)
    private LocalDate assessmentDate;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal estimatedLoss;

    @Column(length = 1000)
    private String notes;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private AssessmentStatus status;
}