package com.eventsphere.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface EventRepository extends JpaRepository<Event, UUID> {
    List<Event> findByTenantId(UUID tenantId);
    List<Event> findByTenantIdAndStatus(UUID tenantId, String status);
    long countByTenantIdAndEventDateAfter(UUID tenantId, java.time.LocalDate date);
    List<Event> findByOrganizerId(UUID organizerId);
}
