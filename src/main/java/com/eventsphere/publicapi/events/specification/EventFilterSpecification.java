package com.eventsphere.publicapi.events.specification;

import com.eventsphere.organizer.events.entity.Event;
import com.eventsphere.organizer.ticketing.entity.TicketTier;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Builds a dynamic JPA {@link Specification} for public event discovery filtering.
 * <p>
 * Supports filtering by: category (substring match on title/description), date range,
 * free events, price range (via ticket tiers), and ticket availability.
 */
public final class EventFilterSpecification {

    private EventFilterSpecification() {
        // utility class
    }

    /**
     * Composes filter predicates from optional query parameters.
     * {@code null} parameters are silently ignored.
     */
    public static Specification<Event> buildFilter(String category,
                                                   LocalDateTime startDate,
                                                   LocalDateTime endDate,
                                                   Boolean isFree,
                                                   BigDecimal minPrice,
                                                   BigDecimal maxPrice,
                                                   Boolean hasAvailableTickets,
                                                   java.util.UUID tenantId) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // ── Only PUBLISHED events ───────────────────────────────────────
            predicates.add(cb.equal(
                    root.get("status"), 
                    com.eventsphere.organizer.events.entity.EventStatus.PUBLISHED
            ));

            // ── Category/Keyword (case-insensitive substring match on category, title, or description) ────────
            if (category != null && !category.isBlank()) {
                String searchStr = "%" + category.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("category")), searchStr),
                        cb.like(cb.lower(root.get("title")), searchStr),
                        cb.like(cb.lower(root.get("description")), searchStr)
                ));
            }

            // ── Date range ──────────────────────────────────────────────────
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("eventDate"), startDate));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("eventDate"), endDate));
            }

            // ── Free event filter (all ticket tiers have price = 0) ─────────
            if (isFree != null) {
                Subquery<BigDecimal> priceSubquery = query.subquery(BigDecimal.class);
                var tierRoot = priceSubquery.from(TicketTier.class);

                if (isFree) {
                    // MAX price should be 0 (or no tiers at all) ⇒ all tiers are free
                    priceSubquery.select(cb.max(tierRoot.get("price")))
                            .where(cb.equal(tierRoot.get("event").get("id"), root.get("id")));
                    predicates.add(cb.or(
                            cb.isNull(priceSubquery),
                            cb.equal(priceSubquery, BigDecimal.ZERO)
                    ));
                } else {
                    // At least one tier has price > 0
                    priceSubquery.select(cb.max(tierRoot.get("price")))
                            .where(cb.equal(tierRoot.get("event").get("id"), root.get("id")));
                    predicates.add(cb.greaterThan(priceSubquery, BigDecimal.ZERO));
                }
            }

            // ── Price range (at least one tier falls within range) ──────────
            if (minPrice != null || maxPrice != null) {
                Subquery<Long> priceRangeSubquery = query.subquery(Long.class);
                var tierRoot = priceRangeSubquery.from(TicketTier.class);
                List<Predicate> tierPredicates = new ArrayList<>();
                tierPredicates.add(cb.equal(tierRoot.get("event").get("id"), root.get("id")));

                if (minPrice != null) {
                    tierPredicates.add(cb.greaterThanOrEqualTo(tierRoot.get("price"), minPrice));
                }
                if (maxPrice != null) {
                    tierPredicates.add(cb.lessThanOrEqualTo(tierRoot.get("price"), maxPrice));
                }

                priceRangeSubquery.select(cb.count(tierRoot))
                        .where(tierPredicates.toArray(Predicate[]::new));
                predicates.add(cb.greaterThan(priceRangeSubquery, 0L));
            }

            // ── Has available tickets ───────────────────────────────────────
            if (hasAvailableTickets != null && hasAvailableTickets) {
                // total capacity > booked attendee count
                Subquery<Long> bookedSubquery = query.subquery(Long.class);
                var attendeeRoot = bookedSubquery.from(
                        com.eventsphere.organizer.ticketing.entity.Attendee.class);
                bookedSubquery.select(cb.count(attendeeRoot))
                        .where(cb.equal(
                                attendeeRoot.get("booking").get("event").get("id"),
                                root.get("id")
                        ));
                predicates.add(cb.greaterThan(
                        root.get("totalCapacity").as(Long.class),
                        bookedSubquery
                ));
            }

            // ── Tenant filter ───────────────────────────────────────────────
            if (tenantId != null) {
                predicates.add(cb.equal(root.get("tenantId"), tenantId));
            }

            // ── Ensure distinct results when joins are involved ─────────────
            query.distinct(true);

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
