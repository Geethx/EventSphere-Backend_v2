package com.eventsphere.organizer.ticketing.dto;

import com.eventsphere.organizer.ticketing.entity.PromoCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Read-only projection of a PromoCode entity.
 */
public record PromoCodeResponse(
        UUID id,
        UUID eventId,
        String code,
        String discountType,
        BigDecimal discountValue,
        LocalDateTime validUntil,
        Integer maxUses,
        Integer usesCount,
        LocalDateTime createdAt
) {
    public static PromoCodeResponse from(PromoCode p) {
        return new PromoCodeResponse(
                p.getId(),
                p.getEvent().getId(),
                p.getCode(),
                p.getDiscountType(),
                p.getDiscountValue(),
                p.getValidUntil(),
                p.getMaxUses(),
                p.getUsesCount(),
                p.getCreatedAt()
        );
    }
}
