package com.claimsurex.policyservice.controller;



import com.claimsurex.policyservice.dto.*;
import com.claimsurex.policyservice.enums.PolicyStatus;
import com.claimsurex.policyservice.enums.ProductType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

import java.util.List;

/**
 * Contract for Policy REST API endpoints.
 *
 * <p>Swagger annotations are defined here on the interface
 * so the Impl class stays clean and focused on logic only.</p>
 */
@Tag(name = "Policy REST API", description = "Policy and Coverage Management — Policy Operations V1")
public interface PolicyController {

    @Operation(description = "Create a new policy")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Policy successfully created"),
            @ApiResponse(responseCode = "400", description = "Validation failed on request body"),
            @ApiResponse(responseCode = "409", description = "Policy number already exists")
    })
    ResponseEntity<PolicyResponse> createPolicy(PolicyRequest request);

    @Operation(description = "Get all policies")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Policies successfully fetched")
    })
    ResponseEntity<List<PolicyResponse>> getAllPolicies();

    @Operation(description = "Get a policy by its database ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Policy successfully fetched"),
            @ApiResponse(responseCode = "404", description = "Policy not found")
    })
    ResponseEntity<PolicyResponse> getPolicyById(Long policyId);

    @Operation(description = "Get a policy by its unique policy number")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Policy successfully fetched"),
            @ApiResponse(responseCode = "404", description = "Policy not found")
    })
    ResponseEntity<PolicyResponse> getPolicyByPolicyNumber(String policyNumber);

    @Operation(description = "Get all policies for a specific customer")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Policies successfully fetched")
    })
    ResponseEntity<List<PolicyResponse>> getPoliciesByCustomerId(Long customerId);

    @Operation(description = "Get all policies filtered by status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Policies successfully fetched")
    })
    ResponseEntity<List<PolicyResponse>> getPoliciesByStatus(PolicyStatus status);

    @Operation(description = "Get all policies filtered by product type")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Policies successfully fetched")
    })
    ResponseEntity<List<PolicyResponse>> getPoliciesByProductType(ProductType productType);

    @Operation(description = "Full update of an existing policy")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Policy successfully updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed on request body"),
            @ApiResponse(responseCode = "404", description = "Policy not found"),
            @ApiResponse(responseCode = "409", description = "Policy number already exists")
    })
    ResponseEntity<PolicyResponse> updatePolicy(Long policyId, PolicyRequest request);

    @Operation(description = "Update only the status of an existing policy")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Policy status successfully updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed or invalid status transition"),
            @ApiResponse(responseCode = "404", description = "Policy not found")
    })
    ResponseEntity<PolicyResponse> updatePolicyStatus(Long policyId, PolicyStatusUpdateRequest request);

    @Operation(description = "Delete a policy and all its associated coverages")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Policy successfully deleted"),
            @ApiResponse(responseCode = "404", description = "Policy not found")
    })
    ResponseEntity<Void> deletePolicy(Long policyId);
}
