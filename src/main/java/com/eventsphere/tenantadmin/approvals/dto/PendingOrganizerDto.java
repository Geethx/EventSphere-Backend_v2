package com.eventsphere.tenantadmin.approvals.dto;

import java.util.UUID;

public record PendingOrganizerDto(
        UUID id,
        String name,
        String email,
        String clubName,
        String description,
        String phone,
        String documentUrl,
        String date
) {}
