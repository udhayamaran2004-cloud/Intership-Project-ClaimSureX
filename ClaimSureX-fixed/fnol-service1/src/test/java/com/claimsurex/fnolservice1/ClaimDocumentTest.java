package com.claimsurex.fnolservice1;

import com.claimsurex.fnolservice1.dto.*;
import com.claimsurex.fnolservice1.entity.Claim;
import com.claimsurex.fnolservice1.entity.Claim.ClaimStatus;
import com.claimsurex.fnolservice1.entity.ClaimDocument;
import com.claimsurex.fnolservice1.entity.ClaimDocument.VerificationStatus;
import com.claimsurex.fnolservice1.exception.ResourceNotFoundException;
import com.claimsurex.fnolservice1.repository.ClaimDocumentRepository;
import com.claimsurex.fnolservice1.repository.ClaimRepository;
import com.claimsurex.fnolservice1.service.DocumentService;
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
@DisplayName("Document Service Tests")
class ClaimDocumentTest {

    @Mock
    private ClaimDocumentRepository documentRepository;

    @Mock
    private ClaimRepository claimRepository;

    @InjectMocks
    private DocumentService documentService;

    private Claim sampleClaim;
    private ClaimDocument sampleDoc;
    private DocumentRequest sampleDocRequest;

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

        sampleDoc = ClaimDocument.builder()
                .docId(10L)
                .claimId(1L)
                .documentType("Police Report")
                .fileUri("https://storage.example.com/police-report.pdf")
                .uploadedDate(LocalDateTime.now())
                .verificationStatus(VerificationStatus.PENDING)
                .build();

        sampleDocRequest = new DocumentRequest();
        sampleDocRequest.setClaimId(1L);
        sampleDocRequest.setDocumentType("Police Report");
        sampleDocRequest.setFileUri(
                "https://storage.example.com/police-report.pdf");
    }

    @Test
    @DisplayName("Should add document to claim")
    void testAddDocument() {
        when(claimRepository.findById(1L))
                .thenReturn(Optional.of(sampleClaim));
        when(documentRepository.save(any(ClaimDocument.class)))
                .thenReturn(sampleDoc);

        DocumentResponse result =
                documentService.addDocument(sampleDocRequest);

        assertThat(result.getDocId()).isEqualTo(10L);
        assertThat(result.getDocumentType())
                .isEqualTo("Police Report");
        assertThat(result.getVerificationStatus())
                .isEqualTo(VerificationStatus.PENDING);
    }

    @Test
    @DisplayName("Should throw exception when adding doc to invalid claim")
    void testAddDocument_ClaimNotFound() {
        when(claimRepository.findById(999L))
                .thenReturn(Optional.empty());

        sampleDocRequest.setClaimId(999L);

        assertThatThrownBy(() ->
                documentService.addDocument(sampleDocRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    @DisplayName("Should return documents for claim")
    void testGetDocuments() {
        when(claimRepository.findById(1L))
                .thenReturn(Optional.of(sampleClaim));
        when(documentRepository.findByClaimId(1L))
                .thenReturn(List.of(sampleDoc));

        List<DocumentResponse> result =
                documentService.getDocumentsByClaimId(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDocumentType())
                .isEqualTo("Police Report");
    }

    @Test
    @DisplayName("Should throw exception when getting docs for invalid claim")
    void testGetDocuments_ClaimNotFound() {
        when(claimRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                documentService.getDocumentsByClaimId(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }
}