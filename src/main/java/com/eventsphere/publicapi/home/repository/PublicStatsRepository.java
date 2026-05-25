package com.eventsphere.publicapi.home.repository;

import com.eventsphere.organizer.events.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.UUID;

/**
 * Read-only repository for platform-wide aggregate statistics.
 * Queries span the organizer module's {@code events}, {@code bookings},
 * and {@code attendees} tables.
 */
public interface PublicStatsRepository extends JpaRepository<Event, UUID> {

    /**
     * Total number of non-deleted events on the platform.
     */
    @Query("SELECT COUNT(e) FROM com.eventsphere.organizer.events.entity.Event e")
    long countAllEvents();

    /**
     * Total tickets sold (attendee rows linked to confirmed/pending bookings).
     * Uses a native query because the Attendee entity lives in the ticketing package
     * and we need a simple aggregate count.
     */
    @Query(value = "SELECT COUNT(*) FROM attendees a " +
            "JOIN bookings b ON a.booking_id = b.id " +
            "WHERE b.deleted_at IS NULL AND b.status IN ('CONFIRMED', 'PENDING')",
            nativeQuery = true)
    long countAllTicketsSold();
}
