package com.eventsphere.tenantadmin.approvals.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record PendingEventDto(
        UUID eventId,
        String title,
        String location,
        LocalDateTime eventDate,
        String organizerName,
        String organizerEmail,
        LocalDateTime submittedAt
) {}
