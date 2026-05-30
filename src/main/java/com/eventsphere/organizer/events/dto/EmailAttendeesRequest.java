package com.eventsphere.organizer.events.dto;

import jakarta.validation.constraints.NotBlank;

public record EmailAttendeesRequest(

        @NotBlank(message = "subject is required")
        String subject,

        @NotBlank(message = "body is required")
        String body
) {}
