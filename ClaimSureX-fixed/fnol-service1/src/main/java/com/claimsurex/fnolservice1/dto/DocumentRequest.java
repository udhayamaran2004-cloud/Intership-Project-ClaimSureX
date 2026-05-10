package com.claimsurex.fnolservice1.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class DocumentRequest {

    @NotNull(message = "Claim ID cannot be null")
    @Positive(message = "Claim ID must be a positive number")
    private Long claimId;

    @NotBlank(message = "Document type cannot be blank")
    @Size(max = 100, message = "Document type cannot exceed 100 characters")
    private String documentType;

    @NotBlank(message = "File URI cannot be blank")
    @Size(max = 500, message = "File URI cannot exceed 500 characters")
    private String fileUri;
}