package com.eventsphere.organizer.ticketing.dto;

import java.util.List;

/**
 * Typed response for the generate-receipt endpoint.
 * The Organizer reviews this before calling dispatch-receipt.
 */
public record ReceiptPreviewResponse(
        BookingResponse booking,
        List<AttendeeResponse> attendees,
        String emailSubject,
        String suggestedHtmlBody
) {}
