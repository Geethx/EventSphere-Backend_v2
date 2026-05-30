package com.eventsphere.attendee.registration.controller;

import com.eventsphere.attendee.registration.dto.RegistrationRequest;
import com.eventsphere.attendee.registration.dto.RegistrationResponse;
import com.eventsphere.attendee.registration.service.RegistrationCommandService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

/**
 * Attendee registration / profile completion endpoint.
 * Accepts multipart/form-data with an optional ID card image.
 */
@RestController
@RequestMapping("/api/v1/attendee/profile")
public class RegistrationController {

    private final RegistrationCommandService registrationCommandService;

    public RegistrationController(RegistrationCommandService registrationCommandService) {
        this.registrationCommandService = registrationCommandService;
    }

    /**
     * Completes the attendee profile. Supports two flows:
     * <ul>
     *   <li>Outside Attendee — no ID card needed.</li>
     *   <li>University Student — ID card photo (idCard part) and domain-validated email required.</li>
     * </ul>
     */
    @PostMapping(value = "/complete", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RegistrationResponse> completeProfile(
            @RequestPart("data") RegistrationRequest request,
            @RequestPart(value = "idCard", required = false) MultipartFile idCard,
            @AuthenticationPrincipal Jwt jwt) throws IOException {

        UUID userId = UUID.fromString(jwt.getSubject());
        RegistrationResponse response = registrationCommandService.completeProfile(
                userId, request, idCard);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
