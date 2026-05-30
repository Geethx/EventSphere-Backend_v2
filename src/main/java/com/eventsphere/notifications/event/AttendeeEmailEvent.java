package com.eventsphere.notifications.event;

public record AttendeeEmailEvent(
        String attendeeEmail,
        String subject,
        String htmlBody
) {
}
