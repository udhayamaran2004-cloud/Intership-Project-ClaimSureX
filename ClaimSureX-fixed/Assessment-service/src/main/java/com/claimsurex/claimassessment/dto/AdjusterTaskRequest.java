package com.claimsurex.claimassessment.dto;

import com.claimsurex.claimassessment.enums.TaskStatus;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AdjusterTaskRequest {

    // claimId must be provided
    @NotNull(message = "Claim ID is required")
    private Long claimId;

    // adjusterId must be provided
    @NotNull(message = "Adjuster ID is required")
    private Long adjusterId;

    // taskDescription must be provided
    // must be between 10 and 500 characters
    @NotBlank(message = "Task description is required")
    @Size(
            min = 10,
            max = 500,
            message = "Task description must be"
                    + " between 10 and 500 characters")
    private String taskDescription;

    // dueDate must be provided
    // must be in future
    @NotNull(message = "Due date is required")
    @Future(
            message = "Due date must be"
                    + " in the future")
    private LocalDate dueDate;

    // status must be provided
    @NotNull(message = "Status is required")
    private TaskStatus status;
}