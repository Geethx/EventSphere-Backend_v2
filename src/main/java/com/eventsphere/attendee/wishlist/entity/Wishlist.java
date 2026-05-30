package com.eventsphere.attendee.wishlist.entity;

import com.eventsphere.attendee.tickets.entity.AttendeeEventView;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Wishlist entity — allows an attendee to bookmark events.
 * Unique constraint: one wishlist entry per (user, event).
 */
@Entity
@Table(name = "wishlists", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "event_id"})
})
public class Wishlist {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false, updatable = false)
    private AttendeeEventView event;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public AttendeeEventView getEvent() { return event; }
    public void setEvent(AttendeeEventView event) { this.event = event; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
