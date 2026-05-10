package com.claimsurex.policyservice.service;

import com.claimsurex.policyservice.dto.*;
import com.claimsurex.policyservice.client.NotificationServiceClient;
import com.claimsurex.policyservice.client.dto.NotificationRequest;
import com.claimsurex.policyservice.entities.Policy;
import com.claimsurex.policyservice.enums.PolicyStatus;
import com.claimsurex.policyservice.enums.ProductType;
import com.claimsurex.policyservice.exception.DuplicateResourceException;
import com.claimsurex.policyservice.exception.ResourceNotFoundException;
import com.claimsurex.policyservice.repository.PolicyRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of {@link PolicyService}.
 *
 * <p>Uses {@link ModelMapper} with TypeMap rules configured in
 * {@code ModelMapperConfiguration} to handle all entity ↔ DTO
 * mappings automatically.</p>
 *
 * <p>Mapping summary:
 * <ul>
 *   <li>{@code PolicyRequest} → {@code Policy}: fully automatic</li>
 *   <li>{@code Policy} → {@code PolicyResponse}: fully automatic
 *       including nested coverages list</li>
 *   <li>{@code Coverage} → {@code CoverageResponse}: automatic via
 *       TypeMap rule for {@code policyId}</li>
 * </ul>
 * </p>
 */
@Service
@Slf4j
public class PolicyServiceImpl implements PolicyService {

    private final PolicyRepository policyRepository;
    private final ModelMapper mapper;
    private final NotificationServiceClient notificationServiceClient;

    /**
     * Constructor injection of repository and ModelMapper.
     *
     * @param policyRepository repository for Policy DB operations
     * @param mapper           ModelMapper bean from configuration
     */
    @Autowired
    public PolicyServiceImpl(PolicyRepository policyRepository,
                             ModelMapper mapper,
                             NotificationServiceClient notificationServiceClient) {
        this.policyRepository = policyRepository;
        this.mapper = mapper;
        this.notificationServiceClient = notificationServiceClient;
    }

    // ── Mapper Helper ────────────────────────────────────────────────────────

    /**
     * Maps a {@link Policy} entity to a {@link PolicyResponse} DTO.
     *
     * <p>ModelMapper handles everything automatically:
     * <ul>
     *   <li>All flat fields map by matching names</li>
     *   <li>Nested {@code coverages} list maps via the TypeMap rule
     *       registered in {@code ModelMapperConfiguration} which
     *       resolves {@code coverage.policy.policyId} →
     *       {@code CoverageResponse.policyId}</li>
     * </ul>
     * </p>
     *
     * @param policy the entity to map
     * @return fully mapped {@link PolicyResponse}
     */
    private PolicyResponse mapToResponse(Policy policy) {
        return mapper.map(policy, PolicyResponse.class);
    }

    // ── Business Logic Helpers ───────────────────────────────────────────────

    /**
     * Validates that effectiveDate is strictly before expiryDate.
     *
     * @param effectiveDate policy start date
     * @param expiryDate    policy end date
     * @throws IllegalArgumentException if effectiveDate is not before expiryDate
     */
    private void validatePolicyDates(LocalDate effectiveDate, LocalDate expiryDate) {
        if (!effectiveDate.isBefore(expiryDate)) {
            throw new IllegalArgumentException(
                    "Effective date must be before expiry date."
            );
        }
    }

    // ── Create ───────────────────────────────────────────────────────────────

    /**
     * Creates a new policy after validating uniqueness and date range.
     *
     * @param request the incoming request DTO
     * @return saved policy as response DTO
     * @throws DuplicateResourceException if policy number already exists
     * @throws IllegalArgumentException   if dates are invalid
     */
    @Override
    @Transactional
    public PolicyResponse createPolicy(PolicyRequest request) {

        if (policyRepository.existsByPolicyNumber(request.getPolicyNumber())) {
            throw new DuplicateResourceException(
                    "Policy", "policyNumber", request.getPolicyNumber()
            );
        }

        validatePolicyDates(request.getEffectiveDate(), request.getExpiryDate());

        // PolicyRequest → Policy: fully automatic, all field names match
        Policy policy = mapper.map(request, Policy.class);
        Policy saved = policyRepository.save(policy);
        sendPolicyNotification(saved.getCustomerId(),
                "Policy created: " + saved.getPolicyNumber());
        return mapToResponse(saved);
    }

    // ── Read ─────────────────────────────────────────────────────────────────

