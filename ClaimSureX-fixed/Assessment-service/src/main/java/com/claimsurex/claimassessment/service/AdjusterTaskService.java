package com.claimsurex.claimassessment.service;

import com.claimsurex.claimassessment.entity.AdjusterTask;
import com.claimsurex.claimassessment.enums.TaskStatus;

import java.util.List;

public interface AdjusterTaskService {

    // ── CRUD ──────────────────────────────────────────────
    AdjusterTask createTask(AdjusterTask task);

    List<AdjusterTask> getAllTasks();

    AdjusterTask getTaskById(Long id);

    List<AdjusterTask> getTasksByClaimId(Long claimId);

    List<AdjusterTask> getTasksByStatus(TaskStatus status);

    AdjusterTask updateTask(Long id, AdjusterTask task);

    void deleteTask(Long id);

    // ── Computation ───────────────────────────────────────
    List<AdjusterTask> getOverdueTasksByClaimId(Long claimId);

    List<AdjusterTask> getAllOverdueTasks();
}