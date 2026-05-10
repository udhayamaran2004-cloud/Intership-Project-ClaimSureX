package com.claimsurex.notificationservice.controller;

import com.claimsurex.notificationservice.dto.NotificationRequestDTO;
import com.claimsurex.notificationservice.dto.NotificationResponseDTO;
import com.claimsurex.notificationservice.enums.NotificationStatus;
import com.claimsurex.notificationservice.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class NotificationControllerImpl implements NotificationController {

    private final NotificationService notificationService;

    public NotificationControllerImpl(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // ── Create ─────────────────────────────────────────────────
    @Override
    public ResponseEntity<NotificationResponseDTO> createNotification(
            NotificationRequestDTO requestDTO) {
        NotificationResponseDTO response = notificationService.createNotification(requestDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // ── Get By ID ──────────────────────────────────────────────
    @Override
    public ResponseEntity<NotificationResponseDTO> getNotificationById(Long id) {
        NotificationResponseDTO response = notificationService.getNotificationById(id);
        return ResponseEntity.ok(response);
    }

    // ── Get All By User ────────────────────────────────────────
    @Override
    public ResponseEntity<List<NotificationResponseDTO>> getNotificationsByUserId(Long userId) {
        List<NotificationResponseDTO> response = notificationService
                .getNotificationsByUserId(userId);
        return ResponseEntity.ok(response);
    }

    // ── Get Unread By User ─────────────────────────────────────
    @Override
    public ResponseEntity<List<NotificationResponseDTO>> getUnreadNotificationsByUserId(
            Long userId) {
        List<NotificationResponseDTO> response = notificationService
                .getUnreadNotificationsByUserId(userId);
        return ResponseEntity.ok(response);
    }

    // ── Update Status ──────────────────────────────────────────
    @Override
    public ResponseEntity<NotificationResponseDTO> updateNotificationStatus(
            Long id, NotificationStatus status) {
        NotificationResponseDTO response = notificationService
                .updateNotificationStatus(id, status);
        return ResponseEntity.ok(response);
    }

    // ── Delete ─────────────────────────────────────────────────
    @Override
    public ResponseEntity<Void> deleteNotification(Long id) {
        notificationService.deleteNotification(id);
        return ResponseEntity.noContent().build();
    }
}
