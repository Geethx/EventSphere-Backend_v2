package com.eventsphere.notifications.event;

import java.util.UUID;

public record EventApprovedEvent(
        UUID userId,
        boolean approved,
        String eventTitle,
        String reason
) {
}
