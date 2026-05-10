package com.claimsurex.fraudchecks.service;

import com.claimsurex.fraudchecks.entity.ComplianceRecord;
import com.claimsurex.fraudchecks.enums.CheckType;
import com.claimsurex.fraudchecks.enums.ComplianceResult;
import com.claimsurex.fraudchecks.enums.FraudStatus;
import com.claimsurex.fraudchecks.exception.ResourceNotFoundException;
import com.claimsurex.fraudchecks.repository.ComplianceRecordRepository;
import com.claimsurex.fraudchecks.repository.FraudCheckRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ComplianceRecordServiceImpl
        implements ComplianceRecordService {

    private final ComplianceRecordRepository
            complianceRecordRepository;
    private final FraudCheckRepository
            fraudCheckRepository;

    // ── Min notes length ──────────────────────────────────
    private static final int MIN_NOTES_LENGTH = 10;

    @Autowired
    public ComplianceRecordServiceImpl(
            ComplianceRecordRepository
                    complianceRecordRepository,
            FraudCheckRepository fraudCheckRepository) {
        this.complianceRecordRepository =
                complianceRecordRepository;
        this.fraudCheckRepository = fraudCheckRepository;
    }

    // ── Create ────────────────────────────────────────────
    @Override
    public ComplianceRecord createComplianceRecord(
            ComplianceRecord complianceRecord) {

        // Business Rule 1:
        // CheckedDate cannot be in the future
        if (complianceRecord.getCheckedDate()
                .isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Checked date cannot be"
                            + " in the future");
        }

        // Business Rule 2:
        // Cannot create duplicate compliance record
        // for same claim + same check type
        List<ComplianceRecord> existing =
                complianceRecordRepository
                        .findByClaimId(
                                complianceRecord
                                        .getClaimId());

        for (ComplianceRecord existingRecord : existing) {
            if (existingRecord.getCheckType()
                    == complianceRecord.getCheckType()) {
                throw new IllegalArgumentException(
                        "A compliance record with"
                                + " check type: "
                                + complianceRecord.getCheckType()
                                + " already exists"
                                + " for claim id: "
                                + complianceRecord.getClaimId());
            }
        }

        // Business Rule 3:
        // Cannot create compliance record
        // if claim has OPEN fraud checks
        int openFraudChecks =
                fraudCheckRepository
                        .countByClaimIdAndStatus(
                                complianceRecord.getClaimId(),
                                FraudStatus.OPEN);

        if (openFraudChecks > 0) {
            throw new IllegalArgumentException(
                    "Cannot create compliance record."
                            + " Claim id: "
                            + complianceRecord.getClaimId()
                            + " has " + openFraudChecks
                            + " open fraud check(s)."
                            + " Resolve them first.");
        }

        // Business Rule 4:
        // Notes are mandatory when result is FAIL
        if (complianceRecord.getResult()
                == ComplianceResult.FAIL) {
            if (complianceRecord.getNotes() == null
                    || complianceRecord.getNotes()
                    .trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Notes are mandatory"
                                + " when compliance result is FAIL");
            }
        }

        // Business Rule 5:
        // Notes must be at least 10 characters
        // if provided
        if (complianceRecord.getNotes() != null
                && !complianceRecord.getNotes()
                .trim().isEmpty()) {
            if (complianceRecord.getNotes().trim()
                    .length() < MIN_NOTES_LENGTH) {
                throw new IllegalArgumentException(
                        "Notes must be at least "
                                + MIN_NOTES_LENGTH
                                + " characters");
            }
        }

        return complianceRecordRepository
                .save(complianceRecord);
    }

    // ── Get All ───────────────────────────────────────────
    @Override
    public List<ComplianceRecord> getAllComplianceRecords() {
        List<ComplianceRecord> records =
                complianceRecordRepository.findAll();

        if (records.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No compliance records found");
        }

        List<ComplianceRecord> recordList =
                new ArrayList<>();
        for (ComplianceRecord record : records) {
            recordList.add(record);
        }
        return recordList;
    }

    // ── Get By ID ─────────────────────────────────────────
    @Override
    public ComplianceRecord getComplianceRecordById(
            Long id) {
        Optional<ComplianceRecord> record =
                complianceRecordRepository.findById(id);

        if (!record.isPresent()) {
            throw new ResourceNotFoundException(
                    "Compliance record not found"
                            + " with id: " + id);
        }

        return record.get();
    }

    // ── Get By Claim ID ───────────────────────────────────
    @Override
    public List<ComplianceRecord>
    getComplianceRecordsByClaimId(Long claimId) {
        List<ComplianceRecord> records =
                complianceRecordRepository
                        .findByClaimId(claimId);

        if (records.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No compliance records found"
                            + " for claim id: " + claimId);
        }

        List<ComplianceRecord> recordList =
                new ArrayList<>();
        for (ComplianceRecord record : records) {
            recordList.add(record);
        }
        return recordList;
    }

    // ── Get By Check Type ─────────────────────────────────
    @Override
    public List<ComplianceRecord>
    getComplianceRecordsByCheckType(
            CheckType checkType) {
        List<ComplianceRecord> records =
                complianceRecordRepository
                        .findByCheckType(checkType);

        if (records.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No compliance records found"
                            + " with check type: " + checkType);
        }

        List<ComplianceRecord> recordList =
                new ArrayList<>();
        for (ComplianceRecord record : records) {
            recordList.add(record);
        }
        return recordList;
    }

    // ── Get By Result ─────────────────────────────────────
    @Override
    public List<ComplianceRecord>
    getComplianceRecordsByResult(
            ComplianceResult result) {
        List<ComplianceRecord> records =
                complianceRecordRepository
                        .findByResult(result);

        if (records.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No compliance records found"
                            + " with result: " + result);
        }

        List<ComplianceRecord> recordList =
                new ArrayList<>();
        for (ComplianceRecord record : records) {
            recordList.add(record);
        }
        return recordList;
    }

    // ── Update ────────────────────────────────────────────
    @Override
    public ComplianceRecord updateComplianceRecord(
            Long id,
            ComplianceRecord complianceRecord) {
        Optional<ComplianceRecord> recordFound =
                complianceRecordRepository.findById(id);

        if (!recordFound.isPresent()) {
            throw new ResourceNotFoundException(
                    "Compliance record not found"
                            + " with id: " + id);
        }

        ComplianceRecord existing = recordFound.get();

        // Business Rule 6:
        // Cannot update a PASS compliance record
        if (existing.getResult()
                == ComplianceResult.PASS) {
            throw new IllegalArgumentException(
                    "Cannot update a passed"
                            + " compliance record with id: "
                            + id);
        }

        // Business Rule 7:
        // Notes mandatory when result is FAIL
        if (complianceRecord.getResult()
                == ComplianceResult.FAIL) {
            if (complianceRecord.getNotes() == null
                    || complianceRecord.getNotes()
                    .trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Notes are mandatory when"
                                + " compliance result is FAIL");
            }
        }

        existing.setClaimId(
                complianceRecord.getClaimId());
        existing.setCheckType(
                complianceRecord.getCheckType());
        existing.setResult(
                complianceRecord.getResult());
        existing.setCheckedDate(
                complianceRecord.getCheckedDate());
        existing.setNotes(
                complianceRecord.getNotes());

        return complianceRecordRepository.save(existing);
    }

    // ── Delete ────────────────────────────────────────────
    @Override
    public void deleteComplianceRecord(Long id) {
        Optional<ComplianceRecord> record =
                complianceRecordRepository.findById(id);

        if (record.isPresent()) {

            // Business Rule 8:
            // Cannot delete a compliance record
            throw new IllegalArgumentException(
                    "Compliance records cannot be deleted"
                            + " as they are permanent audit records");
        } else {
            throw new ResourceNotFoundException(
                    "Compliance record not found"
                            + " with id: " + id);
        }
    }

    // ── Computation: Failed Compliance ────────────────────
    @Override
    public List<ComplianceRecord>
    getFailedComplianceByClaimId(Long claimId) {
        List<ComplianceRecord> allRecords =
                complianceRecordRepository
                        .findByClaimId(claimId);

        if (allRecords.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No compliance records found"
                            + " for claim id: " + claimId);
        }

        List<ComplianceRecord> failedRecords =
                complianceRecordRepository
                        .findByClaimIdAndResult(
                                claimId,
                                ComplianceResult.FAIL);

        if (failedRecords.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No failed compliance records found"
                            + " for claim id: " + claimId);
        }

        List<ComplianceRecord> failedList =
                new ArrayList<>();
        for (ComplianceRecord record : failedRecords) {
            failedList.add(record);
        }
        return failedList;
    }
}