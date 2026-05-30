package com.eventsphere.attendee.tickets.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Attendee bounded-context view of the organizer's {@code bookings} table.
 * Supports both reads (ticket list) and targeted writes (status change to REFUND_PENDING).
 */
@Entity
@Table(name = "bookings")
@SQLRestriction("deleted_at IS NULL")
public class AttendeeBookingView {

    @Id
    @Column(updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false, updatable = false)
    private AttendeeEventView event;

    @Column(name = "purchaser_id", updatable = false)
    private UUID purchaserId;

    @Column(name = "purchaser_email", nullable = false, updatable = false)
    private String purchaserEmail;

    @Column(name = "total_amount", nullable = false, updatable = false)
    private BigDecimal totalAmount;

    @Column(nullable = false)
    private String status;

    @Column(name = "stripe_payment_intent_id", updatable = false)
    private String stripePaymentIntentId;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at", updatable = false)
    private LocalDateTime deletedAt;

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public UUID getId() { return id; }
    public AttendeeEventView getEvent() { return event; }
    public UUID getPurchaserId() { return purchaserId; }
    public String getPurchaserEmail() { return purchaserEmail; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getStatus() { return status; }
    public String getStripePaymentIntentId() { return stripePaymentIntentId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // ── Targeted setter (status only — for refund flow) ───────────────────────

    public void setStatus(String status) { this.status = status; }
}
