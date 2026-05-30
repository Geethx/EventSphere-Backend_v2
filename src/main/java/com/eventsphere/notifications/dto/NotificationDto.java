package com.eventsphere.notifications.dto;

import com.eventsphere.notifications.entity.NotificationType;

import java.time.LocalDateTime;
import java.util.UUID;

public record NotificationDto(
        UUID id,
        String title,
        String message,
        NotificationType type,
        UUID referenceId,
        boolean read,
        LocalDateTime createdAt
) {}
