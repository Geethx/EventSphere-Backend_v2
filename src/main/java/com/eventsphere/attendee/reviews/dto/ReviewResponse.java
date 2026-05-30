package com.eventsphere.attendee.reviews.dto;

import com.eventsphere.attendee.reviews.entity.EventReview;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Read-only projection of an event review.
 */
public record ReviewResponse(
        UUID id,
        UUID eventId,
        UUID userId,
        Integer rating,
        String comment,
        LocalDateTime createdAt
) {
    public static ReviewResponse from(EventReview r) {
        return new ReviewResponse(
                r.getId(),
                r.getEventId(),
                r.getUserId(),
                r.getRating(),
                r.getComment(),
                r.getCreatedAt()
        );
    }
}
