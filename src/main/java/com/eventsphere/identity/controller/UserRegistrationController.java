package com.eventsphere.identity.controller;

import com.eventsphere.identity.dto.UserRegistrationDto;
import com.eventsphere.identity.dto.UserResponseDto;
import com.eventsphere.identity.service.UserService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/identity/users")
@Validated
public class UserRegistrationController {

    private final UserService userService;

    public UserRegistrationController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Called by the SPA immediately after Supabase sign-up so the relational model stays in sync. The caller must
     * present a Supabase access token whose {@code sub} claim matches {@link UserRegistrationDto#getId()}.
     */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseDto register(
            @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody UserRegistrationDto dto) {
        UUID subject = parseUuid(jwt.getSubject(), "Invalid JWT subject");
        if (!subject.equals(dto.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Authenticated subject must match the registration user id");
        }
        return userService.registerUser(dto);
    }

    private static UUID parseUuid(String raw, String message) {
        if (raw == null || raw.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, message);
        }
        try {
            return UUID.fromString(raw);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, message, ex);
        }
    }
}
