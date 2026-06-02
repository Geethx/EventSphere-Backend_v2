package com.eventsphere.organizer.ticketing.controller;

import com.eventsphere.organizer.ticketing.dto.ValidateTicketRequest;
import com.eventsphere.organizer.ticketing.dto.ValidateTicketResponse;
import com.eventsphere.organizer.ticketing.service.TicketValidationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrganizerTicketController {

    private final TicketValidationService ticketValidationService;

    public OrganizerTicketController(TicketValidationService ticketValidationService) {
        this.ticketValidationService = ticketValidationService;
    }

    @PostMapping("/api/v1/organizers/tickets/validate")
    @PreAuthorize("hasRole('ORGANIZER') or hasRole('SUPER_ADMIN') or hasRole('GATE_SCANNER')")
    public ResponseEntity<ValidateTicketResponse> validateTicket(
            @RequestBody @Valid ValidateTicketRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        String currentUserId = jwt.getSubject();
        ValidateTicketResponse response = ticketValidationService.validateAndCheckIn(request, currentUserId);
        return ResponseEntity.ok(response);
    }
}
