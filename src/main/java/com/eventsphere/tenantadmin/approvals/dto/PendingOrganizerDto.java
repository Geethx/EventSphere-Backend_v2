package com.eventsphere.tenantadmin.approvals.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record PendingOrganizerDto(
        UUID profileId,
        UUID userId,
        String fullName,
        String email,
        String clubName,
        String approvalDocumentUrl,
        LocalDateTime registeredAt
) {}
