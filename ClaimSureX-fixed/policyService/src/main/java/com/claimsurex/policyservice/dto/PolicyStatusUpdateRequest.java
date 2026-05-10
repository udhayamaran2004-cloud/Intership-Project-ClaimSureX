package com.claimsurex.policyservice.dto;



import com.claimsurex.policyservice.enums.PolicyStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * Request DTO for updating only the status of a {@code Policy}.
 *
 * <p>Used by the {@code PATCH /api/policies/{id}/status} endpoint.
 * Keeps status-only updates separate from full policy updates.</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicyStatusUpdateRequest {

    @Schema(description = "New status to apply to the policy", example = "EXPIRED")
    @NotNull(message = "{com.claimsurex.policyservice.dto.PolicyStatusUpdateRequest.status.error}")
    private PolicyStatus status;
}