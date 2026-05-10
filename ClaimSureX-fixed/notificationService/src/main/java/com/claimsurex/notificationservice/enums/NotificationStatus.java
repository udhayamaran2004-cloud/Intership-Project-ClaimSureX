package com.claimsurex.notificationservice.enums;

/**
 * Represents the read status of a notification.
 *
 * <p>Tracks whether the user has seen or acted on a notification:</p>
 * <ul>
 *   <li>{@link #UNREAD} — notification has not been seen by the user</li>
 *   <li>{@link #READ} — notification has been viewed by the user</li>
 *   <li>{@link #DISMISSED} — notification has been dismissed by the user</li>
 * </ul>
 *
 * <p>New notifications default to {@link #UNREAD} via the
 * {@code @PrePersist} hook in the {@code Notification} entity.</p>
 *
 * <p>Stored as a {@code STRING} in the database via
 * {@code @Enumerated(EnumType.STRING)} on the entity.</p>
 */
public enum NotificationStatus {

    /** Notification has not been seen by the user. */
    UNREAD,

    /** Notification has been viewed by the user. */
    READ,

    /** Notification has been dismissed by the user. */
    DISMISSED
}