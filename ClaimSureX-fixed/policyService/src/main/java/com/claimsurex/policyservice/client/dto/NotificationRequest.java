package com.claimsurex.policyservice.client.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class NotificationRequest {
    private Long userId;
    private String message;
    private String category;
    private String status;
}

