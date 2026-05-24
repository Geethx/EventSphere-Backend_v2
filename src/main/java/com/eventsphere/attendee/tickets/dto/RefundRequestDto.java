package com.eventsphere.attendee.tickets.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request body for submitting a refund request.
 */
public record RefundRequestDto(
        @NotBlank(message = "reason is required")
        String reason
) {}
