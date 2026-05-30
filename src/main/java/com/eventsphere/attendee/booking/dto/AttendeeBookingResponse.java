package com.eventsphere.attendee.booking.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record AttendeeBookingResponse(
        UUID bookingId,
        BigDecimal totalAmount,
        String status,
        String checkoutUrl
) {}
