package com.eventsphere.publicapi.events.service;

import com.eventsphere.organizer.events.entity.Event;
import com.eventsphere.organizer.ticketing.entity.TicketTier;
import com.eventsphere.organizer.ticketing.repository.TicketTierRepository;
import com.eventsphere.publicapi.events.dto.PublicEventResponse;
import com.eventsphere.publicapi.events.repository.PublicEventRepository;
import com.eventsphere.publicapi.events.specification.EventFilterSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Read-only query service for public event discovery with dynamic filtering.
 */
@Service
@Transactional(readOnly = true)
public class EventDiscoveryQueryService {

    private final PublicEventRepository publicEventRepository;
    private final TicketTierRepository ticketTierRepository;

    public EventDiscoveryQueryService(PublicEventRepository publicEventRepository,
                                      TicketTierRepository ticketTierRepository) {
        this.publicEventRepository = publicEventRepository;
        this.ticketTierRepository = ticketTierRepository;
    }

    /**
     * Discovers events matching the given filter criteria with pagination support.
     *
     * @param category            Substring search on event title (nullable)
     * @param startDate           Earliest event date (nullable)
     * @param endDate             Latest event date (nullable)
     * @param isFree              Filter for free-only or paid-only events (nullable)
     * @param minPrice            Minimum ticket tier price (nullable)
     * @param maxPrice            Maximum ticket tier price (nullable)
     * @param hasAvailableTickets Only events with remaining capacity (nullable)
     * @param pageable            Spring Data pagination/sort parameters
     * @return paginated public event projections
     */
    public Page<PublicEventResponse> discoverEvents(String category,
                                                    LocalDateTime startDate,
                                                    LocalDateTime endDate,
                                                    Boolean isFree,
                                                    BigDecimal minPrice,
                                                    BigDecimal maxPrice,
                                                    Boolean hasAvailableTickets,
                                                    java.util.UUID tenantId,
                                                    Pageable pageable) {

        Specification<Event> spec = EventFilterSpecification.buildFilter(
                category, startDate, endDate, isFree, minPrice, maxPrice, hasAvailableTickets, tenantId);

        return publicEventRepository.findAll(spec, pageable)
                .map(this::toPublicEventResponse);
    }

    /**
     * Maps an Event entity to a public response DTO, enriching with ticket tier pricing.
     */
    private PublicEventResponse toPublicEventResponse(Event event) {
        List<TicketTier> tiers = ticketTierRepository.findByEventId(event.getId());

        BigDecimal minPrice = tiers.stream()
                .map(TicketTier::getPrice)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        BigDecimal maxPrice = tiers.stream()
                .map(TicketTier::getPrice)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        boolean free = tiers.isEmpty() || tiers.stream()
                .allMatch(t -> t.getPrice().compareTo(BigDecimal.ZERO) == 0);

        int totalTierCapacity = tiers.stream()
                .mapToInt(TicketTier::getCapacity)
                .sum();

        // Available tickets is a simplified approximation based on tier capacity.
        // A precise count would require subtracting booked attendees, but for the
        // discovery listing this lightweight approach avoids N+1 booking queries.
        int availableTickets = Math.max(0, totalTierCapacity);

        return new PublicEventResponse(
                event.getId(),
                event.getTitle(),
                event.getDescription(),
                event.getCategory(),
                event.getEventDate(),
                event.getLocation(),
                event.getTotalCapacity(),
                event.getCoverImageUrl(),
                event.getOrganizer().getOrganizationName(),
                event.getOrganizer().getId(),
                minPrice,
                maxPrice,
                free,
                availableTickets
        );
    }
}
