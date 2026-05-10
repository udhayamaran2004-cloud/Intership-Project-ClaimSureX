package com.claimsurex.claimassessment.service;

import com.claimsurex.claimassessment.client.FraudCheckServiceClient;
import com.claimsurex.claimassessment.client.FnolServiceClient;
import com.claimsurex.claimassessment.client.NotificationServiceClient;
import com.claimsurex.claimassessment.client.dto.FnolClaimResponse;
import com.claimsurex.claimassessment.client.dto.NotificationRequest;
import com.claimsurex.claimassessment.dto.FraudCheckRequestDTO;
import com.claimsurex.claimassessment.dto.FraudCheckResponseDTO;
import com.claimsurex.claimassessment.entity.Assessment;
import com.claimsurex.claimassessment.enums.AssessmentStatus;
import com.claimsurex.claimassessment.exception.ResourceNotFoundException;
import com.claimsurex.claimassessment.repository.AssessmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import feign.FeignException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

@Service
public class AssessmentServiceImpl implements AssessmentService {

    private static final Logger logger = Logger.getLogger(AssessmentServiceImpl.class.getName());

    private final AssessmentRepository assessmentRepository;
    private final FraudCheckServiceClient fraudCheckServiceClient;
    private final FnolServiceClient fnolServiceClient;
    private final NotificationServiceClient notificationServiceClient;

    // ── Maximum allowed estimated loss ────────────────────
    private static final BigDecimal MAX_ESTIMATED_LOSS =
            new BigDecimal("10000000");

    // ── Maximum active assessments per assessor ───────────
    private static final int MAX_ACTIVE_ASSESSMENTS_PER_ASSESSOR = 5;

    @Autowired
    public AssessmentServiceImpl(
            AssessmentRepository assessmentRepository,
            FraudCheckServiceClient fraudCheckServiceClient,
            FnolServiceClient fnolServiceClient,
            NotificationServiceClient notificationServiceClient) {
        this.assessmentRepository = assessmentRepository;
        this.fraudCheckServiceClient = fraudCheckServiceClient;
        this.fnolServiceClient = fnolServiceClient;
        this.notificationServiceClient = notificationServiceClient;
    }

    // ── Create ────────────────────────────────────────────
    @Override
    public Assessment createAssessment(Assessment assessment) {

        validateClaimExistsInFnol(assessment.getClaimId());

        // Business Rule 1:
        // No duplicate assessment for same claim + assessor + date
        List<Assessment> existing =
                assessmentRepository.findByClaimId(assessment.getClaimId());

        for (Assessment existingAssessment : existing) {
            if (existingAssessment.getAssessorId().equals(
                    assessment.getAssessorId())
                    && existingAssessment.getAssessmentDate().equals(
                    assessment.getAssessmentDate())) {
                throw new IllegalArgumentException(
                        "An assessment for claim id: "
                                + assessment.getClaimId()
                                + " by assessor id: "
                                + assessment.getAssessorId()
                                + " on date: "
                                + assessment.getAssessmentDate()
                                + " already exists");
            }
        }

        // Business Rule 2:
        // Estimated loss must be greater than 0
        if (assessment.getEstimatedLoss().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Estimated loss must be greater than 0");
        }

        // Business Rule 3:
        // Estimated loss cannot exceed 10,000,000
        if (assessment.getEstimatedLoss().compareTo(MAX_ESTIMATED_LOSS) > 0) {
            throw new IllegalArgumentException(
                    "Estimated loss cannot exceed 10,000,000");
        }

        // Business Rule 4:
        // Assessment date cannot be in the future
        if (assessment.getAssessmentDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Assessment date cannot be in the future");
        }

        // Business Rule 5:
        // Cannot assign assessor to more than 5 active assessments
        int activeCount = assessmentRepository.countByAssessorIdAndStatus(
                assessment.getAssessorId(), AssessmentStatus.PENDING);

        int inProgressCount = assessmentRepository.countByAssessorIdAndStatus(
                assessment.getAssessorId(), AssessmentStatus.IN_PROGRESS);

        if (activeCount + inProgressCount >= MAX_ACTIVE_ASSESSMENTS_PER_ASSESSOR) {
            throw new IllegalArgumentException(
                    "Assessor id: "
                            + assessment.getAssessorId()
                            + " already has "
                            + MAX_ACTIVE_ASSESSMENTS_PER_ASSESSOR
                            + " active assessments. Cannot assign more.");
        }

        // Business Rule 6:
        // New assessment always starts as PENDING
        assessment.setStatus(AssessmentStatus.PENDING);

        Assessment saved = assessmentRepository.save(assessment);
        sendNotification(saved.getAssessorId(),
                "A new assessment #" + saved.getAssessmentId() + " has been assigned to you for claim #" + saved.getClaimId() + ".",
                "ASSESSMENT");
        return saved;
    }

