package com.claimsurex.claimassessment.repository;

import com.claimsurex.claimassessment.entity.Investigation;
import com.claimsurex.claimassessment.enums.InvestigationStatus;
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
public class InvestigationRepositoryTest {

    @Autowired
    private InvestigationRepository investigationRepository;

    @BeforeEach
    public void setUp() {
        Investigation investigation1 = new Investigation();
        investigation1.setClaimId(1L);
        investigation1.setInvestigatorId(201L);
        investigation1.setInvestigationDate(
                LocalDate.now().minusDays(5));
        investigation1.setFindings(
                "Suspicious activity found at claim site");
        investigation1.setRiskScore(8);
        investigation1.setStatus(
                InvestigationStatus.IN_PROGRESS);
        investigationRepository.save(investigation1);

        Investigation investigation2 = new Investigation();
        investigation2.setClaimId(1L);
        investigation2.setInvestigatorId(202L);
        investigation2.setInvestigationDate(
                LocalDate.now().minusDays(3));
        investigation2.setFindings(
                "Further review needed for this claim");
        investigation2.setRiskScore(9);
        investigation2.setStatus(InvestigationStatus.OPEN);
        investigationRepository.save(investigation2);

        Investigation investigation3 = new Investigation();
        investigation3.setClaimId(2L);
        investigation3.setInvestigatorId(201L);
        investigation3.setInvestigationDate(
                LocalDate.now().minusDays(1));
        investigation3.setFindings(
                "No suspicious activity found here");
        investigation3.setRiskScore(4);
        investigation3.setStatus(InvestigationStatus.CLOSED);
        investigationRepository.save(investigation3);
    }

    @AfterEach
    public void tearDown() {
        investigationRepository.deleteAll();
    }

    @Test
    public void testFindByClaimId_ReturnsTwoInvestigations() {
        List<Investigation> result =
                investigationRepository.findByClaimId(1L);

        assertNotNull(result);
        assertEquals(2, result.size());
        for (Investigation investigation : result) {
            assertEquals(1L, investigation.getClaimId());
        }
    }

    @Test
    public void testFindByStatus_ReturnsClosedInvestigation() {
        List<Investigation> result =
                investigationRepository.findByStatus(
                        InvestigationStatus.CLOSED);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(InvestigationStatus.CLOSED,
                result.get(0).getStatus());
    }

    @Test
    public void testFindByInvestigatorId_ReturnsTwoInvestigations() {
        List<Investigation> result =
                investigationRepository
                        .findByInvestigatorId(201L);

        assertNotNull(result);
        assertEquals(2, result.size());
        for (Investigation investigation : result) {
            assertEquals(201L,
                    investigation.getInvestigatorId());
        }
    }

    @Test
    public void testFindByRiskScoreGreaterThanEqual_ReturnsHighRisk() {
        List<Investigation> result =
                investigationRepository
                        .findByRiskScoreGreaterThanEqual(7);

        assertNotNull(result);
        assertEquals(2, result.size());
        for (Investigation investigation : result) {
            assertTrue(investigation.getRiskScore() >= 7);
        }
    }
}