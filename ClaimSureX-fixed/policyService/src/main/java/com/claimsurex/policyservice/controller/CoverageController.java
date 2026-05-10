package com.claimsurex.policyservice.controller;



import com.claimsurex.policyservice.dto.CoverageRequest;
import com.claimsurex.policyservice.dto.CoverageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

import java.util.List;

/**
 * Contract for Coverage REST API endpoints.
 *
 * <p>Swagger annotations are defined here on the interface
 * so the Impl class stays clean and focused on logic only.</p>
 */
@Tag(name = "Coverage REST API", description = "Policy and Coverage Management — Coverage Operations V1")
public interface CoverageController {

    @Operation(description = "Create a new coverage linked to an existing policy")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Coverage successfully created"),
            @ApiResponse(responseCode = "400", description = "Validation failed on request body"),
            @ApiResponse(responseCode = "404", description = "Policy not found")
    })
    ResponseEntity<CoverageResponse> createCoverage(CoverageRequest request);

    @Operation(description = "Get all coverages")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Coverages successfully fetched")
    })
    ResponseEntity<List<CoverageResponse>> getAllCoverages();

    @Operation(description = "Get a coverage by its database ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Coverage successfully fetched"),
            @ApiResponse(responseCode = "404", description = "Coverage not found")
    })
    ResponseEntity<CoverageResponse> getCoverageById(Long coverageId);

    @Operation(description = "Get all coverages belonging to a specific policy")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Coverages successfully fetched"),
            @ApiResponse(responseCode = "404", description = "Policy not found")
    })
    ResponseEntity<List<CoverageResponse>> getCoveragesByPolicyId(Long policyId);

    @Operation(description = "Full update of an existing coverage")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Coverage successfully updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed on request body"),
            @ApiResponse(responseCode = "404", description = "Coverage not found")
    })
    ResponseEntity<CoverageResponse> updateCoverage(Long coverageId, CoverageRequest request);

    @Operation(description = "Delete a coverage by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Coverage successfully deleted"),
            @ApiResponse(responseCode = "404", description = "Coverage not found")
    })
    ResponseEntity<Void> deleteCoverage(Long coverageId);
}
