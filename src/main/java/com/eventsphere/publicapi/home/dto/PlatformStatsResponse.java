package com.eventsphere.publicapi.home.dto;

/**
 * Aggregate platform statistics for the public landing page.
 */
public record PlatformStatsResponse(
        long totalUniversities,
        long totalEventsHosted,
        long totalTicketsSold
) {
}
