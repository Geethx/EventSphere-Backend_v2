package com.eventsphere.identity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;

/**
 * @param student when {@code null} during JSON binding, callers should treat it as {@code false} after merge.
 */
public record AttendeeProfileDto(
        String address,
        @JsonProperty("isStudent") Boolean student,
        String faculty,
        Integer batchYear,
        @Email String universityEmail,
        String idCardUrl) {}
