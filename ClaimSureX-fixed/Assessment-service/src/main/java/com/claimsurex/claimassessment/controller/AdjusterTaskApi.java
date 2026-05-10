package com.claimsurex.claimassessment.controller;

import com.claimsurex.claimassessment.dto.AdjusterTaskRequest;
import com.claimsurex.claimassessment.dto.AdjusterTaskResponse;
import com.claimsurex.claimassessment.enums.TaskStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface AdjusterTaskApi {

    // ── CRUD ──────────────────────────────────────────────
    ResponseEntity<AdjusterTaskResponse> createTask(
            AdjusterTaskRequest request);

    ResponseEntity<List<AdjusterTaskResponse>> getAllTasks();

    ResponseEntity<AdjusterTaskResponse> getTaskById(Long id);

    ResponseEntity<List<AdjusterTaskResponse>> getTasksByClaimId(
            Long claimId);

    ResponseEntity<List<AdjusterTaskResponse>> getTasksByStatus(
            TaskStatus status);

    ResponseEntity<AdjusterTaskResponse> updateTask(
            Long id, AdjusterTaskRequest request);

    ResponseEntity<String> deleteTask(Long id);

    // ── Computation ───────────────────────────────────────
    ResponseEntity<List<AdjusterTaskResponse>> getOverdueTasksByClaimId(
            Long claimId);

    ResponseEntity<List<AdjusterTaskResponse>> getAllOverdueTasks();
}