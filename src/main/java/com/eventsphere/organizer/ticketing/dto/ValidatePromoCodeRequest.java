package com.eventsphere.organizer.ticketing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Public request to validate a promo code and calculate the discounted price.
 */
public record ValidatePromoCodeRequest(

        @NotBlank(message = "code is required")
        String code,

        @NotNull(message = "eventId is required")
        UUID eventId,

        @NotNull(message = "originalAmount is required")
        BigDecimal originalAmount
) {}
