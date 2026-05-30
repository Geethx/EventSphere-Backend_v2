package com.eventsphere.organizer.payouts.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record OrganizerBankProfileResponse(
    UUID id,
    UUID tenantId,
    String accountHolderName,
    String bankName,
    String accountNumber,
    String routingNumber,
    BigDecimal negativeBalance
) {}
