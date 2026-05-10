package com.claimsurex.policyservice.dto;


import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CoverageResponse {

    private Long coverageId;

    // Only expose the policyId, not the entire Policy object
    // Avoids circular serialization (Policy → Coverage → Policy → ...)
    private Long policyId;

    private String coverageType;
    private BigDecimal limitAmount;
    private BigDecimal deductible;
    private String exclusionsJson;
}
