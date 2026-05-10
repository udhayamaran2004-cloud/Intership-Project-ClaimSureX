package com.claimsurex.notificationservice.repository;

import com.claimsurex.notificationservice.entity.Notification;
import com.claimsurex.notificationservice.enums.NotificationCategory;
import com.claimsurex.notificationservice.enums.NotificationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class NotificationRepositoryTests {

    @Autowired
    private NotificationRepository notificationRepository;

    @BeforeEach
    public void setUp() {
        notificationRepository.deleteAll();
    }

    // ── Helper: build and save a notification ──────────────────
    private Notification saveNotification(Long userId, String message,
                                          NotificationCategory category,
                                          NotificationStatus status) {
        Notification n = new Notification();
        n.setUserId(userId);
        n.setMessage(message);
        n.setCategory(category);
        n.setStatus(status);
        return notificationRepository.save(n);
    }

    // ══════════════════════════════════════════════════════════
    // SAVE
    // ══════════════════════════════════════════════════════════

    @Test
    public void testSaveNotification_Success() {
        Notification saved = saveNotification(
                101L,
                "Your claim is pending approval.",
                NotificationCategory.CLAIM,
                NotificationStatus.UNREAD);

        assertNotNull(saved.getNotificationId());
        assertEquals(101L, saved.getUserId());
        assertEquals("Your claim is pending approval.", saved.getMessage());
        assertEquals(NotificationCategory.CLAIM, saved.getCategory());
        assertEquals(NotificationStatus.UNREAD, saved.getStatus());
        assertNotNull(saved.getCreatedDate());
    }

    // ══════════════════════════════════════════════════════════
    // FIND BY ID
    // ══════════════════════════════════════════════════════════

    @Test
    public void testFindById_Success() {
        Notification saved = saveNotification(
                101L,
                "Your assessment is ready.",
                NotificationCategory.ASSESSMENT,
                NotificationStatus.UNREAD);

        Optional<Notification> result =
                notificationRepository.findById(saved.getNotificationId());

        assertTrue(result.isPresent());
        assertEquals(saved.getNotificationId(), result.get().getNotificationId());
    }

    @Test
    public void testFindById_NotFound() {
        Optional<Notification> result = notificationRepository.findById(999L);
        assertFalse(result.isPresent());
    }

    // ══════════════════════════════════════════════════════════
    // FIND BY USER ID
    // ══════════════════════════════════════════════════════════

    @Test
    public void testFindByUserId_Success() {
        saveNotification(101L, "Claim alert.",
                NotificationCategory.CLAIM, NotificationStatus.UNREAD);
        saveNotification(101L, "Payment processed.",
                NotificationCategory.PAYMENT, NotificationStatus.READ);
        saveNotification(202L, "Fraud detected.",
                NotificationCategory.FRAUD, NotificationStatus.UNREAD);

        List<Notification> result = notificationRepository.findByUserId(101L);

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(n -> n.getUserId().equals(101L)));
    }

    @Test
    public void testFindByUserId_NoNotificationsForUser() {
        List<Notification> result = notificationRepository.findByUserId(999L);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ══════════════════════════════════════════════════════════
    // FIND BY USER ID AND STATUS
    // ══════════════════════════════════════════════════════════

    @Test
    public void testFindByUserIdAndStatus_Unread() {
        saveNotification(101L, "Claim alert.",
                NotificationCategory.CLAIM, NotificationStatus.UNREAD);
        saveNotification(101L, "Payment processed.",
                NotificationCategory.PAYMENT, NotificationStatus.READ);
        saveNotification(101L, "Fraud alert.",
                NotificationCategory.FRAUD, NotificationStatus.DISMISSED);

        List<Notification> result =
                notificationRepository.findByUserIdAndStatus(101L, NotificationStatus.UNREAD);

        assertEquals(1, result.size());
        assertEquals(NotificationStatus.UNREAD, result.get(0).getStatus());
    }

    @Test
    public void testFindByUserIdAndStatus_NoneMatch() {
        saveNotification(101L, "Claim alert.",
                NotificationCategory.CLAIM, NotificationStatus.READ);

        List<Notification> result =
                notificationRepository.findByUserIdAndStatus(101L, NotificationStatus.UNREAD);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ══════════════════════════════════════════════════════════
    // UPDATE STATUS
    // ══════════════════════════════════════════════════════════

    @Test
    public void testUpdateNotificationStatus_Success() {
        Notification saved = saveNotification(
                101L,
                "Your claim is pending approval.",
                NotificationCategory.CLAIM,
                NotificationStatus.UNREAD);

        saved.setStatus(NotificationStatus.READ);
        Notification updated = notificationRepository.save(saved);

        assertEquals(NotificationStatus.READ, updated.getStatus());
        assertEquals(saved.getNotificationId(), updated.getNotificationId());
    }

    // ══════════════════════════════════════════════════════════
    // DELETE
    // ══════════════════════════════════════════════════════════

    @Test
    public void testDeleteNotification_Success() {
        Notification saved = saveNotification(
                101L,
                "Your claim is pending approval.",
                NotificationCategory.CLAIM,
                NotificationStatus.UNREAD);

        notificationRepository.delete(saved);

        Optional<Notification> result =
                notificationRepository.findById(saved.getNotificationId());
        assertFalse(result.isPresent());
    }

    // ══════════════════════════════════════════════════════════
    // CREATED DATE AUTO SET
    // ══════════════════════════════════════════════════════════

    @Test
    public void testCreatedDate_AutoSetOnSave() {
        Notification saved = saveNotification(
                101L,
                "Assessment scheduled.",
                NotificationCategory.ASSESSMENT,
                NotificationStatus.UNREAD);

        assertNotNull(saved.getCreatedDate());
        assertTrue(saved.getCreatedDate().isBefore(
                saved.getCreatedDate().plusSeconds(1)));
    }

    // ══════════════════════════════════════════════════════════
    // DEFAULT STATUS
    // ══════════════════════════════════════════════════════════

    @Test
    public void testDefaultStatus_IsUnread_WhenNotProvided() {
        Notification n = new Notification();
        n.setUserId(101L);
        n.setMessage("Missing document alert.");
        n.setCategory(NotificationCategory.CLAIM);
        // status intentionally not set
        Notification saved = notificationRepository.save(n);

        assertEquals(NotificationStatus.UNREAD, saved.getStatus());
    }
}
