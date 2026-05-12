package com.eventsphere.organizer.events.repository;

import com.eventsphere.organizer.events.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface EventRepository extends JpaRepository<Event, UUID> {
    java.util.List<Event> findByOrganizerId(UUID organizerId);
    java.util.Optional<Event> findByIdAndOrganizerId(UUID id, UUID organizerId);
    boolean existsByIdAndOrganizerId(UUID id, UUID organizerId);
}
