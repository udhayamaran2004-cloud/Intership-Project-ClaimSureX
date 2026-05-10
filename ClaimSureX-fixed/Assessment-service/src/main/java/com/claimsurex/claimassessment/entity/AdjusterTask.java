package com.claimsurex.claimassessment.entity;

import com.claimsurex.claimassessment.enums.TaskStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "adjuster_tasks")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdjusterTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long taskId;

    @Column(nullable = false)
    private Long claimId;

    @Column(nullable = false)
    private Long adjusterId;

    @Column(nullable = false, length = 500)
    private String taskDescription;

    @Column(nullable = false)
    private LocalDate dueDate;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TaskStatus status;
}