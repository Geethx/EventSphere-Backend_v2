package com.eventsphere.organizer.events.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import com.eventsphere.organizer.events.dto.EmailAttendeesRequest;
import com.eventsphere.organizer.events.dto.EventResponse;
import com.eventsphere.organizer.events.dto.PostponeRequest;
import com.eventsphere.organizer.events.service.EventCommandService;
import com.eventsphere.organizer.events.service.EventQueryService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * REST controller for event management (full CRUD + postpone).
 * All endpoints are organizer-scoped and require Supabase JWT authentication.
 */
@RestController
@RequestMapping("/api/v1/organizers/{organizerId}/events")
public class EventController {

    private final EventCommandService eventCommandService;
    private final EventQueryService eventQueryService;

    public EventController(EventCommandService eventCommandService,
                           EventQueryService eventQueryService) {
        this.eventCommandService = eventCommandService;
        this.eventQueryService = eventQueryService;
    }

    // ─── Query ────────────────────────────────────────────────────────────────

    @GetMapping
    @PreAuthorize("@authz.canActAsOrganizer(#organizerId)")
    public ResponseEntity<List<EventResponse>> listEvents(
            @PathVariable UUID organizerId,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(eventQueryService.listByOrganizer(organizerId));
    }

    @GetMapping("/{eventId}")
    @PreAuthorize("@authz.canActAsOrganizer(#organizerId)")
    public ResponseEntity<EventResponse> getEvent(
            @PathVariable UUID organizerId,
            @PathVariable UUID eventId,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(eventQueryService.getByIdForOrganizer(eventId, organizerId));
    }

    // ─── Commands ─────────────────────────────────────────────────────────────

    /**
     * Creates a new event with an optional cover image.
     * Accepts multipart/form-data. Binary image data is uploaded to Cloudinary;
     * only the returned secure URL is stored in the database.
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("@authz.canActAsOrganizer(#organizerId)")
    public ResponseEntity<EventResponse> createEvent(
            @PathVariable UUID organizerId,
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String category,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime eventDate,
            @RequestParam(required = false) String location,
            @RequestParam Integer totalCapacity,
            @RequestPart(value = "coverImage", required = false) MultipartFile coverImage,
            @RequestPart(value = "approvalDocument", required = false) MultipartFile approvalDocument,
            @AuthenticationPrincipal Jwt jwt) throws IOException {

        EventResponse response = eventCommandService.createEvent(
                organizerId, title, description, category, eventDate, location, totalCapacity, coverImage, approvalDocument);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Updates an existing event. Pass coverImage part to replace the cover photo.
     */
    @PutMapping(value = "/{eventId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("@authz.canActAsOrganizer(#organizerId)")
    public ResponseEntity<EventResponse> updateEvent(
            @PathVariable UUID organizerId,
            @PathVariable UUID eventId,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String category,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime eventDate,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Integer totalCapacity,
            @RequestPart(value = "coverImage", required = false) MultipartFile coverImage,
            @RequestPart(value = "approvalDocument", required = false) MultipartFile approvalDocument,
            @AuthenticationPrincipal Jwt jwt) throws IOException {

        EventResponse response = eventCommandService.updateEvent(
                eventId, organizerId, title, description, category, eventDate, location, totalCapacity, coverImage, approvalDocument);
        return ResponseEntity.ok(response);
    }

    /**
     * Soft-deletes an event (sets deleted_at; the row stays in the database).
     */
    @DeleteMapping("/{eventId}")
    @PreAuthorize("@authz.canActAsOrganizer(#organizerId)")
    public ResponseEntity<Void> deleteEvent(
            @PathVariable UUID organizerId,
            @PathVariable UUID eventId,
            @AuthenticationPrincipal Jwt jwt) {

        eventCommandService.deleteEvent(eventId, organizerId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Postpones the event to a new date/time and dispatches notification emails
     * to all registered attendees.
     */
    @PutMapping("/{eventId}/postpone")
    @PreAuthorize("@authz.canActAsOrganizer(#organizerId)")
    public ResponseEntity<EventResponse> postponeEvent(
            @PathVariable UUID organizerId,
            @PathVariable UUID eventId,
            @RequestBody @Valid PostponeRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        EventResponse response = eventCommandService.postponeEvent(
                eventId, organizerId, request.newDate());
        return ResponseEntity.ok(response);
    }
    /**
     * Sends an email to all registered attendees of an event.
     */
    @PostMapping("/{eventId}/email")
    @PreAuthorize("@authz.canActAsOrganizer(#organizerId)")
    public ResponseEntity<Void> emailAttendees(
            @PathVariable UUID organizerId,
            @PathVariable UUID eventId,
            @RequestBody @Valid EmailAttendeesRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        eventCommandService.emailAttendees(eventId, organizerId, request.subject(), request.body());
        return ResponseEntity.ok().build();
    }
}

