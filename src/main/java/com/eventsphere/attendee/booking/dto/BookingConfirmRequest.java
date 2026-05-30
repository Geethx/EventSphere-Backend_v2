package com.eventsphere.attendee.booking.dto;

import jakarta.validation.constraints.NotBlank;

public record BookingConfirmRequest(
        @NotBlank
        String sessionId
) {}
