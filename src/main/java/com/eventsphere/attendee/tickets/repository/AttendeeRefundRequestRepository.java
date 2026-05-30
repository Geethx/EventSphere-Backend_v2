package com.eventsphere.attendee.tickets.repository;

import com.eventsphere.attendee.tickets.entity.AttendeeRefundRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for attendee-owned refund requests.
 */
public interface AttendeeRefundRequestRepository extends JpaRepository<AttendeeRefundRequest, UUID> {

    boolean existsByBookingId(UUID bookingId);

    Optional<AttendeeRefundRequest> findByBookingId(UUID bookingId);
}
