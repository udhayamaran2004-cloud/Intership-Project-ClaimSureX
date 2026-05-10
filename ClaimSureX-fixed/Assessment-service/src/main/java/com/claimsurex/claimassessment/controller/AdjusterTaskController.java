package com.claimsurex.claimassessment.controller;

import com.claimsurex.claimassessment.dto.AdjusterTaskRequest;
import com.claimsurex.claimassessment.dto.AdjusterTaskResponse;
import com.claimsurex.claimassessment.entity.AdjusterTask;
import com.claimsurex.claimassessment.enums.TaskStatus;
import com.claimsurex.claimassessment.service.AdjusterTaskService;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/adjuster-tasks")
public class AdjusterTaskController implements AdjusterTaskApi {

    private final AdjusterTaskService adjusterTaskService;
    private final ModelMapper modelMapper;

    @Autowired
    public AdjusterTaskController(
            AdjusterTaskService adjusterTaskService,
            ModelMapper modelMapper) {
        this.adjusterTaskService = adjusterTaskService;
        this.modelMapper = modelMapper;
    }

    // ── Create Task ───────────────────────────────────────
    // POST /api/adjuster-tasks
    @Override
    @PostMapping
    public ResponseEntity<AdjusterTaskResponse> createTask(
            @Valid @RequestBody AdjusterTaskRequest request) {

        AdjusterTask task = modelMapper.map(
                request, AdjusterTask.class);
        AdjusterTask saved = adjusterTaskService.createTask(task);
        AdjusterTaskResponse response = modelMapper.map(
                saved, AdjusterTaskResponse.class);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // ── Get All Tasks ─────────────────────────────────────
    // GET /api/adjuster-tasks
    @Override
    @GetMapping
    public ResponseEntity<List<AdjusterTaskResponse>> getAllTasks() {

        List<AdjusterTask> tasks =
                adjusterTaskService.getAllTasks();

        List<AdjusterTaskResponse> responseList = new ArrayList<>();
        for (AdjusterTask task : tasks) {
            responseList.add(modelMapper.map(
                    task, AdjusterTaskResponse.class));
        }

        return new ResponseEntity<>(responseList, HttpStatus.OK);
    }

    // ── Get Task By ID ────────────────────────────────────
    // GET /api/adjuster-tasks/{id}
    @Override
    @GetMapping("/{id}")
    public ResponseEntity<AdjusterTaskResponse> getTaskById(
            @PathVariable Long id) {

        AdjusterTask task = adjusterTaskService.getTaskById(id);
        AdjusterTaskResponse response = modelMapper.map(
                task, AdjusterTaskResponse.class);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // ── Get Tasks By Claim ID ─────────────────────────────
    // GET /api/adjuster-tasks/claim/{claimId}
    @Override
    @GetMapping("/claim/{claimId}")
    public ResponseEntity<List<AdjusterTaskResponse>> getTasksByClaimId(
            @PathVariable Long claimId) {

        List<AdjusterTask> tasks =
                adjusterTaskService.getTasksByClaimId(claimId);

        List<AdjusterTaskResponse> responseList = new ArrayList<>();
        for (AdjusterTask task : tasks) {
            responseList.add(modelMapper.map(
                    task, AdjusterTaskResponse.class));
        }

        return new ResponseEntity<>(responseList, HttpStatus.OK);
    }

    // ── Get Tasks By Status ───────────────────────────────
    // GET /api/adjuster-tasks/status/{status}
    @Override
    @GetMapping("/status/{status}")
    public ResponseEntity<List<AdjusterTaskResponse>> getTasksByStatus(
            @PathVariable TaskStatus status) {

        List<AdjusterTask> tasks =
                adjusterTaskService.getTasksByStatus(status);

        List<AdjusterTaskResponse> responseList = new ArrayList<>();
        for (AdjusterTask task : tasks) {
            responseList.add(modelMapper.map(
                    task, AdjusterTaskResponse.class));
        }

        return new ResponseEntity<>(responseList, HttpStatus.OK);
    }

    // ── Update Task ───────────────────────────────────────
    // PUT /api/adjuster-tasks/{id}
    @Override
    @PutMapping("/{id}")
    public ResponseEntity<AdjusterTaskResponse> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody AdjusterTaskRequest request) {

        AdjusterTask task = modelMapper.map(
                request, AdjusterTask.class);
        AdjusterTask updated = adjusterTaskService.updateTask(
                id, task);
        AdjusterTaskResponse response = modelMapper.map(
                updated, AdjusterTaskResponse.class);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // ── Delete Task ───────────────────────────────────────
    // DELETE /api/adjuster-tasks/{id}
    @Override
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTask(
            @PathVariable Long id) {

        adjusterTaskService.deleteTask(id);
        return new ResponseEntity<>(
                "Adjuster task deleted successfully",
                HttpStatus.OK);
    }

    // ── Get Overdue Tasks By Claim ID ─────────────────────
    // GET /api/adjuster-tasks/claim/{claimId}/overdue
    @Override
    @GetMapping("/claim/{claimId}/overdue")
    public ResponseEntity<List<AdjusterTaskResponse>> getOverdueTasksByClaimId(
            @PathVariable Long claimId) {

        List<AdjusterTask> overdueTasks =
                adjusterTaskService.getOverdueTasksByClaimId(claimId);

        List<AdjusterTaskResponse> responseList = new ArrayList<>();
        for (AdjusterTask task : overdueTasks) {
            responseList.add(modelMapper.map(
                    task, AdjusterTaskResponse.class));
        }

        return new ResponseEntity<>(responseList, HttpStatus.OK);
    }

    // ── Get All Overdue Tasks ─────────────────────────────
    // GET /api/adjuster-tasks/overdue
    @Override
    @GetMapping("/overdue")
    public ResponseEntity<List<AdjusterTaskResponse>> getAllOverdueTasks() {

        List<AdjusterTask> overdueTasks =
                adjusterTaskService.getAllOverdueTasks();

        List<AdjusterTaskResponse> responseList = new ArrayList<>();
        for (AdjusterTask task : overdueTasks) {
            responseList.add(modelMapper.map(
                    task, AdjusterTaskResponse.class));
        }

        return new ResponseEntity<>(responseList, HttpStatus.OK);
    }
}