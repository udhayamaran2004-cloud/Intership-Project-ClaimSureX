package com.claimsurex.fnolservice1.dto;

import com.claimsurex.fnolservice1.entity.ClaimDocument.VerificationStatus;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DocumentResponse {

    private Long docId;

    private Long claimId;

    private String documentType;

    private String fileUri;

    private String originalFileName;

    private Long fileSize;

    private String fileType;

    private LocalDateTime uploadedDate;

    private VerificationStatus verificationStatus;
}