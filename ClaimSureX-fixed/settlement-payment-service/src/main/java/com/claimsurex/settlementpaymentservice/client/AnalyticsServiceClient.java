package com.claimsurex.settlementpaymentservice.client;

import com.claimsurex.settlementpaymentservice.client.dto.AnalyticsEventRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "analytics-service")
public interface AnalyticsServiceClient {
    @PostMapping("/api/analytics/events")
    void logAnalyticsEvent(@RequestBody AnalyticsEventRequest request);
}

