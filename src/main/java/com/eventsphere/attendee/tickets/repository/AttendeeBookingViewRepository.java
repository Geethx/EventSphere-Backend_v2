package com.eventsphere.attendee.tickets.repository;

import com.eventsphere.attendee.tickets.entity.AttendeeBookingView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Repository for the attendee bounded-context booking view.
 * Supports ticket listing (upcoming vs. past) and refund status checks.
 */
public interface AttendeeBookingViewRepository extends JpaRepository<AttendeeBookingView, UUID> {

    @Query("""
            SELECT b FROM AttendeeBookingView b
            JOIN FETCH b.event e
            WHERE b.purchaserId = :userId
              AND e.eventDate >= :now
              AND b.status NOT IN ('REVOKED', 'CANCELLED')
            ORDER BY e.eventDate ASC
            """)
    List<AttendeeBookingView> findUpcomingByUserId(
            @Param("userId") UUID userId,
            @Param("now") LocalDateTime now);

    @Query("""
            SELECT b FROM AttendeeBookingView b
            JOIN FETCH b.event e
            WHERE b.purchaserId = :userId
              AND e.eventDate < :now
            ORDER BY e.eventDate DESC
            """)
    List<AttendeeBookingView> findPastByUserId(
            @Param("userId") UUID userId,
            @Param("now") LocalDateTime now);

    @Query("""
            SELECT COUNT(b) FROM AttendeeBookingView b
            WHERE b.event.id = :eventId
              AND b.purchaserId = :userId
              AND b.status IN ('CONFIRMED', 'RECEIPT_DISPATCHED')
            """)
    long countConfirmedByEventAndUser(
            @Param("eventId") UUID eventId,
            @Param("userId") UUID userId);

    @Query("""
            SELECT b FROM AttendeeBookingView b
            JOIN FETCH b.event e
            WHERE b.purchaserId = :userId
              AND b.status NOT IN ('REVOKED', 'CANCELLED')
            ORDER BY e.eventDate ASC
            """)
    List<AttendeeBookingView> findAllActiveByUserId(@Param("userId") UUID userId);
}
