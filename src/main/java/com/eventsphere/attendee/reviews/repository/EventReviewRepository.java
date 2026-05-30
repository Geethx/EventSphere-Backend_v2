package com.eventsphere.attendee.reviews.repository;

import com.eventsphere.attendee.reviews.entity.EventReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for event reviews.
 */
public interface EventReviewRepository extends JpaRepository<EventReview, UUID> {

    boolean existsByEventIdAndUserId(UUID eventId, UUID userId);

    List<EventReview> findByEventIdOrderByCreatedAtDesc(UUID eventId);

    List<EventReview> findByEventIdIn(List<UUID> eventIds);
}
