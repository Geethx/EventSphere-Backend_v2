package com.eventsphere.organizer.ticketing.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import com.eventsphere.organizer.ticketing.dto.CreateTicketTierRequest;
import com.eventsphere.organizer.ticketing.dto.TicketTierResponse;
import com.eventsphere.organizer.ticketing.service.TicketTierCommandService;
import com.eventsphere.organizer.ticketing.service.TicketTierQueryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for ticket tier management, nested under an event.
 * Capacity-sum validation is enforced in the service layer.
 */
@RestController
@RequestMapping("/api/v1/organizers/events/{eventId}/tiers")
public class TicketTierController {

    private final TicketTierCommandService commandService;
    private final TicketTierQueryService queryService;

    public TicketTierController(TicketTierCommandService commandService,
                                TicketTierQueryService queryService) {
        this.commandService = commandService;
        this.queryService = queryService;
    }

    @GetMapping
    @PreAuthorize("@authz.ownsEvent(#eventId)")
    public ResponseEntity<List<TicketTierResponse>> listTiers(
            @PathVariable UUID eventId,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(queryService.listByEvent(eventId));
    }

    @GetMapping("/{tierId}")
    @PreAuthorize("@authz.ownsTier(#eventId, #tierId)")
    public ResponseEntity<TicketTierResponse> getTier(
            @PathVariable UUID eventId,
            @PathVariable UUID tierId,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(queryService.getById(tierId));
    }

    @PostMapping
    @PreAuthorize("@authz.ownsEvent(#eventId)")
    public ResponseEntity<TicketTierResponse> createTier(
            @PathVariable UUID eventId,
            @RequestBody @Valid CreateTicketTierRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        TicketTierResponse response = commandService.createTier(eventId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{tierId}")
    @PreAuthorize("@authz.ownsTier(#eventId, #tierId)")
    public ResponseEntity<TicketTierResponse> updateTier(
            @PathVariable UUID eventId,
            @PathVariable UUID tierId,
            @RequestBody @Valid CreateTicketTierRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(commandService.updateTier(tierId, request));
    }

    @DeleteMapping("/{tierId}")
    @PreAuthorize("@authz.ownsTier(#eventId, #tierId)")
    public ResponseEntity<Void> deleteTier(
            @PathVariable UUID eventId,
            @PathVariable UUID tierId,
            @AuthenticationPrincipal Jwt jwt) {
        commandService.deleteTier(tierId);
        return ResponseEntity.noContent().build();
    }
}
