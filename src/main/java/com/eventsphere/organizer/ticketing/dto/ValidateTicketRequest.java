package com.eventsphere.organizer.ticketing.dto;

import jakarta.validation.constraints.NotBlank;

public record ValidateTicketRequest(
        @NotBlank(message = "Ticket ID is required")
        String ticketId
) {}
