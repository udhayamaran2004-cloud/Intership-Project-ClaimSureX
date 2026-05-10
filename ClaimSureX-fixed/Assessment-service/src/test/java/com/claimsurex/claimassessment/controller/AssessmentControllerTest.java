package com.claimsurex.claimassessment.controller;

import com.claimsurex.claimassessment.config.AppConfig;
import com.claimsurex.claimassessment.dto.AssessmentRequest;
import com.claimsurex.claimassessment.entity.Assessment;
import com.claimsurex.claimassessment.enums.AssessmentStatus;
import com.claimsurex.claimassessment.exception.GlobalExceptionHandler;
import com.claimsurex.claimassessment.exception.ResourceNotFoundException;
import com.claimsurex.claimassessment.service.AssessmentService;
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

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AssessmentController.class)
@Import({AppConfig.class, GlobalExceptionHandler.class})
public class AssessmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AssessmentService assessmentService;

    private ObjectMapper objectMapper;
    private Assessment assessment;
    private AssessmentRequest assessmentRequest;

    @BeforeEach
    public void setUp() {

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        assessment = new Assessment();
        assessment.setAssessmentId(1L);
        assessment.setClaimId(1L);
        assessment.setAssessorId(101L);
        assessment.setAssessmentDate(
                LocalDate.of(2025, 1, 15));
        assessment.setEstimatedLoss(
                new BigDecimal("50000.00"));
        assessment.setNotes(
                "Vehicle damage assessed at the site");
        assessment.setStatus(AssessmentStatus.PENDING);

        assessmentRequest = new AssessmentRequest();
        assessmentRequest.setClaimId(1L);
        assessmentRequest.setAssessorId(101L);
        assessmentRequest.setAssessmentDate(
                LocalDate.of(2025, 1, 15));
        assessmentRequest.setEstimatedLoss(
                new BigDecimal("50000.00"));
        assessmentRequest.setNotes(
                "Vehicle damage assessed at the site");
        assessmentRequest.setStatus(
                AssessmentStatus.PENDING);
    }

    // ── Test 1: Create Assessment — Success ───────────────
    // POST /api/assessments
    // Valid request → 201 Created
    @Test
    public void testCreateAssessment_Success()
            throws Exception {

        when(assessmentService.createAssessment(
                any(Assessment.class)))
                .thenReturn(assessment);

        mockMvc.perform(post("/api/assessments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper
                                .writeValueAsString(
                                        assessmentRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.assessmentId")
                        .value(1))
                .andExpect(jsonPath("$.claimId")
                        .value(1))
                .andExpect(jsonPath("$.assessorId")
                        .value(101))
                .andExpect(jsonPath("$.status")
                        .value("PENDING"));
    }

    // ── Test 2: Get Assessment By ID — Success ────────────
    // GET /api/assessments/1
    // Valid ID → 200 OK
    @Test
    public void testGetAssessmentById_Success()
            throws Exception {

        when(assessmentService.getAssessmentById(1L))
                .thenReturn(assessment);

        mockMvc.perform(get("/api/assessments/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assessmentId")
                        .value(1))
                .andExpect(jsonPath("$.claimId")
                        .value(1))
                .andExpect(jsonPath("$.status")
                        .value("PENDING"));
    }

    // ── Test 3: Get Assessment By ID — Not Found ──────────
    // GET /api/assessments/999
    // Wrong ID → 404 Not Found
    @Test
    public void testGetAssessmentById_NotFound()
            throws Exception {

        when(assessmentService.getAssessmentById(999L))
                .thenThrow(new ResourceNotFoundException(
                        "Assessment not found"
                                + " with id: 999"));

        mockMvc.perform(get("/api/assessments/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Assessment not found"
                                + " with id: 999"));
    }

    // ── Test 4: Delete Assessment — Success ───────────────
    // DELETE /api/assessments/1
    // Valid ID → 200 OK
    @Test
    public void testDeleteAssessment_Success()
            throws Exception {

        doNothing().when(assessmentService)
                .deleteAssessment(1L);

        mockMvc.perform(delete("/api/assessments/1"))
                .andExpect(status().isOk());

        verify(assessmentService).deleteAssessment(1L);
    }
}