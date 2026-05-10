package com.claimsurex.settlementpaymentservice.service;

import com.claimsurex.settlementpaymentservice.dto.RecoveryRequestDTO;
import com.claimsurex.settlementpaymentservice.dto.RecoveryResponseDTO;
import com.claimsurex.settlementpaymentservice.entity.Recovery;
import com.claimsurex.settlementpaymentservice.exception.ResourceNotFoundException;
import com.claimsurex.settlementpaymentservice.repository.RecoveryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecoveryServiceImpl implements RecoveryService {

    private final RecoveryRepository recoveryRepository;
    private final ModelMapper modelMapper; // Injected from ModelMapperConfig

    // -------------------- CREATE --------------------
    @Override
    public RecoveryResponseDTO createRecovery(RecoveryRequestDTO requestDTO) {
        log.info("Creating recovery for claimId: {}", requestDTO.getClaimId());

        Recovery recovery = modelMapper.map(requestDTO, Recovery.class);
        Recovery saved = recoveryRepository.save(recovery);

        log.info("Recovery created with ID: {}", saved.getRecoveryId());
        return modelMapper.map(saved, RecoveryResponseDTO.class);
    }

    // -------------------- GET BY ID --------------------
    @Override
    public RecoveryResponseDTO getRecoveryById(Long recoveryId) {
        log.info("Fetching recovery with ID: {}", recoveryId);

        Recovery recovery = recoveryRepository.findById(recoveryId)
                .orElseThrow(() -> new ResourceNotFoundException("Recovery", recoveryId));

        return modelMapper.map(recovery, RecoveryResponseDTO.class);
    }

    // -------------------- GET ALL --------------------
    @Override
    public List<RecoveryResponseDTO> getAllRecoveries() {
        log.info("Fetching all recoveries");

        return recoveryRepository.findAll()
                .stream()
                .map(r -> modelMapper.map(r, RecoveryResponseDTO.class))
                .collect(Collectors.toList());
    }

    // -------------------- GET BY CLAIM ID --------------------
    @Override
    public List<RecoveryResponseDTO> getRecoveriesByClaimId(Long claimId) {
        log.info("Fetching recoveries for claimId: {}", claimId);

        return recoveryRepository.findByClaimId(claimId)
                .stream()
                .map(r -> modelMapper.map(r, RecoveryResponseDTO.class))
                .collect(Collectors.toList());
    }

    // -------------------- GET BY TYPE --------------------
    @Override
    public List<RecoveryResponseDTO> getRecoveriesByType(Recovery.RecoveryType recoveryType) {
        log.info("Fetching recoveries with type: {}", recoveryType);

        return recoveryRepository.findByRecoveryType(recoveryType)
                .stream()
                .map(r -> modelMapper.map(r, RecoveryResponseDTO.class))
                .collect(Collectors.toList());
    }

    // -------------------- GET BY STATUS --------------------
    @Override
    public List<RecoveryResponseDTO> getRecoveriesByStatus(Recovery.RecoveryStatus status) {
        log.info("Fetching recoveries with status: {}", status);

        return recoveryRepository.findByStatus(status)
                .stream()
                .map(r -> modelMapper.map(r, RecoveryResponseDTO.class))
                .collect(Collectors.toList());
    }

    // -------------------- UPDATE --------------------
    @Override
    public RecoveryResponseDTO updateRecovery(Long recoveryId, RecoveryRequestDTO requestDTO) {
        log.info("Updating recovery with ID: {}", recoveryId);

        Recovery existing = recoveryRepository.findById(recoveryId)
                .orElseThrow(() -> new ResourceNotFoundException("Recovery", recoveryId));

        // Update fields from DTO into existing entity
        modelMapper.map(requestDTO, existing);

        Recovery updated = recoveryRepository.save(existing);

        log.info("Recovery updated with ID: {}", updated.getRecoveryId());
        return modelMapper.map(updated, RecoveryResponseDTO.class);
    }

    // -------------------- DELETE --------------------
    @Override
    public void deleteRecovery(Long recoveryId) {
        log.info("Deleting recovery with ID: {}", recoveryId);

        Recovery existing = recoveryRepository.findById(recoveryId)
                .orElseThrow(() -> new ResourceNotFoundException("Recovery", recoveryId));

        recoveryRepository.delete(existing);
        log.info("Recovery deleted with ID: {}", recoveryId);
    }
}
