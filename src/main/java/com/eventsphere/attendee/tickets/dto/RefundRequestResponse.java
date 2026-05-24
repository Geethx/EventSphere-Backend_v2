package com.eventsphere.attendee.tickets.dto;

import com.eventsphere.attendee.tickets.entity.AttendeeRefundRequest;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response after a refund request is submitted.
 */
public record RefundRequestResponse(
        UUID id,
        UUID bookingId,
        String reason,
        String status,
        LocalDateTime createdAt,
        String message
) {
    public static RefundRequestResponse from(AttendeeRefundRequest r, String message) {
        return new RefundRequestResponse(
                r.getId(),
                r.getBookingId(),
                r.getReason(),
                r.getStatus(),
                r.getCreatedAt(),
                message
        );
    }
}
