package com.claimsurex.policyservice.service;

import com.claimsurex.policyservice.dto.CoverageRequest;
import com.claimsurex.policyservice.dto.CoverageResponse;

import java.util.List;

public interface CoverageService {

    CoverageResponse createCoverage(CoverageRequest request);

    CoverageResponse getCoverageById(Long coverageId);

    List<CoverageResponse> getCoveragesByPolicyId(Long policyId);

    List<CoverageResponse> getAllCoverages();

    CoverageResponse updateCoverage(Long coverageId, CoverageRequest request);

    void deleteCoverage(Long coverageId);
}
