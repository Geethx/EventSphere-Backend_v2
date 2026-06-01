package com.eventsphere.publicapi.organizers.service;

import com.eventsphere.attendee.reviews.entity.EventReview;
import com.eventsphere.attendee.reviews.repository.EventReviewRepository;
import com.eventsphere.organizer.events.entity.Event;
import com.eventsphere.organizer.events.repository.EventRepository;
import com.eventsphere.organizer.team.entity.Organizer;
import com.eventsphere.organizer.team.repository.OrganizerRepository;
import com.eventsphere.organizer.ticketing.entity.TicketTier;
import com.eventsphere.organizer.ticketing.repository.TicketTierRepository;
import com.eventsphere.publicapi.events.dto.PublicEventResponse;
import com.eventsphere.identity.repository.UserRepository;
import com.eventsphere.identity.entity.User;
import com.eventsphere.publicapi.organizers.dto.PublicEventDetailResponse;
import com.eventsphere.publicapi.organizers.dto.PublicEventDetailResponse.OrganizerSummary;
import com.eventsphere.publicapi.organizers.dto.PublicEventDetailResponse.ReviewInfo;
import com.eventsphere.publicapi.organizers.dto.PublicEventDetailResponse.TicketTierInfo;
import com.eventsphere.publicapi.organizers.dto.PublicOrganizerResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Read-only query service for public event detail and organizer profile pages.
 */
@Service
@Transactional(readOnly = true)
public class PublicProfileQueryService {

    private final EventRepository eventRepository;
    private final OrganizerRepository organizerRepository;
    private final TicketTierRepository ticketTierRepository;
    private final EventReviewRepository eventReviewRepository;
    private final UserRepository userRepository;

    public PublicProfileQueryService(EventRepository eventRepository,
                                     OrganizerRepository organizerRepository,
                                     TicketTierRepository ticketTierRepository,
                                     EventReviewRepository eventReviewRepository,
                                     UserRepository userRepository) {
        this.eventRepository = eventRepository;
        this.organizerRepository = organizerRepository;
        this.ticketTierRepository = ticketTierRepository;
        this.eventReviewRepository = eventReviewRepository;
        this.userRepository = userRepository;
    }

    // ── Event Detail ────────────────────────────────────────────────────────

