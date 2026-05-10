package com.claimsurex.notificationservice.service;

import com.claimsurex.notificationservice.client.AnalyticsServiceClient;
import com.claimsurex.notificationservice.client.dto.AnalyticsEventRequest;
import com.claimsurex.notificationservice.dto.NotificationRequestDTO;
import com.claimsurex.notificationservice.dto.NotificationResponseDTO;
import com.claimsurex.notificationservice.entity.Notification;
import com.claimsurex.notificationservice.enums.NotificationStatus;
import com.claimsurex.notificationservice.exception.ResourceNotFoundException;
import com.claimsurex.notificationservice.repository.NotificationRepository;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import feign.FeignException;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of {@link NotificationService}.
 *
 * <p>Handles all business logic for creating, retrieving,
 * updating, and deleting notifications. Uses {@link ModelMapper}
 * for mapping between entities and DTOs.</p>
 *
 * <p>All lookups by ID throw {@link ResourceNotFoundException}
 * if the record does not exist, which is handled globally by
 * {@link com.claimsurex.notificationservice.exception.GlobalExceptionHandler}.</p>
 *
 * @see NotificationService
 * @see NotificationRepository
 */
@Service
public class NotificationServiceImpl implements NotificationService {

    /** Repository for performing database operations on notifications. */
    private final NotificationRepository notificationRepository;

    /** ModelMapper instance for converting between entities and DTOs. */
    private final ModelMapper modelMapper;
    private final AnalyticsServiceClient analyticsServiceClient;

    /**
     * Constructs a {@code NotificationServiceImpl} with the required dependencies.
     *
     * @param notificationRepository repository for notification data access
     * @param modelMapper            mapper for entity-DTO conversion
     */
    public NotificationServiceImpl(NotificationRepository notificationRepository,
                                   ModelMapper modelMapper,
                                   AnalyticsServiceClient analyticsServiceClient) {
        this.notificationRepository = notificationRepository;
        this.modelMapper = modelMapper;
        this.analyticsServiceClient = analyticsServiceClient;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Maps the request DTO to a {@link Notification} entity,
     * saves it, and returns the saved entity mapped to a response DTO.</p>
     */
    @Override
    public NotificationResponseDTO createNotification(NotificationRequestDTO requestDTO) {
        Notification notification = modelMapper.map(requestDTO, Notification.class);
        Notification saved = notificationRepository.save(notification);
        logAnalyticsEvent(saved);
        return modelMapper.map(saved, NotificationResponseDTO.class);
    }

    private void logAnalyticsEvent(Notification notification) {
        try {
            AnalyticsEventRequest event = AnalyticsEventRequest.builder()
                    .claimId(notification.getUserId())
                    .eventType("NOTIFICATION_CREATED")
                    .amount(null)
                    .date(notification.getCreatedDate().toLocalDate())
                    .status(notification.getStatus().name())
                    .build();
            analyticsServiceClient.logAnalyticsEvent(event);
        } catch (FeignException ex) {
            // Notification flow should not fail if analytics is down
        }
    }

    /**
     * {@inheritDoc}
     *
     * <p>Throws {@link ResourceNotFoundException} if no notification
     * exists with the given ID.</p>
     */
    @Override
    public NotificationResponseDTO getNotificationById(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Notification not found with ID: " + notificationId));
        return modelMapper.map(notification, NotificationResponseDTO.class);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Returns an empty list if no notifications exist for the user.</p>
     */
    @Override
    public List<NotificationResponseDTO> getNotificationsByUserId(Long userId) {
        List<Notification> notifications = notificationRepository.findByUserId(userId);
        return notifications.stream()
                .map(notification -> modelMapper.map(notification, NotificationResponseDTO.class))
                .collect(Collectors.toList());
    }

    /**
     * {@inheritDoc}
     *
     * <p>Filters notifications by {@link NotificationStatus#UNREAD}.
     * Returns an empty list if no unread notifications exist.</p>
     */
    @Override
    public List<NotificationResponseDTO> getUnreadNotificationsByUserId(Long userId) {
        List<Notification> notifications = notificationRepository
                .findByUserIdAndStatus(userId, NotificationStatus.UNREAD);
        return notifications.stream()
                .map(notification -> modelMapper.map(notification, NotificationResponseDTO.class))
                .collect(Collectors.toList());
    }

    /**
     * {@inheritDoc}
     *
     * <p>Fetches the existing notification, updates only the
     * {@code status} field, and saves it back.</p>
     */
    @Override
    public NotificationResponseDTO updateNotificationStatus(Long notificationId,
                                                            NotificationStatus status) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Notification not found with ID: " + notificationId));
        notification.setStatus(status);
        Notification updated = notificationRepository.save(notification);
        return modelMapper.map(updated, NotificationResponseDTO.class);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Fetches the notification first to confirm it exists,
     * then deletes it. Throws {@link ResourceNotFoundException}
     * if the ID does not exist.</p>
     */
    @Override
    public void deleteNotification(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Notification not found with ID: " + notificationId));
        notificationRepository.delete(notification);
    }
}