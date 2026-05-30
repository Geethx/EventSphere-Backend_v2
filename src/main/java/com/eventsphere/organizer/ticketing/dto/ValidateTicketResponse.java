package com.eventsphere.organizer.ticketing.dto;

import java.time.LocalDateTime;

public record ValidateTicketResponse(
        String attendeeName,
        String ticketTierName,
        LocalDateTime checkInTime,
        String message
) {}
