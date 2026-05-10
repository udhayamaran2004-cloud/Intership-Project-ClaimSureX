package com.claimsurex.analyticsservice.client;

import com.claimsurex.analyticsservice.client.dto.SettlementResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "settlement-payment-service")
public interface SettlementServiceClient {

    @GetMapping("/api/settlements")
    List<SettlementResponse> getAllSettlements();
}

