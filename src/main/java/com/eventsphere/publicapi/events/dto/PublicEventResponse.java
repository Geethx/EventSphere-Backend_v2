package com.eventsphere.publicapi.events.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Public event card projection used by the event discovery listing.
 */
public record PublicEventResponse(
        UUID id,
        String title,
        String description,
        String category,
        LocalDateTime eventDate,
        String location,
        Integer totalCapacity,
        String coverImageUrl,
        String organizerName,
        UUID organizerId,
        BigDecimal minTicketPrice,
        BigDecimal maxTicketPrice,
        boolean isFree,
        int availableTickets
) {
}
