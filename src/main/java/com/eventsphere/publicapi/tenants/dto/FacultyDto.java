package com.eventsphere.publicapi.tenants.dto;

import java.util.UUID;

public record FacultyDto(
        UUID id,
        String name,
        String code
) {}
