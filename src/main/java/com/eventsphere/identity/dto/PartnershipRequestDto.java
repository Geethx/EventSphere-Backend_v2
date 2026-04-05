package com.eventsphere.identity.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record PartnershipRequestDto(
        @NotBlank String universityName,
        @NotBlank String representativeName,
        @NotBlank String designation,
        @NotBlank @Email String officialEmail,
        @NotBlank String phone,
        String message) {}
