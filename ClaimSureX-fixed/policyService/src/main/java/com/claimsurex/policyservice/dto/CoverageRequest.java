package com.claimsurex.policyservice.dto;

import com.claimsurex.policyservice.validation.ValidExclusionsJson;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Request DTO for creating or updating a {@code Coverage}.
 *
 * <p>All validation messages are resolved from {@code error.properties}.</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CoverageRequest {

    @Schema(description = "ID of the policy this coverage belongs to", example = "1")
    @NotNull(message = "{com.claimsurex.policyservice.dto.CoverageRequest.policyId.error}")
    @Positive(message = "{com.claimsurex.policyservice.dto.CoverageRequest.policyId.error}")
    private Long policyId;

    @Schema(description = "Type of coverage e.g. Collision, Fire, Theft", example = "Collision")
    @NotBlank(message = "{com.claimsurex.policyservice.dto.CoverageRequest.coverageType.blank}")
    @Size(max = 100, message = "{com.claimsurex.policyservice.dto.CoverageRequest.coverageType.error}")
    private String coverageType;

    @Schema(description = "Maximum amount the insurer will pay", example = "50000.00")
    @NotNull(message = "{com.claimsurex.policyservice.dto.CoverageRequest.limitAmount.error}")
    @DecimalMin(value = "0.01", message = "{com.claimsurex.policyservice.dto.CoverageRequest.limitAmount.error}")
    @Digits(integer = 13, fraction = 2, message = "{com.claimsurex.policyservice.dto.CoverageRequest.limitAmount.digits}")
    private BigDecimal limitAmount;

    @Schema(description = "Amount the policyholder pays before insurance kicks in", example = "500.00")
    @NotNull(message = "{com.claimsurex.policyservice.dto.CoverageRequest.deductible.error}")
    @DecimalMin(value = "0.00", inclusive = true, message = "{com.claimsurex.policyservice.dto.CoverageRequest.deductible.error}")
    @Digits(integer = 13, fraction = 2, message = "{com.claimsurex.policyservice.dto.CoverageRequest.deductible.digits}")
    private BigDecimal deductible;

//    @Schema(description = "JSON array of exclusions e.g. [\"flood\",\"earthquake\"]", example = "[\"flood\"]")
//    private String exclusionsJson;

    @Schema(description = "JSON array of exclusions e.g. [\"flood\",\"earthquake\"]", example = "[\"flood\"]")
    @ValidExclusionsJson(message = "{com.claimsurex.policyservice.dto.CoverageRequest.exclusionsJson.error}")
    private String exclusionsJson;
}
