package com.claimsurex.fnolservice1.controller;

import com.claimsurex.fnolservice1.dto.DocumentRequest;
import com.claimsurex.fnolservice1.dto.DocumentResponse;
import com.claimsurex.fnolservice1.service.DocumentService;
import com.claimsurex.fnolservice1.service.FileStorageService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/fnol")
@RequiredArgsConstructor
@Tag(name = "Document Management",
        description = "APIs for managing claim documents and file uploads")
public class DocumentController {

    private final DocumentService documentService;
    private final FileStorageService fileStorageService;

    // 1. Upload document with file
    @PostMapping(value = "/documents/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentResponse> uploadDocument(
            @RequestParam("claimId") Long claimId,
            @RequestParam("documentType") String documentType,
            @RequestParam("file") MultipartFile file) {
        log.info("REST request to upload document for claimId: {}",
                claimId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(documentService.uploadDocument(
                        claimId, documentType, file));
    }

    // 2. Add document without file
    @PostMapping("/documents")
    public ResponseEntity<DocumentResponse> addDocument(
            @Valid @RequestBody DocumentRequest request) {
        log.info("REST request to add document for claimId: {}",
                request.getClaimId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(documentService.addDocument(request));
    }

    // 3. Get documents for a claim
    @GetMapping("/documents/{claimId}")
    public ResponseEntity<List<DocumentResponse>> getDocuments(
            @PathVariable Long claimId) {
        log.info("REST request to get documents for claimId: {}",
                claimId);
        return ResponseEntity.ok(
                documentService.getDocumentsByClaimId(claimId));
    }

    // 4. Download document file
    @GetMapping("/documents/download/{docId}")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable Long docId) {
        log.info("REST request to download document ID: {}", docId);

        try {
            DocumentResponse doc = documentService.getDocumentById(docId);
            Path filePath =
                    fileStorageService.getFilePath(doc.getFileUri());
            Resource resource = new UrlResource(
                    filePath.toUri());

            if (!resource.exists()) {
                log.error("File not found: {}", doc.getFileUri());
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(
                            doc.getFileType() != null
                                    ? doc.getFileType()
                                    : "application/octet-stream"))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\""
                                    + doc.getOriginalFileName() + "\"")
                    .body(resource);

        } catch (MalformedURLException ex) {
            log.error("Error downloading file: {}", ex.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    // 5. Delete document
    @DeleteMapping("/documents/{docId}")
    public ResponseEntity<Void> deleteDocument(
            @PathVariable Long docId) {
        log.info("REST request to delete document ID: {}", docId);
        documentService.deleteDocument(docId);
        return ResponseEntity.noContent().build();
    }
}