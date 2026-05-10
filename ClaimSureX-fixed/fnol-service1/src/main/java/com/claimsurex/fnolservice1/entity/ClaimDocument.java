package com.claimsurex.fnolservice1.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "claim_documents")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClaimDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long docId;

    private Long claimId;

    private String documentType;

    // Stores the file path on local storage
    private String fileUri;

    // Stores original filename for display
    private String originalFileName;

    // Stores file size in bytes
    private Long fileSize;

    // Stores file type e.g. application/pdf
    private String fileType;

    private LocalDateTime uploadedDate;

    @Enumerated(EnumType.STRING)
    private VerificationStatus verificationStatus;

    public enum VerificationStatus {
        PENDING, VERIFIED, REJECTED
    }

    @PrePersist
    protected void onCreate() {
        this.uploadedDate = LocalDateTime.now();
        if (this.verificationStatus == null) {
            this.verificationStatus = VerificationStatus.PENDING;
        }
    }
}