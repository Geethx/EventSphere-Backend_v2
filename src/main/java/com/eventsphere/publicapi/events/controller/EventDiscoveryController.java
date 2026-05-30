package com.eventsphere.publicapi.events.controller;

import com.eventsphere.publicapi.events.dto.PublicEventResponse;
import com.eventsphere.publicapi.events.service.EventDiscoveryQueryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Public event discovery endpoint with advanced filtering and pagination.
 * No authentication required.
 */
@RestController
@RequestMapping("/api/public/events")
public class EventDiscoveryController {

    private final EventDiscoveryQueryService eventDiscoveryQueryService;

    public EventDiscoveryController(EventDiscoveryQueryService eventDiscoveryQueryService) {
        this.eventDiscoveryQueryService = eventDiscoveryQueryService;
    }

    /**
     * GET /api/public/events
     * <p>
     * Supports query parameters:
     * <ul>
     *     <li>{@code category} — substring match on event title</li>
     *     <li>{@code startDate} — earliest event date (ISO 8601)</li>
     *     <li>{@code endDate} — latest event date (ISO 8601)</li>
     *     <li>{@code isFree} — {@code true} for free-only, {@code false} for paid-only</li>
     *     <li>{@code minPrice} — minimum ticket price filter</li>
     *     <li>{@code maxPrice} — maximum ticket price filter</li>
     *     <li>{@code hasAvailableTickets} — only events with remaining capacity</li>
     *     <li>{@code page}, {@code size}, {@code sort} — Spring Data pagination</li>
     * </ul>
     */
    @GetMapping
    public ResponseEntity<Page<PublicEventResponse>> discoverEvents(
            @RequestParam(required = false) String category,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(required = false) Boolean isFree,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean hasAvailableTickets,
            @RequestParam(required = false) java.util.UUID tenantId,
            @PageableDefault(size = 12, sort = "eventDate") Pageable pageable) {

        Page<PublicEventResponse> page = eventDiscoveryQueryService.discoverEvents(
                category, startDate, endDate, isFree, minPrice, maxPrice,
                hasAvailableTickets, tenantId, pageable);

        return ResponseEntity.ok(page);
    }
}
