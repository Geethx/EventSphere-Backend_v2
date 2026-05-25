package com.eventsphere.tenantadmin.disputes.dto;

import com.eventsphere.tenantadmin.disputes.entity.DisputeStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record DisputeDto(
        UUID id,
        UUID organizerId,
        String organizerName,
        UUID reporterId,
        String subject,
        String description,
        DisputeStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
