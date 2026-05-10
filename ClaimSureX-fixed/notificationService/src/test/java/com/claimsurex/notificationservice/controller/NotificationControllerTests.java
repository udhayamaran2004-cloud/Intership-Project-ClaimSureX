package com.claimsurex.notificationservice.controller;

//import com.claimsurex.notificationservice.controller.NotificationControllerImpl;
import com.claimsurex.notificationservice.dto.NotificationRequestDTO;
import com.claimsurex.notificationservice.dto.NotificationResponseDTO;
import com.claimsurex.notificationservice.enums.NotificationCategory;
import com.claimsurex.notificationservice.enums.NotificationStatus;
import com.claimsurex.notificationservice.exception.ResourceNotFoundException;
import com.claimsurex.notificationservice.service.NotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;



@WebMvcTest(NotificationController.class)
public class NotificationControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private NotificationService notificationService;

    // ── Helper: build a sample ResponseDTO ────────────────────
    private NotificationResponseDTO buildResponseDTO() {
        NotificationResponseDTO dto = new NotificationResponseDTO();
        dto.setNotificationId(1L);
        dto.setUserId(101L);
        dto.setMessage("Your claim is pending approval.");
        dto.setCategory(NotificationCategory.CLAIM);
        dto.setStatus(NotificationStatus.UNREAD);
        dto.setCreatedDate(LocalDateTime.now());
        return dto;
    }

    // ── Helper: build a sample RequestDTO ─────────────────────
    private NotificationRequestDTO buildRequestDTO() {
        NotificationRequestDTO dto = new NotificationRequestDTO();
        dto.setUserId(101L);
        dto.setMessage("Your claim is pending approval.");
        dto.setCategory(NotificationCategory.CLAIM);
        return dto;
    }

    // ══════════════════════════════════════════════════════════
    // POST /api/notifications
    // ══════════════════════════════════════════════════════════

    @Test
    public void testCreateNotification_Returns201() throws Exception {
        NotificationResponseDTO response = buildResponseDTO();

        when(notificationService.createNotification(any(NotificationRequestDTO.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRequestDTO())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.notificationId").value(1))
                .andExpect(jsonPath("$.userId").value(101))
                .andExpect(jsonPath("$.message").value("Your claim is pending approval."))
                .andExpect(jsonPath("$.category").value("CLAIM"))
                .andExpect(jsonPath("$.status").value("UNREAD"));

        verify(notificationService, times(1))
                .createNotification(any(NotificationRequestDTO.class));
    }

    @Test
    public void testCreateNotification_ValidationFails_Returns400() throws Exception {
        NotificationRequestDTO invalid = new NotificationRequestDTO();
        // userId and category intentionally left null, message left blank

        mockMvc.perform(post("/api/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        verify(notificationService, never())
                .createNotification(any(NotificationRequestDTO.class));
    }

    // ══════════════════════════════════════════════════════════
    // GET /api/notifications/{id}
    // ══════════════════════════════════════════════════════════

    @Test
    public void testGetNotificationById_Returns200() throws Exception {
        NotificationResponseDTO response = buildResponseDTO();

        when(notificationService.getNotificationById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/notifications/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notificationId").value(1))
                .andExpect(jsonPath("$.status").value("UNREAD"));

        verify(notificationService, times(1)).getNotificationById(1L);
    }

    @Test
    public void testGetNotificationById_NotFound_Returns404() throws Exception {
        when(notificationService.getNotificationById(99L))
                .thenThrow(new ResourceNotFoundException(
                        "Notification not found with ID: 99"));

        mockMvc.perform(get("/api/notifications/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Notification not found with ID: 99"));

        verify(notificationService, times(1)).getNotificationById(99L);
    }

    // ══════════════════════════════════════════════════════════
    // GET /api/notifications/user/{userId}
    // ══════════════════════════════════════════════════════════

    @Test
    public void testGetNotificationsByUserId_Returns200() throws Exception {
        NotificationResponseDTO r1 = buildResponseDTO();
        NotificationResponseDTO r2 = buildResponseDTO();
        r2.setNotificationId(2L);
        r2.setCategory(NotificationCategory.PAYMENT);

        when(notificationService.getNotificationsByUserId(101L))
                .thenReturn(List.of(r1, r2));

        mockMvc.perform(get("/api/notifications/user/101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].notificationId").value(1))
                .andExpect(jsonPath("$[1].notificationId").value(2));

        verify(notificationService, times(1)).getNotificationsByUserId(101L);
    }

    @Test
    public void testGetNotificationsByUserId_EmptyList_Returns200() throws Exception {
        when(notificationService.getNotificationsByUserId(999L))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/notifications/user/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(notificationService, times(1)).getNotificationsByUserId(999L);
    }

    // ══════════════════════════════════════════════════════════
    // GET /api/notifications/user/{userId}/unread
    // ══════════════════════════════════════════════════════════

    @Test
    public void testGetUnreadNotificationsByUserId_Returns200() throws Exception {
        NotificationResponseDTO unread = buildResponseDTO();

        when(notificationService.getUnreadNotificationsByUserId(101L))
                .thenReturn(List.of(unread));

        mockMvc.perform(get("/api/notifications/user/101/unread"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("UNREAD"));

        verify(notificationService, times(1)).getUnreadNotificationsByUserId(101L);
    }

    @Test
    public void testGetUnreadNotificationsByUserId_NoneUnread_Returns200() throws Exception {
        when(notificationService.getUnreadNotificationsByUserId(101L))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/notifications/user/101/unread"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(notificationService, times(1)).getUnreadNotificationsByUserId(101L);
    }

    // ══════════════════════════════════════════════════════════
    // PATCH /api/notifications/{id}/status
    // ══════════════════════════════════════════════════════════

    @Test
    public void testUpdateNotificationStatus_Returns200() throws Exception {
        NotificationResponseDTO updated = buildResponseDTO();
        updated.setStatus(NotificationStatus.READ);

        when(notificationService.updateNotificationStatus(1L, NotificationStatus.READ))
                .thenReturn(updated);

        mockMvc.perform(patch("/api/notifications/1/status")
                        .param("status", "READ"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("READ"));

        verify(notificationService, times(1))
                .updateNotificationStatus(1L, NotificationStatus.READ);
    }

    @Test
    public void testUpdateNotificationStatus_NotFound_Returns404() throws Exception {
        when(notificationService.updateNotificationStatus(99L, NotificationStatus.READ))
                .thenThrow(new ResourceNotFoundException(
                        "Notification not found with ID: 99"));

        mockMvc.perform(patch("/api/notifications/99/status")
                        .param("status", "READ"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Notification not found with ID: 99"));

        verify(notificationService, times(1))
                .updateNotificationStatus(99L, NotificationStatus.READ);
    }

    // ══════════════════════════════════════════════════════════
    // DELETE /api/notifications/{id}
    // ══════════════════════════════════════════════════════════

    @Test
    public void testDeleteNotification_Returns204() throws Exception {
        doNothing().when(notificationService).deleteNotification(1L);

        mockMvc.perform(delete("/api/notifications/1"))
                .andExpect(status().isNoContent());

        verify(notificationService, times(1)).deleteNotification(1L);
    }

    @Test
    public void testDeleteNotification_NotFound_Returns404() throws Exception {
        doThrow(new ResourceNotFoundException("Notification not found with ID: 99"))
                .when(notificationService).deleteNotification(99L);

        mockMvc.perform(delete("/api/notifications/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Notification not found with ID: 99"));

        verify(notificationService, times(1)).deleteNotification(99L);
    }
}
