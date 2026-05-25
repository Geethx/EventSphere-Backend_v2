package com.eventsphere.notifications.entity;

/**
 * Categories of in-app notifications delivered to platform users.
 */
public enum NotificationType {
    // Organizer flow
    ORGANIZER_APPROVED,
    ORGANIZER_REJECTED,
    EVENT_APPROVED,
    EVENT_REJECTED,
    DISPUTE_WARNING,

    // Attendee flow
    BOOKING_CONFIRMED,
    BOOKING_CANCELLED,
    REFUND_PROCESSED,
    EVENT_CANCELLED,
    EVENT_POSTPONED,

    // General
    SYSTEM_ANNOUNCEMENT
}
