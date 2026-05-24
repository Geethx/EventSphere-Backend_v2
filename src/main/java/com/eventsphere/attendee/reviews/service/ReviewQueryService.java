package com.eventsphere.attendee.reviews.service;

import com.eventsphere.attendee.reviews.dto.ReviewResponse;
import com.eventsphere.attendee.reviews.repository.EventReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Read-only queries for event reviews (CQRS query side).
 */
@Service
@Transactional(readOnly = true)
public class ReviewQueryService {

    private final EventReviewRepository reviewRepo;

    public ReviewQueryService(EventReviewRepository reviewRepo) {
        this.reviewRepo = reviewRepo;
    }

    /**
     * Returns all reviews for a given event, most recent first.
     * Public endpoint — no authentication required.
     */
    public List<ReviewResponse> getReviewsForEvent(UUID eventId) {
        return reviewRepo.findByEventIdOrderByCreatedAtDesc(eventId)
                .stream()
                .map(ReviewResponse::from)
                .toList();
    }
}
