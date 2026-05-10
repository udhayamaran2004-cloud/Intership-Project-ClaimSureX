package com.claimsurex.fnolservice1;

import com.claimsurex.fnolservice1.entity.Claim;
import com.claimsurex.fnolservice1.entity.Claim.ClaimStatus;
import com.claimsurex.fnolservice1.entity.ClaimDocument;
import com.claimsurex.fnolservice1.entity.ClaimDocument.VerificationStatus;
import com.claimsurex.fnolservice1.repository.ClaimDocumentRepository;
import com.claimsurex.fnolservice1.repository.ClaimRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import java.time.LocalDate;
import java.util.List;
import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@DisplayName("Repository - Database Tests")
class ClaimRepositoryTest {

    @Autowired
    private ClaimRepository claimRepository;

    @Autowired
    private ClaimDocumentRepository documentRepository;

    private Claim sampleClaim;

    @BeforeEach
    void setUp() {
        documentRepository.deleteAll();
        claimRepository.deleteAll();

        sampleClaim = new Claim();
        sampleClaim.setPolicyId(100L);
        sampleClaim.setReportedByUserId(200L);
        sampleClaim.setLossDate(LocalDate.of(2026, 3, 1));
        sampleClaim.setLossType("Auto");
        sampleClaim.setLossDescription("Car accident on highway");
        sampleClaim = claimRepository.save(sampleClaim);
    }

    @Test
    @DisplayName("Should save claim to database")
    void testSaveClaim() {
        assertThat(sampleClaim.getClaimId()).isNotNull();
        assertThat(sampleClaim.getLossType()).isEqualTo("Auto");
        assertThat(sampleClaim.getStatus()).isEqualTo(ClaimStatus.FILED);
    }

    @Test
    @DisplayName("Should find claim by ID")
    void testFindById() {
        Claim found = claimRepository
                .findById(sampleClaim.getClaimId())
                .orElse(null);

        assertThat(found).isNotNull();
        assertThat(found.getPolicyId()).isEqualTo(100L);
    }

    @Test
    @DisplayName("Should find claims by policy ID")
    void testFindByPolicyId() {
        List<Claim> claims =
                claimRepository.findByPolicyId(100L);

        assertThat(claims).hasSize(1);
        assertThat(claims.get(0).getPolicyId()).isEqualTo(100L);
    }

    @Test
    @DisplayName("Should find claims by status FILED")
    void testFindByStatus() {
        List<Claim> claims =
                claimRepository.findByStatus(ClaimStatus.FILED);

        assertThat(claims).hasSize(1);
        assertThat(claims.get(0).getStatus())
                .isEqualTo(ClaimStatus.FILED);
    }

    @Test
    @DisplayName("Should return all claims")
    void testFindAllClaims() {
        List<Claim> claims = claimRepository.findAll();
        assertThat(claims).hasSize(1);
    }

    @Test
    @DisplayName("Should delete claim from database")
    void testDeleteClaim() {
        claimRepository.deleteById(sampleClaim.getClaimId());
        assertThat(claimRepository
                .findById(sampleClaim.getClaimId())).isEmpty();
    }

    @Test
    @DisplayName("Should save document to database")
    void testSaveDocument() {
        ClaimDocument doc = new ClaimDocument();
        doc.setClaimId(sampleClaim.getClaimId());
        doc.setDocumentType("Police Report");
        doc.setFileUri("https://storage.example.com/report.pdf");
        ClaimDocument saved = documentRepository.save(doc);

        assertThat(saved.getDocId()).isNotNull();
        assertThat(saved.getVerificationStatus())
                .isEqualTo(VerificationStatus.PENDING);
    }

    @Test
    @DisplayName("Should find documents by claim ID")
    void testFindDocumentsByClaimId() {
        ClaimDocument doc = new ClaimDocument();
        doc.setClaimId(sampleClaim.getClaimId());
        doc.setDocumentType("Medical Bill");
        doc.setFileUri("https://storage.example.com/bill.pdf");
        documentRepository.save(doc);

        List<ClaimDocument> docs =
                documentRepository.findByClaimId(
                        sampleClaim.getClaimId());

        assertThat(docs).hasSize(1);
        assertThat(docs.get(0).getDocumentType())
                .isEqualTo("Medical Bill");
    }
}