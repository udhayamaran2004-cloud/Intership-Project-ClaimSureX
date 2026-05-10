package com.claimsurex.claimassessment.service;

import com.claimsurex.claimassessment.entity.AdjusterTask;
import com.claimsurex.claimassessment.enums.TaskStatus;
import com.claimsurex.claimassessment.exception.ResourceNotFoundException;
import com.claimsurex.claimassessment.repository.AdjusterTaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AdjusterTaskServiceTest {

    @Mock
    private AdjusterTaskRepository adjusterTaskRepository;

    @InjectMocks
    private AdjusterTaskServiceImpl adjusterTaskService;

    private AdjusterTask adjusterTask;

    @BeforeEach
    public void setUp() {
        adjusterTask = new AdjusterTask();
        adjusterTask.setTaskId(1L);
        adjusterTask.setClaimId(1L);
        adjusterTask.setAdjusterId(301L);
        adjusterTask.setTaskDescription(
                "Review all submitted documents for claim");
        adjusterTask.setDueDate(LocalDate.now().plusDays(10));
        adjusterTask.setStatus(TaskStatus.PENDING);
    }

    @Test
    public void testCreateTask_Success() {
        when(adjusterTaskRepository.findByClaimIdAndStatus(
                1L, TaskStatus.PENDING))
                .thenReturn(Collections.emptyList());
        when(adjusterTaskRepository.findByClaimId(1L))
                .thenReturn(Collections.emptyList());
        when(adjusterTaskRepository.save(any(AdjusterTask.class)))
                .thenReturn(adjusterTask);

        AdjusterTask result =
                adjusterTaskService.createTask(adjusterTask);

        assertNotNull(result);
        assertEquals(TaskStatus.PENDING, result.getStatus());
        verify(adjusterTaskRepository, times(1))
                .save(any(AdjusterTask.class));
    }

    @Test
    public void testCreateTask_DueDateInPastThrowsException() {
        adjusterTask.setDueDate(LocalDate.now().minusDays(1));

        assertThrows(IllegalArgumentException.class, () ->
                adjusterTaskService.createTask(adjusterTask));

        verify(adjusterTaskRepository, never())
                .save(any(AdjusterTask.class));
    }

    @Test
    public void testDeleteTask_Success() {
        when(adjusterTaskRepository.findById(1L))
                .thenReturn(Optional.of(adjusterTask));

        adjusterTaskService.deleteTask(1L);

        verify(adjusterTaskRepository, times(1))
                .deleteById(1L);
    }

    @Test
    public void testGetOverdueTasksByClaimId_Found() {
        AdjusterTask overdueTask = new AdjusterTask();
        overdueTask.setTaskId(1L);
        overdueTask.setClaimId(1L);
        overdueTask.setAdjusterId(301L);
        overdueTask.setTaskDescription(
                "Review all submitted documents for claim");
        overdueTask.setDueDate(LocalDate.now().minusDays(5));
        overdueTask.setStatus(TaskStatus.PENDING);

        when(adjusterTaskRepository.findByClaimId(1L))
                .thenReturn(Arrays.asList(overdueTask));
        when(adjusterTaskRepository
                .findByClaimIdAndStatusAndDueDateBefore(
                        1L, TaskStatus.PENDING, LocalDate.now()))
                .thenReturn(Arrays.asList(overdueTask));

        List<AdjusterTask> result =
                adjusterTaskService.getOverdueTasksByClaimId(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(TaskStatus.PENDING,
                result.get(0).getStatus());
    }
}