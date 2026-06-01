package com.eventsphere.organizer.events.service;

import com.eventsphere.organizer.events.dto.EventResponse;
import com.eventsphere.organizer.events.entity.Event;
import com.eventsphere.organizer.events.repository.EventRepository;
import com.eventsphere.organizer.ticketing.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Read-only queries for the event feature (CQRS query side).
 */
@Service
@Transactional(readOnly = true)
public class EventQueryService {

    private final EventRepository eventRepository;
    private final BookingRepository bookingRepository;

    public EventQueryService(EventRepository eventRepository, BookingRepository bookingRepository) {
        this.eventRepository = eventRepository;
        this.bookingRepository = bookingRepository;
    }

    private EventResponse mapToResponseWithStats(Event event) {
        Long bookings = bookingRepository.countConfirmedBookingsByEventId(event.getId());
        BigDecimal revenue = bookingRepository.sumConfirmedRevenueByEventId(event.getId());
        
        return EventResponse.from(
                event,
                bookings != null ? bookings : 0L,
                revenue != null ? String.format("Rs. %.2f", revenue) : "Rs. 0.00"
        );
    }

    /**
     * Returns all non-deleted events belonging to an organizer, ordered by eventDate desc.
     */
    public List<EventResponse> listByOrganizer(UUID organizerId) {
        return eventRepository.findByOrganizerUserId(organizerId)
                .stream()
                .map(this::mapToResponseWithStats)
                .toList();
    }

    /**
     * Returns all non-deleted events belonging to a tenant.
     */
    public List<EventResponse> listByTenant(UUID tenantId) {
        return eventRepository.findByTenantIdOrderByCreatedAtDesc(tenantId)
                .stream()
                .map(this::mapToResponseWithStats)
                .toList();
    }

    /**
     * Returns a single event, verifying it belongs to the given organizer.
     */
    public EventResponse getByIdForOrganizer(UUID eventId, UUID organizerId) {
        Event event = eventRepository.findByIdAndOrganizerUserId(eventId, organizerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Event not found or does not belong to this organizer: " + eventId));
        return mapToResponseWithStats(event);
    }

    /**
     * Public lookup — no organizer ownership check.
     */
    public EventResponse getById(UUID eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));
        return mapToResponseWithStats(event);
    }
}
