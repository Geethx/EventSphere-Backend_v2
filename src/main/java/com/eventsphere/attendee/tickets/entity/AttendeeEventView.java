package com.eventsphere.attendee.tickets.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Read-only bounded-context projection of the organizer's {@code events} table.
 * The Attendee module uses this to display event info on tickets, calendar, and wishlist
 * without coupling to the Organizer module's Event entity.
 *
 * <p>Marked {@link Immutable} — attendees never mutate event data.</p>
 */
@Entity
@Immutable
@Table(name = "events")
@SQLRestriction("deleted_at IS NULL")
public class AttendeeEventView {

    @Id
    @Column(updatable = false)
    private UUID id;

    @Column(nullable = false, updatable = false)
    private String title;

    @Column(columnDefinition = "TEXT", updatable = false)
    private String description;

    @Column(name = "event_date", nullable = false, updatable = false)
    private LocalDateTime eventDate;

    @Column(updatable = false)
    private String location;

    @Column(name = "total_capacity", updatable = false)
    private Integer totalCapacity;

    @Column(name = "cover_image_url", updatable = false)
    private String coverImageUrl;

    @Column(name = "organizer_id", updatable = false)
    private UUID organizerId;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "deleted_at", updatable = false)
    private LocalDateTime deletedAt;

    // ── Getters (no setters — immutable) ──────────────────────────────────────

    public UUID getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDateTime getEventDate() { return eventDate; }
    public String getLocation() { return location; }
    public Integer getTotalCapacity() { return totalCapacity; }
    public String getCoverImageUrl() { return coverImageUrl; }
    public UUID getOrganizerId() { return organizerId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
}
