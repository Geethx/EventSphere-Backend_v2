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
    List<Event> findByOrganizerUserId(UUID userId);
    Optional<Event> findByIdAndOrganizerUserId(UUID id, UUID userId);
    boolean existsByIdAndOrganizerUserId(UUID id, UUID userId);

    // ── Tenant Admin: Approval Center ────────────────────────────────────────
    List<Event> findByTenantIdAndStatus(UUID tenantId, EventStatus status);

    // ── Tenant Admin: Dashboard ───────────────────────────────────────────────
    long countByTenantIdAndStatusAndEventDateAfter(UUID tenantId, EventStatus status, LocalDateTime after);
    List<Event> findTop5ByTenantIdOrderByCreatedAtDesc(UUID tenantId);
    List<Event> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);

    // ── Campaigns & Newsletter ───────────────────────────────────────────────
    List<Event> findByStatusAndEventDateBetween(EventStatus status, LocalDateTime startDate, LocalDateTime endDate);
    List<Event> findByStatusAndEventDateBefore(EventStatus status, LocalDateTime dateTime);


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
