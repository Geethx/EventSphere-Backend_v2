package com.eventsphere.publicapi.organizers.controller;

import com.eventsphere.publicapi.organizers.dto.PublicEventDetailResponse;
import com.eventsphere.publicapi.organizers.dto.PublicOrganizerResponse;
import com.eventsphere.publicapi.organizers.service.PublicProfileQueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Public endpoints for event detail and organizer profile pages.
 * No authentication required.
 */
@RestController
@RequestMapping("/api/public")
public class PublicProfileController {

    private final PublicProfileQueryService publicProfileQueryService;

    public PublicProfileController(PublicProfileQueryService publicProfileQueryService) {
        this.publicProfileQueryService = publicProfileQueryService;
    }

    /**
     * GET /api/public/events/{eventId}
     * Full event detail with organizer summary, ticket tiers, and reviews.
     */
    @GetMapping("/events/{eventId}")
    public ResponseEntity<PublicEventDetailResponse> getEventDetail(
            @PathVariable UUID eventId) {
        return ResponseEntity.ok(publicProfileQueryService.getEventDetail(eventId));
    }

    /**
     * GET /api/public/organizers/{organizerId}
     * Public organizer profile with upcoming events and aggregated review scores.
     */
    @GetMapping("/organizers/{organizerId}")
    public ResponseEntity<PublicOrganizerResponse> getOrganizerProfile(
            @PathVariable UUID organizerId) {
        return ResponseEntity.ok(publicProfileQueryService.getOrganizerProfile(organizerId));
    }
}
