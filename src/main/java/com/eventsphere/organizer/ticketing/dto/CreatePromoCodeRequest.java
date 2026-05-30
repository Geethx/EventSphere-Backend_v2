package com.eventsphere.organizer.ticketing.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Request body for creating a promo code for an event.
 * discountType must be "FLAT" or "PERCENTAGE".
 */
public record CreatePromoCodeRequest(

        @NotBlank(message = "code is required")
        String code,

        @NotNull(message = "discountType is required")
        @Pattern(regexp = "FLAT|PERCENTAGE", message = "discountType must be FLAT or PERCENTAGE")
        String discountType,

        @NotNull(message = "discountValue is required")
        @DecimalMin(value = "0.01", message = "discountValue must be > 0")
        BigDecimal discountValue,

        /** Optional expiry — null means no expiry. */
        LocalDateTime validUntil,

        /** Optional max usage limit — null means unlimited. */
        Integer maxUses
) {}
