package com.claimsurex.policyservice.dto;



import com.claimsurex.policyservice.enums.PolicyStatus;
import com.claimsurex.policyservice.enums.ProductType;
import com.claimsurex.policyservice.validation.ValidPolicyNumber;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

/**
 * Request DTO for creating or updating a {@code Policy}.
 *
 * <p>All validation messages are resolved from {@code error.properties}
 * via the key pattern {@code {fully.qualified.ClassName.fieldName.errorType}}.</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicyRequest {

//    @Schema(description = "Unique policy number", example = "POL-1001")
//    @NotBlank(message = "{com.claimsurex.policyservice.dto.PolicyRequest.policyNumber.blank}")
//    @Size(max = 50, message = "{com.claimsurex.policyservice.dto.PolicyRequest.policyNumber.error}")
//    private String policyNumber;

    @Schema(description = "Unique policy number in format POL-XXXX", example = "POL-1001")
    @NotBlank(message = "{com.claimsurex.policyservice.dto.PolicyRequest.policyNumber.blank}")
    @Size(max = 50, message = "{com.claimsurex.policyservice.dto.PolicyRequest.policyNumber.error}")
    @ValidPolicyNumber(message = "{com.claimsurex.policyservice.dto.PolicyRequest.policyNumber.format}")
    private String policyNumber;

    @Schema(description = "ID of the customer who owns this policy", example = "1")
    @NotNull(message = "{com.claimsurex.policyservice.dto.PolicyRequest.customerId.error}")
    @Positive(message = "{com.claimsurex.policyservice.dto.PolicyRequest.customerId.error}")
    private Long customerId;

    @Schema(description = "Type of insurance product", example = "AUTO")
    @NotNull(message = "{com.claimsurex.policyservice.dto.PolicyRequest.productType.error}")
    private ProductType productType;

    @Schema(description = "Date when policy coverage starts", example = "2026-01-01")
    @NotNull(message = "{com.claimsurex.policyservice.dto.PolicyRequest.effectiveDate.error}")
    private LocalDate effectiveDate;

    @Schema(description = "Date when policy coverage ends — must be in the future", example = "2027-01-01")
    @NotNull(message = "{com.claimsurex.policyservice.dto.PolicyRequest.expiryDate.error}")
    @Future(message = "{com.claimsurex.policyservice.dto.PolicyRequest.expiryDate.future}")
    private LocalDate expiryDate;

    @Schema(description = "Current status of the policy", example = "ACTIVE")
    @NotNull(message = "{com.claimsurex.policyservice.dto.PolicyRequest.status.error}")
    private PolicyStatus status;




}
