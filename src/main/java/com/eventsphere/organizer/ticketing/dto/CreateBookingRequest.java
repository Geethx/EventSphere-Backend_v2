package com.eventsphere.organizer.ticketing.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

/**
 * Request body for creating a booking after the frontend completes Stripe Checkout.
 * The stripePaymentIntentId is recorded for potential future refunds.
 */
public record CreateBookingRequest(

        @NotNull(message = "eventId is required")
        UUID eventId,

        @NotBlank(message = "purchaserEmail is required")
        @Email(message = "purchaserEmail must be valid")
        String purchaserEmail,

        /** Optional — populated when the purchaser is an authenticated Supabase user. */
        UUID purchaserId,

        /** Optional promo code to apply during booking creation. */
        String promoCode,

        /** Stripe Payment Intent ID from the frontend checkout session. */
        String stripePaymentIntentId,

        @NotEmpty(message = "At least one attendee is required")
        @Valid
        List<AttendeeInput> attendees
) {}
