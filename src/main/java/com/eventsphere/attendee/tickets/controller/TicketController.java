package com.eventsphere.attendee.tickets.controller;

import com.eventsphere.attendee.tickets.dto.MyTicketResponse;
import com.eventsphere.attendee.tickets.dto.RefundRequestDto;
import com.eventsphere.attendee.tickets.dto.RefundRequestResponse;
import com.eventsphere.attendee.tickets.service.TicketCommandService;
import com.eventsphere.attendee.tickets.service.TicketQueryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for attendee ticket management.
 * Provides upcoming/past ticket views and refund request submission.
 */
@RestController
@RequestMapping("/api/v1/attendee/tickets")
public class TicketController {

    private final TicketQueryService queryService;
    private final TicketCommandService commandService;

    public TicketController(TicketQueryService queryService,
                            TicketCommandService commandService) {
        this.queryService = queryService;
        this.commandService = commandService;
    }

    @GetMapping("/upcoming")
    public ResponseEntity<List<MyTicketResponse>> getUpcomingTickets(
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(queryService.getUpcomingTickets(userId));
    }

    @GetMapping("/past")
    public ResponseEntity<List<MyTicketResponse>> getPastTickets(
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(queryService.getPastTickets(userId));
    }

    /**
     * Submits a refund request. Immediately sets the booking status to REFUND_PENDING,
     * invalidating the QR code at the gate scanner.
     */
    @PostMapping("/{bookingId}/refund-request")
    public ResponseEntity<RefundRequestResponse> requestRefund(
            @PathVariable UUID bookingId,
            @RequestBody @Valid RefundRequestDto request,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        RefundRequestResponse response = commandService.requestRefund(
                userId, bookingId, request.reason());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
