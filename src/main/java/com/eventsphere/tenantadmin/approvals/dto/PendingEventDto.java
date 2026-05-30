package com.eventsphere.tenantadmin.approvals.dto;

import java.util.UUID;

public record PendingEventDto(
        UUID id,
        String title,
        String organizer,
        String category,
        String date,
        String time,
        String venue,
        Integer capacity,
        String status,
        String coverImageUrl,
        String documentUrl,
        String audience
) {}