    /**
     * Fetches full event detail with organizer info, ticket tiers, and reviews.
     */
    public PublicEventDetailResponse getEventDetail(UUID eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));

        Organizer organizer = event.getOrganizer();

        // Ticket tiers
        List<TicketTierInfo> tierInfos = ticketTierRepository.findByEventId(eventId)
                .stream()
                .map(t -> new TicketTierInfo(t.getId(), t.getName(), t.getPrice(), t.getCapacity()))
                .toList();

        // Reviews (Aggregate across all of the organizer's events)
        List<Event> allOrganizerEvents = eventRepository.findByOrganizerId(organizer.getId());
        List<UUID> eventIds = allOrganizerEvents.stream().map(Event::getId).toList();
        java.util.Map<UUID, String> eventIdToTitle = allOrganizerEvents.stream()
                .collect(java.util.stream.Collectors.toMap(Event::getId, Event::getTitle));

        List<EventReview> evReviews = eventIds.isEmpty() ? java.util.List.of() : eventReviewRepository.findByEventIdIn(eventIds);
        int totalReviews = evReviews.size();
        double ratingSum = evReviews.stream().mapToInt(EventReview::getRating).sum();

        List<UUID> userIds = evReviews.stream().map(EventReview::getUserId).distinct().toList();
        java.util.Map<UUID, String> userIdToName = userIds.isEmpty() ? java.util.Map.of() : userRepository.findAllById(userIds).stream()
                .collect(java.util.stream.Collectors.toMap(User::getId, u -> u.getFullName() != null ? u.getFullName() : "Anonymous Attendee"));

        List<ReviewInfo> allReviewInfos = evReviews.stream()
                .map(r -> new ReviewInfo(
                        r.getId(),
                        r.getRating(),
                        r.getComment(),
                        r.getCreatedAt(),
                        eventIdToTitle.getOrDefault(r.getEventId(), "Unknown Event"),
                        userIdToName.getOrDefault(r.getUserId(), "Anonymous Attendee")
                ))
                .sorted((r1, r2) -> r2.createdAt().compareTo(r1.createdAt()))
                .toList();

        double averageRating = totalReviews > 0 ? ratingSum / totalReviews : 0.0;

        return new PublicEventDetailResponse(
                event.getId(),
                event.getTenantId(),
                event.getTitle(),
                event.getDescription(),
                event.getCategory(),
                event.getEventDate(),
                event.getLocation(),
                event.getTotalCapacity(),
                event.getCoverImageUrl(),
                new OrganizerSummary(
                        organizer.getId(),
                        organizer.getOrganizationName(),
                        organizer.getContactEmail()
                ),
                tierInfos,
                allReviewInfos,
                Math.round(averageRating * 10.0) / 10.0, // round to 1 decimal
                totalReviews
        );
    }

    // ── Organizer Profile ───────────────────────────────────────────────────

    /**
     * Fetches the public organizer profile with upcoming events and aggregated reviews.
     */
    public PublicOrganizerResponse getOrganizerProfile(UUID organizerId) {
        Organizer organizer = organizerRepository.findById(organizerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Organizer not found: " + organizerId));

        // Upcoming events (future dates only)
        List<Event> allEvents = eventRepository.findByOrganizerId(organizerId);
        LocalDateTime now = LocalDateTime.now();

        List<PublicEventResponse> upcomingEvents = allEvents.stream()
                .filter(e -> e.getEventDate() != null && e.getEventDate().isAfter(now))
                .filter(e -> e.getStatus() == com.eventsphere.organizer.events.entity.EventStatus.PUBLISHED)
                .map(this::toPublicEventResponse)
                .toList();

        // Aggregate review scores across all organizer's events
        List<UUID> eventIds = allEvents.stream().map(Event::getId).toList();
        java.util.Map<UUID, String> eventIdToTitle = allEvents.stream()
                .collect(java.util.stream.Collectors.toMap(Event::getId, Event::getTitle));

        List<EventReview> evReviews = eventIds.isEmpty() ? java.util.List.of() : eventReviewRepository.findByEventIdIn(eventIds);
        int totalReviews = evReviews.size();
        double ratingSum = evReviews.stream().mapToInt(EventReview::getRating).sum();

        List<UUID> userIds = evReviews.stream().map(EventReview::getUserId).distinct().toList();
        java.util.Map<UUID, String> userIdToName = userIds.isEmpty() ? java.util.Map.of() : userRepository.findAllById(userIds).stream()
                .collect(java.util.stream.Collectors.toMap(User::getId, u -> u.getFullName() != null ? u.getFullName() : "Anonymous Attendee"));

        List<ReviewInfo> allReviewInfos = evReviews.stream()
                .map(r -> new ReviewInfo(
                        r.getId(),
                        r.getRating(),
                        r.getComment(),
                        r.getCreatedAt(),
                        eventIdToTitle.getOrDefault(r.getEventId(), "Unknown Event"),
                        userIdToName.getOrDefault(r.getUserId(), "Anonymous Attendee")
                ))
                .sorted((r1, r2) -> r2.createdAt().compareTo(r1.createdAt()))
                .toList();

        double averageRating = totalReviews > 0
                ? Math.round((ratingSum / totalReviews) * 10.0) / 10.0
                : 0.0;

        return new PublicOrganizerResponse(
                organizer.getId(),
                organizer.getTenantId(),
                organizer.getOrganizationName(),
                organizer.getContactEmail(),
                upcomingEvents,
                averageRating,
                totalReviews,
                allReviewInfos
        );
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private PublicEventResponse toPublicEventResponse(Event event) {
        List<TicketTier> tiers = ticketTierRepository.findByEventId(event.getId());

        BigDecimal minPrice = tiers.stream()
                .map(TicketTier::getPrice)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        BigDecimal maxPrice = tiers.stream()
                .map(TicketTier::getPrice)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        boolean free = tiers.isEmpty() || tiers.stream()
                .allMatch(t -> t.getPrice().compareTo(BigDecimal.ZERO) == 0);

        int totalTierCapacity = tiers.stream()
                .mapToInt(TicketTier::getCapacity)
                .sum();

        return new PublicEventResponse(
                event.getId(),
                event.getTitle(),
                event.getDescription(),
                event.getCategory(),
                event.getEventDate(),
                event.getLocation(),
                event.getTotalCapacity(),
                event.getCoverImageUrl(),
                event.getOrganizer().getOrganizationName(),
                event.getOrganizer().getId(),
                minPrice,
                maxPrice,
                free,
                Math.max(0, totalTierCapacity)
        );
    }
}
