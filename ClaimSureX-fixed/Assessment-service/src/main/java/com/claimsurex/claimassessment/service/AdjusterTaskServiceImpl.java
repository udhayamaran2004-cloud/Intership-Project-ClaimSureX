package com.claimsurex.claimassessment.service;

import com.claimsurex.claimassessment.entity.AdjusterTask;
import com.claimsurex.claimassessment.enums.TaskStatus;
import com.claimsurex.claimassessment.exception.ResourceNotFoundException;
import com.claimsurex.claimassessment.repository.AdjusterTaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AdjusterTaskServiceImpl
        implements AdjusterTaskService {

    private final AdjusterTaskRepository
            adjusterTaskRepository;

    private static final int MAX_PENDING_TASKS_PER_CLAIM
            = 10;
    private static final int MAX_DUE_DATE_DAYS = 90;
    private static final int MIN_DESCRIPTION_LENGTH = 10;

    @Autowired
    public AdjusterTaskServiceImpl(
            AdjusterTaskRepository adjusterTaskRepository) {
        this.adjusterTaskRepository = adjusterTaskRepository;
    }

    @Override
    public AdjusterTask createTask(AdjusterTask task) {

        if (task.getTaskDescription() == null
                || task.getTaskDescription().trim().length()
                < MIN_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException(
                    "Task description must be at least "
                            + MIN_DESCRIPTION_LENGTH
                            + " characters");
        }

        if (task.getDueDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Due date cannot be in the past");
        }

        if (task.getDueDate().isAfter(
                LocalDate.now().plusDays(
                        MAX_DUE_DATE_DAYS))) {
            throw new IllegalArgumentException(
                    "Due date cannot be more than "
                            + MAX_DUE_DATE_DAYS
                            + " days from today");
        }

        List<AdjusterTask> pendingTasks =
                adjusterTaskRepository
                        .findByClaimIdAndStatus(
                                task.getClaimId(),
                                TaskStatus.PENDING);

        if (pendingTasks.size()
                >= MAX_PENDING_TASKS_PER_CLAIM) {
            throw new IllegalArgumentException(
                    "Cannot create more than "
                            + MAX_PENDING_TASKS_PER_CLAIM
                            + " pending tasks for claim id: "
                            + task.getClaimId());
        }

        List<AdjusterTask> existingTasks =
                adjusterTaskRepository.findByClaimId(
                        task.getClaimId());

        for (AdjusterTask existingTask : existingTasks) {
            if (existingTask.getAdjusterId().equals(
                    task.getAdjusterId())
                    && existingTask.getTaskDescription()
                    .equalsIgnoreCase(
                            task.getTaskDescription())) {
                throw new IllegalArgumentException(
                        "A task with the same description"
                                + " already exists for claim id: "
                                + task.getClaimId()
                                + " and adjuster id: "
                                + task.getAdjusterId());
            }
        }

        task.setStatus(TaskStatus.PENDING);

        return adjusterTaskRepository.save(task);
    }

    @Override
    public List<AdjusterTask> getAllTasks() {
        List<AdjusterTask> tasks =
                adjusterTaskRepository.findAll();

        if (tasks.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No adjuster tasks found");
        }

        List<AdjusterTask> taskList = new ArrayList<>();
        for (AdjusterTask task : tasks) {
            taskList.add(task);
        }
        return taskList;
    }

    @Override
    public AdjusterTask getTaskById(Long id) {
        Optional<AdjusterTask> task =
                adjusterTaskRepository.findById(id);

        if (!task.isPresent()) {
            throw new ResourceNotFoundException(
                    "Adjuster task not found with id: "
                            + id);
        }

        return task.get();
    }

    @Override
    public List<AdjusterTask> getTasksByClaimId(
            Long claimId) {
        List<AdjusterTask> tasks =
                adjusterTaskRepository
                        .findByClaimId(claimId);

        if (tasks.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No adjuster tasks found"
                            + " for claim id: " + claimId);
        }

        List<AdjusterTask> taskList = new ArrayList<>();
        for (AdjusterTask task : tasks) {
            taskList.add(task);
        }
        return taskList;
    }

    @Override
    public List<AdjusterTask> getTasksByStatus(
            TaskStatus status) {
        List<AdjusterTask> tasks =
                adjusterTaskRepository
                        .findByStatus(status);

        if (tasks.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No adjuster tasks found"
                            + " with status: " + status);
        }

        List<AdjusterTask> taskList = new ArrayList<>();
        for (AdjusterTask task : tasks) {
            taskList.add(task);
        }
        return taskList;
    }

    @Override
    public AdjusterTask updateTask(
            Long id, AdjusterTask task) {
        Optional<AdjusterTask> taskFound =
                adjusterTaskRepository.findById(id);

        if (!taskFound.isPresent()) {
            throw new ResourceNotFoundException(
                    "Adjuster task not found with id: "
                            + id);
        }

        AdjusterTask existing = taskFound.get();

        if (existing.getStatus()
                == TaskStatus.COMPLETED) {
            throw new IllegalArgumentException(
                    "Cannot update a completed task"
                            + " with id: " + id);
        }

        if (task.getTaskDescription() == null
                || task.getTaskDescription().trim().length()
                < MIN_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException(
                    "Task description must be at least "
                            + MIN_DESCRIPTION_LENGTH
                            + " characters");
        }

        if (task.getDueDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Due date cannot be in the past");
        }

        if (task.getDueDate().isAfter(
                LocalDate.now().plusDays(
                        MAX_DUE_DATE_DAYS))) {
            throw new IllegalArgumentException(
                    "Due date cannot be more than "
                            + MAX_DUE_DATE_DAYS
                            + " days from today");
        }

        if (!existing.getAdjusterId().equals(
                task.getAdjusterId())) {
            throw new IllegalArgumentException(
                    "Cannot reassign task to a"
                            + " different adjuster"
                            + " once it has been assigned");
        }

        existing.setClaimId(task.getClaimId());
        existing.setTaskDescription(
                task.getTaskDescription());
        existing.setDueDate(task.getDueDate());
        existing.setStatus(task.getStatus());

        return adjusterTaskRepository.save(existing);
    }

    @Override
    public void deleteTask(Long id) {
        Optional<AdjusterTask> task =
                adjusterTaskRepository.findById(id);

        if (task.isPresent()) {
            if (task.get().getStatus()
                    == TaskStatus.COMPLETED) {
                throw new IllegalArgumentException(
                        "Cannot delete a completed task"
                                + " with id: " + id);
            }
            adjusterTaskRepository.deleteById(id);
        } else {
            throw new ResourceNotFoundException(
                    "Adjuster task not found with id: "
                            + id);
        }
    }

    @Override
    public List<AdjusterTask> getOverdueTasksByClaimId(
            Long claimId) {
        List<AdjusterTask> allTasks =
                adjusterTaskRepository
                        .findByClaimId(claimId);

        if (allTasks.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No tasks found for claim id: "
                            + claimId);
        }

        List<AdjusterTask> overdueTasks =
                adjusterTaskRepository
                        .findByClaimIdAndStatusAndDueDateBefore(
                                claimId,
                                TaskStatus.PENDING,
                                LocalDate.now());

        if (overdueTasks.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No overdue tasks found"
                            + " for claim id: " + claimId);
        }

        List<AdjusterTask> overdueList = new ArrayList<>();
        for (AdjusterTask task : overdueTasks) {
            overdueList.add(task);
        }
        return overdueList;
    }

    @Override
    public List<AdjusterTask> getAllOverdueTasks() {
        List<AdjusterTask> overdueTasks =
                adjusterTaskRepository
                        .findByStatusAndDueDateBefore(
                                TaskStatus.PENDING,
                                LocalDate.now());

        if (overdueTasks.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No overdue tasks found");
        }

        List<AdjusterTask> overdueList = new ArrayList<>();
        for (AdjusterTask task : overdueTasks) {
            overdueList.add(task);
        }
        return overdueList;
    }
}