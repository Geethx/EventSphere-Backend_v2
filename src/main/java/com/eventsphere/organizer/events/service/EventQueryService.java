package com.eventsphere.organizer.events.service;

import com.eventsphere.organizer.events.dto.EventResponse;
import com.eventsphere.organizer.events.entity.Event;
import com.eventsphere.organizer.events.repository.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Read-only queries for the event feature (CQRS query side).
 */
@Service
@Transactional(readOnly = true)
public class EventQueryService {

    private final EventRepository eventRepository;

    public EventQueryService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    /**
     * Returns all non-deleted events belonging to an organizer, ordered by eventDate desc.
     */
    public List<EventResponse> listByOrganizer(UUID organizerId) {
        return eventRepository.findByOrganizerId(organizerId)
                .stream()
                .map(EventResponse::from)
                .toList();
    }

    /**
     * Returns a single event, verifying it belongs to the given organizer.
     */
    public EventResponse getByIdForOrganizer(UUID eventId, UUID organizerId) {
        Event event = eventRepository.findByIdAndOrganizerId(eventId, organizerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Event not found or does not belong to this organizer: " + eventId));
        return EventResponse.from(event);
    }

    /**
     * Public lookup — no organizer ownership check.
     */
    public EventResponse getById(UUID eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));
        return EventResponse.from(event);
    }
}
