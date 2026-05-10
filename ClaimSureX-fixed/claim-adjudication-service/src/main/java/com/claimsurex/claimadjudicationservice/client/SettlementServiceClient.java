package com.claimsurex.claimadjudicationservice.client;

import com.claimsurex.claimadjudicationservice.client.dto.SettlementRequest;
import com.claimsurex.claimadjudicationservice.client.dto.SettlementResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "settlement-payment-service")
public interface SettlementServiceClient {

    @PostMapping("/api/settlements")
    SettlementResponse createSettlement(@RequestBody SettlementRequest request);
}

