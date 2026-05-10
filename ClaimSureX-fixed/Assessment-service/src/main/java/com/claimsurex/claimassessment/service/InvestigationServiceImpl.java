package com.claimsurex.claimassessment.service;

import com.claimsurex.claimassessment.entity.Investigation;
import com.claimsurex.claimassessment.enums.InvestigationStatus;
import com.claimsurex.claimassessment.exception.ResourceNotFoundException;
import com.claimsurex.claimassessment.repository.InvestigationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class InvestigationServiceImpl implements InvestigationService {

    private final InvestigationRepository investigationRepository;

    // ── High risk threshold ───────────────────────────────
    // Any investigation with riskScore >= 7
    // is considered high risk
    private static final int HIGH_RISK_THRESHOLD = 7;

    // ── Maximum active investigations per investigator ────
    private static final int MAX_ACTIVE_INVESTIGATIONS = 3;

    // ── Minimum findings length ───────────────────────────
    private static final int MIN_FINDINGS_LENGTH = 20;

    @Autowired
    public InvestigationServiceImpl(
            InvestigationRepository investigationRepository) {
        this.investigationRepository = investigationRepository;
    }

    // ── Create ────────────────────────────────────────────
    @Override
    public Investigation createInvestigation(Investigation investigation) {

        // Business Rule 1:
        // No duplicate investigation for same
        // claim + investigator + date
        List<Investigation> existing =
                investigationRepository.findByClaimId(
                        investigation.getClaimId());

        for (Investigation existingInvestigation : existing) {
            if (existingInvestigation.getInvestigatorId().equals(
                    investigation.getInvestigatorId())
                    && existingInvestigation.getInvestigationDate().equals(
                    investigation.getInvestigationDate())) {
                throw new IllegalArgumentException(
                        "An investigation for claim id: "
                                + investigation.getClaimId()
                                + " by investigator id: "
                                + investigation.getInvestigatorId()
                                + " on date: "
                                + investigation.getInvestigationDate()
                                + " already exists");
            }
        }

        // Business Rule 2:
        // Risk score must be between 1 and 10
        if (investigation.getRiskScore() < 1
                || investigation.getRiskScore() > 10) {
            throw new IllegalArgumentException(
                    "Risk score must be between 1 and 10");
        }

        // Business Rule 3:
        // Investigation date cannot be in the future
        if (investigation.getInvestigationDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Investigation date cannot be in the future");
        }

        // Business Rule 4:
        // Cannot assign investigator to more than
        // 3 active investigations
        List<Investigation> openInvestigations =
                investigationRepository.findByInvestigatorId(
                        investigation.getInvestigatorId());

        int activeCount = 0;
        for (Investigation inv : openInvestigations) {
            if (inv.getStatus() == InvestigationStatus.OPEN
                    || inv.getStatus() == InvestigationStatus.IN_PROGRESS) {
                activeCount++;
            }
        }

        if (activeCount >= MAX_ACTIVE_INVESTIGATIONS) {
            throw new IllegalArgumentException(
                    "Investigator id: "
                            + investigation.getInvestigatorId()
                            + " already has "
                            + MAX_ACTIVE_INVESTIGATIONS
                            + " active investigations."
                            + " Cannot assign more.");
        }

        // Business Rule 5:
        // Findings must be at least 20 characters
        // if provided
        if (investigation.getFindings() != null
                && !investigation.getFindings().trim().isEmpty()) {
            if (investigation.getFindings().trim().length()
                    < MIN_FINDINGS_LENGTH) {
                throw new IllegalArgumentException(
                        "Findings must be at least "
                                + MIN_FINDINGS_LENGTH
                                + " characters");
            }
        }

        // Business Rule 6:
        // New investigation always starts as OPEN
        investigation.setStatus(InvestigationStatus.OPEN);

        // Business Rule 7:
        // High risk score >= 7 auto sets
        // status to IN_PROGRESS
        // High risk claims need immediate attention
        if (investigation.getRiskScore() >= HIGH_RISK_THRESHOLD) {
            investigation.setStatus(InvestigationStatus.IN_PROGRESS);
        }

        return investigationRepository.save(investigation);
    }

    // ── Get All ───────────────────────────────────────────
    @Override
    public List<Investigation> getAllInvestigations() {
        List<Investigation> investigations =
                investigationRepository.findAll();

        if (investigations.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No investigations found");
        }

        List<Investigation> investigationList = new ArrayList<>();
        for (Investigation investigation : investigations) {
            investigationList.add(investigation);
        }
        return investigationList;
    }

    // ── Get By ID ─────────────────────────────────────────
    @Override
    public Investigation getInvestigationById(Long id) {
        Optional<Investigation> investigation =
                investigationRepository.findById(id);

        if (!investigation.isPresent()) {
            throw new ResourceNotFoundException(
                    "Investigation not found with id: " + id);
        }

        return investigation.get();
    }

    // ── Get By Claim ID ───────────────────────────────────
    @Override
    public List<Investigation> getInvestigationsByClaimId(Long claimId) {
        List<Investigation> investigations =
                investigationRepository.findByClaimId(claimId);

        if (investigations.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No investigations found for claim id: "
                            + claimId);
        }

        List<Investigation> investigationList = new ArrayList<>();
        for (Investigation investigation : investigations) {
            investigationList.add(investigation);
        }
        return investigationList;
    }

    // ── Get By Status ─────────────────────────────────────
    @Override
    public List<Investigation> getInvestigationsByStatus(
            InvestigationStatus status) {
        List<Investigation> investigations =
                investigationRepository.findByStatus(status);

        if (investigations.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No investigations found with status: "
                            + status);
        }

        List<Investigation> investigationList = new ArrayList<>();
        for (Investigation investigation : investigations) {
            investigationList.add(investigation);
        }
        return investigationList;
    }

    // ── Get High Risk ─────────────────────────────────────
    @Override
    public List<Investigation> getHighRiskInvestigations(
            Integer minRiskScore) {

        // Business Rule 8:
        // minRiskScore filter must be between 1 and 10
        if (minRiskScore < 1 || minRiskScore > 10) {
            throw new IllegalArgumentException(
                    "Risk score filter must be between 1 and 10");
        }

        List<Investigation> investigations =
                investigationRepository
                        .findByRiskScoreGreaterThanEqual(minRiskScore);

        if (investigations.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No investigations found with risk score >= "
                            + minRiskScore);
        }

        List<Investigation> investigationList = new ArrayList<>();
        for (Investigation investigation : investigations) {
            investigationList.add(investigation);
        }
        return investigationList;
    }

    // ── Update ────────────────────────────────────────────
    @Override
    public Investigation updateInvestigation(Long id,
                                             Investigation investigation) {
        Optional<Investigation> investigationFound =
                investigationRepository.findById(id);

        if (!investigationFound.isPresent()) {
            throw new ResourceNotFoundException(
                    "Investigation not found with id: " + id);
        }

        Investigation existing = investigationFound.get();

        // Business Rule 9:
        // Cannot update a CLOSED investigation
        if (existing.getStatus() == InvestigationStatus.CLOSED) {
            throw new IllegalArgumentException(
                    "Cannot update a closed investigation"
                            + " with id: " + id);
        }

        // Business Rule 10:
        // Cannot close investigation without findings
        if (investigation.getStatus() == InvestigationStatus.CLOSED) {
            if (investigation.getFindings() == null
                    || investigation.getFindings().trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Cannot close investigation"
                                + " without providing findings");
            }
        }

        // Business Rule 11:
        // Findings must be at least 20 characters
        // if provided
        if (investigation.getFindings() != null
                && !investigation.getFindings().trim().isEmpty()) {
            if (investigation.getFindings().trim().length()
                    < MIN_FINDINGS_LENGTH) {
                throw new IllegalArgumentException(
                        "Findings must be at least "
                                + MIN_FINDINGS_LENGTH
                                + " characters");
            }
        }

        // Business Rule 12:
        // Cannot change investigator once IN_PROGRESS
        if (existing.getStatus() == InvestigationStatus.IN_PROGRESS) {
            if (!existing.getInvestigatorId().equals(
                    investigation.getInvestigatorId())) {
                throw new IllegalArgumentException(
                        "Cannot change investigator"
                                + " once investigation is IN_PROGRESS");
            }
        }

        // Business Rule 13:
        // Risk score cannot be downgraded
        // by more than 2 points in single update
        if (investigation.getRiskScore() < existing.getRiskScore() - 2) {
            throw new IllegalArgumentException(
                    "Risk score cannot be downgraded"
                            + " by more than 2 points."
                            + " Current score: "
                            + existing.getRiskScore()
                            + " Minimum allowed: "
                            + (existing.getRiskScore() - 2));
        }

        // Business Rule 14:
        // Status cannot go backwards
        // OPEN → IN_PROGRESS → CLOSED only forward
        if (existing.getStatus() == InvestigationStatus.IN_PROGRESS
                && investigation.getStatus()
                == InvestigationStatus.OPEN) {
            throw new IllegalArgumentException(
                    "Cannot move status backwards"
                            + " from IN_PROGRESS to OPEN");
        }

        existing.setClaimId(investigation.getClaimId());
        existing.setInvestigatorId(investigation.getInvestigatorId());
        existing.setInvestigationDate(
                investigation.getInvestigationDate());
        existing.setFindings(investigation.getFindings());
        existing.setRiskScore(investigation.getRiskScore());
        existing.setStatus(investigation.getStatus());

        return investigationRepository.save(existing);
    }

    // ── Delete ────────────────────────────────────────────
    @Override
    public void deleteInvestigation(Long id) {
        Optional<Investigation> investigation =
                investigationRepository.findById(id);

        if (investigation.isPresent()) {

            // Business Rule 15:
            // Cannot delete a CLOSED investigation
            if (investigation.get().getStatus()
                    == InvestigationStatus.CLOSED) {
                throw new IllegalArgumentException(
                        "Cannot delete a closed investigation"
                                + " with id: " + id);
            }

            investigationRepository.deleteById(id);

        } else {
            throw new ResourceNotFoundException(
                    "Investigation not found with id: " + id);
        }
    }
}