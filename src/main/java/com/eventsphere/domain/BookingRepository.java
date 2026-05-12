package com.eventsphere.domain;

import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingRepository extends JpaRepository<Booking, UUID> {
    
    // Find all bookings for an organizer's events
    @Query("SELECT b FROM Booking b WHERE b.event.organizer.id = :organizerId ORDER BY b.purchaseDate DESC")
    List<Booking> findRecentBookingsByOrganizer(@Param("organizerId") UUID organizerId, Pageable pageable);

    @Query("SELECT b FROM Booking b WHERE b.event.organizer.id = :organizerId AND b.event.id = :eventId")
    List<Booking> findByEventIdAndOrganizerId(@Param("eventId") UUID eventId, @Param("organizerId") UUID organizerId);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.event.id = :eventId AND b.status IN ('CONFIRMED', 'CHECKED_IN')")
    long countConfirmedBookingsForEvent(@Param("eventId") UUID eventId);

    @Query("SELECT SUM(b.amountPaid) FROM Booking b WHERE b.event.id = :eventId AND b.status IN ('CONFIRMED', 'CHECKED_IN')")
    Double sumRevenueForEvent(@Param("eventId") UUID eventId);
}
