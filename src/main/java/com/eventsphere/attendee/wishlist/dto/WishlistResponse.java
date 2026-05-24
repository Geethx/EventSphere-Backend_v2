package com.eventsphere.attendee.wishlist.dto;

import com.eventsphere.attendee.wishlist.entity.Wishlist;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Read-only projection of a wishlist entry with event details.
 */
public record WishlistResponse(
        UUID id,
        UUID eventId,
        String eventTitle,
        LocalDateTime eventDate,
        String location,
        String coverImageUrl,
        LocalDateTime addedAt
) {
    public static WishlistResponse from(Wishlist w) {
        return new WishlistResponse(
                w.getId(),
                w.getEvent().getId(),
                w.getEvent().getTitle(),
                w.getEvent().getEventDate(),
                w.getEvent().getLocation(),
                w.getEvent().getCoverImageUrl(),
                w.getCreatedAt()
        );
    }
}
