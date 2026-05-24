package com.eventsphere.attendee.tickets.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Read-only bounded-context view of the organizer's {@code attendees} table.
 * Used by the gate check-in guard and ticket display.
 */
@Entity
@Immutable
@Table(name = "attendees")
@SQLRestriction("deleted_at IS NULL")
public class AttendeeTicketView {

    @Id
    @Column(updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false, updatable = false)
    private AttendeeBookingView booking;

    @Column(name = "ticket_tier_id", updatable = false)
    private UUID ticketTierId;

    @Column(name = "attendee_name", nullable = false, updatable = false)
    private String attendeeName;

    @Column(name = "attendee_email", nullable = false, updatable = false)
    private String attendeeEmail;

    @Column(name = "qr_code_url", columnDefinition = "TEXT", updatable = false)
    private String qrCodeUrl;

    @Column(name = "check_in_status", updatable = false)
    private Boolean checkInStatus;

    @Column(name = "check_in_time", updatable = false)
    private LocalDateTime checkInTime;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // ── Getters (immutable) ───────────────────────────────────────────────────

    public UUID getId() { return id; }
    public AttendeeBookingView getBooking() { return booking; }
    public UUID getTicketTierId() { return ticketTierId; }
    public String getAttendeeName() { return attendeeName; }
    public String getAttendeeEmail() { return attendeeEmail; }
    public String getQrCodeUrl() { return qrCodeUrl; }
    public Boolean getCheckInStatus() { return checkInStatus; }
    public LocalDateTime getCheckInTime() { return checkInTime; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
