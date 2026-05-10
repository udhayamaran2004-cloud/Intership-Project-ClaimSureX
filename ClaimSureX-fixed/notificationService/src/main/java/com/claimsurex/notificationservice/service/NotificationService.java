package com.claimsurex.notificationservice.service;

import com.claimsurex.notificationservice.dto.NotificationRequestDTO;
import com.claimsurex.notificationservice.dto.NotificationResponseDTO;
import com.claimsurex.notificationservice.enums.NotificationStatus;

import java.util.List;

/**
 * Service interface defining the business operations for
 * notification management in the ClaimSureX system.
 *
 * <p>Implemented by {@link NotificationServiceImpl}.</p>
 *
 * @see NotificationServiceImpl
 */
public interface NotificationService {

    /**
     * Creates a new notification for a user.
     *
     * @param requestDTO the notification data from the client
     * @return the created notification as a response DTO
     */
    NotificationResponseDTO createNotification(NotificationRequestDTO requestDTO);

    /**
     * Retrieves a notification by its unique ID.
     *
     * @param notificationId the ID of the notification to retrieve
     * @return the matching notification as a response DTO
     * @throws com.claimsurex.notificationservice.exception.ResourceNotFoundException
     *         if no notification exists with the given ID
     */
    NotificationResponseDTO getNotificationById(Long notificationId);

    /**
     * Retrieves all notifications for a specific user.
     *
     * @param userId the ID of the user
     * @return a list of all notifications for the user,
     *         or an empty list if none exist
     */
    List<NotificationResponseDTO> getNotificationsByUserId(Long userId);

    /**
     * Retrieves only unread notifications for a specific user.
     *
     * @param userId the ID of the user
     * @return a list of unread notifications for the user,
     *         or an empty list if none exist
     */
    List<NotificationResponseDTO> getUnreadNotificationsByUserId(Long userId);

    /**
     * Updates the status of an existing notification.
     *
     * @param notificationId the ID of the notification to update
     * @param status         the new status to apply
     * @return the updated notification as a response DTO
     * @throws com.claimsurex.notificationservice.exception.ResourceNotFoundException
     *         if no notification exists with the given ID
     */
    NotificationResponseDTO updateNotificationStatus(Long notificationId,
                                                     NotificationStatus status);

    /**
     * Deletes a notification by its unique ID.
     *
     * @param notificationId the ID of the notification to delete
     * @throws com.claimsurex.notificationservice.exception.ResourceNotFoundException
     *         if no notification exists with the given ID
     */
    void deleteNotification(Long notificationId);
}