package com.claimsurex.claimassessment.client.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FnolDocumentResponse {
    private Long docId;
    private Long claimId;
    private String documentType;
    private String fileUri;
    private String originalFileName;
    private Long fileSize;
    private String fileType;
    private LocalDateTime uploadedDate;
    private String verificationStatus;
}

