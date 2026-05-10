package com.claimsurex.fnolservice1.service;

import com.claimsurex.fnolservice1.dto.DocumentRequest;
import com.claimsurex.fnolservice1.dto.DocumentResponse;
import com.claimsurex.fnolservice1.entity.ClaimDocument;
import com.claimsurex.fnolservice1.exception.ResourceNotFoundException;
import com.claimsurex.fnolservice1.repository.ClaimDocumentRepository;
import com.claimsurex.fnolservice1.repository.ClaimRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentService {

    private final ClaimDocumentRepository documentRepository;
    private final ClaimRepository claimRepository;
    private final FileStorageService fileStorageService;

    // Upload document with file
    @Transactional
    public DocumentResponse uploadDocument(
            Long claimId,
            String documentType,
            MultipartFile file) {

        log.info("Uploading document for claimId: {}", claimId);

        // Check claim exists first
        claimRepository.findById(claimId)
                .orElseThrow(() -> {
                    log.error("Claim not found with ID: {}", claimId);
                    return new ResourceNotFoundException(
                            "Claim not found with ID: " + claimId);
                });

        // Save file to local folder
        String fileUri = fileStorageService.saveFile(file);

        // Save document details to database
        ClaimDocument document = new ClaimDocument();
        document.setClaimId(claimId);
        document.setDocumentType(documentType);
        document.setFileUri(fileUri);
        document.setOriginalFileName(file.getOriginalFilename());
        document.setFileSize(file.getSize());
        document.setFileType(file.getContentType());

        DocumentResponse response =
                mapToDocumentResponse(documentRepository.save(document));
        log.info("Document uploaded successfully with ID: {}",
                response.getDocId());
        return response;
    }

    // Add document without file (keep old method)
    public DocumentResponse addDocument(DocumentRequest request) {
        log.info("Adding document for claimId: {}",
                request.getClaimId());

        claimRepository.findById(request.getClaimId())
                .orElseThrow(() -> {
                    log.error("Claim not found with ID: {}",
                            request.getClaimId());
                    return new ResourceNotFoundException(
                            "Claim not found with ID: "
                                    + request.getClaimId());
                });

        ClaimDocument document = new ClaimDocument();
        document.setClaimId(request.getClaimId());
        document.setDocumentType(request.getDocumentType());
        document.setFileUri(request.getFileUri());

        DocumentResponse response =
                mapToDocumentResponse(documentRepository.save(document));
        log.info("Document added successfully with ID: {}",
                response.getDocId());
        return response;
    }

    // Get documents by claim ID
    public List<DocumentResponse> getDocumentsByClaimId(Long claimId) {
        log.info("Fetching documents for claimId: {}", claimId);

        claimRepository.findById(claimId)
                .orElseThrow(() -> {
                    log.error("Claim not found with ID: {}", claimId);
                    return new ResourceNotFoundException(
                            "Claim not found with ID: " + claimId);
                });

        List<DocumentResponse> documents =
                documentRepository.findByClaimId(claimId)
                        .stream()
                        .map(this::mapToDocumentResponse)
                        .collect(Collectors.toList());

        log.info("Found {} documents for claimId: {}",
                documents.size(), claimId);
        return documents;
    }

    // Get one document by document ID
    public DocumentResponse getDocumentById(Long docId) {
        log.info("Fetching document by ID: {}", docId);

        ClaimDocument document = documentRepository.findById(docId)
                .orElseThrow(() -> {
                    log.error("Document not found with ID: {}", docId);
                    return new ResourceNotFoundException(
                            "Document not found with ID: " + docId);
                });

        return mapToDocumentResponse(document);
    }

    // Delete document
    public void deleteDocument(Long docId) {
        log.info("Deleting document with ID: {}", docId);

        ClaimDocument document = documentRepository.findById(docId)
                .orElseThrow(() -> {
                    log.error("Document not found with ID: {}", docId);
                    return new ResourceNotFoundException(
                            "Document not found with ID: " + docId);
                });

        // Delete file from local folder
        if (document.getFileUri() != null) {
            fileStorageService.deleteFile(document.getFileUri());
        }

        documentRepository.deleteById(docId);
        log.info("Document deleted successfully with ID: {}", docId);
    }

    // ── Mapper ───────────────────────────────────────────────────────

    private DocumentResponse mapToDocumentResponse(ClaimDocument doc) {
        DocumentResponse response = new DocumentResponse();
        response.setDocId(doc.getDocId());
        response.setClaimId(doc.getClaimId());
        response.setDocumentType(doc.getDocumentType());
        response.setFileUri(doc.getFileUri());
        response.setOriginalFileName(doc.getOriginalFileName());
        response.setFileSize(doc.getFileSize());
        response.setFileType(doc.getFileType());
        response.setUploadedDate(doc.getUploadedDate());
        response.setVerificationStatus(doc.getVerificationStatus());
        return response;
    }
}