package com.eventsphere.attendee.wishlist.controller;

import com.eventsphere.attendee.wishlist.dto.CalendarResponse;
import com.eventsphere.attendee.wishlist.dto.WishlistResponse;
import com.eventsphere.attendee.wishlist.service.CalendarQueryService;
import com.eventsphere.attendee.wishlist.service.WishlistCommandService;
import com.eventsphere.attendee.wishlist.service.WishlistQueryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for the Attendee Wishlist and Calendar features.
 */
@RestController
@RequestMapping("/api/v1/attendee")
public class WishlistController {

    private final WishlistCommandService wishlistCommandService;
    private final WishlistQueryService wishlistQueryService;
    private final CalendarQueryService calendarQueryService;

    public WishlistController(WishlistCommandService wishlistCommandService,
                              WishlistQueryService wishlistQueryService,
                              CalendarQueryService calendarQueryService) {
        this.wishlistCommandService = wishlistCommandService;
        this.wishlistQueryService = wishlistQueryService;
        this.calendarQueryService = calendarQueryService;
    }

    // ─── Wishlist ──────────────────────────────────────────────────────────────

    @GetMapping("/wishlist")
    public ResponseEntity<List<WishlistResponse>> getWishlist(
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(wishlistQueryService.getWishlist(userId));
    }

    @PostMapping("/wishlist/{eventId}")
    public ResponseEntity<WishlistResponse> addToWishlist(
            @PathVariable UUID eventId,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        WishlistResponse response = wishlistCommandService.addToWishlist(userId, eventId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/wishlist/{eventId}")
    public ResponseEntity<Void> removeFromWishlist(
            @PathVariable UUID eventId,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        wishlistCommandService.removeFromWishlist(userId, eventId);
        return ResponseEntity.noContent().build();
    }

    // ─── Calendar ─────────────────────────────────────────────────────────────

    /**
     * Returns the user's purchased tickets formatted for calendar UI sync.
     */
    @GetMapping("/calendar")
    public ResponseEntity<List<CalendarResponse>> getCalendarEvents(
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(calendarQueryService.getCalendarEvents(userId));
    }
}
