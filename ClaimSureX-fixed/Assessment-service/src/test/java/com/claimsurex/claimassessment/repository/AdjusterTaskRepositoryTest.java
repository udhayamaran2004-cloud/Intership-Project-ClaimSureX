package com.claimsurex.claimassessment.repository;

import com.claimsurex.claimassessment.entity.AdjusterTask;
import com.claimsurex.claimassessment.enums.TaskStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@ActiveProfiles("test")
public class AdjusterTaskRepositoryTest {

    @Autowired
    private AdjusterTaskRepository adjusterTaskRepository;

    @BeforeEach
    public void setUp() {
        AdjusterTask task1 = new AdjusterTask();
        task1.setClaimId(1L);
        task1.setAdjusterId(301L);
        task1.setTaskDescription(
                "Review all submitted documents for claim");
        task1.setDueDate(LocalDate.now().plusDays(10));
        task1.setStatus(TaskStatus.PENDING);
        adjusterTaskRepository.save(task1);

        AdjusterTask task2 = new AdjusterTask();
        task2.setClaimId(1L);
        task2.setAdjusterId(301L);
        task2.setTaskDescription(
                "Verify policy coverage for the claim");
        task2.setDueDate(LocalDate.now().minusDays(5));
        task2.setStatus(TaskStatus.PENDING);
        adjusterTaskRepository.save(task2);

        AdjusterTask task3 = new AdjusterTask();
        task3.setClaimId(1L);
        task3.setAdjusterId(302L);
        task3.setTaskDescription(
                "Get second opinion on damage estimate");
        task3.setDueDate(LocalDate.now().minusDays(3));
        task3.setStatus(TaskStatus.COMPLETED);
        adjusterTaskRepository.save(task3);

        AdjusterTask task4 = new AdjusterTask();
        task4.setClaimId(2L);
        task4.setAdjusterId(301L);
        task4.setTaskDescription(
                "Collect all repair bills from claimant");
        task4.setDueDate(LocalDate.now().minusDays(2));
        task4.setStatus(TaskStatus.PENDING);
        adjusterTaskRepository.save(task4);
    }

    @AfterEach
    public void tearDown() {
        adjusterTaskRepository.deleteAll();
    }

    @Test
    public void testFindByClaimId_ReturnsThreeTasks() {
        List<AdjusterTask> result =
                adjusterTaskRepository.findByClaimId(1L);

        assertNotNull(result);
        assertEquals(3, result.size());
        for (AdjusterTask task : result) {
            assertEquals(1L, task.getClaimId());
        }
    }

    @Test
    public void testFindByClaimIdAndStatus_ReturnsPendingTasks() {
        List<AdjusterTask> result =
                adjusterTaskRepository.findByClaimIdAndStatus(
                        1L, TaskStatus.PENDING);

        assertNotNull(result);
        assertEquals(2, result.size());
        for (AdjusterTask task : result) {
            assertEquals(TaskStatus.PENDING, task.getStatus());
            assertEquals(1L, task.getClaimId());
        }
    }

    @Test
    public void testFindByClaimIdAndStatusAndDueDateBefore_ReturnsOverdueTasks() {
        List<AdjusterTask> result =
                adjusterTaskRepository
                        .findByClaimIdAndStatusAndDueDateBefore(
                                1L,
                                TaskStatus.PENDING,
                                LocalDate.now());

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(TaskStatus.PENDING,
                result.get(0).getStatus());
        assertTrue(result.get(0).getDueDate()
                .isBefore(LocalDate.now()));
    }

    @Test
    public void testFindByStatusAndDueDateBefore_ReturnsAllOverdueTasks() {
        List<AdjusterTask> result =
                adjusterTaskRepository
                        .findByStatusAndDueDateBefore(
                                TaskStatus.PENDING,
                                LocalDate.now());

        assertNotNull(result);
        assertEquals(2, result.size());
        for (AdjusterTask task : result) {
            assertEquals(TaskStatus.PENDING, task.getStatus());
            assertTrue(task.getDueDate()
                    .isBefore(LocalDate.now()));
        }
    }
}