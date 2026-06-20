package com.eventsphere.attendee.reviews.service;

import com.eventsphere.attendee.reviews.dto.ReviewResponse;
import com.eventsphere.attendee.reviews.dto.SubmitReviewRequest;
import com.eventsphere.attendee.reviews.entity.EventReview;
import com.eventsphere.attendee.reviews.repository.EventReviewRepository;
import com.eventsphere.attendee.tickets.entity.AttendeeEventView;
import com.eventsphere.attendee.tickets.repository.AttendeeBookingViewRepository;
import com.eventsphere.attendee.tickets.repository.AttendeeEventViewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Write operations for event reviews.
 * Enforces two strict constraints:
 * <ol>
 *   <li>The event must be in the past (eventDate &lt; now).</li>
 *   <li>The user must have at least one confirmed booking for the event.</li>
 * </ol>
 */
@Service
@Transactional
public class ReviewCommandService {

    private final EventReviewRepository reviewRepo;
    private final AttendeeEventViewRepository eventRepo;
    private final AttendeeBookingViewRepository bookingRepo;

    public ReviewCommandService(EventReviewRepository reviewRepo,
                                AttendeeEventViewRepository eventRepo,
                                AttendeeBookingViewRepository bookingRepo) {
        this.reviewRepo = reviewRepo;
        this.eventRepo = eventRepo;
        this.bookingRepo = bookingRepo;
    }

    /**
     * Submits a review for a past event the user attended.
     *
     * @throws IllegalStateException    if the event is still upcoming or the user already reviewed it
     * @throws IllegalArgumentException if the event doesn't exist or user didn't attend
     */
    public ReviewResponse submitReview(UUID userId, UUID eventId, SubmitReviewRequest request) {
        // 1. Fetch event and verify it exists
        AttendeeEventView event = eventRepo.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Event not found: " + eventId));

        // Restricts reviews to only events that have already occurred
        if (event.getEventDate().isAfter(LocalDateTime.now())) {
            throw new IllegalStateException(
                    "Cannot review an upcoming event. This event is scheduled for: "
                            + event.getEventDate());
        }

        // Validates that the user has a confirmed booking to prevent fake reviews
        long confirmedCount = bookingRepo.countConfirmedByEventAndUser(eventId, userId);
        if (confirmedCount == 0) {
            throw new IllegalArgumentException(
                    "You did not attend this event — no valid reservation found");
        }

        // Enforces a strict one-review-per-user-per-event limit
        if (reviewRepo.existsByEventIdAndUserId(eventId, userId)) {
            throw new IllegalStateException(
                    "You have already reviewed this event");
        }

        // 5. Persist
        EventReview review = new EventReview();
        review.setEventId(eventId);
        review.setUserId(userId);
        review.setRating(request.rating());
        review.setComment(request.comment());

        return ReviewResponse.from(reviewRepo.save(review));
    }
}
