package com.eventsphere.notifications.event;

public record PartnershipRequestedEvent(
        String superAdminEmail,
        String subject,
        String htmlBody
) {
}
