package com.eventsphere.attendee.wishlist.dto;

import com.eventsphere.attendee.tickets.entity.AttendeeBookingView;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Calendar-friendly DTO shaped for iCal/FullCalendar consumption.
 * Returns only the fields a calendar UI needs.
 */
public record CalendarResponse(
        UUID bookingId,
        String title,
        LocalDateTime eventDate,
        String location,
        String status,
        BigDecimal totalAmount
) {
    public static CalendarResponse from(AttendeeBookingView b) {
        return new CalendarResponse(
                b.getId(),
                b.getEvent().getTitle(),
                b.getEvent().getEventDate(),
                b.getEvent().getLocation(),
                b.getStatus(),
                b.getTotalAmount()
        );
    }
}
