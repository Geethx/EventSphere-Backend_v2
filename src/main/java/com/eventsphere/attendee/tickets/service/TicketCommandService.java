package com.eventsphere.attendee.tickets.service;

import com.eventsphere.attendee.tickets.dto.RefundRequestResponse;
import com.eventsphere.attendee.tickets.entity.AttendeeBookingView;
import com.eventsphere.attendee.tickets.entity.AttendeeRefundRequest;
import com.eventsphere.attendee.tickets.repository.AttendeeBookingViewRepository;
import com.eventsphere.attendee.tickets.repository.AttendeeRefundRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Write operations for the attendee ticket lifecycle.
 * Handles refund request submission and immediate ticket invalidation.
 */
@Service
@Transactional
public class TicketCommandService {

    private final AttendeeBookingViewRepository bookingRepo;
    private final AttendeeRefundRequestRepository refundRepo;

    public TicketCommandService(AttendeeBookingViewRepository bookingRepo,
                                AttendeeRefundRequestRepository refundRepo) {
        this.bookingRepo = bookingRepo;
        this.refundRepo = refundRepo;
    }

    /**
     * Submits a refund request for a booking.
     * <ol>
     *   <li>Verifies the booking belongs to the requesting user.</li>
     *   <li>Verifies the booking is in a refundable state (CONFIRMED / RECEIPT_DISPATCHED).</li>
     *   <li>Creates an {@link AttendeeRefundRequest} with status PENDING.</li>
     *   <li><b>Immediately sets booking status to REFUND_PENDING</b> — this invalidates the
     *       QR code at the gate scanner (the gate check-in service checks booking status).</li>
     * </ol>
     */
    public RefundRequestResponse requestRefund(UUID userId, UUID bookingId, String reason) {
        AttendeeBookingView booking = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Booking not found: " + bookingId));

        // Ownership check
        if (!userId.equals(booking.getPurchaserId())) {
            throw new SecurityException("You are not the owner of this booking");
        }

        // Status guard
        String currentStatus = booking.getStatus();
        if ("REFUND_PENDING".equals(currentStatus)) {
            throw new IllegalStateException("A refund request is already pending for this booking");
        }
        if ("REVOKED".equals(currentStatus) || "CANCELLED".equals(currentStatus)) {
            throw new IllegalStateException("This booking has already been " + currentStatus.toLowerCase());
        }
        if ("REFUNDED".equals(currentStatus)) {
            throw new IllegalStateException("This booking has already been refunded");
        }

        // Duplicate guard
        if (refundRepo.existsByBookingId(bookingId)) {
            throw new IllegalStateException("A refund request already exists for this booking");
        }

        // Create refund request
        AttendeeRefundRequest refundRequest = new AttendeeRefundRequest();
        refundRequest.setBookingId(bookingId);
        refundRequest.setUserId(userId);
        refundRequest.setReason(reason);
        refundRequest.setStatus("PENDING");
        AttendeeRefundRequest saved = refundRepo.save(refundRequest);

        // *** IMMEDIATELY invalidate the ticket ***
        booking.setStatus("REFUND_PENDING");
        bookingRepo.save(booking);

        return RefundRequestResponse.from(saved,
                "Refund request submitted. Your ticket has been suspended pending organizer review.");
    }
}
