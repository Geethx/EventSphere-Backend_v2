package com.eventsphere.organizer.events.controller;

import com.eventsphere.organizer.events.service.EventCommandService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for global event management (admin tasks).
 */
@RestController
@RequestMapping("/api/v1/events")
public class GlobalEventController {

    private final EventCommandService eventCommandService;

    public GlobalEventController(EventCommandService eventCommandService) {
        this.eventCommandService = eventCommandService;
    }

    /**
     * Soft-deletes an event globally.
     */
    @DeleteMapping("/{eventId}")
    public ResponseEntity<Void> deleteEvent(
            @PathVariable UUID eventId,
            java.security.Principal principal,
            @AuthenticationPrincipal Jwt jwt) {
        
        UUID userId = UUID.fromString(jwt.getSubject());
        java.util.Collection<org.springframework.security.core.GrantedAuthority> authorities = java.util.Collections.emptyList();
        
        if (principal instanceof JwtAuthenticationToken auth) {
            authorities = auth.getAuthorities();
        }

        eventCommandService.deleteEventGlobal(eventId, userId, authorities);
        return ResponseEntity.noContent().build();
    }
}
