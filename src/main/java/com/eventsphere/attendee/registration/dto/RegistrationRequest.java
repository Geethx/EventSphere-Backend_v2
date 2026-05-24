package com.eventsphere.attendee.registration.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

/**
 * Request body for completing an attendee's profile.
 * <p>
 * Two-tier flow:
 * <ul>
 *   <li><b>Outside Attendee</b> ({@code isStudent=false}): only {@code address} is needed.</li>
 *   <li><b>University Student</b> ({@code isStudent=true}): requires {@code tenantId},
 *       {@code universityEmail} (domain-validated), {@code faculty}, {@code batchYear},
 *       and a separate multipart {@code idCard} file upload.</li>
 * </ul>
 */
public record RegistrationRequest(

        String address,

        @JsonProperty("isStudent")
        boolean student,

        /** Required when isStudent = true. The UUID of the Tenant (university). */
        UUID tenantId,

        /** Required when isStudent = true. */
        String faculty,

        /** Required when isStudent = true. */
        Integer batchYear,

        /** Required when isStudent = true. Must end with @{tenant.domain}. */
        @Email(message = "universityEmail must be a valid email address")
        String universityEmail
) {}
