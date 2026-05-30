package com.eventsphere.attendee.booking.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.Map;
import java.util.UUID;

public record AttendeeBookingRequest(
        @NotEmpty
        Map<UUID, Integer> tickets,
        String promoCode
) {}
