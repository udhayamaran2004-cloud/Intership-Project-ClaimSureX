package com.claimsurex.fnolservice1;

import com.claimsurex.fnolservice1.controller.ClaimController;
import com.claimsurex.fnolservice1.dto.ClaimRequest;
import com.claimsurex.fnolservice1.dto.ClaimResponse;
import com.claimsurex.fnolservice1.entity.Claim.ClaimStatus;
import com.claimsurex.fnolservice1.exception.GlobalExceptionHandler;
import com.claimsurex.fnolservice1.exception.ResourceNotFoundException;
import com.claimsurex.fnolservice1.service.ClaimService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Claim Controller Tests")
class ClaimControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ClaimService claimService;

    @InjectMocks
    private ClaimController claimController;

    private ObjectMapper objectMapper;
    private ClaimResponse sampleResponse;
    private ClaimRequest sampleRequest;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(claimController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        sampleResponse = new ClaimResponse();
        sampleResponse.setClaimId(1L);
        sampleResponse.setPolicyId(100L);
        sampleResponse.setReportedByUserId(200L);
        sampleResponse.setLossDate(LocalDate.of(2026, 3, 1));
        sampleResponse.setLossType("Auto");
        sampleResponse.setLossDescription("Car accident on highway");
        sampleResponse.setReportedDate(LocalDateTime.now());
        sampleResponse.setStatus(ClaimStatus.FILED);

        sampleRequest = new ClaimRequest();
        sampleRequest.setPolicyId(100L);
        sampleRequest.setReportedByUserId(200L);
        sampleRequest.setLossDate(LocalDate.of(2026, 3, 1));
        sampleRequest.setLossType("Auto");
        sampleRequest.setLossDescription("Car accident on highway");
    }

    @Test
    @DisplayName("Should file new claim and return 201")
    void testFileClaim() throws Exception {
        when(claimService.fileClaim(any(ClaimRequest.class)))
                .thenReturn(sampleResponse);

        mockMvc.perform(post("/api/fnol/claims")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.claimId").value(1))
                .andExpect(jsonPath("$.lossType").value("Auto"))
                .andExpect(jsonPath("$.status").value("FILED"));
    }

    @Test
    @DisplayName("Should get all claims and return 200")
    void testGetAllClaims() throws Exception {
        when(claimService.getAllClaims())
                .thenReturn(List.of(sampleResponse));

        mockMvc.perform(get("/api/fnol/claims"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].lossType").value("Auto"));
    }

    @Test
    @DisplayName("Should get claim by ID and return 200")
    void testGetClaimById() throws Exception {
        when(claimService.getClaimById(1L))
                .thenReturn(sampleResponse);

        mockMvc.perform(get("/api/fnol/claims/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.claimId").value(1))
                .andExpect(jsonPath("$.policyId").value(100));
    }

    @Test
    @DisplayName("Should return 404 when claim not found")
    void testGetClaimById_NotFound() throws Exception {
        when(claimService.getClaimById(999L))
                .thenThrow(new ResourceNotFoundException(
                        "Claim not found with ID: 999"));

        mockMvc.perform(get("/api/fnol/claims/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error")
                        .value("Claim not found with ID: 999"));
    }

    @Test
    @DisplayName("Should update claim status and return 200")
    void testUpdateClaimStatus() throws Exception {
        sampleResponse.setStatus(ClaimStatus.UNDER_REVIEW);
        when(claimService.updateClaimStatus(1L, "UNDER_REVIEW"))
                .thenReturn(sampleResponse);

        mockMvc.perform(patch("/api/fnol/claims/1/status")
                        .param("status", "UNDER_REVIEW"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status")
                        .value("UNDER_REVIEW"));
    }

    @Test
    @DisplayName("Should delete claim and return 204")
    void testDeleteClaim() throws Exception {
        doNothing().when(claimService).deleteClaim(1L);

        mockMvc.perform(delete("/api/fnol/claims/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Should return 400 when request is invalid")
    void testFileClaim_ValidationFailed() throws Exception {
        ClaimRequest invalidRequest = new ClaimRequest();
        invalidRequest.setPolicyId(null);
        invalidRequest.setLossType("");
        invalidRequest.setLossDescription("");

        mockMvc.perform(post("/api/fnol/claims")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper
                                .writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }
}
