package com.eventsphere.organizer.ticketing.service;

import com.eventsphere.organizer.ticketing.dto.TicketTierResponse;
import com.eventsphere.organizer.ticketing.repository.TicketTierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Read-only queries for ticket tiers (CQRS query side).
 */
@Service
@Transactional(readOnly = true)
public class TicketTierQueryService {

    private final TicketTierRepository ticketTierRepository;

    public TicketTierQueryService(TicketTierRepository ticketTierRepository) {
        this.ticketTierRepository = ticketTierRepository;
    }

    public List<TicketTierResponse> listByEvent(UUID eventId) {
        return ticketTierRepository.findByEventId(eventId)
                .stream()
                .map(TicketTierResponse::from)
                .toList();
    }

    public TicketTierResponse getById(UUID tierId) {
        return ticketTierRepository.findById(tierId)
                .map(TicketTierResponse::from)
                .orElseThrow(() -> new IllegalArgumentException("Ticket tier not found: " + tierId));
    }
}
