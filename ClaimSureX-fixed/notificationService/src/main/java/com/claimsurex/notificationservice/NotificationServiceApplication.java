package com.claimsurex.notificationservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Entry point for the Notification Service microservice.
 *
 * <p>This service is part of the ClaimSureX Insurance Claims Management System
 * and is responsible for managing notifications and alerts for users,
 * including alerts for pending tasks, missing documents, and approvals.</p>
 *
 * <p>Module: 2.9 — Notifications and Alerts</p>
 * <p>Port: 8009</p>
 * <p>Database: claimsurex_notifications</p>
 *
 * @see org.springframework.boot.autoconfigure.SpringBootApplication
 */
@SpringBootApplication
@EnableFeignClients
public class NotificationServiceApplication {

    /**
     * Main method that bootstraps the Spring Boot application.
     *
     * @param args command-line arguments passed at startup
     */
    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}