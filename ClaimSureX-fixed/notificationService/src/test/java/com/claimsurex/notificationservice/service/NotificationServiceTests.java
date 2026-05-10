package com.claimsurex.notificationservice.service;

import com.claimsurex.notificationservice.client.AnalyticsServiceClient;
import com.claimsurex.notificationservice.dto.NotificationRequestDTO;
import com.claimsurex.notificationservice.dto.NotificationResponseDTO;
import com.claimsurex.notificationservice.entity.Notification;
import com.claimsurex.notificationservice.enums.NotificationCategory;
import com.claimsurex.notificationservice.enums.NotificationStatus;
import com.claimsurex.notificationservice.exception.ResourceNotFoundException;
import com.claimsurex.notificationservice.repository.NotificationRepository;
import com.claimsurex.notificationservice.service.NotificationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NotificationServiceTests {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private AnalyticsServiceClient analyticsServiceClient;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    // ── Helper: build a sample Notification entity ─────────────
    private Notification buildNotification() {
        Notification n = new Notification();
        n.setNotificationId(1L);
        n.setUserId(101L);
        n.setMessage("Your claim is pending approval.");
        n.setCategory(NotificationCategory.CLAIM);
        n.setStatus(NotificationStatus.UNREAD);
        n.setCreatedDate(LocalDateTime.now());
        return n;
    }

    // ── Helper: build a sample RequestDTO ──────────────────────
    private NotificationRequestDTO buildRequestDTO() {
        NotificationRequestDTO dto = new NotificationRequestDTO();
        dto.setUserId(101L);
        dto.setMessage("Your claim is pending approval.");
        dto.setCategory(NotificationCategory.CLAIM);
        return dto;
    }

    // ── Helper: build a sample ResponseDTO ─────────────────────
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

    // ══════════════════════════════════════════════════════════
    // CREATE
    // ══════════════════════════════════════════════════════════

    @Test
    public void testCreateNotification_Success() {
        NotificationRequestDTO requestDTO = buildRequestDTO();
        Notification notification = buildNotification();
        NotificationResponseDTO responseDTO = buildResponseDTO();

        when(modelMapper.map(requestDTO, Notification.class)).thenReturn(notification);
        when(notificationRepository.save(any(Notification.class))).thenReturn(notification);
        when(modelMapper.map(notification, NotificationResponseDTO.class)).thenReturn(responseDTO);

        NotificationResponseDTO response = notificationService.createNotification(requestDTO);

        assertNotNull(response);
        assertEquals(1L, response.getNotificationId());
        assertEquals(101L, response.getUserId());
        assertEquals("Your claim is pending approval.", response.getMessage());
        assertEquals(NotificationCategory.CLAIM, response.getCategory());
        assertEquals(NotificationStatus.UNREAD, response.getStatus());
        verify(notificationRepository, times(1)).save(any(Notification.class));
    }

    // ══════════════════════════════════════════════════════════
    // GET BY ID
    // ══════════════════════════════════════════════════════════

    @Test
    public void testGetNotificationById_Success() {
        Notification notification = buildNotification();
        NotificationResponseDTO responseDTO = buildResponseDTO();

        when(notificationRepository.findById(1L)).thenReturn(Optional.of(notification));
        when(modelMapper.map(notification, NotificationResponseDTO.class)).thenReturn(responseDTO);

        NotificationResponseDTO response = notificationService.getNotificationById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getNotificationId());
        assertEquals(NotificationStatus.UNREAD, response.getStatus());
        verify(notificationRepository, times(1)).findById(1L);
    }

    @Test
    public void testGetNotificationById_NotFound() {
        when(notificationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> notificationService.getNotificationById(99L));

        verify(notificationRepository, times(1)).findById(99L);
        verify(modelMapper, never()).map(any(), eq(NotificationResponseDTO.class));
    }

    // ══════════════════════════════════════════════════════════
    // GET BY USER ID
    // ══════════════════════════════════════════════════════════

    @Test
    public void testGetNotificationsByUserId_Success() {
        Notification n1 = buildNotification();
        Notification n2 = buildNotification();
        n2.setNotificationId(2L);
        n2.setCategory(NotificationCategory.PAYMENT);

        NotificationResponseDTO r1 = buildResponseDTO();
        NotificationResponseDTO r2 = buildResponseDTO();
        r2.setNotificationId(2L);
        r2.setCategory(NotificationCategory.PAYMENT);

        when(notificationRepository.findByUserId(101L)).thenReturn(List.of(n1, n2));
        when(modelMapper.map(n1, NotificationResponseDTO.class)).thenReturn(r1);
        when(modelMapper.map(n2, NotificationResponseDTO.class)).thenReturn(r2);

        List<NotificationResponseDTO> response =
                notificationService.getNotificationsByUserId(101L);

        assertNotNull(response);
        assertEquals(2, response.size());
        assertEquals(1L, response.get(0).getNotificationId());
        assertEquals(2L, response.get(1).getNotificationId());
        verify(notificationRepository, times(1)).findByUserId(101L);
    }

    @Test
    public void testGetNotificationsByUserId_EmptyList() {
        when(notificationRepository.findByUserId(999L)).thenReturn(List.of());

        List<NotificationResponseDTO> response =
                notificationService.getNotificationsByUserId(999L);

        assertNotNull(response);
        assertTrue(response.isEmpty());
        verify(notificationRepository, times(1)).findByUserId(999L);
        verify(modelMapper, never()).map(any(), eq(NotificationResponseDTO.class));
    }

    // ══════════════════════════════════════════════════════════
    // GET UNREAD BY USER ID
    // ══════════════════════════════════════════════════════════

    @Test
    public void testGetUnreadNotificationsByUserId_Success() {
        Notification unread = buildNotification();
        NotificationResponseDTO responseDTO = buildResponseDTO();

        when(notificationRepository.findByUserIdAndStatus(101L, NotificationStatus.UNREAD))
                .thenReturn(List.of(unread));
        when(modelMapper.map(unread, NotificationResponseDTO.class)).thenReturn(responseDTO);

        List<NotificationResponseDTO> response =
                notificationService.getUnreadNotificationsByUserId(101L);

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(NotificationStatus.UNREAD, response.get(0).getStatus());
        verify(notificationRepository, times(1))
                .findByUserIdAndStatus(101L, NotificationStatus.UNREAD);
    }

    @Test
    public void testGetUnreadNotificationsByUserId_NoneUnread() {
        when(notificationRepository.findByUserIdAndStatus(101L, NotificationStatus.UNREAD))
                .thenReturn(List.of());

        List<NotificationResponseDTO> response =
                notificationService.getUnreadNotificationsByUserId(101L);

        assertNotNull(response);
        assertTrue(response.isEmpty());
        verify(notificationRepository, times(1))
                .findByUserIdAndStatus(101L, NotificationStatus.UNREAD);
        verify(modelMapper, never()).map(any(), eq(NotificationResponseDTO.class));
    }

    // ══════════════════════════════════════════════════════════
    // UPDATE STATUS
    // ══════════════════════════════════════════════════════════

    @Test
    public void testUpdateNotificationStatus_Success() {
        Notification notification = buildNotification();
        Notification updated = buildNotification();
        updated.setStatus(NotificationStatus.READ);

        NotificationResponseDTO responseDTO = buildResponseDTO();
        responseDTO.setStatus(NotificationStatus.READ);

        when(notificationRepository.findById(1L)).thenReturn(Optional.of(notification));
        when(notificationRepository.save(any(Notification.class))).thenReturn(updated);
        when(modelMapper.map(updated, NotificationResponseDTO.class)).thenReturn(responseDTO);

        NotificationResponseDTO response =
                notificationService.updateNotificationStatus(1L, NotificationStatus.READ);

        assertNotNull(response);
        assertEquals(NotificationStatus.READ, response.getStatus());
        verify(notificationRepository, times(1)).findById(1L);
        verify(notificationRepository, times(1)).save(any(Notification.class));
    }

    @Test
    public void testUpdateNotificationStatus_NotFound() {
        when(notificationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> notificationService.updateNotificationStatus(99L, NotificationStatus.READ));

        verify(notificationRepository, times(1)).findById(99L);
        verify(notificationRepository, never()).save(any());
        verify(modelMapper, never()).map(any(), eq(NotificationResponseDTO.class));
    }

    // ══════════════════════════════════════════════════════════
    // DELETE
    // ══════════════════════════════════════════════════════════

    @Test
    public void testDeleteNotification_Success() {
        Notification notification = buildNotification();

        when(notificationRepository.findById(1L)).thenReturn(Optional.of(notification));
        doNothing().when(notificationRepository).delete(notification);

        assertDoesNotThrow(() -> notificationService.deleteNotification(1L));

        verify(notificationRepository, times(1)).findById(1L);
        verify(notificationRepository, times(1)).delete(notification);
    }

    @Test
    public void testDeleteNotification_NotFound() {
        when(notificationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> notificationService.deleteNotification(99L));

        verify(notificationRepository, times(1)).findById(99L);
        verify(notificationRepository, never()).delete(any());
    }
}