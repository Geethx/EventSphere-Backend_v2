package com.eventsphere.identity.dto;

import java.util.UUID;

public record TeamInviteResponseDto(UUID userId, String email, String message) {}
