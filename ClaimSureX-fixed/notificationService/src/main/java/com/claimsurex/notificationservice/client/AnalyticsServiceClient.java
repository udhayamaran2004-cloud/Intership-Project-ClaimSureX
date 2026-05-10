package com.claimsurex.notificationservice.client;

import com.claimsurex.notificationservice.client.dto.AnalyticsEventRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "analytics-service")
public interface AnalyticsServiceClient {

    @PostMapping("/api/analytics/events")
    void logAnalyticsEvent(@RequestBody AnalyticsEventRequest request);
}

