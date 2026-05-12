package com.eventsphere.organizer.ticketing.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * Individual attendee details submitted when creating a booking.
 */
public record AttendeeInput(

        @NotNull(message = "ticketTierId is required")
        UUID ticketTierId,

        @NotBlank(message = "attendeeName is required")
        String attendeeName,

        @NotBlank(message = "attendeeEmail is required")
        @Email(message = "attendeeEmail must be a valid email")
        String attendeeEmail
) {}
