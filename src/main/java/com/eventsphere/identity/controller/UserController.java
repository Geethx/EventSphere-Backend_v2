package com.eventsphere.identity.controller;

import com.eventsphere.identity.dto.UpdatePasswordRequest;
import com.eventsphere.identity.dto.UpdateProfileRequest;
import com.eventsphere.identity.dto.UserResponseDto;
import com.eventsphere.identity.service.UserService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/identity/users")
@Validated
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** GET /api/identity/users/me — return current user profile. */
    @GetMapping("/me")
    public UserResponseDto me(@AuthenticationPrincipal Jwt jwt) {
        UUID subject = parseUuid(jwt.getSubject(), "Invalid JWT subject");
        return userService.getCurrentUser(subject);
    }

    /** PUT /api/identity/users/me — update fullName, phone, address. */
    @PutMapping("/me")
    public UserResponseDto updateMe(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UpdateProfileRequest body) {
        UUID subject = parseUuid(jwt.getSubject(), "Invalid JWT subject");
        return userService.updateProfile(subject, body);
    }

    /** PUT /api/identity/users/me/password — change password via Supabase Admin API. */
    @PutMapping("/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updatePassword(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UpdatePasswordRequest body) {
        UUID subject = parseUuid(jwt.getSubject(), "Invalid JWT subject");
        userService.updatePassword(subject, body);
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
