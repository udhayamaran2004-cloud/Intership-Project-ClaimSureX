package com.claimsurex.claimadjudicationservice.repository;

import com.claimsurex.claimadjudicationservice.entity.Adjudication;
import com.claimsurex.claimadjudicationservice.enums.Decision;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class AdjudicationRepositoryTest {

    @Autowired
    private AdjudicationRepository adjudicationRepository;

    private Adjudication adjudication;


    @BeforeEach
    void setUp() {
        adjudicationRepository.deleteAll();

        adjudication = Adjudication.builder()
                .claimId(101L)
                .decisionType(Decision.Approve)   // ✅ matches enum
                .decisionDate(LocalDate.now())
                .approverId(201L)
                .reason("All documents verified")
                .build();

        adjudicationRepository.save(adjudication);
    }


    @Test
    @DisplayName("Test Save Adjudication - Success")
    void testSaveAdjudication_Success() {
        Adjudication newAdj = Adjudication.builder()
                .claimId(102L)
                .decisionType(Decision.Reject)   // ✅
                .decisionDate(LocalDate.now())
                .approverId(202L)
                .reason("Fraud suspected")
                .build();

        Adjudication saved = adjudicationRepository.save(newAdj);

        assertNotNull(saved.getAdjudicationId());
        assertEquals(102L, saved.getClaimId());
        assertEquals(Decision.Reject, saved.getDecisionType());
        assertEquals("Fraud suspected", saved.getReason());
    }


    @Test
    @DisplayName("Test Find By ID - Success")
    void testFindById_Success() {
        Optional<Adjudication> found =
                adjudicationRepository.findById(adjudication.getAdjudicationId());

        assertTrue(found.isPresent());
        assertEquals(101L, found.get().getClaimId());
        assertEquals(Decision.Approve, found.get().getDecisionType());
    }

    @Test
    @DisplayName("Test Find By ID - Not Found")
    void testFindById_NotFound() {
        Optional<Adjudication> found = adjudicationRepository.findById(999L);
        assertFalse(found.isPresent());
    }


    @Test
    @DisplayName("Test Find By Claim ID - Success")
    void testFindByClaimId_Success() {
        List<Adjudication> result = adjudicationRepository.findByClaimId(101L);

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(101L, result.get(0).getClaimId());
    }

    @Test
    @DisplayName("Test Find By Claim ID - Not Found")
    void testFindByClaimId_NotFound() {
        List<Adjudication> result = adjudicationRepository.findByClaimId(999L);
        assertTrue(result.isEmpty());
    }


    @Test
    @DisplayName("Test Find By Decision Approve - Success")
    void testFindByDecision_Approve_Success() {
        List<Adjudication> result = adjudicationRepository.findByDecisionType(Decision.Approve);

        assertFalse(result.isEmpty());
        assertEquals(Decision.Approve, result.get(0).getDecisionType());
    }

    @Test
    @DisplayName("Test Find By Decision Reject - Empty")
    void testFindByDecision_Reject_Empty() {
        List<Adjudication> result = adjudicationRepository.findByDecisionType(Decision.Reject);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Test Find By Decision Partial - Empty")
    void testFindByDecision_Partial_Empty() {
        List<Adjudication> result = adjudicationRepository.findByDecisionType(Decision.Partial);
        assertTrue(result.isEmpty());
    }


    @Test
    @DisplayName("Test Find By Approver ID - Success")
    void testFindByApproverId_Success() {
        List<Adjudication> result = adjudicationRepository.findByApproverId(201L);

        assertFalse(result.isEmpty());
        assertEquals(201L, result.get(0).getApproverId());
    }

    @Test
    @DisplayName("Test Find By Approver ID - Not Found")
    void testFindByApproverId_NotFound() {
        List<Adjudication> result = adjudicationRepository.findByApproverId(999L);
        assertTrue(result.isEmpty());
    }


    @Test
    @DisplayName("Test Exists By Claim ID - True")
    void testExistsByClaimId_True() {
        boolean exists = adjudicationRepository.existsByClaimId(101L);
        assertTrue(exists);
    }

    @Test
    @DisplayName("Test Exists By Claim ID - False")
    void testExistsByClaimId_False() {
        boolean exists = adjudicationRepository.existsByClaimId(999L);
        assertFalse(exists);
    }


    @Test
    @DisplayName("Test Update Adjudication - Success")
    void testUpdateAdjudication_Success() {
        Optional<Adjudication> found = adjudicationRepository.findById(adjudication.getAdjudicationId());
        assertTrue(found.isPresent());

        Adjudication toUpdate = found.get();
        toUpdate.setDecisionType(Decision.Reject);   // ✅
        toUpdate.setReason("Updated reason");

        Adjudication updated = adjudicationRepository.save(toUpdate);

        assertEquals(Decision.Reject, updated.getDecisionType());
        assertEquals("Updated reason", updated.getReason());
    }


    @Test
    @DisplayName("Test Delete Adjudication - Success")
    void testDeleteAdjudication_Success() {
        adjudicationRepository.delete(adjudication);

        Optional<Adjudication> found = adjudicationRepository.findById(adjudication.getAdjudicationId());
        assertFalse(found.isPresent());
    }

    @Test
    @DisplayName("Test Delete All - Success")
    void testDeleteAll_Success() {
        adjudicationRepository.deleteAll();
        List<Adjudication> result = adjudicationRepository.findAll();
        assertTrue(result.isEmpty());
    }


    @Test
    @DisplayName("Test Find All - Success")
    void testFindAll_Success() {
        List<Adjudication> result = adjudicationRepository.findAll();
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("Test Find All - Multiple Records")
    void testFindAll_MultipleRecords() {
        Adjudication second = Adjudication.builder()
                .claimId(102L)
                .decisionType(Decision.Reject)   // ✅
                .decisionDate(LocalDate.now())
                .approverId(202L)
                .reason("Incomplete documents")
                .build();

        adjudicationRepository.save(second);

        List<Adjudication> result = adjudicationRepository.findAll();
        assertEquals(2, result.size());
    }
}