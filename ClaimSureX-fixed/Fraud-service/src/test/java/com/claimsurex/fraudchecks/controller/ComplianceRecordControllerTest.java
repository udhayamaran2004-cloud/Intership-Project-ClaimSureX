package com.claimsurex.fraudchecks.controller;

import com.claimsurex.fraudchecks.config.AppConfig;
import com.claimsurex.fraudchecks.dto.ComplianceRecordRequest;
import com.claimsurex.fraudchecks.entity.ComplianceRecord;
import com.claimsurex.fraudchecks.enums.CheckType;
import com.claimsurex.fraudchecks.enums.ComplianceResult;
import com.claimsurex.fraudchecks.exception.GlobalExceptionHandler;
import com.claimsurex.fraudchecks.exception.ResourceNotFoundException;
import com.claimsurex.fraudchecks.service.ComplianceRecordService;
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
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ComplianceRecordController.class)
@Import({AppConfig.class, GlobalExceptionHandler.class})
public class ComplianceRecordControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ComplianceRecordService complianceRecordService;

    private ObjectMapper objectMapper;
    private ComplianceRecord complianceRecord;
    private ComplianceRecordRequest complianceRecordRequest;

    @BeforeEach
    public void setUp() {

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        complianceRecord = new ComplianceRecord();
        complianceRecord.setComplianceId(1L);
        complianceRecord.setClaimId(1L);
        complianceRecord.setCheckType(CheckType.KYC);
        complianceRecord.setResult(ComplianceResult.PASS);
        complianceRecord.setCheckedDate(
                LocalDate.of(2025, 1, 11));
        complianceRecord.setNotes(
                "Identity verified successfully");

        complianceRecordRequest =
                new ComplianceRecordRequest();
        complianceRecordRequest.setClaimId(1L);
        complianceRecordRequest.setCheckType(
                CheckType.KYC);
        complianceRecordRequest.setResult(
                ComplianceResult.PASS);
        complianceRecordRequest.setCheckedDate(
                LocalDate.of(2025, 1, 11));
        complianceRecordRequest.setNotes(
                "Identity verified successfully");
    }

    // ── Test 1: Create ComplianceRecord — Success ─────────
    @Test
    public void testCreateComplianceRecord_Success()
            throws Exception {

        when(complianceRecordService
                .createComplianceRecord(
                        any(ComplianceRecord.class)))
                .thenReturn(complianceRecord);

        mockMvc.perform(post("/api/compliance-records")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper
                                .writeValueAsString(
                                        complianceRecordRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.complianceId")
                        .value(1))
                .andExpect(jsonPath("$.claimId").value(1))
                .andExpect(jsonPath("$.checkType")
                        .value("KYC"))
                .andExpect(jsonPath("$.result")
                        .value("PASS"));
    }

    // ── Test 2: Get ComplianceRecord By ID — Not Found ────
    @Test
    public void testGetComplianceRecordById_NotFound()
            throws Exception {

        when(complianceRecordService
                .getComplianceRecordById(999L))
                .thenThrow(new ResourceNotFoundException(
                        "Compliance record not found"
                                + " with id: 999"));

        mockMvc.perform(
                        get("/api/compliance-records/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Compliance record not found"
                                + " with id: 999"));
    }

    // ── Test 3: Update PASS Record — Business Rule ────────
    @Test
    public void testUpdateComplianceRecord_PassThrowsException()
            throws Exception {

        when(complianceRecordService
                .updateComplianceRecord(
                        anyLong(),
                        any(ComplianceRecord.class)))
                .thenThrow(new IllegalArgumentException(
                        "Cannot update a passed"
                                + " compliance record with id: 1"));

        mockMvc.perform(put(
                        "/api/compliance-records/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper
                                .writeValueAsString(
                                        complianceRecordRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Cannot update a passed"
                                + " compliance record"
                                + " with id: 1"));
    }

    // ── Test 4: Delete — Always Business Rule ─────────────
    @Test
    public void testDeleteComplianceRecord_AlwaysThrowsException()
            throws Exception {

        doThrow(new IllegalArgumentException(
                "Compliance records cannot be deleted"
                        + " as they are permanent audit records"))
                .when(complianceRecordService)
                .deleteComplianceRecord(1L);

        mockMvc.perform(
                        delete("/api/compliance-records/1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Compliance records"
                                + " cannot be deleted as"
                                + " they are permanent"
                                + " audit records"));
    }

    // ── Test 5: Get Failed Compliance By Claim ID ─────────
    @Test
    public void testGetFailedComplianceByClaimId_Success()
            throws Exception {

        ComplianceRecord failedRecord =
                new ComplianceRecord();
        failedRecord.setComplianceId(2L);
        failedRecord.setClaimId(1L);
        failedRecord.setCheckType(CheckType.AML);
        failedRecord.setResult(ComplianceResult.FAIL);
        failedRecord.setCheckedDate(
                LocalDate.of(2025, 1, 12));
        failedRecord.setNotes(
                "Suspicious transaction pattern"
                        + " detected in account");

        List<ComplianceRecord> failedList =
                Arrays.asList(failedRecord);

        when(complianceRecordService
                .getFailedComplianceByClaimId(1L))
                .thenReturn(failedList);

        mockMvc.perform(get(
                        "/api/compliance-records/claim/1/failed"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()")
                        .value(1))
                .andExpect(jsonPath("$[0].result")
                        .value("FAIL"))
                .andExpect(jsonPath("$[0].checkType")
                        .value("AML"));
    }

    // ── Test 6: Get By CheckType — Success ────────────────
    @Test
    public void testGetComplianceRecordsByCheckType_Success()
            throws Exception {

        List<ComplianceRecord> kycList =
                Arrays.asList(complianceRecord);

        when(complianceRecordService
                .getComplianceRecordsByCheckType(
                        CheckType.KYC))
                .thenReturn(kycList);

        mockMvc.perform(get(
                        "/api/compliance-records/check-type/KYC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()")
                        .value(1))
                .andExpect(jsonPath("$[0].checkType")
                        .value("KYC"));
    }
}