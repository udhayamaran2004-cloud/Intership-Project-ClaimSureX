package com.claimsurex.claimassessment.repository;

import com.claimsurex.claimassessment.entity.AdjusterTask;
import com.claimsurex.claimassessment.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AdjusterTaskRepository
        extends JpaRepository<AdjusterTask, Long> {

    // Find all tasks for a specific claim
    List<AdjusterTask> findByClaimId(Long claimId);

    // Find all tasks assigned to a specific adjuster
    List<AdjusterTask> findByAdjusterId(Long adjusterId);

    // Find all tasks by status
    List<AdjusterTask> findByStatus(TaskStatus status);

    // Find all tasks for a specific claim by status
    // Used in business rule:
    // Cannot have more than 10 pending tasks for same claim
    List<AdjusterTask> findByClaimIdAndStatus(
            Long claimId, TaskStatus status);

    // Computation:
    // Find all overdue tasks for a specific claim
    // Overdue = DueDate is before today AND status is still PENDING
    // Used to alert managers about delayed tasks
    List<AdjusterTask> findByClaimIdAndStatusAndDueDateBefore(
            Long claimId, TaskStatus status, LocalDate date);

    // Find all overdue tasks across all claims
    // Used for system wide overdue task reporting
    List<AdjusterTask> findByStatusAndDueDateBefore(
            TaskStatus status, LocalDate date);
}