package com.eventsphere.notifications.event;

import java.util.UUID;

public record DisputeWarningEvent(
        UUID organizerUserId,
        String organizerEmail,
        String subject,
        String htmlBody,
        UUID disputeId
) {
}
