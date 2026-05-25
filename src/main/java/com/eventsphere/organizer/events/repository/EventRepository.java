package com.eventsphere.organizer.events.repository;

import com.eventsphere.organizer.events.entity.Event;
import com.eventsphere.organizer.events.entity.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EventRepository extends JpaRepository<Event, UUID> {
    List<Event> findByOrganizerId(UUID organizerId);
    Optional<Event> findByIdAndOrganizerId(UUID id, UUID organizerId);
    boolean existsByIdAndOrganizerId(UUID id, UUID organizerId);

    // ── Tenant Admin: Approval Center ────────────────────────────────────────
    List<Event> findByTenantIdAndStatus(UUID tenantId, EventStatus status);

    // ── Tenant Admin: Dashboard ───────────────────────────────────────────────
    long countByTenantIdAndStatusAndEventDateAfter(UUID tenantId, EventStatus status, LocalDateTime after);

    /** Confirmed bookings for all events belonging to a tenant (for ticket-sales chart). */
    @Query("""
        SELECT e FROM Event e
        WHERE e.tenantId = :tenantId
          AND e.status   = :status
        """)
    List<Event> findAllByTenantIdAndStatus(
            @Param("tenantId") UUID tenantId,
            @Param("status")   EventStatus status);
}
