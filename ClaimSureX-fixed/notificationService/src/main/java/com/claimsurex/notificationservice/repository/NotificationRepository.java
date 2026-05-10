package com.claimsurex.notificationservice.repository;

import com.claimsurex.notificationservice.entity.Notification;
import com.claimsurex.notificationservice.enums.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link Notification} entities.
 *
 * <p>Extends {@link JpaRepository} to inherit standard CRUD operations
 * such as {@code save()}, {@code findById()}, {@code findAll()},
 * and {@code deleteById()} without any additional implementation.</p>
 *
 * <p>Custom derived query methods are declared here and automatically
 * implemented by Spring Data JPA at runtime based on method naming
 * conventions.</p>
 *
 * @see Notification
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    /**
     * Retrieves all notifications belonging to a specific user.
     *
     * <p>Spring Data JPA derives the query automatically:
     * {@code SELECT * FROM notifications WHERE user_id = ?}</p>
     *
     * @param userId the ID of the user whose notifications to retrieve
     * @return a list of all notifications for the given user,
     *         or an empty list if none exist
     */
    List<Notification> findByUserId(Long userId);

    /**
     * Retrieves all notifications for a specific user filtered by status.
     *
     * <p>Spring Data JPA derives the query automatically:
     * {@code SELECT * FROM notifications WHERE user_id = ? AND status = ?}</p>
     *
     * <p>Primarily used to fetch {@link NotificationStatus#UNREAD}
     * notifications for a user.</p>
     *
     * @param userId the ID of the user whose notifications to retrieve
     * @param status the status to filter by
     * @return a list of matching notifications,
     *         or an empty list if none match
     */
    List<Notification> findByUserIdAndStatus(Long userId, NotificationStatus status);
}