package com.eventsphere.organizer.gate.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * Request body for the gate scanner check-in endpoint.
 */
public record CheckInRequest(

        @NotNull(message = "attendeeId is required")
        UUID attendeeId
) {}
