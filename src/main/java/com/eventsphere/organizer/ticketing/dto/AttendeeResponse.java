package com.eventsphere.organizer.ticketing.dto;

import com.eventsphere.organizer.ticketing.entity.Attendee;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Read-only projection of an Attendee entity.
 */
public record AttendeeResponse(
        UUID id,
        UUID bookingId,
        UUID ticketTierId,
        String attendeeName,
        String attendeeEmail,
        String qrCodeUrl,
        Boolean checkInStatus,
        LocalDateTime checkInTime,
        LocalDateTime createdAt
) {
    public static AttendeeResponse from(Attendee a) {
        return new AttendeeResponse(
                a.getId(),
                a.getBooking().getId(),
                a.getTicketTier().getId(),
                a.getAttendeeName(),
                a.getAttendeeEmail(),
                a.getQrCodeUrl(),
                a.getCheckInStatus(),
                a.getCheckInTime(),
                a.getCreatedAt()
        );
    }
}
