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
        String category,
        LocalDateTime eventDate,
        String location,
        Integer totalCapacity,
        String coverImageUrl,
        String approvalDocumentUrl,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        // UI convenience fields
        Integer capacity,
        Long bookings,
        String revenue
) {
    public static EventResponse from(Event e) {
        return from(e, 0L, "0.00");
    }

    public static EventResponse from(Event e, Long bookings, String revenue) {
        return new EventResponse(
                e.getId(),
                e.getOrganizer().getId(),
                e.getTitle(),
                e.getDescription(),
                e.getCategory(),
                e.getEventDate(),
                e.getLocation(),
                e.getTotalCapacity(),
                e.getCoverImageUrl(),
                e.getApprovalDocumentUrl(),
                e.getStatus() != null ? e.getStatus().name() : null,
                e.getCreatedAt(),
                e.getUpdatedAt(),
                e.getTotalCapacity(),
                bookings,
                revenue
        );
    }
}
