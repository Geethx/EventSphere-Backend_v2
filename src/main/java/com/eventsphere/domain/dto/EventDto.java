package com.eventsphere.domain.dto;

import java.util.UUID;

public record EventDto(
    UUID id,
    String title,
    String organizer,
    String category,
    String date,
    String time,
    String venue,
    Integer capacity,
    String audience,
    String status,
    String documentUrl,
    String coverImageUrl
) {}