    // ── Get All ───────────────────────────────────────────
    @Override
    public List<Assessment> getAllAssessments() {
        List<Assessment> assessments = assessmentRepository.findAll();

        if (assessments.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No assessments found");
        }

        List<Assessment> assessmentList = new ArrayList<>();
        for (Assessment assessment : assessments) {
            assessmentList.add(assessment);
        }
        return assessmentList;
    }

    // ── Get By ID ─────────────────────────────────────────
    @Override
    public Assessment getAssessmentById(Long id) {
        Optional<Assessment> assessment =
                assessmentRepository.findById(id);

        if (!assessment.isPresent()) {
            throw new ResourceNotFoundException(
                    "Assessment not found with id: " + id);
        }

        return assessment.get();
    }

    // ── Get By Claim ID ───────────────────────────────────
    @Override
    public List<Assessment> getAssessmentsByClaimId(Long claimId) {
        List<Assessment> assessments =
                assessmentRepository.findByClaimId(claimId);

        if (assessments.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No assessments found for claim id: " + claimId);
        }

        List<Assessment> assessmentList = new ArrayList<>();
        for (Assessment assessment : assessments) {
            assessmentList.add(assessment);
        }
        return assessmentList;
    }

    // ── Get By Status ─────────────────────────────────────
    @Override
    public List<Assessment> getAssessmentsByStatus(AssessmentStatus status) {
        List<Assessment> assessments =
                assessmentRepository.findByStatus(status);

        if (assessments.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No assessments found with status: " + status);
        }

        List<Assessment> assessmentList = new ArrayList<>();
        for (Assessment assessment : assessments) {
            assessmentList.add(assessment);
        }
        return assessmentList;
    }

    // ── Update ────────────────────────────────────────────
    @Override
    public Assessment updateAssessment(Long id, Assessment assessment) {
        Optional<Assessment> assessmentFound =
                assessmentRepository.findById(id);

        if (!assessmentFound.isPresent()) {
            throw new ResourceNotFoundException(
                    "Assessment not found with id: " + id);
        }

        Assessment existing = assessmentFound.get();

        // Business Rule 7:
        // Cannot update a COMPLETED assessment
        if (existing.getStatus() == AssessmentStatus.COMPLETED) {
            throw new IllegalArgumentException(
                    "Cannot update a completed assessment with id: " + id);
        }

        // Business Rule 8:
        // Cannot change assessor on existing assessment
        if (!existing.getAssessorId().equals(assessment.getAssessorId())) {
            throw new IllegalArgumentException(
                    "Cannot change assessor on an existing assessment");
        }

        // Business Rule 9:
        // Estimated loss must be greater than 0
        if (assessment.getEstimatedLoss().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Estimated loss must be greater than 0");
        }

        // Business Rule 10:
        // Estimated loss cannot exceed 10,000,000
        if (assessment.getEstimatedLoss().compareTo(MAX_ESTIMATED_LOSS) > 0) {
            throw new IllegalArgumentException(
                    "Estimated loss cannot exceed 10,000,000");
        }

        // Business Rule 11:
        // Notes are mandatory when status is COMPLETED
        if (assessment.getStatus() == AssessmentStatus.COMPLETED) {
            if (assessment.getNotes() == null
                    || assessment.getNotes().trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Notes are mandatory when completing an assessment");
            }
        }

        // Business Rule 12:
        // Status cannot go backwards
        // PENDING → IN_PROGRESS → COMPLETED only forward allowed
        if (existing.getStatus() == AssessmentStatus.IN_PROGRESS
                && assessment.getStatus() == AssessmentStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Cannot move status backwards "
                            + "from IN_PROGRESS to PENDING");
        }

        existing.setClaimId(assessment.getClaimId());
        existing.setAssessmentDate(assessment.getAssessmentDate());
        existing.setEstimatedLoss(assessment.getEstimatedLoss());
        existing.setNotes(assessment.getNotes());
        existing.setStatus(assessment.getStatus());

