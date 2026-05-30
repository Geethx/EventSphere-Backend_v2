package com.eventsphere.organizer.gate.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response returned after a gate-scanner check-in attempt.
 */
public record CheckInResponse(
        UUID attendeeId,
        String attendeeName,
        String attendeeEmail,
        UUID eventId,
        String eventTitle,
        String ticketTierName,
        boolean alreadyCheckedIn,
        boolean success,
        LocalDateTime checkInTime,
        String message
) {}
