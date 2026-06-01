package com.eventsphere.publicapi.organizers.dto;

import com.eventsphere.publicapi.events.dto.PublicEventResponse;

import java.util.List;
import java.util.UUID;

/**
 * Public organizer profile with upcoming events and aggregated review scores.
 */
public record PublicOrganizerResponse(
        UUID id,
        UUID tenantId,
        String organizationName,
        String contactEmail,
        List<PublicEventResponse> upcomingEvents,
        double averageRating,
        int totalReviews,
        List<PublicEventDetailResponse.ReviewInfo> reviews
) {
}
