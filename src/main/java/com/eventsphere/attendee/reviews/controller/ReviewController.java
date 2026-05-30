package com.eventsphere.attendee.reviews.controller;

import com.eventsphere.attendee.reviews.dto.ReviewResponse;
import com.eventsphere.attendee.reviews.dto.SubmitReviewRequest;
import com.eventsphere.attendee.reviews.service.ReviewCommandService;
import com.eventsphere.attendee.reviews.service.ReviewQueryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for event reviews.
 * - Authenticated: submit a review for a past attended event.
 * - Public: list all reviews for an event.
 */
@RestController
public class ReviewController {

    private final ReviewCommandService commandService;
    private final ReviewQueryService queryService;

    public ReviewController(ReviewCommandService commandService,
                            ReviewQueryService queryService) {
        this.commandService = commandService;
        this.queryService = queryService;
    }

    /**
     * Submit a review for a past event. Requires authentication.
     * Fails if the event is upcoming or the user has no confirmed booking.
     */
    @PostMapping("/api/v1/attendee/events/{eventId}/reviews")
    public ResponseEntity<ReviewResponse> submitReview(
            @PathVariable UUID eventId,
            @RequestBody @Valid SubmitReviewRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        ReviewResponse response = commandService.submitReview(userId, eventId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Public endpoint — list all reviews for an event.
     */
    @GetMapping("/api/v1/events/{eventId}/reviews")
    public ResponseEntity<List<ReviewResponse>> getReviews(
            @PathVariable UUID eventId) {
        return ResponseEntity.ok(queryService.getReviewsForEvent(eventId));
    }
}
