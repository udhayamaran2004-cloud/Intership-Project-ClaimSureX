package com.claimsurex.claimassessment.controller;

import com.claimsurex.claimassessment.config.AppConfig;
import com.claimsurex.claimassessment.dto.AdjusterTaskRequest;
import com.claimsurex.claimassessment.entity.AdjusterTask;
import com.claimsurex.claimassessment.enums.TaskStatus;
import com.claimsurex.claimassessment.exception.GlobalExceptionHandler;
import com.claimsurex.claimassessment.exception.ResourceNotFoundException;
import com.claimsurex.claimassessment.service.AdjusterTaskService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdjusterTaskController.class)
@Import({AppConfig.class, GlobalExceptionHandler.class})
public class AdjusterTaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AdjusterTaskService adjusterTaskService;

    private ObjectMapper objectMapper;
    private AdjusterTask adjusterTask;
    private AdjusterTaskRequest adjusterTaskRequest;

    @BeforeEach
    public void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        adjusterTask = new AdjusterTask();
        adjusterTask.setTaskId(1L);
        adjusterTask.setClaimId(1L);
        adjusterTask.setAdjusterId(301L);
        adjusterTask.setTaskDescription(
                "Review all submitted documents for claim");
        adjusterTask.setDueDate(LocalDate.now().plusDays(10));
        adjusterTask.setStatus(TaskStatus.PENDING);

        adjusterTaskRequest = new AdjusterTaskRequest();
        adjusterTaskRequest.setClaimId(1L);
        adjusterTaskRequest.setAdjusterId(301L);
        adjusterTaskRequest.setTaskDescription(
                "Review all submitted documents for claim");
        adjusterTaskRequest.setDueDate(LocalDate.now().plusDays(10));
        adjusterTaskRequest.setStatus(TaskStatus.PENDING);
    }

    @Test
    public void testCreateTask_Success() throws Exception {
        when(adjusterTaskService.createTask(any(AdjusterTask.class)))
                .thenReturn(adjusterTask);

        mockMvc.perform(post("/api/adjuster-tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(adjusterTaskRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.taskId").value(1))
                .andExpect(jsonPath("$.claimId").value(1))
                .andExpect(jsonPath("$.adjusterId").value(301))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    public void testGetTaskById_Success() throws Exception {
        when(adjusterTaskService.getTaskById(1L))
                .thenReturn(adjusterTask);

        mockMvc.perform(get("/api/adjuster-tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.taskId").value(1))
                .andExpect(jsonPath("$.claimId").value(1))
                .andExpect(jsonPath("$.adjusterId").value(301))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    public void testGetTaskById_NotFound() throws Exception {
        when(adjusterTaskService.getTaskById(999L))
                .thenThrow(new ResourceNotFoundException(
                        "Adjuster task not found with id: 999"));

        mockMvc.perform(get("/api/adjuster-tasks/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Adjuster task not found with id: 999"));
    }

    @Test
    public void testGetOverdueTasksByClaimId_Success() throws Exception {
        AdjusterTask overdueTask = new AdjusterTask();
        overdueTask.setTaskId(1L);
        overdueTask.setClaimId(1L);
        overdueTask.setAdjusterId(301L);
        overdueTask.setTaskDescription(
                "Review all submitted documents for claim");
        overdueTask.setDueDate(LocalDate.now().minusDays(5));
        overdueTask.setStatus(TaskStatus.PENDING);

        List<AdjusterTask> overdueList = Arrays.asList(overdueTask);

        when(adjusterTaskService.getOverdueTasksByClaimId(1L))
                .thenReturn(overdueList);

        mockMvc.perform(get("/api/adjuster-tasks/claim/1/overdue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].claimId").value(1))
                .andExpect(jsonPath("$[0].status").value("PENDING"));
    }
}