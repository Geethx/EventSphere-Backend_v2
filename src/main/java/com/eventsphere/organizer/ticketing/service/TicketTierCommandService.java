package com.eventsphere.organizer.ticketing.service;

import com.eventsphere.organizer.events.entity.Event;
import com.eventsphere.organizer.events.repository.EventRepository;
import com.eventsphere.organizer.ticketing.dto.CreateTicketTierRequest;
import com.eventsphere.organizer.ticketing.dto.TicketTierResponse;
import com.eventsphere.organizer.ticketing.entity.TicketTier;
import com.eventsphere.organizer.ticketing.repository.TicketTierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Write operations for ticket tiers.
 * Critical business rule: the sum of all tier capacities for an event must
 * never exceed the event's {@code totalCapacity}.
 */
@Service
@Transactional
public class TicketTierCommandService {

    private final TicketTierRepository ticketTierRepository;
    private final EventRepository eventRepository;

    public TicketTierCommandService(TicketTierRepository ticketTierRepository,
                                    EventRepository eventRepository) {
        this.ticketTierRepository = ticketTierRepository;
        this.eventRepository = eventRepository;
    }

    public TicketTierResponse createTier(UUID eventId, CreateTicketTierRequest request) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));

        // Capacity constraint: existing sum + new capacity <= event total
        int currentSum = ticketTierRepository.sumCapacityByEventId(eventId);
        int proposed = currentSum + request.capacity();
        if (proposed > event.getTotalCapacity()) {
            throw new IllegalArgumentException(String.format(
                    "Capacity exceeded: event allows %d total seats, %d already allocated, cannot add %d more.",
                    event.getTotalCapacity(), currentSum, request.capacity()));
        }

        TicketTier tier = new TicketTier();
        tier.setEvent(event);
        tier.setName(request.name());
        tier.setPrice(request.price());
        tier.setCapacity(request.capacity());

        return TicketTierResponse.from(ticketTierRepository.save(tier));
    }

    public TicketTierResponse updateTier(UUID tierId, CreateTicketTierRequest request) {
        TicketTier tier = ticketTierRepository.findById(tierId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket tier not found: " + tierId));

        Event event = tier.getEvent();

        // Capacity check: sum excluding this tier + new capacity <= event total
        int sumExcluding = ticketTierRepository.sumCapacityByEventIdExcluding(event.getId(), tierId);
        int proposed = sumExcluding + request.capacity();
        if (proposed > event.getTotalCapacity()) {
            throw new IllegalArgumentException(String.format(
                    "Capacity exceeded: event allows %d total seats, %d used by other tiers, cannot set this tier to %d.",
                    event.getTotalCapacity(), sumExcluding, request.capacity()));
        }

        tier.setName(request.name());
        tier.setPrice(request.price());
        tier.setCapacity(request.capacity());

        return TicketTierResponse.from(ticketTierRepository.save(tier));
    }

    public void deleteTier(UUID tierId) {
        TicketTier tier = ticketTierRepository.findById(tierId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket tier not found: " + tierId));
        ticketTierRepository.delete(tier); // soft-deleted via @SQLDelete
    }
}
