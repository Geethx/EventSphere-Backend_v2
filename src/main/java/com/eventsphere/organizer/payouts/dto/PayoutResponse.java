package com.eventsphere.organizer.payouts.dto;

import com.eventsphere.organizer.payouts.entity.PayoutStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record PayoutResponse(
    UUID id,
    UUID eventId,
    BigDecimal totalRevenue,
    BigDecimal platformFee,
    BigDecimal netPayoutAmount,
    PayoutStatus status,
    LocalDateTime paidAt,
    LocalDateTime createdAt
) {}
