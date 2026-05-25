package com.eventsphere.publicapi.events.repository;

import com.eventsphere.organizer.events.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

/**
 * Read-only repository for public event discovery.
 * Extends {@link JpaSpecificationExecutor} to support dynamic multi-parameter filtering
 * via JPA Criteria API specifications.
 */
public interface PublicEventRepository extends JpaRepository<Event, UUID>,
        JpaSpecificationExecutor<Event> {
}
