package com.eventsphere.tenantadmin.dashboard.dto;

import java.math.BigDecimal;

public record TicketSalesDataPointDto(
        String period,        // e.g. "2025-05"
        long ticketCount,
        BigDecimal totalSales
) {}
