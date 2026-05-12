package com.eventsphere.organizer.gate.controller;

import com.eventsphere.organizer.gate.dto.CheckInRequest;
import com.eventsphere.organizer.gate.dto.CheckInResponse;
import com.eventsphere.organizer.gate.service.CheckInCommandService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for gate scanner operations.
 * GATE_SCANNER role users call this endpoint after reading a ticket QR code.
 */
@RestController
@RequestMapping("/api/v1/gate")
public class CheckInController {

    private final CheckInCommandService checkInCommandService;

    public CheckInController(CheckInCommandService checkInCommandService) {
        this.checkInCommandService = checkInCommandService;
    }

    /**
     * Processes a QR-code scan and marks the attendee as checked in.
     * If the attendee was already checked in, returns alreadyCheckedIn=true
     * with the original check-in time — does not return an error.
     */
    @PostMapping("/check-in")
    public ResponseEntity<CheckInResponse> checkIn(
            @RequestBody @Valid CheckInRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        CheckInResponse response = checkInCommandService.processCheckIn(request.attendeeId());
        return ResponseEntity.ok(response);
    }
}
