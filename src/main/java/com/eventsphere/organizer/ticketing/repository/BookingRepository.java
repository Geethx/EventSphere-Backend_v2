package com.eventsphere.organizer.ticketing.repository;

import com.eventsphere.organizer.ticketing.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, UUID> {
    List<Booking> findByEventId(UUID eventId);
    Optional<Booking> findByIdAndEventId(UUID id, UUID eventId);
    List<Booking> findByEventIdOrderByCreatedAtDesc(UUID eventId);

    /**
     * Fetches confirmed bookings for all events belonging to a tenant.
     * Used by the Tenant Admin ticket-sales dashboard chart.
     */
    @Query("""
        SELECT b FROM Booking b
        WHERE b.event.tenantId = :tenantId
          AND b.status         = 'CONFIRMED'
          AND b.createdAt     >= :since
        ORDER BY b.createdAt
        """)
    List<Booking> findConfirmedByTenantIdSince(
            @Param("tenantId") UUID tenantId,
            @Param("since")    LocalDateTime since);
}
