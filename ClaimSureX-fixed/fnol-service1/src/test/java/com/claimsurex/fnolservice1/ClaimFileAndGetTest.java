package com.claimsurex.fnolservice1;

import com.claimsurex.fnolservice1.client.AssessmentServiceClient;
import com.claimsurex.fnolservice1.client.NotificationServiceClient;
import com.claimsurex.fnolservice1.client.PolicyServiceClient;
import com.claimsurex.fnolservice1.client.dto.PolicySummaryResponse;
import com.claimsurex.fnolservice1.dto.*;
import com.claimsurex.fnolservice1.entity.Claim;
import com.claimsurex.fnolservice1.entity.Claim.ClaimStatus;
import com.claimsurex.fnolservice1.exception.ResourceNotFoundException;
import com.claimsurex.fnolservice1.repository.ClaimRepository;
import com.claimsurex.fnolservice1.service.ClaimService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Claim - File and Get Tests")
class ClaimFileAndGetTest {

    @Mock
    private ClaimRepository claimRepository;

    @Mock
    private PolicyServiceClient policyServiceClient;

    @Mock
    private AssessmentServiceClient assessmentServiceClient;

    @Mock
    private NotificationServiceClient notificationServiceClient;

    @InjectMocks
    private ClaimService claimService;

    private Claim sampleClaim;
    private ClaimRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleClaim = Claim.builder()
                .claimId(1L)
                .policyId(100L)
                .reportedByUserId(200L)
                .lossDate(LocalDate.of(2026, 3, 1))
                .lossType("Auto")
                .lossDescription("Car accident on highway")
                .reportedDate(LocalDateTime.now())
                .status(ClaimStatus.FILED)
                .build();

        sampleRequest = new ClaimRequest();
        sampleRequest.setPolicyId(100L);
        sampleRequest.setReportedByUserId(200L);
        sampleRequest.setLossDate(LocalDate.of(2026, 3, 1));
        sampleRequest.setLossType("Auto");
        sampleRequest.setLossDescription("Car accident on highway");
    }

    @Test
    @DisplayName("Should file a new claim successfully")
    void testFileClaim() {
        PolicySummaryResponse policy = new PolicySummaryResponse();
        policy.setPolicyId(100L);
        when(policyServiceClient.getPolicyById(100L)).thenReturn(policy);
        when(claimRepository.save(any(Claim.class)))
                .thenReturn(sampleClaim);

        ClaimResponse result = claimService.fileClaim(sampleRequest);

        assertThat(result.getClaimId()).isEqualTo(1L);
        assertThat(result.getLossType()).isEqualTo("Auto");
        assertThat(result.getStatus()).isEqualTo(ClaimStatus.FILED);
        verify(claimRepository, times(1)).save(any(Claim.class));
    }

    @Test
    @DisplayName("Should return claim for valid ID")
    void testGetClaimById_Found() {
        when(claimRepository.findById(1L))
                .thenReturn(Optional.of(sampleClaim));

        ClaimResponse result = claimService.getClaimById(1L);

        assertThat(result.getClaimId()).isEqualTo(1L);
        assertThat(result.getPolicyId()).isEqualTo(100L);
    }

    @Test
    @DisplayName("Should throw exception for invalid claim ID")
    void testGetClaimById_NotFound() {
        when(claimRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> claimService.getClaimById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    @DisplayName("Should return all claims")
    void testGetAllClaims() {
        when(claimRepository.findAll())
                .thenReturn(List.of(sampleClaim));

        List<ClaimResponse> result = claimService.getAllClaims();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getLossType()).isEqualTo("Auto");
    }
}