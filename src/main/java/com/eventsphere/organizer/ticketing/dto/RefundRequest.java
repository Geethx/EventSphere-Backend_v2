package com.eventsphere.organizer.ticketing.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request body for issuing a Stripe refund against a booking's payment intent.
 */
public record RefundRequest(

        @NotNull(message = "refundPercentage is required")
        @DecimalMin(value = "0.01", message = "refundPercentage must be > 0")
        @DecimalMax(value = "100.0", message = "refundPercentage must be <= 100")
        Double refundPercentage,

        /** Optional reason to record internally. */
        String reason
) {}
