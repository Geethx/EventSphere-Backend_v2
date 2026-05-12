package com.eventsphere.organizer.ticketing.dto;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Result of a promo code validation — returned to the frontend before booking.
 * The uses_count is NOT incremented at this stage; it increments only when a
 * booking is confirmed via {@code createBooking}.
 */
public record ValidatePromoCodeResponse(
        UUID promoCodeId,
        String code,
        String discountType,
        BigDecimal discountValue,
        BigDecimal originalAmount,
        BigDecimal discountedAmount,
        boolean valid,
        String message
) {}
