package com.claimsurex.policyservice.controller;



import com.claimsurex.policyservice.dto.*;
import com.claimsurex.policyservice.enums.PolicyStatus;
import com.claimsurex.policyservice.enums.ProductType;
import com.claimsurex.policyservice.service.PolicyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller implementation for Policy operations.
 *
 * <p>Implements {@link PolicyController} interface.
 * All Swagger annotations live on the interface.
 * All Spring MVC annotations live here.</p>
 */
@RestController
@RequestMapping("/api/policies")
@RequiredArgsConstructor
@EnableAspectJAutoProxy
public class PolicyControllerImpl implements PolicyController {

    private final PolicyService policyService;

    // ── CREATE ───────────────────────────────────────────────────────────────

    @PostMapping
    @Override
    public ResponseEntity<PolicyResponse> createPolicy(
            @Valid @RequestBody PolicyRequest request) {

        PolicyResponse response = policyService.createPolicy(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // ── READ ─────────────────────────────────────────────────────────────────

    @GetMapping
    @Override
    public ResponseEntity<List<PolicyResponse>> getAllPolicies() {
        return new ResponseEntity<>(policyService.getAllPolicies(), HttpStatus.OK);
    }

    @GetMapping("/{policyId}")
    @Override
    public ResponseEntity<PolicyResponse> getPolicyById(
            @PathVariable Long policyId) {

        return new ResponseEntity<>(policyService.getPolicyById(policyId), HttpStatus.OK);
    }

    @GetMapping("/number/{policyNumber}")
    @Override
    public ResponseEntity<PolicyResponse> getPolicyByPolicyNumber(
            @PathVariable String policyNumber) {

        return new ResponseEntity<>(policyService.getPolicyByPolicyNumber(policyNumber), HttpStatus.OK);
    }

    @GetMapping("/customer/{customerId}")
    @Override
    public ResponseEntity<List<PolicyResponse>> getPoliciesByCustomerId(
            @PathVariable Long customerId) {

        return new ResponseEntity<>(policyService.getPoliciesByCustomerId(customerId), HttpStatus.OK);
    }

    @GetMapping("/status/{status}")
    @Override
    public ResponseEntity<List<PolicyResponse>> getPoliciesByStatus(
            @PathVariable PolicyStatus status) {

        return new ResponseEntity<>(policyService.getPoliciesByStatus(status), HttpStatus.OK);
    }

    @GetMapping("/product/{productType}")
    @Override
    public ResponseEntity<List<PolicyResponse>> getPoliciesByProductType(
            @PathVariable ProductType productType) {

        return new ResponseEntity<>(policyService.getPoliciesByProductType(productType), HttpStatus.OK);
    }

    // ── UPDATE ───────────────────────────────────────────────────────────────

    @PutMapping("/{policyId}")
    @Override
    public ResponseEntity<PolicyResponse> updatePolicy(
            @PathVariable Long policyId,
            @Valid @RequestBody PolicyRequest request) {

        return new ResponseEntity<>(policyService.updatePolicy(policyId, request), HttpStatus.OK);
    }

    @PatchMapping("/{policyId}/status")
    @Override
    public ResponseEntity<PolicyResponse> updatePolicyStatus(
            @PathVariable Long policyId,
            @Valid @RequestBody PolicyStatusUpdateRequest request) {

        return new ResponseEntity<>(policyService.updatePolicyStatus(policyId, request), HttpStatus.OK);
    }

    // ── DELETE ───────────────────────────────────────────────────────────────

    @DeleteMapping("/{policyId}")
    @Override
    public ResponseEntity<Void> deletePolicy(
            @PathVariable Long policyId) {

        policyService.deletePolicy(policyId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
