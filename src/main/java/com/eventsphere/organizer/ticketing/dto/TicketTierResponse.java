package com.eventsphere.organizer.ticketing.dto;

import com.eventsphere.organizer.ticketing.entity.TicketTier;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Read-only projection of a TicketTier entity.
 */
public record TicketTierResponse(
        UUID id,
        UUID eventId,
        String name,
        BigDecimal price,
        Integer capacity,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static TicketTierResponse from(TicketTier t) {
        return new TicketTierResponse(
                t.getId(),
                t.getEvent().getId(),
                t.getName(),
                t.getPrice(),
                t.getCapacity(),
                t.getCreatedAt(),
                t.getUpdatedAt()
        );
    }
}
