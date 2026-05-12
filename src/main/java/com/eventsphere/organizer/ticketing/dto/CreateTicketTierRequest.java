package com.eventsphere.organizer.ticketing.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Request body for creating a ticket tier within an event.
 */
public record CreateTicketTierRequest(

        @NotBlank(message = "name is required")
        String name,

        @NotNull(message = "price is required")
        @DecimalMin(value = "0.00", message = "price must be >= 0")
        BigDecimal price,

        @NotNull(message = "capacity is required")
        @Min(value = 1, message = "capacity must be at least 1")
        Integer capacity
) {}
