package com.eventsphere.organizer.ticketing.dto;

import com.eventsphere.organizer.ticketing.entity.Booking;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Read-only projection of a Booking entity (without attendees — use ReceiptPreviewResponse for full detail).
 */
public record BookingResponse(
        UUID id,
        UUID eventId,
        String eventTitle,
        UUID purchaserId,
        String purchaserEmail,
        BigDecimal totalAmount,
        String status,
        String stripePaymentIntentId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static BookingResponse from(Booking b) {
        return new BookingResponse(
                b.getId(),
                b.getEvent().getId(),
                b.getEvent().getTitle(),
                b.getPurchaserId(),
                b.getPurchaserEmail(),
                b.getTotalAmount(),
                b.getStatus(),
                b.getStripePaymentIntentId(),
                b.getCreatedAt(),
                b.getUpdatedAt()
        );
    }
}
