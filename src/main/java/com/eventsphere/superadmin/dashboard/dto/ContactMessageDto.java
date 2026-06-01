package com.eventsphere.superadmin.dashboard.dto;

import com.eventsphere.publicapi.contact.entity.ContactMessageStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record ContactMessageDto(
        UUID id,
        String firstName,
        String lastName,
        String email,
        String subject,
        String message,
        ContactMessageStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
