package com.claimsurex.policyservice.service;

import com.claimsurex.policyservice.dto.CoverageRequest;
import com.claimsurex.policyservice.dto.CoverageResponse;
import com.claimsurex.policyservice.entities.Coverage;
import com.claimsurex.policyservice.entities.Policy;
import com.claimsurex.policyservice.exception.ResourceNotFoundException;
import com.claimsurex.policyservice.repository.CoverageRepository;
import com.claimsurex.policyservice.repository.PolicyRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of {@link CoverageService}.
 *
 * <p>Uses {@link ModelMapper} with TypeMap rules to handle all
 * entity ↔ DTO mappings. The two TypeMap rules registered in
 * {@code ModelMapperConfiguration} handle the only mismatches:</p>
 *
 * <ul>
 *   <li>{@code Coverage.policy.policyId} → {@code CoverageResponse.policyId}</li>
 *   <li>Skip {@code Coverage.policy} on {@code CoverageRequest} → {@code Coverage}
 *       mapping — service sets it manually after DB fetch</li>
 * </ul>
 */
@Service
public class CoverageServiceImpl implements CoverageService {

    private final CoverageRepository coverageRepository;
    private final PolicyRepository policyRepository;
    private final ModelMapper mapper;

    /**
     * Constructor injection of repositories and ModelMapper.
     *
     * @param coverageRepository repository for Coverage DB operations
     * @param policyRepository   repository for Policy DB operations
     * @param mapper             ModelMapper bean from configuration
     */
    @Autowired
    public CoverageServiceImpl(CoverageRepository coverageRepository,
                               PolicyRepository policyRepository,
                               ModelMapper mapper) {
        this.coverageRepository = coverageRepository;
        this.policyRepository = policyRepository;
        this.mapper = mapper;
    }

    // ── Mapper Helper ────────────────────────────────────────────────────────

    /**
     * Maps a {@link Coverage} entity to a {@link CoverageResponse} DTO.
     *
     * <p>ModelMapper resolves {@code coverage.policy.policyId} →
     * {@code CoverageResponse.policyId} automatically via the
     * TypeMap rule registered in {@code ModelMapperConfiguration}.</p>
     *
     * @param coverage the entity to map
     * @return fully mapped {@link CoverageResponse}
     */
    private CoverageResponse mapToResponse(Coverage coverage) {
        return mapper.map(coverage, CoverageResponse.class);
    }

    // ── Create ───────────────────────────────────────────────────────────────

    /**
     * Creates a new coverage linked to an existing policy.
     *
     * @param request incoming request DTO
     * @return saved coverage as response DTO
     * @throws ResourceNotFoundException if linked policy does not exist
     * @throws IllegalArgumentException  if deductible exceeds limit amount
     */
    @Override
    @Transactional
    public CoverageResponse createCoverage(CoverageRequest request) {

        Policy policy = policyRepository.findById(request.getPolicyId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Policy", "policyId", request.getPolicyId()
                ));

        if (request.getDeductible().compareTo(request.getLimitAmount()) > 0) {
            throw new IllegalArgumentException(
                    "Deductible cannot be greater than the limit amount."
            );
        }

        // CoverageRequest → Coverage: TypeMap rule skips 'policy' field
        Coverage coverage = mapper.map(request, Coverage.class);

        // Set full Policy object manually — TypeMap skipped it above
        // because CoverageRequest only has policyId (Long), not a Policy object
        coverage.setPolicy(policy);

        Coverage saved = coverageRepository.save(coverage);
        return mapToResponse(saved);
    }

    // ── Read ─────────────────────────────────────────────────────────────────

    /**
     * Retrieves a coverage by its database ID.
     *
     * @param coverageId the database ID
     * @return found coverage as response DTO
     * @throws ResourceNotFoundException if coverage not found
     */
    @Override
    @Transactional(readOnly = true)
    public CoverageResponse getCoverageById(Long coverageId) {
        Coverage coverage = coverageRepository.findById(coverageId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Coverage", "coverageId", coverageId
                ));
        return mapToResponse(coverage);
    }

    /**
     * Retrieves all coverages belonging to a specific policy.
     *
     * @param policyId the ID of the policy
     * @return list of coverages as response DTOs
     * @throws ResourceNotFoundException if policy not found
     */
    @Override
    @Transactional(readOnly = true)
    public List<CoverageResponse> getCoveragesByPolicyId(Long policyId) {

        if (!policyRepository.existsById(policyId)) {
            throw new ResourceNotFoundException(
                    "Policy", "policyId", policyId
            );
        }

        return coverageRepository.findByPolicy_PolicyId(policyId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all coverages in the system.
     *
     * @return list of all coverages as response DTOs
     */
    @Override
    @Transactional(readOnly = true)
    public List<CoverageResponse> getAllCoverages() {
        return coverageRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ── Update ───────────────────────────────────────────────────────────────

    /**
     * Fully updates an existing coverage.
     *
     * @param coverageId the ID of the coverage to update
     * @param request    updated data
     * @return updated coverage as response DTO
     * @throws ResourceNotFoundException if coverage or linked policy not found
     * @throws IllegalArgumentException  if deductible exceeds limit amount
     */
    @Override
    @Transactional
    public CoverageResponse updateCoverage(Long coverageId, CoverageRequest request) {

        Coverage existing = coverageRepository.findById(coverageId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Coverage", "coverageId", coverageId
                ));

        Policy policy = policyRepository.findById(request.getPolicyId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Policy", "policyId", request.getPolicyId()
                ));

        if (request.getDeductible().compareTo(request.getLimitAmount()) > 0) {
            throw new IllegalArgumentException(
                    "Deductible cannot be greater than the limit amount."
            );
        }

        // Maps all matching fields onto existing entity
        // TypeMap rule skips 'policy' — set manually below
        mapper.map(request, existing);

        // Set full Policy object manually after mapping
        existing.setPolicy(policy);

        Coverage updated = coverageRepository.save(existing);
        return mapToResponse(updated);
    }

    // ── Delete ───────────────────────────────────────────────────────────────

    /**
     * Deletes a coverage by its ID.
     *
     * @param coverageId the ID of the coverage to delete
     * @throws ResourceNotFoundException if coverage not found
     */
    @Override
    @Transactional
    public void deleteCoverage(Long coverageId) {
        Coverage existing = coverageRepository.findById(coverageId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Coverage", "coverageId", coverageId
                ));
        coverageRepository.delete(existing);
    }
}