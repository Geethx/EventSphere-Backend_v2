package com.eventsphere.tenantadmin.disputes.dto;

import com.eventsphere.tenantadmin.disputes.entity.DisputeStatus;

import com.eventsphere.tenantadmin.disputes.entity.TargetType;
import java.time.LocalDateTime;
import java.util.UUID;

public record DisputeDto(
        UUID id,
        UUID targetId,
        String targetName,
        TargetType targetType,
        UUID reporterId,
        String reason,
        String description,
        DisputeStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
