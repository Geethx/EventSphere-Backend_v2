package com.eventsphere.organizer.ticketing.repository;

import com.eventsphere.organizer.ticketing.entity.TicketTier;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface TicketTierRepository extends JpaRepository<TicketTier, UUID> {
    java.util.List<TicketTier> findByEventId(UUID eventId);

    @org.springframework.data.jpa.repository.Query(
            "SELECT COALESCE(SUM(t.capacity), 0) FROM TicketTier t WHERE t.event.id = :eventId")
    int sumCapacityByEventId(@org.springframework.data.repository.query.Param("eventId") UUID eventId);

    @org.springframework.data.jpa.repository.Query(
            "SELECT COALESCE(SUM(t.capacity), 0) FROM TicketTier t WHERE t.event.id = :eventId AND t.id <> :excludeId")
    int sumCapacityByEventIdExcluding(
            @org.springframework.data.repository.query.Param("eventId") UUID eventId,
            @org.springframework.data.repository.query.Param("excludeId") UUID excludeId);
}
