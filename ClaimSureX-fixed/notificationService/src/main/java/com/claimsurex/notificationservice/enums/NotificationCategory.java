package com.claimsurex.notificationservice.enums;

/**
 * Represents the category of a notification in the ClaimSureX system.
 *
 * <p>Each notification is tagged with a category that indicates
 * which part of the claims process it relates to:</p>
 * <ul>
 *   <li>{@link #CLAIM} — alerts related to claim submissions or updates</li>
 *   <li>{@link #ASSESSMENT} — alerts related to claim assessments</li>
 *   <li>{@link #PAYMENT} — alerts related to payment processing</li>
 *   <li>{@link #FRAUD} — alerts related to suspected fraudulent activity</li>
 * </ul>
 *
 * <p>Stored as a {@code STRING} in the database via
 * {@code @Enumerated(EnumType.STRING)} on the entity.</p>
 */
public enum NotificationCategory {

    /** Alert relates to a claim submission or update. */
    CLAIM,

    /** Alert relates to a claim assessment. */
    ASSESSMENT,

    /** Alert relates to payment processing. */
    PAYMENT,

    /** Alert relates to suspected fraudulent activity. */
    FRAUD
}