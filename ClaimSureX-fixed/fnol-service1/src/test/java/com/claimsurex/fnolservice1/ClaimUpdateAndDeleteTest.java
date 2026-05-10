package com.claimsurex.fnolservice1;

import com.claimsurex.fnolservice1.client.AssessmentServiceClient;
import com.claimsurex.fnolservice1.client.NotificationServiceClient;
import com.claimsurex.fnolservice1.client.PolicyServiceClient;
import com.claimsurex.fnolservice1.dto.ClaimResponse;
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
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Claim - Update and Delete Tests")
class ClaimUpdateAndDeleteTest {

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
    }

    @Test
    @DisplayName("Should update claim status to UNDER_REVIEW")
    void testUpdateClaimStatus() {
        sampleClaim.setStatus(ClaimStatus.UNDER_REVIEW);
        when(claimRepository.findById(1L))
                .thenReturn(Optional.of(sampleClaim));
        when(claimRepository.save(any(Claim.class)))
                .thenReturn(sampleClaim);

        ClaimResponse result =
                claimService.updateClaimStatus(1L, "UNDER_REVIEW");

        assertThat(result.getStatus())
                .isEqualTo(ClaimStatus.UNDER_REVIEW);
    }

    @Test
    @DisplayName("Should delete claim successfully")
    void testDeleteClaim() {
        when(claimRepository.existsById(1L)).thenReturn(true);
        doNothing().when(claimRepository).deleteById(1L);

        assertThatCode(() -> claimService.deleteClaim(1L))
                .doesNotThrowAnyException();
        verify(claimRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw exception when deleting non existent claim")
    void testDeleteClaim_NotFound() {
        when(claimRepository.existsById(999L)).thenReturn(false);

        assertThatThrownBy(() -> claimService.deleteClaim(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }
}