        Assessment updated = assessmentRepository.save(existing);
        if (updated.getStatus() == AssessmentStatus.COMPLETED) {
            sendNotification(updated.getAssessorId(),
                    "Assessment #" + updated.getAssessmentId() + " for claim #" + updated.getClaimId() + " has been completed.",
                    "ASSESSMENT");
        }
        return updated;
    }

    // ── Delete ────────────────────────────────────────────
    @Override
    public void deleteAssessment(Long id) {
        Optional<Assessment> assessment =
                assessmentRepository.findById(id);

        if (assessment.isPresent()) {

            // Business Rule 13:
            // Cannot delete a COMPLETED assessment
            if (assessment.get().getStatus() == AssessmentStatus.COMPLETED) {
                throw new IllegalArgumentException(
                        "Cannot delete a completed assessment with id: "
                                + id);
            }

            assessmentRepository.deleteById(id);

        } else {
            throw new ResourceNotFoundException(
                    "Assessment not found with id: " + id);
        }
    }

    // ── Computation 1: Total Estimated Loss ───────────────
    @Override
    public BigDecimal getTotalEstimatedLossByClaimId(Long claimId) {

        // Check if any assessments exist for this claim
        List<Assessment> assessments =
                assessmentRepository.findByClaimId(claimId);

        if (assessments.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No assessments found for claim id: " + claimId);
        }

        // Add up only COMPLETED assessments
        // PENDING and IN_PROGRESS are not verified yet
        // so we do not include them in the total
        BigDecimal total = assessmentRepository
                .getTotalEstimatedLossByClaimId(
                        claimId,
                        AssessmentStatus.COMPLETED);

        return total;
    }

    /**
     * Helper method to get fraud checks from Fraud Service
     * This method calls the Fraud Service via Feign client
     * to retrieve fraud check information for a claim
     */
    public List<FraudCheckResponseDTO> getFraudChecksByClaimIdFromFraudService(Long claimId) {
        try {
            ResponseEntity<List<FraudCheckResponseDTO>> response =
                    fraudCheckServiceClient.getFraudChecksByClaimId(claimId);

            if (response.getStatusCode().is2xxSuccessful()
                    && response.getBody() != null) {
                logger.info("Successfully retrieved fraud checks from Fraud Service for claim ID: " + claimId);
                return response.getBody();
            } else {
                logger.warning("Fraud Service returned unsuccessful status for claim ID: " + claimId);
                return new ArrayList<>();
            }
        } catch (Exception e) {
            logger.warning("Error retrieving fraud checks from Fraud Service: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Helper method to create fraud check in Fraud Service
     * This method calls the Fraud Service via Feign client
     * to create a new fraud check for a claim
     */
    public FraudCheckResponseDTO createFraudCheckInFraudService(FraudCheckRequestDTO fraudCheckRequest) {
        try {
            ResponseEntity<FraudCheckResponseDTO> response =
                    fraudCheckServiceClient.createFraudCheck(fraudCheckRequest);

            if (response.getStatusCode().is2xxSuccessful()
                    && response.getBody() != null) {
                logger.info("Successfully created fraud check in Fraud Service for claim ID: " + fraudCheckRequest.getClaimId());
                return response.getBody();
            } else {
                logger.warning("Fraud Service returned unsuccessful status while creating fraud check");
                throw new RuntimeException("Failed to create fraud check in Fraud Service");
            }
        } catch (Exception e) {
            logger.warning("Error creating fraud check in Fraud Service: " + e.getMessage());
            throw new RuntimeException("Error creating fraud check: " + e.getMessage());
        }
    }

    private void sendNotification(Long userId, String message, String category) {
        try {
            NotificationRequest request = NotificationRequest.builder()
                    .userId(userId)
                    .message(message)
                    .category(category)
                    .status("UNREAD")
                    .build();
            notificationServiceClient.sendNotification(request);
            logger.info("Notification sent to userId: " + userId);
        } catch (Exception ex) {
            logger.warning("Failed to send notification to userId: " + userId + ". Cause: " + ex.getMessage());
        }
    }

    private void validateClaimExistsInFnol(Long claimId) {
        try {
            FnolClaimResponse claim = fnolServiceClient.getClaimById(claimId);
            if (claim == null || claim.getClaimId() == null) {
                throw new ResourceNotFoundException("Claim not found with id: " + claimId);
            }
        } catch (FeignException.NotFound ex) {
            throw new ResourceNotFoundException("Claim not found with id: " + claimId);
        } catch (FeignException ex) {
            throw new IllegalArgumentException("FNOL service is currently unavailable");
        }
    }
}