    /**
     * Retrieves a policy by its database ID.
     *
     * @param policyId the database ID
     * @return found policy as response DTO
     * @throws ResourceNotFoundException if policy not found
     */
    @Override
    @Transactional(readOnly = true)
    public PolicyResponse getPolicyById(Long policyId) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Policy", "policyId", policyId
                ));
        return mapToResponse(policy);
    }

    /**
     * Retrieves a policy by its unique business policy number.
     *
     * @param policyNumber unique policy number e.g. POL-1001
     * @return found policy as response DTO
     * @throws ResourceNotFoundException if policy not found
     */
    @Override
    @Transactional(readOnly = true)
    public PolicyResponse getPolicyByPolicyNumber(String policyNumber) {
        Policy policy = policyRepository.findByPolicyNumber(policyNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Policy", "policyNumber", policyNumber
                ));
        return mapToResponse(policy);
    }

    /**
     * Retrieves all policies in the system.
     *
     * @return list of all policies as response DTOs
     */
    @Override
    @Transactional(readOnly = true)
    public List<PolicyResponse> getAllPolicies() {
        return policyRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all policies belonging to a specific customer.
     *
     * @param customerId the customer ID to filter by
     * @return list of matching policies as response DTOs
     */
    @Override
    @Transactional(readOnly = true)
    public List<PolicyResponse> getPoliciesByCustomerId(Long customerId) {
        return policyRepository.findByCustomerId(customerId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all policies with a specific status.
     *
     * @param status the status to filter by
     * @return list of matching policies as response DTOs
     */
    @Override
    @Transactional(readOnly = true)
    public List<PolicyResponse> getPoliciesByStatus(PolicyStatus status) {
        return policyRepository.findByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all policies of a specific product type.
     *
     * @param productType the product type to filter by
     * @return list of matching policies as response DTOs
     */
    @Override
    @Transactional(readOnly = true)
    public List<PolicyResponse> getPoliciesByProductType(ProductType productType) {
        return policyRepository.findByProductType(productType)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ── Update ───────────────────────────────────────────────────────────────

    /**
     * Fully updates an existing policy.
     *
     * @param policyId the ID of the policy to update
     * @param request  updated data
     * @return updated policy as response DTO
     * @throws ResourceNotFoundException  if policy not found
     * @throws DuplicateResourceException if new policy number already taken
     * @throws IllegalArgumentException   if dates are invalid
     */
    @Override
    @Transactional
    public PolicyResponse updatePolicy(Long policyId, PolicyRequest request) {

        Policy existing = policyRepository.findById(policyId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Policy", "policyId", policyId
                ));

        if (!existing.getPolicyNumber().equals(request.getPolicyNumber()) &&
                policyRepository.existsByPolicyNumber(request.getPolicyNumber())) {
            throw new DuplicateResourceException(
                    "Policy", "policyNumber", request.getPolicyNumber()
            );
        }

        validatePolicyDates(request.getEffectiveDate(), request.getExpiryDate());

        // Maps all matching fields from request onto existing entity
        // Preserves policyId and coverages since they are not in PolicyRequest
        mapper.map(request, existing);

        Policy updated = policyRepository.save(existing);
        sendPolicyNotification(updated.getCustomerId(),
                "Policy updated: " + updated.getPolicyNumber());
        return mapToResponse(updated);
    }

    /**
     * Updates only the status of an existing policy.
     *
     * @param policyId the ID of the policy to update
     * @param request  new status
     * @return updated policy as response DTO
     * @throws ResourceNotFoundException if policy not found
     * @throws IllegalArgumentException  if trying to reactivate a cancelled policy
     */
    @Override
    @Transactional
    public PolicyResponse updatePolicyStatus(Long policyId,
                                             PolicyStatusUpdateRequest request) {

        Policy existing = policyRepository.findById(policyId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Policy", "policyId", policyId
                ));

        if (existing.getStatus() == PolicyStatus.CANCELLED &&
                request.getStatus() != PolicyStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "A cancelled policy cannot be reactivated."
            );
        }

        existing.setStatus(request.getStatus());
        Policy updated = policyRepository.save(existing);
        sendPolicyNotification(updated.getCustomerId(),
                "Policy status updated to " + updated.getStatus() + ": " + updated.getPolicyNumber());
        return mapToResponse(updated);
    }

    // ── Delete ───────────────────────────────────────────────────────────────

    /**
     * Deletes a policy and all its associated coverages.
     *
     * @param policyId the ID of the policy to delete
     * @throws ResourceNotFoundException if policy not found
     */
    @Override
    @Transactional
    public void deletePolicy(Long policyId) {
        Policy existing = policyRepository.findById(policyId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Policy", "policyId", policyId
                ));
        sendPolicyNotification(existing.getCustomerId(),
                "Policy deleted: " + existing.getPolicyNumber());
        policyRepository.delete(existing);
    }

    private void sendPolicyNotification(Long userId, String message) {
        try {
            NotificationRequest request = NotificationRequest.builder()
                    .userId(userId)
                    .message(message)
                    .category("CLAIM")
                    .status("UNREAD")
                    .build();
            notificationServiceClient.sendNotification(request);
        } catch (FeignException ex) {
            log.warn("Notification service unavailable while sending policy event: {}", ex.getMessage());
        }
    }
}
