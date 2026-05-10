package com.claimsurex.claimassessment.dto;

import com.claimsurex.claimassessment.enums.TaskStatus;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AdjusterTaskResponse {

    private Long taskId;
    private Long claimId;
    private Long adjusterId;
    private String taskDescription;
    private LocalDate dueDate;
    private TaskStatus status;
}