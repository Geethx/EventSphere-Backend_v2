package com.eventsphere.attendee.booking.controller;

import com.eventsphere.attendee.booking.dto.AttendeeBookingRequest;
import com.eventsphere.attendee.booking.dto.AttendeeBookingResponse;
import com.eventsphere.attendee.booking.dto.BookingConfirmRequest;
import com.eventsphere.attendee.booking.service.AttendeeBookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attendee")
public class AttendeeBookingController {

    private final AttendeeBookingService attendeeBookingService;

    public AttendeeBookingController(AttendeeBookingService attendeeBookingService) {
        this.attendeeBookingService = attendeeBookingService;
    }

    @PostMapping("/events/{eventId}/bookings")
    public ResponseEntity<AttendeeBookingResponse> createBooking(
            @PathVariable UUID eventId,
            @Valid @RequestBody AttendeeBookingRequest request,
            @AuthenticationPrincipal Jwt jwt) throws Exception {

        String userId = jwt.getSubject();
        AttendeeBookingResponse response = attendeeBookingService.initiateBooking(eventId, request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/bookings/confirm")
    public ResponseEntity<Void> confirmBooking(
            @Valid @RequestBody BookingConfirmRequest request,
            @AuthenticationPrincipal Jwt jwt) throws Exception {

        attendeeBookingService.confirmBooking(request.sessionId());
        return ResponseEntity.ok().build();
    }
}
