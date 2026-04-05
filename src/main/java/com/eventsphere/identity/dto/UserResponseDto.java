package com.eventsphere.identity.dto;

import com.eventsphere.identity.entity.Role;
import com.eventsphere.identity.entity.UserStatus;
import java.util.UUID;

public record UserResponseDto(
        UUID id,
        String email,
        String fullName,
        String phone,
        Role role,
        UUID tenantId,
        UUID invitedBy,
        UserStatus status,
        AttendeeProfileDto attendeeProfile,
        OrganizerProfileDto organizerProfile) {}
