package com.eventsphere.domain.dto;

import java.util.UUID;

public record DisputeDto(
    UUID id,
    String organizer,
    String event,
    String reason,
    String status,
    String date
) {}
