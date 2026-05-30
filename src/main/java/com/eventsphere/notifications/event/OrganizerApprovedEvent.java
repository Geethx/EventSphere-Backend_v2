package com.eventsphere.notifications.event;

import java.util.UUID;

public record OrganizerApprovedEvent(
        UUID userId,
        boolean approved,
        String reason
) {
}
