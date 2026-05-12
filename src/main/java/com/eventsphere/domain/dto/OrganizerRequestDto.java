package com.eventsphere.domain.dto;

import java.util.UUID;

public record OrganizerRequestDto(
    UUID id,
    String name,
    String email,
    String phone,
    String clubName,
    String description,
    String date,
    String documentUrl
) {}
