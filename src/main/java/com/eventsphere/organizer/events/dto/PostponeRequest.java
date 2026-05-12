package com.eventsphere.organizer.events.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 * Request body for postponing an event to a new date/time.
 */
public record PostponeRequest(

        @NotNull(message = "newDate is required")
        @Future(message = "newDate must be in the future")
        LocalDateTime newDate
) {}
