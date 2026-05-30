package com.eventsphere.attendee.tickets.dto;

import com.eventsphere.attendee.tickets.entity.AttendeeBookingView;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Read-only projection for the attendee's ticket list (My Tickets).
 */
public record MyTicketResponse(
        UUID bookingId,
        UUID eventId,
        String eventTitle,
        LocalDateTime eventDate,
        String location,
        String coverImageUrl,
        BigDecimal totalAmount,
        String status,
        LocalDateTime purchaseDate
) {
    public static MyTicketResponse from(AttendeeBookingView b) {
        return new MyTicketResponse(
                b.getId(),
                b.getEvent().getId(),
                b.getEvent().getTitle(),
                b.getEvent().getEventDate(),
                b.getEvent().getLocation(),
                b.getEvent().getCoverImageUrl(),
                b.getTotalAmount(),
                b.getStatus(),
                b.getCreatedAt()
        );
    }
}
