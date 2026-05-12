package com.eventsphere.organizer.events.dto;

import com.eventsphere.organizer.events.entity.Event;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Read-only projection of an Event entity.
 */
public record EventResponse(
        UUID id,
        UUID organizerId,
        String title,
        String description,
        LocalDateTime eventDate,
        String location,
        Integer totalCapacity,
        String coverImageUrl,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static EventResponse from(Event e) {
        return new EventResponse(
                e.getId(),
                e.getOrganizer().getId(),
                e.getTitle(),
                e.getDescription(),
                e.getEventDate(),
                e.getLocation(),
                e.getTotalCapacity(),
                e.getCoverImageUrl(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }
}
