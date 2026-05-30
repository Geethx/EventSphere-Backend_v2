package com.eventsphere.publicapi.contact.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PartnershipSubmissionRequest(
        @NotBlank(message = "University name is required")
        String universityName,

        @NotBlank(message = "Official representative name is required")
        String representativeName,

        @NotBlank(message = "Designation is required")
        String designation,

        @NotBlank(message = "Official email is required")
        @Email(message = "Must be a valid email address")
        String officialEmail,

        @NotBlank(message = "Phone number is required")
        String phoneNumber,

        @Size(max = 2000, message = "Message must not exceed 2000 characters")
        String message
) {
}
