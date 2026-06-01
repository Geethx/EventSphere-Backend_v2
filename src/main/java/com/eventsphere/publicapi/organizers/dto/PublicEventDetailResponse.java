package com.eventsphere.publicapi.organizers.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Full event detail projection for the public event detail page.
 * Includes organizer summary, ticket tiers, and reviews.
 */
public record PublicEventDetailResponse(
        UUID id,
        UUID tenantId,
        String title,
        String description,
        String category,
        LocalDateTime eventDate,
        String location,
        Integer totalCapacity,
        String coverImageUrl,
        OrganizerSummary organizer,
        List<TicketTierInfo> ticketTiers,
        List<ReviewInfo> reviews,
        double averageRating,
        int totalReviews
) {

    /**
     * Lightweight organizer card embedded in the event detail.
     */
    public record OrganizerSummary(
            UUID id,
            String organizationName,
            String contactEmail
    ) {
    }

    /**
     * Public ticket tier info (no internal IDs beyond the tier itself).
     */
    public record TicketTierInfo(
            UUID id,
            String name,
            BigDecimal price,
            Integer capacity
    ) {
    }

    /**
     * Public review projection (anonymized — userId not exposed).
     */
    public record ReviewInfo(
            UUID id,
            Integer rating,
            String comment,
            LocalDateTime createdAt,
            String eventName,
            String reviewerName
    ) {
    }
}
