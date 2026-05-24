package com.eventsphere.attendee.registration.dto;

import java.util.UUID;

/**
 * Response after completing registration / profile setup.
 */
public record RegistrationResponse(
        UUID profileId,
        UUID userId,
        boolean student,
        String address,
        String faculty,
        Integer batchYear,
        String universityEmail,
        String idCardUrl,
        String message
) {}
